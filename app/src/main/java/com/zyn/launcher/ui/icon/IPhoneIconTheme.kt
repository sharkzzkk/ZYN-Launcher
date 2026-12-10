package com.zyn.launcher.ui.icon

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.min

/** Draws only the visual replacement; the underlying app package and launch intent are untouched. */
internal object IPhoneIconTheme {
    private val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 5f
    }

    @Synchronized
    fun apply(bitmap: Bitmap, packageName: String?) {
        val canvas = Canvas(bitmap)
        val size = min(bitmap.width, bitmap.height).toFloat()
        when (packageName?.lowercase()) {
            "org.mozilla.firefox", "org.mozilla.fennec_fdroid", "com.android.chrome",
            "com.microsoft.emmx", "com.brave.browser" -> drawSafari(canvas, size)
            "com.android.settings" -> drawSettings(canvas, size)
            "com.google.android.dialer", "com.android.dialer" -> drawPhone(canvas, size)
            "com.google.android.apps.photos", "com.android.gallery3d" -> drawPhotos(canvas, size)
            "com.android.camera2", "com.google.android.GoogleCamera" -> drawCamera(canvas, size)
            "com.google.android.apps.messaging", "com.android.mms" -> drawMessages(canvas, size)
            "com.google.android.gm" -> drawMail(canvas, size)
            "com.google.android.apps.maps" -> drawMaps(canvas, size)
            "com.google.android.apps.docs", "com.google.android.documentsui" -> drawFiles(canvas, size)
            "com.spotify.music" -> drawMusic(canvas, size)
            "com.google.android.deskclock", "com.android.deskclock" -> drawClock(canvas, size)
            else -> drawGeneric(canvas, bitmap, size)
        }
    }

    private fun drawSafari(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(30, 190, 245))
        val center = size / 2f
        val radius = size * 0.34f
        canvas.drawCircle(center, center, radius, white)
        stroke.color = Color.rgb(35, 105, 205)
        canvas.drawCircle(center, center, radius * 0.78f, stroke)
        val needle = Path().apply {
            moveTo(center, center - radius * 0.68f)
            lineTo(center + radius * 0.2f, center + radius * 0.18f)
            lineTo(center - radius * 0.68f, center + radius * 0.68f)
            close()
        }
        stroke.style = Paint.Style.FILL
        stroke.color = Color.rgb(225, 55, 70)
        canvas.drawPath(needle, stroke)
        stroke.style = Paint.Style.STROKE
    }

    private fun drawSettings(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(145, 145, 150))
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.08f
        stroke.color = Color.WHITE
        val center = size / 2f
        canvas.drawCircle(center, center, size * 0.23f, stroke)
        for (index in 0 until 8) {
            val angle = Math.toRadians(index * 45.0)
            val x1 = center + kotlin.math.cos(angle).toFloat() * size * 0.29f
            val y1 = center + kotlin.math.sin(angle).toFloat() * size * 0.29f
            val x2 = center + kotlin.math.cos(angle).toFloat() * size * 0.42f
            val y2 = center + kotlin.math.sin(angle).toFloat() * size * 0.42f
            canvas.drawLine(x1, y1, x2, y2, stroke)
        }
    }

    private fun drawPhone(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(52, 199, 89))
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.11f
        stroke.color = Color.WHITE
        val path = Path().apply {
            moveTo(size * 0.32f, size * 0.27f)
            cubicTo(size * 0.23f, size * 0.42f, size * 0.58f, size * 0.78f, size * 0.73f, size * 0.68f)
        }
        canvas.drawPath(path, stroke)
    }

    private fun drawPhotos(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.WHITE)
        val center = size / 2f
        val colors = intArrayOf(Color.rgb(255, 59, 48), Color.rgb(255, 149, 0), Color.rgb(52, 199, 89), Color.rgb(0, 122, 255), Color.rgb(175, 82, 222), Color.rgb(255, 45, 85))
        colors.forEachIndexed { index, color ->
            stroke.style = Paint.Style.STROKE
            stroke.strokeWidth = size * 0.13f
            stroke.color = color
            val angle = Math.toRadians(index * 60.0)
            canvas.drawLine(center, center, center + kotlin.math.cos(angle).toFloat() * size * 0.29f, center + kotlin.math.sin(angle).toFloat() * size * 0.29f, stroke)
        }
        canvas.drawCircle(center, center, size * 0.08f, white)
    }

    private fun drawCamera(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(28, 28, 30))
        val body = RectF(size * 0.17f, size * 0.31f, size * 0.83f, size * 0.7f)
        canvas.drawRoundRect(body, size * 0.1f, size * 0.1f, white)
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.06f
        stroke.color = Color.rgb(28, 28, 30)
        canvas.drawCircle(size / 2f, size * 0.5f, size * 0.16f, stroke)
        canvas.drawCircle(size * 0.69f, size * 0.39f, size * 0.035f, stroke)
    }

    private fun drawMessages(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(52, 199, 89))
        val bubble = Path().apply {
            moveTo(size * 0.2f, size * 0.31f)
            cubicTo(size * 0.2f, size * 0.2f, size * 0.8f, size * 0.2f, size * 0.8f, size * 0.39f)
            cubicTo(size * 0.8f, size * 0.63f, size * 0.33f, size * 0.67f, size * 0.29f, size * 0.63f)
            lineTo(size * 0.19f, size * 0.72f)
            lineTo(size * 0.22f, size * 0.59f)
            close()
        }
        canvas.drawPath(bubble, white)
    }

    private fun drawMail(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(0, 122, 255))
        val box = RectF(size * 0.17f, size * 0.3f, size * 0.83f, size * 0.7f)
        canvas.drawRoundRect(box, size * 0.06f, size * 0.06f, white)
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.05f
        stroke.color = Color.rgb(0, 122, 255)
        canvas.drawLine(box.left, box.top, size / 2f, size * 0.52f, stroke)
        canvas.drawLine(size / 2f, size * 0.52f, box.right, box.top, stroke)
    }

    private fun drawMaps(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.WHITE)
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.12f
        stroke.color = Color.rgb(52, 199, 89)
        canvas.drawLine(size * 0.34f, size * 0.18f, size * 0.34f, size * 0.82f, stroke)
        stroke.color = Color.rgb(0, 122, 255)
        canvas.drawLine(size * 0.66f, size * 0.18f, size * 0.66f, size * 0.82f, stroke)
    }

    private fun drawFiles(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(0, 122, 255))
        val folder = Path().apply {
            moveTo(size * 0.18f, size * 0.34f)
            lineTo(size * 0.43f, size * 0.34f)
            lineTo(size * 0.5f, size * 0.42f)
            lineTo(size * 0.82f, size * 0.42f)
            lineTo(size * 0.82f, size * 0.7f)
            lineTo(size * 0.18f, size * 0.7f)
            close()
        }
        canvas.drawPath(folder, white)
    }

    private fun drawMusic(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.rgb(175, 82, 222))
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.08f
        stroke.color = Color.WHITE
        canvas.drawLine(size * 0.64f, size * 0.24f, size * 0.64f, size * 0.65f, stroke)
        canvas.drawLine(size * 0.64f, size * 0.24f, size * 0.79f, size * 0.2f, stroke)
        canvas.drawCircle(size * 0.5f, size * 0.68f, size * 0.12f, stroke)
    }

    private fun drawClock(canvas: Canvas, size: Float) {
        canvas.drawColor(Color.WHITE)
        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.07f
        stroke.color = Color.rgb(28, 28, 30)
        val center = size / 2f
        canvas.drawCircle(center, center, size * 0.31f, stroke)
        canvas.drawLine(center, center, center, size * 0.3f, stroke)
        canvas.drawLine(center, center, size * 0.66f, size * 0.58f, stroke)
    }

    private fun drawGeneric(canvas: Canvas, bitmap: Bitmap, size: Float) {
        val source = bitmap.copy(Bitmap.Config.ARGB_8888, false)
        canvas.drawColor(Color.WHITE)
        val inset = size * 0.17f
        canvas.drawBitmap(source, null, RectF(inset, inset, size - inset, size - inset), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        source.recycle()
    }
}
