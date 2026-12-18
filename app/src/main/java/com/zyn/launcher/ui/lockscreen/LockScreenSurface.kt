package com.zyn.launcher.ui.lockscreen

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.consume
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.platform.LocalDensity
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
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 72.dp.toPx() }
    val gestureModifier = if (onUnlock != null) {
        Modifier.pointerInput(onUnlock, swipeThreshold) {
            var dragDistance = 0f
            detectVerticalDragGestures(
                onDragStart = { dragDistance = 0f },
                onVerticalDrag = { change, dragAmount ->
                    dragDistance += dragAmount
                    change.consume()
                },
                onDragEnd = {
                    if (dragDistance <= -swipeThreshold) onUnlock()
                },
                onDragCancel = { dragDistance = 0f },
            )
        }
    } else {
        Modifier
    }

    Box(modifier.fillMaxSize().then(gestureModifier).background(Color(0xFF11131D))) {
        if (wallpaper != null) {
            androidx.compose.foundation.Image(
                bitmap = wallpaper,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.92f),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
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
            Icon(Icons.Rounded.Lock, null, tint = Color.White.copy(alpha = .9f), modifier = Modifier.height(18.dp))
            Text(time, color = Color.White, fontSize = 76.sp, lineHeight = 80.sp, fontWeight = FontWeight.Light)
            if (preferences.showDate) Text(date.replaceFirstChar { it.uppercase() }, color = Color.White.copy(alpha = .95f), fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            if (preferences.showHint) {
                Text(stringResource(R.string.lockscreen_swipe_hint), color = Color.White.copy(alpha = .78f), fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
            }
            Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = .82f)))
            Spacer(Modifier.height(4.dp))
        }
    }
}
