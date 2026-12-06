package com.zyn.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayDropTest {
    private fun widget(id: String) = WidgetItem(id, WidgetKind.Clock, WidgetSize.Small)

    private fun layout() = LayoutData(
        pages = listOf(listOf(widget("p"), AppItem("a"))),
        dock = emptyList(),
        today = listOf(widget("w1"), widget("w2"), widget("w3")),
    )

    @Test
    fun widgetsAreReorderedOnToday() {
        val next = layout().move(widget("w3"), DropPosition.Today(0)) { "" }
        assertEquals(listOf("w3", "w1", "w2"), next.today.map { it.id })
    }

    @Test
    fun widgetFromAHomePageMovesToToday() {
        val next = layout().move(widget("p"), DropPosition.Today(1)) { "" }
        assertEquals(listOf("w1", "p", "w2", "w3"), next.today.map { it.id })
        assertTrue(next.pages.flatten().none { it.id == "p" })
        assertTrue("a" in next.allAppKeys())
    }

    @Test
    fun widgetFromTodayMovesToAHomePage() {
        val next = layout().move(widget("w2"), DropPosition.PageCell(0, 0)) { "" }
        assertEquals(listOf("w1", "w3"), next.today.map { it.id })
        assertTrue(next.pages.flatten().any { it.id == "w2" })
    }

    @Test
    fun appsCannotGoToToday() {
        val before = layout()
        assertEquals(before, before.move(AppItem("a"), DropPosition.Today(0)) { "" })
    }
}
