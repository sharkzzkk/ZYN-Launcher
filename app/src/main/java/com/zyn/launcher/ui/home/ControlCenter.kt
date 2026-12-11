package com.zyn.launcher.ui.home

import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ControlCenter(
    onClose: () -> Unit,
    actions: LauncherActions,
) {
    val context = LocalContext.current
    val audio = remember { context.getSystemService(AudioManager::class.java) }
    var brightness by remember { mutableFloatStateOf(readBrightness(context)) }
    var volume by remember { mutableFloatStateOf(readVolume(audio)) }
    var torch by remember { mutableStateOf(false) }
    var rotation by remember { mutableStateOf(readRotation(context)) }
    var focus by remember { mutableStateOf(false) }

    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.54f)).clickable(onClick = onClose),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)
                .clickable(onClick = {})
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xCC202124))
                .padding(18.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Central de Controle", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("ZYN • estilo iPhone", color = Color.White.copy(alpha = .62f), fontSize = 13.sp)
                }
                IconButton(Icons.Rounded.Close, "Fechar", onClose, Color.White.copy(alpha = .16f))
            }
            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth().height(142.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Panel(Modifier.weight(1.2f).fillMaxHeight()) {
                    Text("Conexões", color = Color.White.copy(alpha = .72f), fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Toggle(Icons.Default.Wifi, "Wi‑Fi", true) { actions.openWifiSettings() }
                        Toggle(Icons.Default.Bluetooth, "Bluetooth", true) { actions.openBluetoothSettings() }
                    }
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Toggle(Icons.Default.AirplanemodeActive, "Avião", false) { actions.openAirplaneSettings() }
                        Toggle(Icons.Default.Nightlight, "Foco", focus) { focus = !focus; actions.openDoNotDisturbSettings() }
                    }
                }
                Panel(Modifier.weight(.8f).fillMaxHeight()) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(alpha = .82f), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Não reproduzindo", color = Color.White, fontSize = 13.sp, maxLines = 1)
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("‹", color = Color.White, fontSize = 28.sp)
                        Text("▶", color = Color.White, fontSize = 18.sp)
                        Text("›", color = Color.White, fontSize = 28.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VerticalSliderCard(Icons.Default.Brightness6, "Brilho", brightness, Modifier.weight(1f)) { value -> brightness = value; actions.setScreenBrightness(value) }
                VerticalSliderCard(Icons.Default.VolumeUp, "Volume", volume, Modifier.weight(1f)) { value -> volume = value; actions.setMusicVolume(value) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToggleCard(Icons.Default.FlashlightOn, "Lanterna", torch) { torch = !torch; actions.toggleFlashlight(torch) }
                    ToggleCard(Icons.Default.ScreenRotation, "Rotação", rotation) { rotation = !rotation; actions.toggleRotation(rotation) }
                }
            }
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionCard(Icons.Default.CameraAlt, "Câmera", Modifier.weight(1f)) { actions.openCamera() }
                ActionCard(Icons.Default.Settings, "Ajustes", Modifier.weight(1f)) { actions.openSettings() }
                ActionCard(Icons.Default.Lock, "Tela", Modifier.weight(1f)) { actions.lockScreen() }
                ActionCard(Icons.Default.MoreHoriz, "Mais", Modifier.weight(1f)) { actions.openSystemSettings() }
            }
            Spacer(Modifier.weight(1f))
            Text("Deslize para baixo a partir do canto superior direito para abrir", color = Color.White.copy(alpha = .48f), fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable private fun Panel(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) = Column(modifier.clip(RoundedCornerShape(24.dp)).background(Color.White.copy(alpha = .10f)).padding(12.dp), content = content)

@Composable private fun ToggleCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean, onClick: () -> Unit) = Panel(Modifier.fillMaxWidth().height(85.dp)) { Toggle(icon, label, active, onClick) }

@Composable private fun Toggle(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(18.dp)).background(if (active) Color(0xFF0A84FF) else Color.White.copy(alpha = .14f)), contentAlignment = Alignment.Center) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(23.dp)) }
        Spacer(Modifier.height(4.dp)); Text(label, color = Color.White.copy(alpha = .82f), fontSize = 11.sp)
    }
}

@Composable private fun VerticalSliderCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: Float, modifier: Modifier, onValueChange: (Float) -> Unit) {
    Panel(modifier) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp)); Spacer(Modifier.height(4.dp)); Text(label, color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
        Slider(value = value, onValueChange = onValueChange, modifier = Modifier.weight(1f).width(54.dp).rotate(270f), valueRange = 0f..1f)
    }
}

@Composable private fun ActionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) = Column(modifier.height(72.dp).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = .1f)).clickable(onClick = onClick).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp)); Spacer(Modifier.height(4.dp)); Text(label, color = Color.White.copy(alpha = .82f), fontSize = 10.sp) }

@Composable private fun IconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, color: Color) = Box(Modifier.size(42.dp).clip(RoundedCornerShape(16.dp)).background(color).clickable(onClick = onClick), contentAlignment = Alignment.Center) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp)) }

private fun readBrightness(context: Context): Float = runCatching { Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f }.getOrDefault(.5f).coerceIn(0f, 1f)
private fun readVolume(audio: AudioManager): Float = (audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)).coerceIn(0f, 1f)
private fun readRotation(context: Context): Boolean = runCatching { Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION) == 1 }.getOrDefault(false)
