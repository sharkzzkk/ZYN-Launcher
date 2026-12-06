package com.zyn.launcher.keyboard

import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.zyn.launcher.R
import com.zyn.launcher.ui.theme.ZynKeyboard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Optional IME with on-device history and a user-triggered, remote AI completion button. */
class ZynKeyboardService : InputMethodService() {
    private var sessionDraft by mutableStateOf("")
    private var privateEditor by mutableStateOf(false)
    private var candidates by mutableStateOf(emptyList<String>())
    private var aiLoading by mutableStateOf(false)
    private var aiEnabled by mutableStateOf(false)
    /** Grows with every new field, so the keyboard starts fresh for it. */
    private var sessionId by mutableStateOf(0)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var requestVersion = 0

    override fun onCreateInputView(): View {
        aiEnabled = GroqKeyboardAi.isEnabled(this)
        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                ZynKeyboard(
                    suggestions = candidates,
                    onSuggestion = ::applySuggestion,
                    onText = ::insertText,
                    onDelete = ::delete,
                    onEnter = ::handleEnter,
                    onSwitchKeyboard = ::switchToNextKeyboard,
                    aiEnabled = aiEnabled && !privateEditor,
                    aiLoading = aiLoading,
                    onRequestAi = ::requestAiSuggestions,
                    sessionId = sessionId,
                )
            }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        val nextEditorIsPrivate = attribute?.isSensitiveInput() ?: true
        if (!restarting || nextEditorIsPrivate != privateEditor) {
            saveCurrentSession()
            sessionDraft = ""
        }
        requestVersion++
        aiLoading = false
        privateEditor = nextEditorIsPrivate
        aiEnabled = GroqKeyboardAi.isEnabled(this)
        sessionId++
        refreshSuggestions()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        requestVersion++
        aiLoading = false
        saveCurrentSession()
        sessionDraft = ""
        candidates = emptyList()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun insertText(text: String) {
        currentInputConnection?.commitText(text, 1)
        if (!privateEditor) {
            sessionDraft = KeyboardText.insert(sessionDraft, text)
            requestVersion++
            aiLoading = false
            refreshSuggestions()
        }
    }

    private fun delete() {
        currentInputConnection?.deleteSurroundingTextInCodePoints(1, 0)
        if (!privateEditor && sessionDraft.isNotEmpty()) {
            sessionDraft = KeyboardText.deleteLast(sessionDraft)
            requestVersion++
            aiLoading = false
            refreshSuggestions()
        }
    }

    private fun applySuggestion(word: String) {
        val connection = currentInputConnection ?: return
        if (privateEditor) return
        val typedPrefix = KeyboardText.partialWord(sessionDraft)
        val prefixLength = typedPrefix.codePointCount(0, typedPrefix.length)
        if (prefixLength > 0) connection.deleteSurroundingTextInCodePoints(prefixLength, 0)
        val replacement = if (typedPrefix.firstOrNull()?.isUpperCase() == true) word.replaceFirstChar { it.titlecase() } else word
        connection.commitText("$replacement ", 1)
        sessionDraft = KeyboardText.applySuggestion(sessionDraft, word)
        requestVersion++
        aiLoading = false
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        candidates = if (privateEditor || !LocalKeyboardLearning.isEnabled(this)) {
            emptyList()
        } else {
            LocalKeyboardLearning.suggestions(this, sessionDraft)
        }
    }

    /** Hands the typing over to the next keyboard the user has enabled. */
    private fun switchToNextKeyboard() {
        runCatching { switchToNextInputMethod(false) }
    }

    /** Sends only the recent typed buffer after an explicit tap on the sparkle button. */
    private fun requestAiSuggestions() {
        if (privateEditor || !GroqKeyboardAi.isEnabled(this) || sessionDraft.isBlank() || aiLoading) return
        val config = GroqKeyboardAi.config(this)
        if (!config.enabled || !config.consented || config.apiKey.isBlank()) return
        val contextText = sessionDraft.takeLast(160)
        val version = ++requestVersion
        aiLoading = true
        serviceScope.launch {
            try {
                val result = GroqKeyboardAi.suggest(config, contextText)
                if (version == requestVersion && !privateEditor) {
                    if (result.isNotEmpty()) candidates = result
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (version == requestVersion) {
                    Toast.makeText(applicationContext, getString(R.string.keyboard_ai_request_failed), Toast.LENGTH_SHORT).show()
                }
            } finally {
                if (version == requestVersion) aiLoading = false
            }
        }
    }

    private fun saveCurrentSession() {
        if (!privateEditor && LocalKeyboardLearning.isEnabled(this)) {
            LocalKeyboardLearning.saveSession(this, sessionDraft)
        }
    }

    private fun handleEnter() {
        val connection = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_NONE
        val noInlineAction = (currentInputEditorInfo?.imeOptions ?: 0).and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (!noInlineAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            saveCurrentSession()
            sessionDraft = ""
            connection.performEditorAction(action)
        } else {
            connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            if (!privateEditor) {
                sessionDraft = KeyboardText.insert(sessionDraft, "\n")
                refreshSuggestions()
            }
        }
    }

    private fun EditorInfo.isSensitiveInput(): Boolean {
        if (imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0) return true
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        if (inputClass == InputType.TYPE_CLASS_TEXT &&
            inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0
        ) return true
        return when (inputClass) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }
}
