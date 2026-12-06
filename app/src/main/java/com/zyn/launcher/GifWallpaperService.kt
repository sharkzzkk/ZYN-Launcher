package com.zyn.launcher

import android.service.wallpaper.WallpaperService
import android.graphics.Canvas
import android.graphics.Movie
import android.os.Handler
import android.os.Looper
import android.view.SurfaceHolder
import java.io.File
import kotlin.math.max

/** Renders a user-selected GIF as an Android live wallpaper. */
class GifWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = GifEngine()

    private inner class GifEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var movie: Movie? = null
        private var startedAt = 0L
        private var visible = false
        private val drawFrame = object : Runnable {
            override fun run() {
                draw()
                if (visible) handler.postDelayed(this, FRAME_DELAY_MS)
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(false)
            val file = File(getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_GIF_PATH, "") ?: "")
            movie = runCatching { Movie.decodeFile(file.absolutePath) }.getOrNull()
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            handler.removeCallbacks(drawFrame)
            if (isVisible && movie != null) {
                startedAt = android.os.SystemClock.uptimeMillis()
                handler.post(drawFrame)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            if (visible) draw()
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawFrame)
            movie = null
            super.onDestroy()
        }

        private fun draw() {
            val animation = movie ?: return
            val canvas: Canvas = try { surfaceHolder.lockCanvas() } catch (_: Exception) { null } ?: return
            try {
                val duration = animation.duration().takeIf { it > 0 } ?: DEFAULT_DURATION_MS
                val frameTime = ((android.os.SystemClock.uptimeMillis() - startedAt) % duration).toInt()
                animation.setTime(frameTime)
                val scale = max(canvas.width.toFloat() / animation.width(), canvas.height.toFloat() / animation.height())
                val left = (canvas.width - animation.width() * scale) / 2f
                val top = (canvas.height - animation.height() * scale) / 2f
                canvas.drawColor(android.graphics.Color.BLACK)
                canvas.save()
                canvas.translate(left, top)
                canvas.scale(scale, scale)
                animation.draw(canvas, 0f, 0f)
                canvas.restore()
            } finally {
                surfaceHolder.unlockCanvasAndPost(canvas)
            }
        }
    }

    companion object {
        const val PREFS = "gif_wallpaper"
        const val KEY_GIF_PATH = "gif_path"
        private const val FRAME_DELAY_MS = 33L
        private const val DEFAULT_DURATION_MS = 1000
    }
}
