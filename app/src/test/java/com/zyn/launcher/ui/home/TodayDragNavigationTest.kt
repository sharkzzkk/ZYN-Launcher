package com.zyn.launcher.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TodayDragNavigationTest {
    @Test
    fun aWidgetCanEnterToday() {
        assertEquals(-1, HomePages(3, true, false).dragNeighbor(0, -1, allowLibrary = false, allowToday = true))
    }

    @Test
    fun appsCannotEnterToday() {
        assertNull(HomePages(3, true, false).dragNeighbor(0, -1, allowLibrary = true))
    }

    @Test
    fun noTodayPageMeansNowhereToGo() {
        assertNull(HomePages(3, false, false).dragNeighbor(0, -1, allowLibrary = false, allowToday = true))
    }

    @Test
    fun aWidgetOnTodayCanReturnToTheFirstHomePage() {
        assertEquals(0, HomePages(3, true, false).dragNeighbor(-1, 1, allowLibrary = false, allowToday = true))
    }
}
