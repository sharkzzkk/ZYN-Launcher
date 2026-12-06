package com.zyn.launcher.ui.theme

import kotlin.math.abs
import kotlin.math.roundToInt

/** Opaque white ARGB, used when brightening a Dynamic Color accent. */
internal const val WHITE: Int = -1

private fun red(color: Int): Int = (color shr 16) and 0xFF
private fun green(color: Int): Int = (color shr 8) and 0xFF
private fun blue(color: Int): Int = color and 0xFF

private fun argb(alpha: Int, red: Int, green: Int, blue: Int): Int =
    (alpha.coerceIn(0, 255) shl 24) or
        (red.coerceIn(0, 255) shl 16) or
        (green.coerceIn(0, 255) shl 8) or
        blue.coerceIn(0, 255)

/** Perceived brightness 0..1 (Rec. 709 weights on sRGB values). */
internal fun luma(color: Int): Float =
    (0.2126f * red(color) + 0.7152f * green(color) + 0.0722f * blue(color)) / 255f

/** Linear blend of RGB channels, keeping the alpha of [from]. */
internal fun mix(from: Int, to: Int, fraction: Float): Int {
    val amount = fraction.coerceIn(0f, 1f)
    fun channel(a: Int, b: Int): Int = (a + (b - a) * amount).roundToInt()
    return argb(
        from ushr 24,
        channel(red(from), red(to)),
        channel(green(from), green(to)),
        channel(blue(from), blue(to)),
    )
}

/** Hue in degrees 0..360, saturation and value 0..1. */
internal fun rgbToHsv(color: Int): FloatArray {
    val r = red(color) / 255f
    val g = green(color) / 255f
    val b = blue(color) / 255f
    val max = maxOf(r, g, b)
    val delta = max - minOf(r, g, b)
    val hue = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta).mod(6f))
        max == g -> 60f * ((b - r) / delta + 2f)
        else -> 60f * ((r - g) / delta + 4f)
    }
    return floatArrayOf(hue, if (max == 0f) 0f else delta / max, max)
}

/** Opaque ARGB from hue 0..360, saturation and value 0..1. */
internal fun hsvToRgb(hue: Float, saturation: Float, value: Float): Int {
    val chroma = value * saturation
    val h = hue.mod(360f) / 60f
    val x = chroma * (1f - abs(h.mod(2f) - 1f))
    val (r, g, b) = when (h.toInt()) {
        0 -> Triple(chroma, x, 0f)
        1 -> Triple(x, chroma, 0f)
        2 -> Triple(0f, chroma, x)
        3 -> Triple(0f, x, chroma)
        4 -> Triple(x, 0f, chroma)
        else -> Triple(chroma, 0f, x)
    }
    val offset = value - chroma
    return argb(
        255,
        ((r + offset) * 255).roundToInt(),
        ((g + offset) * 255).roundToInt(),
        ((b + offset) * 255).roundToInt(),
    )
}
