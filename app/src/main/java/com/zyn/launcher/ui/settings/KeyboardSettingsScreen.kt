package com.zyn.launcher.ui.settings

import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zyn.launcher.R
import com.zyn.launcher.keyboard.GroqKeyboardAi
import com.zyn.launcher.keyboard.LocalKeyboardLearning

/**
 * The keyboard page: a live preview of the keyboard, the two steps that put it to work on the
 * phone, and what it does with the text that is typed.
 */
@Composable
fun KeyboardSettingsScreen(actions: SettingsActions, onOpenAi: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var refresh by remember { mutableStateOf(0) }
    var learningEnabled by remember { mutableStateOf(LocalKeyboardLearning.isEnabled(context)) }
    var savedCount by remember { mutableStateOf(LocalKeyboardLearning.history(context).size) }
    var aiEnabled by remember { mutableStateOf(GroqKeyboardAi.isEnabled(context)) }
    var showClearConfirmation by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh++
                learningEnabled = LocalKeyboardLearning.isEnabled(context)
                savedCount = LocalKeyboardLearning.history(context).size
                aiEnabled = GroqKeyboardAi.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val enabled = remember(refresh) { context.zynKeyboardEnabled() }
    val selected = remember(refresh) { context.zynKeyboardSelected() }
    val eraseHistory: (() -> Unit)? = if (savedCount > 0) {
        { showClearConfirmation = true }
    } else {
        null
    }

    SettingsPage(title = stringResource(R.string.keyboard_title), onBack = onBack) {
        item { KeyboardPreviewCard() }
        item { Spacer(Modifier.height(10.dp)) }
        item { SectionFooter(stringResource(R.string.keyboard_preview_note)) }

        item { SectionHeader(stringResource(R.string.keyboard_setup_header)) }
        item {
            SettingsCard {
                NavRow(
                    icon = if (enabled) Icons.Rounded.Check else Icons.Rounded.Keyboard,
                    title = stringResource(R.string.keyboard_enable),
                    description = stringResource(
                        if (enabled) R.string.keyboard_enabled else R.string.keyboard_enable_detail,
                    ),
                    onClick = actions::openKeyboardSettings,
                    tileColor = if (enabled) SettingsStyle.Tile.Green else SettingsStyle.Tile.Blue,
                )
                NavRow(
                    icon = if (selected) Icons.Rounded.Check else Icons.Rounded.Public,
                    title = stringResource(R.string.keyboard_select),
                    description = stringResource(
                        if (selected) R.string.keyboard_selected else R.string.keyboard_select_detail,
                    ),
                    onClick = if (enabled) actions::showKeyboardPicker else actions::openKeyboardSettings,
                    tileColor = if (selected) SettingsStyle.Tile.Green else SettingsStyle.Tile.Indigo,
                )
            }
        }
        item { SectionFooter(stringResource(R.string.keyboard_setup_footer)) }

        item { SectionHeader(stringResource(R.string.keyboard_features_header)) }
        item {
            SettingsCard {
                NavRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.keyboard_ai_title),
                    description = stringResource(
                        if (aiEnabled) R.string.keyboard_ai_enabled else R.string.keyboard_ai_tap_note,
                    ),
                    onClick = onOpenAi,
                    tileColor = SettingsStyle.Tile.Purple,
                )
                IconSwitchRow(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.keyboard_learn_toggle),
                    description = stringResource(R.string.keyboard_learn_detail_short),
                    checked = learningEnabled,
                    onCheckedChange = { checked ->
                        LocalKeyboardLearning.setEnabled(context, checked)
                        learningEnabled = checked
                    },
                    tileColor = SettingsStyle.Tile.Indigo,
                )
                NavRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = stringResource(R.string.keyboard_history_clear),
                    description = if (savedCount > 0) {
                        stringResource(R.string.keyboard_history_count, savedCount)
                    } else {
                        stringResource(R.string.keyboard_history_none)
                    },
                    onClick = eraseHistory,
                    tileColor = if (savedCount > 0) SettingsStyle.Tile.Red else SettingsStyle.Tile.Gray,
                )
            }
        }
        item { SectionFooter(stringResource(R.string.keyboard_clean_privacy_note)) }
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text(stringResource(R.string.keyboard_clear_title)) },
            text = { Text(stringResource(R.string.keyboard_clear_body)) },
            confirmButton = {
                TextButton(onClick = {
                    LocalKeyboardLearning.clear(context)
                    savedCount = 0
                    showClearConfirmation = false
                }) { Text(stringResource(R.string.keyboard_clear_action), color = Color(0xFFFF453A)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

private fun Context.zynKeyboardEnabled(): Boolean {
    val manager = getSystemService(InputMethodManager::class.java)
    return manager.enabledInputMethodList.any { it.packageName == packageName && it.serviceInfo.name == "com.zyn.launcher.keyboard.ZynKeyboardService" }
}

private fun Context.zynKeyboardSelected(): Boolean {
    val selectedId = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: return false
    return selectedId.startsWith("$packageName/") && selectedId.contains("ZynKeyboardService")
}
