package com.zyn.launcher.ui.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyn.launcher.R
import com.zyn.launcher.island.IslandAccess
import com.zyn.launcher.settings.IconArea
import com.zyn.launcher.settings.SettingsState

private val Defaults = SettingsState()

@Composable
fun IconSettingsScreen(vm: SettingsViewModel, actions: SettingsActions, onOpenArea: (IconArea) -> Unit, onBack: () -> Unit) {
    val settings by vm.settings.state.collectAsStateWithLifecycle()
    val grants by IslandAccess.state.collectAsStateWithLifecycle()
    // Local values while dragging; persisted when the finger is lifted.
    var scale by remember(settings.iconScale) { mutableFloatStateOf(settings.iconScale) }
    var corner by remember(settings.iconCorner) { mutableFloatStateOf(settings.iconCorner) }
    val apps = sampleApps(vm, 3)

    SettingsPage(
        title = stringResource(R.string.row_icons),
        onBack = onBack,
        action = {
            ResetAction {
                vm.settings.update {
                    it.copy(
                        iconScale = Defaults.iconScale,
                        iconCorner = Defaults.iconCorner,
                        showLabels = Defaults.showLabels,
                        iconEdge = Defaults.iconEdge,
                        iphoneIconTheme = Defaults.iphoneIconTheme,
                    )
                }
            }
        },
    ) {
        item { SettingsCard { IconPreviewRow(apps, settings, scale, corner) } }
        item { Spacer(Modifier.height(16.dp)) }
        item {
            SettingsCard {
                SliderRow(
                    title = stringResource(R.string.icons_size),
                    value = scale,
                    valueText = percent(scale),
                    onValueChange = { scale = it },
                    onValueChangeFinished = { vm.settings.update { it.copy(iconScale = scale) } },
                    valueRange = SettingsState.MIN_ICON_SCALE..SettingsState.MAX_ICON_SCALE,
                )
                SliderRow(
                    title = stringResource(R.string.icons_corner),
                    value = corner,
                    valueText = percent(corner / SettingsState.MAX_ICON_CORNER),
                    onValueChange = { corner = it },
                    onValueChangeFinished = { vm.settings.update { it.copy(iconCorner = corner) } },
                    valueRange = 0f..SettingsState.MAX_ICON_CORNER,
                )
                SwitchRow(stringResource(R.string.icons_edge), settings.iconEdge, onCheckedChange = { value ->
                    vm.settings.update { it.copy(iconEdge = value) }
                })
                SwitchRow(stringResource(R.string.icons_iphone_theme), settings.iphoneIconTheme, onCheckedChange = { value ->
                    vm.settings.setIphoneIconTheme(value)
                })
                SwitchRow(stringResource(R.string.icons_labels), settings.showLabels, onCheckedChange = { value ->
                    vm.settings.update { it.copy(showLabels = value) }
                })
            }
        }
        item { SectionFooter(stringResource(R.string.icons_footer)) }
        item { SectionHeader(stringResource(R.string.icons_section_areas)) }
        item { SettingsCard { AreaIconRows(settings, onOpenArea) } }
        item { SectionHeader(stringResource(R.string.badges_section)) }
        item {
            SettingsCard {
                BadgeRows(settings.badges, grants, actions) { style -> vm.settings.update { it.copy(badges = style) } }
            }
        }
    }
}
