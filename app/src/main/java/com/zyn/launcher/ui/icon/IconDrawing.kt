package com.zyn.launcher.ui.icon

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import androidx.core.graphics.createBitmap

/** Adaptive layers are 108×108 with a visible 72×72 center: they are drawn 1.5× larger. */
private fun Drawable.setLayerBounds(size: Int) {
    val inset = size / 4
    setBounds(-inset, -inset, size + inset, size + inset)
}

/** Draws an adaptive icon in Default: its original background and foreground layers. */
internal fun drawAdaptive(icon: AdaptiveIconDrawable, canvas: Canvas, size: Int) {
    listOf(icon.background, icon.foreground).forEach { layer ->
        layer ?: return@forEach
        layer.setLayerBounds(size)
        layer.draw(canvas)
    }
}

/** Draws legacy icons in Default, preserving the launcher's existing full-bleed tile handling. */
internal fun drawLegacy(drawable: Drawable, canvas: Canvas, size: Int) {
    val source = createBitmap(size, size)
    drawable.setBounds(0, 0, size, size)
    drawable.draw(Canvas(source))
    val pixels = IntArray(size * size)
    source.getPixels(pixels, 0, size, 0, 0, size, size)
    val box = opaqueBounds(pixels, size)
    if (box != null && fillsBounds(pixels, size, box)) {
        val scale = FULL_BLEED_SCALE * size / maxOf(box.width, box.height)
        val width = box.width * scale
        val height = box.height * scale
        val destination = RectF((size - width) / 2f, (size - height) / 2f, (size + width) / 2f, (size + height) / 2f)
        canvas.drawColor(pixels[(box.top + 2) * size + box.centerX] or Color.BLACK)
        canvas.drawBitmap(source, Rect(box.left, box.top, box.right, box.bottom), destination, Paint(Paint.FILTER_BITMAP_FLAG))
        source.recycle()
        return
    }
    source.recycle()
    val padding = (size * LEGACY_PADDING).toInt()
    canvas.drawColor(Color.WHITE)
    drawable.setBounds(padding, padding, size - padding, size - padding)
    drawable.draw(canvas)
}

/** A user-selected icon image is already a full-bleed bitmap and stays unchanged. */
internal fun drawCustom(image: Bitmap, canvas: Canvas, size: Int) {
    canvas.drawBitmap(image, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
}

private const val FULL_BLEED_SCALE = 1.06f
private const val LEGACY_PADDING = 0.12f
