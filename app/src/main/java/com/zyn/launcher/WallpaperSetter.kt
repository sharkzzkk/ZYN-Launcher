package com.zyn.launcher

import android.app.WallpaperManager
import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Sets the system wallpaper (Home and Lock screen) from an image the user picked, for devices
 * whose own wallpaper picker can't be opened. Needs `SET_WALLPAPER`, see the manifest.
 */
object WallpaperSetter {
    /** True when the image became the wallpaper; false when it is unreadable or the system refuses. */
    suspend fun set(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val manager = WallpaperManager.getInstance(context)
        if (!manager.isWallpaperSupported || !manager.isSetWallpaperAllowed) return@withContext false
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                manager.setStream(stream, null, true, WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) > 0
            } ?: false
        }.getOrDefault(false)
    }
}
