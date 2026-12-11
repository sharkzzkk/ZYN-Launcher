package com.zyn.launcher

import android.Manifest
import android.content.ComponentName
import android.content.ContentUris
import android.widget.Toast
import android.provider.AlarmClock
import android.provider.CalendarContract
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.app.ActivityOptions
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.core.net.toUri
import com.zyn.launcher.data.WidgetTarget
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.app.SearchManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.activity.compose.setContent
import com.zyn.launcher.data.AppInfo
import com.zyn.launcher.island.NotificationBadgeFeed
import com.zyn.launcher.settings.AppLanguage
import com.zyn.launcher.settings.BadgeStyle
import com.zyn.launcher.settings.LocalSettingsState
import com.zyn.launcher.ui.glass.GlassLight
import com.zyn.launcher.ui.glass.GlassMode
import com.zyn.launcher.ui.glass.GlassTiltSensor
import com.zyn.launcher.ui.glass.LocalGlassLight
import com.zyn.launcher.ui.glass.LocalGlassSource
import com.zyn.launcher.ui.glass.glassStyle
import com.zyn.launcher.ui.glass.isLiquidGlassReady
import com.zyn.launcher.ui.glass.resolveGlassMode
import com.zyn.launcher.ui.glass.LocalGlassStyle
import com.zyn.launcher.ui.glass.WallpaperBlur
import com.zyn.launcher.ui.home.HomeScreen
import com.zyn.launcher.ui.home.LauncherActions
import com.zyn.launcher.ui.icon.BadgeSource
import com.zyn.launcher.ui.icon.IconLoader
import com.zyn.launcher.ui.icon.LocalBadges
import com.zyn.launcher.ui.icon.LocalIconLoader
import com.zyn.launcher.ui.theme.AccentColors
import com.zyn.launcher.ui.theme.LocalAccent
import com.zyn.launcher.ui.theme.Tokens
import kotlin.math.roundToInt

/**
 * The home screen. Declared with the HOME intent filter, so Android offers it as the
 * default launcher. The window is transparent and shows the system wallpaper behind it.
 */
class MainActivity : ComponentActivity(), LauncherActions {

    private val vm: LauncherViewModel by viewModels()
    private val launcherApps: LauncherApps by lazy { getSystemService(LauncherApps::class.java) }

    /** Whether Android currently grants access to the wallpaper bitmap. */
    override var hasWallpaperAccess: Boolean by mutableStateOf(false)
        private set

