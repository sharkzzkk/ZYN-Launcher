package com.zyn.launcher.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zyn.launcher.R
import com.zyn.launcher.keyboard.GroqKeyboardAi
import com.zyn.launcher.ui.theme.LocalAccent

@Composable
fun KeyboardAiSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Read in composition: a language change then updates the messages, which
    // LocalContext.getString would keep in the language of the first composition.
    val savedText = stringResource(R.string.keyboard_ai_saved)
    val invalidEndpointText = stringResource(R.string.keyboard_ai_invalid_endpoint)
    val invalidModelText = stringResource(R.string.keyboard_ai_invalid_model)
    val saveErrorText = stringResource(R.string.keyboard_ai_save_error)
    val setupRequiredText = stringResource(R.string.keyboard_ai_setup_required)
    var config by remember { mutableStateOf(GroqKeyboardAi.config(context)) }
    var endpoint by remember(config.endpoint) { mutableStateOf(config.endpoint) }
    var model by remember(config.model) { mutableStateOf(config.model) }
    var apiKey by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var showConsent by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) config = GroqKeyboardAi.config(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    SettingsPage(title = stringResource(R.string.keyboard_ai_title), onBack = onBack) {
        item { SectionHeader(stringResource(R.string.keyboard_ai_provider_header)) }
        item {
            SettingsCard {
                SettingsTextField(endpoint, { endpoint = it; status = "" }, stringResource(R.string.keyboard_ai_endpoint))
                SettingsTextField(model, { model = it; status = "" }, stringResource(R.string.keyboard_ai_model))
                SettingsRow(onClick = null) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.keyboard_ai_key), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        BasicTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it; status = "" },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(LocalAccent.current.primary),
                            decorationBox = { inner ->
                                if (apiKey.isEmpty()) Text(
                                    stringResource(if (config.apiKey.isNotBlank()) R.string.keyboard_ai_key_saved else R.string.keyboard_ai_key_placeholder),
                                    color = SettingsStyle.SecondaryText,
                                    fontSize = 14.sp,
                                )
                                inner()
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                        )
                    }
                }
            }
        }
        item { SectionFooter(stringResource(R.string.keyboard_ai_key_note)) }
        item {
            PrimaryButton(stringResource(R.string.action_save), onClick = {
                val result = GroqKeyboardAi.saveConfiguration(context, endpoint, model, apiKey)
                result.onSuccess {
                    apiKey = ""
                    config = GroqKeyboardAi.config(context)
                    endpoint = config.endpoint
                    model = config.model
                    status = savedText
                }.onFailure { error ->
                    status = when {
                        !GroqKeyboardAi.isValidEndpoint(endpoint.trim()) -> invalidEndpointText
                        model.isBlank() -> invalidModelText
                        else -> saveErrorText
                    }
                }
            })
        }
        if (status.isNotBlank()) item {
            Text(
                status,
                color = if (status == savedText) Color(0xFF30D158) else Color(0xFFFF6961),
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        item { SectionHeader(stringResource(R.string.keyboard_ai_usage_header)) }
        item {
            SettingsCard {
                SettingsRow(onClick = null) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(R.string.keyboard_ai_enable), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(
                            stringResource(if (config.enabled && config.consented) R.string.keyboard_ai_enabled else R.string.keyboard_ai_disabled),
                            color = SettingsStyle.SecondaryText,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                    IosSwitch(
                        checked = config.enabled && config.consented,
                        enabled = config.apiKey.isNotBlank() &&
                            GroqKeyboardAi.isValidEndpoint(config.endpoint) &&
                            endpoint.trim() == config.endpoint && model.trim() == config.model,
                        onCheckedChange = { checked ->
                            if (checked) {
                                showConsent = true
                            } else {
                                GroqKeyboardAi.setEnabledAfterConsent(context, false)
                                config = GroqKeyboardAi.config(context)
                            }
                        },
                    )
                }
            }
        }
        item { SectionFooter(stringResource(R.string.keyboard_ai_usage_note)) }
    }

    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text(stringResource(R.string.keyboard_ai_consent_title)) },
            text = { Text(stringResource(R.string.keyboard_ai_consent_body, config.endpoint)) },
            confirmButton = {
                TextButton(onClick = {
                    val enabled = GroqKeyboardAi.setEnabledAfterConsent(context, true, acceptedDisclosure = true)
                    config = GroqKeyboardAi.config(context)
                    if (!enabled) status = setupRequiredText
                    showConsent = false
                }) { Text(stringResource(R.string.keyboard_ai_consent_accept), color = LocalAccent.current.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showConsent = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}
