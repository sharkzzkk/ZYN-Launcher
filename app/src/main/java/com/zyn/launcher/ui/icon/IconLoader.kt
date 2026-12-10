package com.zyn.launcher.ui.icon

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.zyn.launcher.data.AppInfo
import com.zyn.launcher.settings.LauncherSettings
import com.zyn.launcher.settings.SettingsState
import com.zyn.launcher.ui.shape.iconOutline
import com.zyn.launcher.ui.theme.Tokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Renders app icons into bitmaps of the size they are drawn at, already cut to the user's
 * icon shape (a squircle by default), with the glass edge highlight if enabled. The optional
 * iPhone theme is applied here too, so the UI draws plain images with no per-frame transformation.
 * One bounded cache serves every size.
 *
 * The current [IconSpec] (size, shape and edge) follows the settings. It is snapshot state:
 * [AppIconImage] reads [cacheKey] and reloads only when its own key changes. Rendering happens
 * off the main thread ([drawAdaptive], [drawLegacy], [drawCustom]).
 *
 * Results are kept in an in-memory LRU cache bounded by bytes. Bitmaps of an outdated spec are
 * dropped as soon as the spec changes.
 */
class IconLoader(
    activity: ComponentActivity,
    private val baseSizePx: Int,
    private val settings: LauncherSettings,
) {
    private val resources = activity.resources

    private val cache = object : LruCache<String, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }

    // Inputs of the spec; written on the main thread only.
    @Volatile private var prefs: SettingsState = settings.state.value
    private var wallpaperPrimaryColor: Int? by mutableStateOf(null)

    private var spec: IconSpec by mutableStateOf(prefs.iconSpec(baseSizePx))
    private var customIcons: Map<String, Long> by mutableStateOf(prefs.customIcons)

    /** Cache suffix of the current spec; renders of an older spec are not cached. */
    @Volatile private var liveSuffix: String = spec.cacheSuffix

    /** Main color of the wallpaper (ARGB); `null` while loading or when it has none. Snapshot state. */
    val wallpaperColor: Int? get() = wallpaperPrimaryColor

    private val colorsListener = WallpaperManager.OnColorsChangedListener { colors: WallpaperColors?, which: Int ->
        if (which and WallpaperManager.FLAG_SYSTEM != 0) setWallpaper(colors)
    }
    init {
        val wallpapers = WallpaperManager.getInstance(activity)
        activity.lifecycleScope.launch {
            settings.state.collect { state ->
                prefs = state
                customIcons = state.customIcons
                refresh()
            }
        }
        activity.lifecycleScope.launch {
            val colors = withContext(Dispatchers.IO) {
                runCatching { wallpapers.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) }.getOrNull()
            }
            // A change reported by the listener in the meantime is newer.
            if (wallpaperPrimaryColor == null) setWallpaper(colors)
        }
        wallpapers.addOnColorsChangedListener(colorsListener, Handler(Looper.getMainLooper()))
        activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                wallpapers.removeOnColorsChangedListener(colorsListener)
            }
        })
    }

    private fun setWallpaper(colors: WallpaperColors?) {
        wallpaperPrimaryColor = colors?.primaryColor?.toArgb()
    }

    /** Recomputes the spec; on a change, drops the bitmaps that no longer match it. */
    private fun refresh() {
        val next = prefs.iconSpec(baseSizePx)
        if (next == spec) return
        spec = next
        liveSuffix = next.cacheSuffix
        cache.snapshot().keys.forEach { key -> if (!key.endsWith(liveSuffix)) cache.remove(key) }
    }

    /**
     * Cache key of the icon currently shown for [app].
     * It changes with a custom icon, an app update or any setting baked into the bitmap, so
     * callers can use it as an effect key to reload.
     */
    fun cacheKey(app: AppInfo, sizePx: Int): String =
        iconCacheKey(app.key, app.iconVersion, customIcons[app.key], sizePx, spec)

    /** Returns the icon of [sizePx] if it is already rendered, without blocking. */
    fun cached(app: AppInfo, sizePx: Int): ImageBitmap? = cache.get(cacheKey(app, sizePx))

    /**
     * Returns the cached icon or renders it (custom image first, then the app's own icon) off
     * the main thread.
     */
    suspend fun load(app: AppInfo, sizePx: Int): ImageBitmap? {
        val spec = spec
        val stamp = customIcons[app.key]
        val key = iconCacheKey(app.key, app.iconVersion, stamp, sizePx, spec)
        cache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            val density = resources.displayMetrics.densityDpi
            val icon = themedAsset(app, spec, sizePx)
                ?: stamp?.let { loadCustom(app, spec, sizePx) }
                ?: render(app.info.getIcon(density), spec, sizePx)
            if (key.endsWith(liveSuffix)) cache.put(key, icon)
            icon
        }
    }

    private fun loadCustom(app: AppInfo, spec: IconSpec, s: Int): ImageBitmap? {
        val bitmap = BitmapFactory.decodeFile(settings.customIconFile(app.key).path) ?: return null
        val scaled = bitmap.scale(s, s)
        // The decoded file may be immutable (and scaling to its own size returns it as is).
        var icon = if (scaled.isMutable) scaled else scaled.copy(Bitmap.Config.ARGB_8888, true)
        val styled = createBitmap(s, s)
        drawCustom(icon, Canvas(styled), s)
        icon.recycle()
        icon = styled
        return finish(icon, spec, s)
    }

    /** Loads an original icon image from the optional iPhone theme, never a hand-drawn substitute. */
    private fun themedAsset(app: AppInfo, spec: IconSpec, s: Int): ImageBitmap? {
        if (!spec.iphoneTheme) return null
        val resource = IconThemeAssets.resourceFor(app.packageName) ?: return null
        val source = BitmapFactory.decodeResource(resources, resource) ?: return null
        val themed = createBitmap(s, s)
        Canvas(themed).drawBitmap(source, null, RectF(0f, 0f, s.toFloat(), s.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
        source.recycle()
        return finish(themed, spec, s)
    }

    fun clear(): Unit = cache.evictAll()

    /** Renders any drawable into an icon-sized square bitmap in Default. Also used for shortcut icons. */
    fun render(drawable: Drawable): ImageBitmap {
        val spec = spec
        return render(drawable, spec, spec.sizePx)
    }

    private fun render(drawable: Drawable, spec: IconSpec, s: Int): ImageBitmap {
        val bitmap = createBitmap(s, s)
        val canvas = Canvas(bitmap)
        if (drawable is AdaptiveIconDrawable) {
            drawAdaptive(drawable, canvas, s)
        } else {
            drawLegacy(drawable, canvas, s)
        }
        return finish(bitmap, spec, s)
    }

    /**
     * Cuts the icon to its shape and adds the edge highlight. Icons smaller than the general
     * size get a proportionally thinner edge, as they had when they were scaled-down copies.
     */
    private fun finish(bitmap: Bitmap, spec: IconSpec, sizePx: Int): ImageBitmap {
        maskToSquircle(bitmap, spec.corner)
        if (spec.edge) drawEdge(bitmap, spec.corner, (sizePx.toFloat() / spec.sizePx).coerceAtMost(1f))
        return bitmap.asImageBitmap()
    }

    /** Clears everything outside the icon shape, with antialiased edges. */
    private fun maskToSquircle(bitmap: Bitmap, corner: Float) {
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val outside = iconOutline(w, h, corner).asAndroidPath()
        outside.fillType = Path.FillType.INVERSE_WINDING
        val clear = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
        Canvas(bitmap).drawPath(outside, clear)
    }

    /**
     * The same top-lit stroke glass surfaces have ([com.zyn.launcher.ui.glass.glass]), kept just
     * inside the outline so the icon itself and its size stay untouched.
     */
    private fun drawEdge(bitmap: Bitmap, corner: Float, scale: Float) {
        val width = Tokens.GlassStrokeWidth.value * resources.displayMetrics.density * scale
        val side = bitmap.width - width
        val path = iconOutline(side, side, corner).asAndroidPath().apply { offset(width / 2, width / 2) }
        val stroke = Tokens.GlassStroke
        val colors = intArrayOf(
            stroke.toArgb(),
            stroke.copy(alpha = stroke.alpha * Tokens.GlassStrokeMidAlpha).toArgb(),
            stroke.copy(alpha = stroke.alpha * Tokens.GlassStrokeBottomAlpha).toArgb(),
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
            shader = LinearGradient(0f, 0f, 0f, bitmap.height.toFloat(), colors, floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        }
        Canvas(bitmap).drawPath(path, paint)
    }

    private companion object {
        /** About 300 icons at the default size, fewer at bigger sizes. */
        const val MAX_CACHE_BYTES = 36 * 1024 * 1024
    }
}
