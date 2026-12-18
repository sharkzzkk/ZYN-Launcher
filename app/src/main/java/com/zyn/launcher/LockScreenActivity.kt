package com.zyn.launcher

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyn.launcher.settings.LauncherSettings
import com.zyn.launcher.ui.glass.WallpaperBlur
import com.zyn.launcher.ui.lockscreen.LockScreenSurface

class LockScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val settings = LauncherSettings.get(this)
        setContent {
            BackHandler { finish() }
            val wallpaper by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null) {
                value = WallpaperBlur.loadPreview(this@LockScreenActivity)
            }
            LockScreenSurface(
                preferences = settings.state.collectAsStateWithLifecycle().value.lockScreen,
                wallpaper = wallpaper,
                onUnlock = ::finish,
            )
        }
    }
}
