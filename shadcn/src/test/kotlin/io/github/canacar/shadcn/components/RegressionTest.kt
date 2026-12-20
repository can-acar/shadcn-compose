package io.github.canacar.shadcn.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import io.github.canacar.shadcn.theme.ShadcnTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RegressionTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun sheetTitleTapDoesNotDismiss() {
        var dismissed by mutableStateOf(false)
        rule.setContent { ShadcnTheme { Sheet({ dismissed = true }, title = "Edit profile", description = "Details") { Text("Body") } } }
        rule.onNodeWithText("Edit profile").performClick()
        rule.onNodeWithText("Details").performClick()
        rule.waitForIdle()
        assertEquals(false, dismissed)
    }

    @Test
    fun drawerAndDialogTitleTapDoesNotDismiss() {
        var dismissed by mutableIntStateOf(0)
        rule.setContent {
            ShadcnTheme {
                Drawer({ dismissed++ }, title = "Goal") { Text("Drawer body") }
                Dialog({ dismissed++ }, title = "Edit") { Text("Dialog body") }
            }
        }
        rule.onNodeWithText("Dialog body").performClick()
        rule.onNodeWithText("Edit").performClick()
        rule.waitForIdle()
        assertEquals(0, dismissed)
    }

    @Test
    fun tooltipShowsOverButtonWithoutClicking() {
        var clicks by mutableIntStateOf(0)
        rule.setContent { ShadcnTheme { Tooltip("Settings tip") { Button("Gear", { clicks++ }) } } }
        rule.onNodeWithText("Gear").performTouchInput { longClick() }
        rule.waitForIdle()
        assertEquals(1, rule.onAllNodesWithText("Settings tip").fetchSemanticsNodes().size)
        assertEquals(0, clicks)
    }

    @Test
    fun contextMenuOpensOverClickableItem() {
        var clicks by mutableIntStateOf(0)
        rule.setContent { ShadcnTheme { ContextMenu(menu = { DropdownMenuItem("Reload", {}) }) { Item("Row", onClick = { clicks++ }) } } }
        rule.onNodeWithText("Row").performTouchInput { longClick() }
        rule.waitForIdle()
        rule.onNodeWithText("Reload").assertExists()
        assertEquals(0, clicks)
    }

    @Test
    fun toggleGroupKeepsItsHeightInBoundedParent() {
        rule.setContent {
            ShadcnTheme {
                Column(Modifier.height(600.dp)) {
                    ToggleGroup(listOf("a", "b"), setOf("a"), {}, Modifier.testTag("group")) { Text(it) }
                }
            }
        }
        val height = rule.onNodeWithTag("group").getUnclippedBoundsInRoot().let { it.bottom - it.top }
        assertTrue("height=$height", height < 60.dp)
    }

    @Test
    fun disabledAccordionItemDoesNotOpen() {
        rule.setContent { ShadcnTheme { Accordion(listOf(AccordionItem("1", "Locked", enabled = false) { Text("Secret") })) } }
        rule.onNodeWithText("Locked").performClick()
        rule.waitForIdle()
        assertEquals(0, rule.onAllNodesWithText("Secret").fetchSemanticsNodes().size)
    }

    @Test
    fun sliderIgnoresVerticalSwipe() {
        var value by mutableFloatStateOf(0.5f)
        var calls by mutableIntStateOf(0)
        rule.setContent { ShadcnTheme { Slider(value, { value = it; calls++ }, Modifier.width(300.dp).testTag("slider")) } }
        rule.onNodeWithTag("slider").performTouchInput { swipeDown(startY = top, endY = top + 400f) }
        rule.waitForIdle()
        assertEquals(0.5f, value)
    }

    @Test
    fun sheetScrimDismisses() {
        var dismissed by mutableStateOf(false)
        rule.setContent { ShadcnTheme { Sheet({ dismissed = true }, side = SheetSide.End, title = "Panel") { Text("Body") } } }
        rule.onNode(androidx.compose.ui.test.isDialog()).performTouchInput { click(androidx.compose.ui.geometry.Offset(5f, centerY)) }
        rule.waitForIdle()
        assertEquals(true, dismissed)
    }

    @Test
    fun dialogOutsideTapDismisses() {
        var dismissed by mutableStateOf(false)
        rule.setContent { ShadcnTheme { Dialog({ dismissed = true }, title = "Edit") { Text("Body") } } }
        rule.onNode(androidx.compose.ui.test.isDialog()).performTouchInput { click(androidx.compose.ui.geometry.Offset(5f, 5f)) }
        rule.waitForIdle()
        assertEquals(true, dismissed)
    }

    @Test
    fun drawerDragDownDismisses() {
        var dismissed by mutableStateOf(false)
        rule.setContent { ShadcnTheme { Drawer({ dismissed = true }, title = "Goal") { Text("Body") } } }
        rule.onNodeWithText("Goal").performTouchInput { swipeDown(startY = centerY, endY = centerY + 600f) }
        rule.waitForIdle()
        assertEquals(true, dismissed)
    }

    @Test
    fun shortTapInsideContextMenuStillClicks() {
        var clicks by mutableIntStateOf(0)
        rule.setContent { ShadcnTheme { ContextMenu(menu = { DropdownMenuItem("Reload", {}) }) { Item("Row", onClick = { clicks++ }) } } }
        rule.onNodeWithText("Row").performClick()
        rule.waitForIdle()
        assertEquals(1, clicks)
        assertEquals(0, rule.onAllNodesWithText("Reload").fetchSemanticsNodes().size)
    }
}
