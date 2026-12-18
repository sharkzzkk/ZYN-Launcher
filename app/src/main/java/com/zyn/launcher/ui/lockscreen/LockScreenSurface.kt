package com.zyn.launcher.ui.lockscreen

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyn.launcher.R
import com.zyn.launcher.settings.LockScreenPreferences
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen visual layout inspired by the supplied reference: compact date at the top,
 * oversized translucent clock, current device wallpaper, and two circular bottom shortcuts.
 * Android's native keyguard remains responsible for secure authentication.
 */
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
            delay(15_000)
        }
    }

    val locale = Locale.getDefault()
    val time = SimpleDateFormat("H:mm", locale).format(Date(now))
    val date = SimpleDateFormat("EEE MMM d", locale).format(Date(now))
    val swipeThreshold = with(LocalDensity.current) { 72.dp.toPx() }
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

    Box(modifier.fillMaxSize().then(gestureModifier).background(Color(0xFF160710))) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                filterQuality = FilterQuality.Medium,
            )
        }

        // Keep the wallpaper visible but let the large pale clock remain legible.
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = preferences.dimAmount)))
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = 0.10f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.18f),
                    ),
                ),
            ),
        )

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val clockSize = (maxWidth.value * 0.43f).coerceIn(132f, 180f).sp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (preferences.showDate) {
                    Text(
                        text = date,
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = time,
                    color = Color(0xFFEBC8D8).copy(alpha = 0.66f),
                    fontSize = clockSize,
                    lineHeight = clockSize * 0.94f,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-5).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF5D1837).copy(alpha = 0.40f),
                            offset = Offset(0f, 5f),
                            blurRadius = 18f,
                        ),
                    ),
                )
            }

            if (preferences.showHint) {
                Text(
                    text = stringResource(R.string.lockscreen_swipe_hint),
                    color = Color.White.copy(alpha = 0.52f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 104.dp),
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = maxWidth * 0.16f, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LockScreenShortcut(
                    icon = Icons.Rounded.FlashlightOn,
                    description = stringResource(R.string.lockscreen_flashlight),
                )
                LockScreenShortcut(
                    icon = Icons.Rounded.PhotoCamera,
                    description = stringResource(R.string.lockscreen_camera),
                )
            }
        }
    }
}

@Composable
private fun LockScreenShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
) {
    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = Color.White,
            modifier = Modifier.size(30.dp),
        )
    }
}
