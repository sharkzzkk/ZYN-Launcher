package com.zyn.launcher.ui.icon

import com.zyn.launcher.R

/** Maps installed apps to real icon image resources used by the optional iPhone theme. */
internal object IconThemeAssets {
    fun resourceFor(packageName: String): Int? = when (packageName.lowercase()) {
        "org.mozilla.firefox", "org.mozilla.fennec_fdroid", "com.android.chrome",
        "com.microsoft.emmx", "com.brave.browser" -> R.drawable.ios_safari
        "com.android.settings" -> R.drawable.ios_settings
        "com.google.android.dialer", "com.android.dialer" -> R.drawable.ios_phone
        "com.google.android.apps.photos", "com.android.gallery3d" -> R.drawable.ios_photos
        "com.android.camera2", "com.google.android.GoogleCamera" -> R.drawable.ios_camera
        "com.google.android.apps.messaging", "com.android.mms" -> R.drawable.ios_messages
        "com.google.android.gm" -> R.drawable.ios_gmail
        "com.google.android.apps.maps" -> R.drawable.ios_google_maps
        "com.google.android.apps.docs", "com.google.android.documentsui" -> R.drawable.ios_files
        "com.spotify.music" -> R.drawable.ios_spotify
        "com.google.android.deskclock", "com.android.deskclock" -> R.drawable.ios_clock
        else -> null
    }
}
