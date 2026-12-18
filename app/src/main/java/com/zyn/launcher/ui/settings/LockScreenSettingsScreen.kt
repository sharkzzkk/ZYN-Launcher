package com.zyn.launcher.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyn.launcher.R
import com.zyn.launcher.ui.lockscreen.LockScreenSurface

@Composable
fun LockScreenSettingsScreen(vm: SettingsViewModel, actions: SettingsActions, onBack: () -> Unit) {
    val settings by vm.settings.state.collectAsStateWithLifecycle()
    val wallpaper by vm.wallpaper.collectAsStateWithLifecycle()
    val lock = settings.lockScreen
    SettingsPage(stringResource(R.string.lockscreen_title), onBack) {
        item {
            LockScreenSurface(
                preferences = lock,
                wallpaper = wallpaper,
                modifier = Modifier.fillMaxWidth().height(520.dp).clip(RoundedCornerShape(28.dp)),
            )
        }
        item { SectionGap() }
        item {
            SettingsCard {
                IconSwitchRow(
                    Icons.Rounded.Lock,
                    stringResource(R.string.lockscreen_enable),
                    lock.enabled,
                    onCheckedChange = { enabled ->
                        vm.settings.update { state ->
                            state.copy(lockScreen = lock.copy(enabled = enabled).sanitized())
                        }
                        if (enabled && !actions.isLockScreenServiceEnabled) {
                            actions.requestLockScreenAccess()
                        } else if (enabled && actions.isXiaomiDevice) {
                            actions.openLockScreenOemPermissions()
                        }
                    },
                    tileColor = SettingsStyle.Tile.Purple,
                )
                IconSwitchRow(Icons.Rounded.Lock, stringResource(R.string.lockscreen_show_date), lock.showDate,
                    onCheckedChange = { showDate -> vm.settings.update { state -> state.copy(lockScreen = lock.copy(showDate = showDate)) } },
                    tileColor = SettingsStyle.Tile.Blue)
                IconSwitchRow(Icons.Rounded.Lock, stringResource(R.string.lockscreen_show_hint), lock.showHint,
                    onCheckedChange = { showHint -> vm.settings.update { state -> state.copy(lockScreen = lock.copy(showHint = showHint)) } },
                    tileColor = SettingsStyle.Tile.Teal)
            }
        }
        item { SectionGap() }
        item {
            SettingsCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.lockscreen_dim), color = Color.White, fontSize = 17.sp)
                    Slider(
                        value = lock.dimAmount,
                        onValueChange = { value -> vm.settings.update { it.copy(lockScreen = lock.copy(dimAmount = value)) } },
                        valueRange = 0f..0.65f,
                    )
                    Text(stringResource(R.string.lockscreen_security_note), color = SettingsStyle.SecondaryText, fontSize = 13.sp)
                    Text(
                        stringResource(
                            if (actions.isLockScreenServiceEnabled) R.string.lockscreen_accessibility_status_on
                            else R.string.lockscreen_accessibility_status_off,
                        ),
                        color = if (actions.isLockScreenServiceEnabled) Color(0xFF8FE3B0) else SettingsStyle.SecondaryText,
                        fontSize = 13.sp,
                    )
                    if (!actions.isLockScreenServiceEnabled) {
                        Button(onClick = actions::requestLockScreenAccess, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.lockscreen_accessibility_action))
                        }
                    }
                    if (actions.isXiaomiDevice) {
                        SectionGap()
                        Text(stringResource(R.string.lockscreen_xiaomi_title), color = Color.White, fontSize = 16.sp)
                        Text(
                            stringResource(R.string.lockscreen_xiaomi_help),
                            color = SettingsStyle.SecondaryText,
                            fontSize = 13.sp,
                        )
                        Button(
                            onClick = actions::openLockScreenOemPermissions,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.lockscreen_xiaomi_other_permissions))
                        }
                        Button(
                            onClick = actions::openLockScreenAutoStart,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.lockscreen_xiaomi_autostart))
                        }
                        Button(
                            onClick = actions::openLockScreenBatterySettings,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.lockscreen_xiaomi_battery))
                        }
                    }
                    Button(onClick = actions::openLockScreenPreview, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.lockscreen_test))
                    }
                }
            }
        }
    }
}