    /** Photo widget waiting for the picker result; kept across process death. */
    private var pendingPhotoWidget: String? = null

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val widgetId = pendingPhotoWidget
        pendingPhotoWidget = null
        if (uri != null && widgetId != null) vm.setWidgetPhoto(widgetId, uri)
    }

    private var pendingGifPath: String? = null
    private var previousGifPath: String? = null

    private val applyGifWallpaper = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val pending = pendingGifPath ?: return@registerForActivityResult
        val prefs = getSharedPreferences(GifWallpaperService.PREFS, MODE_PRIVATE)
        if (result.resultCode == RESULT_OK) {
            deleteWallpaperFile(previousGifPath)
        } else {
            previousGifPath?.let { prefs.edit().putString(GifWallpaperService.KEY_GIF_PATH, it).apply() }
                ?: prefs.edit().remove(GifWallpaperService.KEY_GIF_PATH).apply()
            deleteWallpaperFile(pending)
        }
        pendingGifPath = null
        previousGifPath = null
        vm.refreshWallpaper(force = true)
    }

    /** Another app's widget being added; kept across the bind/configure screens and process death. */
    private var pendingWidget: PendingAppWidget? = null

    /** Fallback of [openWallpaperPicker]: a photo picked here is set as the wallpaper directly. */
    private val pickWallpaper = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val mime = contentResolver.getType(uri)
            if (mime?.equals("image/gif", ignoreCase = true) == true) {
                val path = withContext(Dispatchers.IO) {
                    runCatching {
                        // Never overwrite the file currently being decoded by the live wallpaper.
                        val target = File(filesDir, "selected-wallpaper-${System.currentTimeMillis()}.gif")
                        contentResolver.openInputStream(uri)?.use { input -> target.outputStream().use(input::copyTo) }
                            ?: return@runCatching null
                        target.absolutePath
                    }.getOrNull()
                }
                if (path == null) {
                    Toast.makeText(this@MainActivity, R.string.wallpaper_set_failed, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val prefs = getSharedPreferences(GifWallpaperService.PREFS, MODE_PRIVATE)
                previousGifPath = prefs.getString(GifWallpaperService.KEY_GIF_PATH, null)
                pendingGifPath = path
                prefs.edit()
                    .putString(GifWallpaperService.KEY_GIF_PATH, path).apply()
                val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(this@MainActivity, GifWallpaperService::class.java),
                )
                runCatching { applyGifWallpaper.launch(intent) }.onFailure {
                    prefs.edit().apply {
                        previousGifPath?.let { putString(GifWallpaperService.KEY_GIF_PATH, it) }
                            ?: remove(GifWallpaperService.KEY_GIF_PATH)
                    }.apply()
                    deleteWallpaperFile(path)
                    pendingGifPath = null
                    previousGifPath = null
                    Toast.makeText(this@MainActivity, R.string.wallpaper_set_failed, Toast.LENGTH_SHORT).show()
                }
            } else if (WallpaperSetter.set(this@MainActivity, uri)) {
                val prefs = getSharedPreferences(GifWallpaperService.PREFS, MODE_PRIVATE)
                deleteWallpaperFile(prefs.getString(GifWallpaperService.KEY_GIF_PATH, null))
                prefs.edit().remove(GifWallpaperService.KEY_GIF_PATH).apply()
                vm.refreshWallpaper(force = true)
            } else {
                Toast.makeText(this@MainActivity, R.string.wallpaper_set_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Deletes only GIFs stored by this app, never a path supplied by another source. */
    private fun deleteWallpaperFile(path: String?) {
        val root = filesDir.absolutePath + File.separator
        if (path?.startsWith(root) == true) File(path).delete()
    }

    private val bindWidget = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val pending = pendingWidget ?: return@registerForActivityResult
        if (result.resultCode == RESULT_OK) configureOrPlace(pending) else cancelWidget(pending)
    }

    private val requestCalendar = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.refreshWidgets()
    }

    /** Light on Liquid glass, moved by [tiltSensor] while the home screen is started. */
    private val glassLight = GlassLight()
    private val tiltSensor by lazy { GlassTiltSensor(this, glassLight) }

    private val wallpaperListener = WallpaperManager.OnColorsChangedListener { _: WallpaperColors?, _: Int ->
        vm.refreshWallpaper(force = true)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        hasWallpaperAccess = WallpaperBlur.hasAccess()
        pendingPhotoWidget = savedInstanceState?.getString(KEY_PENDING_PHOTO)
        pendingWidget = savedInstanceState?.let(PendingAppWidget::restore)

        val iconSizePx = (Tokens.IconSize.value * resources.displayMetrics.density).roundToInt()
        val iconLoader = IconLoader(this, iconSizePx, vm.settings)

        setContent {
            val glass by vm.glass.collectAsStateWithLifecycle()
            val settings by vm.settings.state.collectAsStateWithLifecycle()
            val editMode by vm.editMode.collectAsStateWithLifecycle()
            // Not read here: each icon reads its own count from it (see BadgeSource).
            val badgeCounts = NotificationBadgeFeed.counts.collectAsStateWithLifecycle()
            val badges = remember(badgeCounts, settings.badges) {
                settings.badges.takeIf { it != BadgeStyle.Off }?.let { BadgeSource(badgeCounts, it) }
            }
            LaunchedEffect(settings.hideNavigation) { applyNavigationBarVisibility(settings.hideNavigation) }
            // Like iOS27L, the status bar makes room for the Edit/Done bar in edit mode.
            LaunchedEffect(editMode) { applyStatusBarVisibility(hidden = editMode) }
            CompositionLocalProvider(
                LocalSettingsState provides settings,
                LocalGlassSource provides glass.takeIf { settings.blurEffect },
                LocalIconLoader provides iconLoader,
                LocalBadges provides badges,
                LocalGlassStyle provides settings.glassStyle(),
                LocalGlassLight provides glassLight,
                LocalAccent provides AccentColors.resolve(settings.dynamicColor, iconLoader.wallpaperColor),
            ) {
                HomeScreen(vm, actions = this)
            }
        }
        WallpaperManager.getInstance(this)
            .addOnColorsChangedListener(wallpaperListener, Handler(Looper.getMainLooper()))
        trackTilt()
    }

    /**
     * Runs the tilt sensor only while the home screen is started (stopped when another app
     * covers it or the screen turns off) and Liquid glass with a wallpaper to refract asks for it.
     */
    private fun trackTilt() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    combine(vm.settings.state, vm.glass) { settings, source ->
                        val mode = resolveGlassMode(settings.glassMode, Build.VERSION.SDK_INT, isLiquidGlassReady())
                        Triple(mode, settings.glassTiltLight, settings.blurEffect && source != null)
                    }.distinctUntilChanged().collect { (mode, tilt, hasGlass) ->
                        tiltSensor.update(mode, tilt, visible = hasGlass)
                    }
                } finally {
                    tiltSensor.update(GlassMode.Frosted, tiltEnabled = false, visible = false)
                }
            }
        }
    }

    /** True after another activity covered the home screen; used for the resume animation. */
    private var leftHome = false
    private val homeIntents = HomeIntentRouter()

    override fun onResume() {
        super.onResume()
        // Android 12: the language was changed in settings while the home screen was paused.
        if (AppLanguage.isStale(this)) {
            recreate()
            return
        }
        // Refresh the permission state separately from the wallpaper bitmap. The bitmap can be
        // null while it is loading (or for a live wallpaper), which must not be treated as a
        // missing All files access grant by the home-screen prompt.
        val previousAccess = hasWallpaperAccess
        hasWallpaperAccess = WallpaperBlur.hasAccess()
        vm.refreshWallpaper(force = previousAccess != hasWallpaperAccess)
        vm.refreshWidgets()
        if (homeIntents.resume()) vm.returnToHome.tryEmit(Unit)
        if (leftHome) {
            leftHome = false
            vm.returnedHome.tryEmit(Unit)
        }
    }

    override fun onStart() {
        super.onStart()
        // Widgets of other apps only update while their host listens.
        vm.appWidgets.startListening()
    }

    override fun onStop() {
        super.onStop()
        vm.appWidgets.stopListening()
        leftHome = true
        homeIntents.stop()
    }

    private fun applyStatusBarVisibility(hidden: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (hidden) controller.hide(WindowInsetsCompat.Type.statusBars()) else controller.show(WindowInsetsCompat.Type.statusBars())
    }

    /** Hides the navigation bar; it can still be revealed temporarily by swiping from the edge. */
    private fun applyNavigationBarVisibility(hidden: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (hidden) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        } else {
            controller.show(WindowInsetsCompat.Type.navigationBars())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val isHome = intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)
        // React only when Home is pressed while the home screen is already showing, like iOS:
        // returning from an app keeps the page you left. The activity is paused during
        // onNewIntent, so the lifecycle can't tell us that; window focus can (same as Launcher3).
        val broughtToFront = intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT != 0
        if (homeIntents.intent(isHome, hasWindowFocus(), broughtToFront)) {
            vm.homePressed.tryEmit(Unit)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_PENDING_PHOTO, pendingPhotoWidget)
        pendingWidget?.save(outState)
    }

    override fun onDestroy() {
        WallpaperManager.getInstance(this).removeOnColorsChangedListener(wallpaperListener)
        super.onDestroy()
    }

    // region LauncherActions

    private fun openExternal(intent: Intent): Result<Unit> = runCatching {
        startActivity(intent)
        homeIntents.appLaunched()
    }

    override fun webSearch(query: String) {
        val intent = Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query)
        openExternal(intent)
            .onFailure { openExternal(Intent(Intent.ACTION_VIEW, ("https://duckduckgo.com/?q=" + Uri.encode(query)).toUri())) }
    }

    override fun launch(app: AppInfo, bounds: Rect) {
        vm.launchStats.recordLaunch(app.key)
        val source = bounds.toAndroidRect()
        val options = if (vm.settings.state.value.openCloseAnimation) {
            // The app grows out of its icon.
            ActivityOptions.makeScaleUpAnimation(
                window.decorView, source.left, source.top, source.width(), source.height(),
            ).toBundle()
        } else {
            ActivityOptions.makeCustomAnimation(this, 0, 0).toBundle()
        }
        runCatching {
            if (launcherApps.isActivityEnabled(app.component, app.user)) {
                launcherApps.startMainActivity(app.component, app.user, source, options)
                if (app.packageName != packageName) homeIntents.appLaunched()
            }
        }
    }

    override fun launchShortcut(shortcut: ShortcutInfo, bounds: Rect) {
        runCatching { launcherApps.startShortcut(shortcut, bounds.toAndroidRect(), null) }.onSuccess { homeIntents.appLaunched() }
    }

    override fun openAppInfo(app: AppInfo) {
        launcherApps.startAppDetailsActivity(app.component, app.user, null, null)
    }

    override fun uninstall(app: AppInfo) {
        startActivity(Intent(Intent.ACTION_DELETE, "package:${app.packageName}".toUri()))
    }

    override fun toggleFlashlight(enabled: Boolean) {
        runCatching {
            val camera = getSystemService(CameraManager::class.java)
            val id = camera.cameraIdList.firstOrNull { camera.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
            if (id != null) camera.setTorchMode(id, enabled)
        }
    }

    override fun setScreenBrightness(value: Float) {
        if (!Settings.System.canWrite(this)) {
            runCatching { startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, "package:$packageName".toUri())) }
            return
        }
        runCatching { Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, (value.coerceIn(0f, 1f) * 255).roundToInt()) }
    }

    override fun setMusicVolume(value: Float) {
        val audio = getSystemService(AudioManager::class.java)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, (value.coerceIn(0f, 1f) * audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)).roundToInt(), 0)
    }

    override fun toggleRotation(enabled: Boolean) {
        if (!Settings.System.canWrite(this)) {
            runCatching { startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, "package:$packageName".toUri())) }
            return
        }
        runCatching { Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (enabled) 1 else 0) }
    }

    override fun openWifiSettings() {
        openExternal(Intent(Settings.Panel.ACTION_WIFI)).onFailure { openExternal(Intent(Settings.ACTION_WIFI_SETTINGS)) }
    }

    override fun openBluetoothSettings() {
        openExternal(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    override fun openAirplaneSettings() { openExternal(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)) }

    override fun openDoNotDisturbSettings() { openExternal(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) }

    override fun openCamera() { openExternal(Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)) }

    override fun lockScreen() { openExternal(Intent(Settings.ACTION_SECURITY_SETTINGS)) }

    override fun openSystemSettings() { openExternal(Intent(Settings.ACTION_SETTINGS)) }

    override fun requestGlassAccess() {
        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, "package:$packageName".toUri())
        runCatching { startActivity(intent) }
            .onFailure { startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
    }

    override fun openSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    override fun openWallpaperPicker() {
        // Pick directly so both still images and animated GIFs can be selected consistently.
        pickWallpaper.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    override fun openClock() {
        // Opening ACTION_SHOW_ALARMS directly needs the SET_ALARM permission on some ROMs (MIUI),
        // so find the clock app that handles it and start it like from its icon.
        val clockPackage = packageManager.resolveActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS), 0)?.activityInfo?.packageName
        val launch = clockPackage?.let { packageManager.getLaunchIntentForPackage(it) } ?: return
        openExternal(launch)
    }

    override fun openCalendar() {
        // The system calendar's "today" view, whichever calendar app handles it.
        val today = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
            .also { ContentUris.appendId(it, System.currentTimeMillis()) }.build()
        openExternal(Intent(Intent.ACTION_VIEW, today))
    }

    override fun requestCalendarPermission() {
        requestCalendar.launch(Manifest.permission.READ_CALENDAR)
    }

    override fun openBatterySettings() {
        runCatching { startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) }
            .onFailure { runCatching { startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) } }
    }

    override fun openWeatherSettings() {
        startActivity(Intent(this, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_ROUTE, SettingsActivity.ROUTE_WEATHER))
    }

    override fun pickWidgetPhoto(widgetId: String) {
        pendingPhotoWidget = widgetId
        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    override fun addAppWidget(info: AppWidgetProviderInfo, target: WidgetTarget) {
        val widgets = vm.appWidgets
        val pending = PendingAppWidget(widgets.allocateId(), info.provider.flattenToString(), target)
        pendingWidget = pending
        if (widgets.manager.bindAppWidgetIdIfAllowed(pending.appWidgetId, info.profile, info.provider, null)) {
            configureOrPlace(pending)
        } else {
            // Android asks the user once whether this launcher may create widgets.
            bindWidget.launch(
                Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pending.appWidgetId)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile),
            )
        }
    }

    /** Opens the widget's own setup screen when it has a required one, then places it. */
    private fun configureOrPlace(pending: PendingAppWidget) {
        val info = vm.appWidgets.info(pending.appWidgetId) ?: return cancelWidget(pending)
        val optional = info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL != 0
        if (info.configure != null && !optional) {
            // The system starts the (possibly non-exported) configure activity for us, through a
            // PendingIntent; Android 14 blocks that start unless we, the visible sender, allow it.
            val options = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                    .toBundle()
            } else null
            runCatching {
                vm.appWidgets.host.startAppWidgetConfigureActivityForResult(this, pending.appWidgetId, 0, REQUEST_CONFIGURE_WIDGET, options)
            }.onFailure { cancelWidget(pending) }
            return
        }
        placeWidget(pending)
    }

    private fun placeWidget(pending: PendingAppWidget) {
        pendingWidget = null
        val info = vm.appWidgets.info(pending.appWidgetId) ?: return cancelWidget(pending)
        vm.addAppWidget(pending.appWidgetId, info, pending.target)
    }

    private fun cancelWidget(pending: PendingAppWidget) {
        pendingWidget = null
        vm.appWidgets.deleteId(pending.appWidgetId)
    }

    /** Result of the widget configure activity (started by AppWidgetHost, which only offers the request-code API). */
    @Deprecated("AppWidgetHost.startAppWidgetConfigureActivityForResult reports through onActivityResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CONFIGURE_WIDGET) return
        val pending = pendingWidget ?: return
        if (resultCode == RESULT_OK) placeWidget(pending) else cancelWidget(pending)
    }

    // endregion

    private companion object {
        const val REQUEST_CONFIGURE_WIDGET = 41
        const val KEY_PENDING_PHOTO = "pending_photo_widget"
    }

    private fun Rect.toAndroidRect(): android.graphics.Rect =
        android.graphics.Rect(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
}
