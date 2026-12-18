package com.zyn.launcher.ui.lockscreen

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyn.launcher.R
import com.zyn.launcher.settings.LockScreenPreferences
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@SuppressLint("NonObservableLocale")
@Composable
fun LockScreenSurface(
    preferences: LockScreenPreferences,
    wallpaper: ImageBitmap? = null,
    modifier: Modifier = Modifier,
    onUnlock: (() -> Unit)? = null,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(30_000)
        }
    }
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now))
    val date = SimpleDateFormat("EEEE, d 'de' MMMM", Locale.getDefault()).format(Date(now))
    Box(modifier.fillMaxSize().background(Color(0xFF11131D))) {
        if (wallpaper != null) {
            androidx.compose.foundation.Image(
                bitmap = wallpaper,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.92f),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Medium,
            )
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = preferences.dimAmount)))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .18f), Color.Transparent, Color.Black.copy(alpha = .5f)))))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))
            Icon(Icons.Rounded.Lock, null, tint = Color.White.copy(alpha = .9f), modifier = Modifier.size(18.dp))
            Text(time, color = Color.White, fontSize = 76.sp, lineHeight = 80.sp, fontWeight = FontWeight.Light)
            if (preferences.showDate) Text(date.replaceFirstChar { it.uppercase() }, color = Color.White.copy(alpha = .95f), fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LockCircleButton(Icons.Rounded.FlashlightOn, stringResource(R.string.lockscreen_flashlight))
                LockCircleButton(Icons.Rounded.PhotoCamera, stringResource(R.string.lockscreen_camera))
            }
            Spacer(Modifier.height(20.dp))
            if (preferences.showHint) {
                Text(stringResource(R.string.lockscreen_swipe_hint), color = Color.White.copy(alpha = .78f), fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
            }
            Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = .82f)))
            Spacer(Modifier.height(4.dp))
        }
        if (onUnlock != null) Box(Modifier.fillMaxSize().clickable(onClick = onUnlock))
    }
}

@Composable
private fun LockCircleButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String) {
    Box(Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = .34f)), contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = Color.White, modifier = Modifier.size(23.dp))
    }
}
