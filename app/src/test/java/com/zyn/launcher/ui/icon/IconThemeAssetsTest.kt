package com.zyn.launcher.ui.icon

import com.zyn.launcher.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconThemeAssetsTest {
    @Test
    fun browsersUseTheRealSafariAsset() {
        assertEquals(R.drawable.ios_safari, IconThemeAssets.resourceFor("org.mozilla.firefox"))
        assertEquals(R.drawable.ios_safari, IconThemeAssets.resourceFor("com.android.chrome"))
    }

    @Test
    fun unmappedAppsKeepTheirOriginalIcon() {
        assertNull(IconThemeAssets.resourceFor("com.example.unknown"))
    }
}
