package com.zyn.launcher.ui.icon

import com.zyn.launcher.settings.SettingsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IconSpecTest {
    private fun spec(state: SettingsState): IconSpec = state.iconSpec(BASE)

    private fun cacheKey(app: String, version: Int, stamp: Long?, spec: IconSpec): String =
        iconCacheKey(app, version, stamp, spec.sizePx, spec)

    @Test
    fun onlyTheDefaultIconSpecIsProduced() {
        val state = SettingsState()
        assertEquals(BASE, spec(state).sizePx)
        assertEquals(state.iconCorner, spec(state).corner)
        assertEquals(state.iconEdge, spec(state).edge)
        assertEquals(spec(state), spec(state.copy(dynamicColor = true)))
    }

    @Test
    fun cacheKeyChangesWithEveryValueBakedIntoTheBitmap() {
        val base = spec(SettingsState())
        val key = cacheKey(APP, 0, null, base)
        assertNotEquals(key, cacheKey(APP, 1, null, base))
        assertNotEquals(key, cacheKey(APP, 0, 42L, base))
        assertNotEquals(cacheKey(APP, 0, 42L, base), cacheKey(APP, 0, 43L, base))
        assertNotEquals(key, cacheKey(APP, 0, null, spec(SettingsState(iconScale = 1.2f))))
        assertNotEquals(key, cacheKey(APP, 0, null, spec(SettingsState(iconCorner = 0.3f))))
        assertNotEquals(key, cacheKey(APP, 0, null, spec(SettingsState(iconEdge = false))))
        assertNotEquals(key, cacheKey(APP, 0, null, spec(SettingsState(iphoneIconTheme = true))))
        assertNotEquals(key, cacheKey("other#0", 0, null, base))
    }

    private companion object {
        const val BASE = 164
        const val APP = "com.example/.Main#0"
    }
}
