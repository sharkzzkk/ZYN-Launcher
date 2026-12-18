package com.zyn.launcher.lockscreen

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.zyn.launcher.settings.AppLanguage
import com.zyn.launcher.settings.LauncherSettings
import com.zyn.launcher.ui.glass.WallpaperBlur
import com.zyn.launcher.ui.lockscreen.LockScreenSurface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Owns the real lock-screen visual layer. It never reads other windows and never replaces the
 * Android PIN, pattern or biometric prompt: a tap removes this visual layer and reveals Android's
 * own secure keyguard.
 */
class LockScreenWindowService : AccessibilityService() {
    private lateinit var window: LockScreenWindow

    override fun onServiceConnected() {
        super.onServiceConnected()
        window = LockScreenWindow(this)
        window.start()
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        if (::window.isInitialized) window.close()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (::window.isInitialized) window.close()
        super.onDestroy()
    }
}

private class LockScreenWindow(private val context: Context) : AutoCloseable {
    private val manager = context.getSystemService(WindowManager::class.java)
    private val settings = LauncherSettings.get(context)
    private val keyguard = context.getSystemService(android.app.KeyguardManager::class.java)
    private val power = context.getSystemService(PowerManager::class.java)
    private val main = Handler(Looper.getMainLooper())
    private var view: ComposeView? = null
    private var lifecycle: LockScreenLifecycle? = null
    private var closed = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF, Intent.ACTION_USER_PRESENT -> hide()
                Intent.ACTION_SCREEN_ON -> update()
            }
        }
    }

    fun start() {
        context.registerReceiver(receiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        })
        update()
    }

    private fun update() {
        if (closed) return
        val shouldShow = settings.state.value.lockScreen.enabled &&
            power.isInteractive && keyguard.isKeyguardLocked
        if (shouldShow) show() else hide()
    }

    private fun show() {
        if (view != null || closed) return
        val owner = LockScreenLifecycle()
        val compose = ComposeView(AppLanguage.wrap(context)).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val prefs by settings.state.collectAsStateWithLifecycle()
                val wallpaper by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null) {
                    value = WallpaperBlur.loadPreview(context)
                }
                LockScreenSurface(preferences = prefs.lockScreen, wallpaper = wallpaper, onUnlock = ::hide)
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            setFitInsetsTypes(0)
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            title = "ZYN Lock Screen"
        }
        try {
            lifecycle = owner
            view = compose
            owner.registry.currentState = Lifecycle.State.STARTED
            manager.addView(compose, params)
        } catch (_: RuntimeException) {
            lifecycle = null
            view = null
            owner.registry.currentState = Lifecycle.State.DESTROYED
        }
    }

    private fun hide() {
        val old = view ?: return
        view = null
        lifecycle?.registry?.currentState = Lifecycle.State.DESTROYED
        lifecycle = null
        old.disposeComposition()
        if (old.isAttachedToWindow) runCatching { manager.removeViewImmediate(old) }
    }

    override fun close() {
        if (closed) return
        closed = true
        runCatching { context.unregisterReceiver(receiver) }
        hide()
    }
}

private class LockScreenLifecycle : SavedStateRegistryOwner {
    val registry = LifecycleRegistry(this)
    private val saved = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = saved.savedStateRegistry

    init {
        saved.performAttach()
        saved.performRestore(null)
        registry.currentState = Lifecycle.State.CREATED
    }
}
