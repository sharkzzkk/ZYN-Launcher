package com.zyn.launcher.ui.home

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import com.zyn.launcher.data.WidgetEntry
import com.zyn.launcher.data.WidgetKind
import com.zyn.launcher.data.WidgetSize
import com.zyn.launcher.data.DropPosition
import com.zyn.launcher.data.GridSpec
import com.zyn.launcher.data.HomeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DragPointersTest {
    private val pointers = DragPointers(10f, 48f)

    private fun finger(id: Long, x: Float, y: Float = 100f, pressed: Boolean = true, wasPressed: Boolean = true) =
        PointerInputChange(
            id = PointerId(id), uptimeMillis = 16L, position = Offset(x, y), pressed = pressed,
            previousUptimeMillis = 0L, previousPosition = Offset(x, y),
            previousPressed = wasPressed, isInitiallyConsumed = false,
        )

    private fun event(vararg changes: PointerInputChange) { pointers.observe(PointerEvent(changes.toList())) }

    private fun pickUp() {
        event(finger(7, 100f))
        pointers.bind(Offset(100f, 100f))
        event(finger(7, 100f), finger(2, 500f, wasPressed = false))
        assertEquals(0, pointers.swipe(true))
    }

    @Test
    fun secondarySwipeDoesNotMoveTheItemEvenIfPointerOrderChanges() {
        pickUp()
        val second = finger(2, 400f)
        event(second, finger(7, 110f))
        assertEquals(1, pointers.swipe(true))
        assertEquals(PointerId(7), pointers.primary()?.id)
        assertEquals(Offset(110f, 100f), pointers.primary()?.position)
        assertTrue(second.isConsumed)
        assertFalse(pointers.primary()!!.isConsumed)
        event(finger(7, 110f), finger(2, 300f))
        assertEquals(0, pointers.swipe(true))
    }

    @Test
    fun liftingSecondaryAllowsAnotherSwipeInEitherDirection() {
        pickUp()
        event(finger(7, 100f), finger(2, 400f))
        assertEquals(1, pointers.swipe(true))
        event(finger(7, 100f), finger(2, 400f, pressed = false))
        assertEquals(0, pointers.swipe(true))
        assertFalse(pointers.hasSecondary)
        event(finger(7, 100f), finger(9, 300f, wasPressed = false))
        assertEquals(0, pointers.swipe(true))
        event(finger(7, 100f), finger(9, 360f))
        assertEquals(-1, pointers.swipe(true))
    }

    @Test
    fun primaryReleaseNeverHandsTheItemToTheRemainingFinger() {
        pickUp()
        event(finger(2, 400f), finger(7, 100f, pressed = false))
        assertFalse(pointers.primary()!!.pressed)
        event(finger(2, 400f))
        assertEquals(null, pointers.primary())
    }

    @Test
    fun verticalGestureCannotTurnIntoPageSwipeAndSmallMovementDoesNothing() {
        pickUp()
        event(finger(7, 100f), finger(2, 495f, 105f))
        assertEquals(0, pointers.swipe(true))
        event(finger(7, 100f), finger(2, 495f, 140f))
        assertEquals(0, pointers.swipe(true))
        event(finger(7, 100f), finger(2, 300f, 140f))
        assertEquals(0, pointers.swipe(true))
    }

    @Test
    fun preparedLongPressAndOpenFolderDoNotFlipPages() {
        pickUp()
        event(finger(7, 100f), finger(2, 400f))
        assertEquals(0, pointers.swipe(false))
    }

    @Test
    fun thirdFingerDoesNotReplaceTheSwipeFinger() {
        pickUp()
        val third = finger(1, 10f, wasPressed = false)
        event(third, finger(7, 100f), finger(2, 490f))
        assertEquals(0, pointers.swipe(true))
        assertTrue(third.isConsumed)
        event(finger(1, 200f), finger(7, 100f), finger(2, 430f))
        assertEquals(1, pointers.swipe(true))
    }

    @Test
    fun bindUsesWindowOriginToPickTheFingerThatStartedTheDrag() {
        event(finger(1, 20f, 30f), finger(2, 210f, 110f))
        pointers.bind(Offset(1_010f, 510f), windowOrigin = Offset(800f, 400f))
        event(finger(1, 25f, 35f), finger(2, 215f, 115f))
        assertEquals(PointerId(2), pointers.primary()?.id)
    }

    @Test
    fun dragControllerKeepsWidgetPointerInWindowCoordinates() {
        val callbacks = object : DragController.Callbacks {
            override fun onDragActivated() = Unit
            override fun onDrop(id: String, position: com.zyn.launcher.data.DropPosition) = Unit
            override fun onFlipPage(page: Int) = Unit
            override fun onLeaveFolder() = Unit
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val drag = DragController(scope, slopPx = 10f, edgePx = 28f, callbacks = callbacks)
        drag.rootWindowOrigin = Offset(800f, 400f)
        val entry = WidgetEntry("widget", WidgetKind.Clock, WidgetSize.Small, photo = null)
        drag.onPointerEvent(PointerEvent(listOf(finger(7, 210f, 110f, wasPressed = false))))
        drag.start(entry, DragSource.Page, Rect(990f, 490f, 1050f, 550f), Offset(1_010f, 510f))

        drag.onPointerEvent(PointerEvent(listOf(finger(7, 215f, 115f))))

        assertEquals(Offset(1_015f, 515f), drag.session?.pointer)
    }

    @Test
    fun widgetRelayMovesAndDropsWithoutARootPointerEvent() {
        val entry = WidgetEntry("widget", WidgetKind.Clock, WidgetSize.Small, photo = null)
        var dropped: DropPosition? = null
        val callbacks = object : DragController.Callbacks {
            override fun onDragActivated() = Unit
            override fun onDrop(id: String, position: DropPosition) { dropped = position }
            override fun onFlipPage(page: Int) = Unit
            override fun onLeaveFolder() = Unit
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val drag = DragController(scope, slopPx = 10f, edgePx = 28f, callbacks = callbacks)
        drag.state = HomeState(pages = listOf(listOf(entry)), grid = GridSpec.Default, cells = mapOf(entry.id to 0))
        drag.pageMap = HomePages(homes = 1, today = false, library = false)
        drag.screenWidth = 400f
        drag.updatePageGrid(GridGeometry(Offset.Zero, 100f, 100f, GridSpec.Default, 48f))
        drag.start(entry, DragSource.Page, Rect(0f, 0f, 100f, 100f), Offset(50f, 50f))

        drag.moveWidgetFromWindow(entry.id, Offset(250f, 150f))

        assertTrue(drag.isDragging)
        assertEquals(Offset(250f, 150f), drag.session?.pointer)
        assertEquals(DropPosition.PageCell(page = 0, cell = 6), drag.pendingTarget)
        drag.finishWidgetDrag(entry.id)

        assertEquals(DropPosition.PageCell(page = 0, cell = 6), dropped)
        assertFalse(drag.isDragging)
    }

    @Test
    fun builtInWidgetReleaseStillFinishesThroughTheRootPointerStream() {
        val entry = WidgetEntry("widget", WidgetKind.Clock, WidgetSize.Small, photo = null)
        var dropped: DropPosition? = null
        val callbacks = object : DragController.Callbacks {
            override fun onDragActivated() = Unit
            override fun onDrop(id: String, position: DropPosition) { dropped = position }
            override fun onFlipPage(page: Int) = Unit
            override fun onLeaveFolder() = Unit
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val drag = DragController(scope, slopPx = 10f, edgePx = 28f, callbacks = callbacks)
        drag.state = HomeState(pages = listOf(listOf(entry)), grid = GridSpec.Default, cells = mapOf(entry.id to 0))
        drag.onPointerEvent(PointerEvent(listOf(finger(7, 50f, 50f, wasPressed = false))))
        drag.start(entry, DragSource.Page, Rect(0f, 0f, 100f, 100f), Offset(50f, 50f))

        drag.onPointerEvent(PointerEvent(listOf(finger(7, 50f, 50f, pressed = false))))

        assertEquals(DropPosition.PageCell(page = 0, cell = 0), dropped)
        assertFalse(drag.isDragging)
    }
}
