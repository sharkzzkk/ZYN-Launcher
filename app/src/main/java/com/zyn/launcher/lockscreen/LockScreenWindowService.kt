package com.zyn.launcher.lockscreen

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.zyn.launcher.settings.AppLanguage
import com.zyn.launcher.settings.LauncherSettings
import com.zyn.launcher.ui.glass.WallpaperBlur
import com.zyn.launcher.ui.lockscreen.LockScreenSurface

/**
 * Owns the real lock-screen visual layer. It never reads other windows and never replaces the
 * Android PIN, pattern or biometric prompt: a tap removes this visual layer and reveals Android's
 * own secure keyguard.
 */
class LockScreenWindowService : AccessibilityService() {
    private var window: LockScreenWindow? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        window = LockScreenWindow(this).also { it.start() }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        window?.onAccessibilityEvent(event)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        window?.close()
        window = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        window?.close()
        window = null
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

    private val updateTask = Runnable { update() }
    private val screenOnRetry = Runnable { update() }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    main.removeCallbacks(updateTask)
                    main.removeCallbacks(screenOnRetry)
                    hide()
                }
                Intent.ACTION_USER_PRESENT -> {
                    main.removeCallbacks(updateTask)
                    main.removeCallbacks(screenOnRetry)
                    hide()
                }
                Intent.ACTION_SCREEN_ON -> scheduleScreenOnChecks()
            }
        }
    }

    fun start() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }
        scheduleScreenOnChecks()
    }

    fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event?.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            scheduleUpdate(180L)
        }
    }

    private fun scheduleUpdate(delayMillis: Long) {
        if (closed) return
        main.removeCallbacks(updateTask)
        main.postDelayed(updateTask, delayMillis)
    }

    /**
     * Screen-on and keyguard window events can arrive in different orders across Android builds.
     * A second bounded check avoids missing the lock transition without polling forever.
     */
    private fun scheduleScreenOnChecks() {
        if (closed) return
        main.removeCallbacks(screenOnRetry)
        scheduleUpdate(250L)
        main.postDelayed(screenOnRetry, 900L)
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
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) setFitInsetsTypes(0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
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
            compose.disposeComposition()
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
        main.removeCallbacksAndMessages(null)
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
