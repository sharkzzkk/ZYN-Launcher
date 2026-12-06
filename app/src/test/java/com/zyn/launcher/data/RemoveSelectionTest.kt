package com.zyn.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoveSelectionTest {
    private fun apps(vararg keys: String): List<HomeItem> = keys.map(::AppItem)

    @Test
    fun removesEveryTickedAppFromPagesAndDock() {
        val layout = LayoutData(pages = listOf(apps("a", "b", "c"), apps("d")), dock = apps("1", "2"))
        val next = layout.removeFromHome(listOf("a", "c", "2"))
        assertEquals(setOf("b", "d", "1"), next.allAppKeys())
        assertEquals(setOf("a", "c", "2"), next.removed)
    }

    @Test
    fun appsInsideFoldersAreRemovedToo() {
        val folder = FolderItem("f", "Folder", listOf("x", "y", "z"))
        val layout = LayoutData(pages = listOf(listOf(folder, AppItem("a"))), dock = emptyList())
        val next = layout.removeFromHome(listOf("x", "y"))
        assertTrue("x" !in next.allAppKeys() && "y" !in next.allAppKeys())
        assertEquals(setOf("z", "a"), next.allAppKeys())
    }

    @Test
    fun unknownKeysChangeNothing() {
        val layout = LayoutData(pages = listOf(apps("a")), dock = emptyList())
        assertEquals(layout, layout.removeFromHome(listOf("ghost")))
        assertEquals(layout, layout.removeFromHome(emptyList()))
    }
}
