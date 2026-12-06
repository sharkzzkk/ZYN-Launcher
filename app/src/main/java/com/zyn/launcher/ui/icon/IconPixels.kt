package com.zyn.launcher.ui.icon

/** Pixel rectangle: [left]..[right) × [top]..[bottom). */
internal data class PixelBox(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val centerX: Int get() = (left + right) / 2
}

/** Alpha channel of an ARGB pixel. */
internal fun alpha(color: Int): Int = color ushr 24

/** Bounding box of mostly opaque pixels, or `null` if the icon is fully transparent. */
internal fun opaqueBounds(pixels: IntArray, size: Int): PixelBox? {
    var left = size
    var top = size
    var right = -1
    var bottom = -1
    for (y in 0 until size) for (x in 0 until size) {
        if (alpha(pixels[y * size + x]) > SOLID_ALPHA) {
            if (x < left) left = x
            if (x > right) right = x
            if (y < top) top = y
            if (y > bottom) bottom = y
        }
    }
    return if (right < left) null else PixelBox(left, top, right + 1, bottom + 1)
}

/** True for an opaque, roughly square tile, but not a circular icon. */
internal fun fillsBounds(pixels: IntArray, size: Int, box: PixelBox): Boolean {
    val aspect = box.width.toFloat() / box.height
    if (aspect !in 0.9f..1.1f || box.width < size / 2) return false
    val probes = listOf(0.1f to 0.1f, 0.9f to 0.1f, 0.1f to 0.9f, 0.9f to 0.9f, 0.5f to 0.5f, 0.5f to 0.03f, 0.03f to 0.5f)
    return probes.all { (fx, fy) ->
        val x = (box.left + fx * (box.width - 1)).toInt()
        val y = (box.top + fy * (box.height - 1)).toInt()
        alpha(pixels[y * size + x]) > SOLID_ALPHA
    }
}

private const val SOLID_ALPHA = 200
