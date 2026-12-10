package com.zyn.launcher.ui.icon

import com.zyn.launcher.settings.SettingsState
import kotlin.math.roundToInt

/** Bitmap properties that are baked into each app icon. App icons always keep their own colors. */
data class IconSpec(
    val sizePx: Int,
    val corner: Float,
    val edge: Boolean,
    val iphoneTheme: Boolean,
) {
    /** Cache entries from older bitmap settings no longer match once one of these values changes. */
    val cacheSuffix: String get() = "#$sizePx#$corner#${if (edge) "e" else ""}${if (iphoneTheme) "#iphone" else ""}"
}

/** Cache key of one icon bitmap. [version] and [customStamp] prevent stale icons after updates. */
fun iconCacheKey(appKey: String, version: Int, customStamp: Long?, sizePx: Int, spec: IconSpec): String {
    val custom = if (customStamp != null) "@$customStamp" else ""
    return "$appKey~$version$custom/$sizePx${spec.cacheSuffix}"
}

/** Resolves the settings into the single Default icon spec. */
fun SettingsState.iconSpec(baseSizePx: Int): IconSpec =
    IconSpec((baseSizePx * iconScale).roundToInt(), iconCorner, iconEdge, iphoneIconTheme)
