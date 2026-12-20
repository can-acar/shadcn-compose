package io.github.canacar.shadcn.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.canacar.shadcn.theme.ShadcnTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ComponentTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun buttonClicksOnlyWhenEnabled() {
        var clicks by mutableIntStateOf(0)
        rule.setContent {
            ShadcnTheme {
                androidx.compose.foundation.layout.Column {
                    Button("Save", { clicks++ })
                    Button("Off", { clicks += 100 }, enabled = false)
                }
            }
        }
        rule.onNodeWithText("Save").performClick()
        rule.onNodeWithText("Off").assertIsNotEnabled()
        assertEquals(1, clicks)
    }

    @Test
    fun switchAndCheckboxToggle() {
        var on by mutableStateOf(false)
        var checked by mutableStateOf(false)
        rule.setContent {
            ShadcnTheme {
                androidx.compose.foundation.layout.Column {
                    Switch(on, { on = it }, contentDescription = "wifi")
                    CheckboxWithLabel(checked, { checked = it }, "Accept")
                }
            }
        }
        rule.onNodeWithContentDescription("wifi").assertIsOff().performClick().assertIsOn()
        rule.onNodeWithText("Accept").performClick()
        rule.waitForIdle()
        assertEquals(true, on)
        assertEquals(true, checked)
    }

    @Test
    fun radioGroupSelects() {
        var value by mutableStateOf<String?>(null)
        rule.setContent { ShadcnTheme { RadioGroup(listOf("a", "b"), value, { value = it }, label = { it.uppercase() }) } }
        rule.onNodeWithText("B").performClick()
        assertEquals("b", value)
    }

    @Test
    fun selectOpensAndPicks() {
        var value by mutableStateOf<Int?>(null)
        rule.setContent {
            ShadcnTheme { Select(listOf(SelectOption(1, "One"), SelectOption(2, "Two")), value, { value = it }, placeholder = "Pick") }
        }
        rule.onNodeWithText("Pick").performClick()
        rule.onNodeWithText("Two").performClick()
        assertEquals(2, value)
        rule.onNodeWithText("Two").assertExists()
    }

    @Test
    fun comboboxFiltersAndPicks() {
        var value by mutableStateOf<String?>(null)
        rule.setContent {
            ShadcnTheme {
                Combobox(listOf(SelectOption("p", "Pompa"), SelectOption("v", "Vana")), value, { value = it }, placeholder = "Pick", searchPlaceholder = "Search")
            }
        }
        rule.onNodeWithText("Pick").performClick()
        rule.onNodeWithContentDescription("Search").performTextInput("van")
        assertEquals(0, rule.onAllNodesWithText("Pompa").fetchSemanticsNodes().size)
        rule.onNodeWithText("Vana").performClick()
        assertEquals("v", value)
    }

    @Test
    fun dialogConfirmAndCancel() {
        var open by mutableStateOf(true)
        var confirmed by mutableStateOf(false)
        rule.setContent {
            ShadcnTheme {
                if (open) AlertDialog({ open = false }, "Delete?", "Delete", { confirmed = true; open = false }, destructive = true)
            }
        }
        rule.onNodeWithText("Delete").performClick()
        rule.waitForIdle()
        assertEquals(true, confirmed)
        assertEquals(0, rule.onAllNodesWithText("Delete?").fetchSemanticsNodes().size)
    }

    @Test
    fun calendarSelectsAndNavigates() {
        var day by mutableStateOf<LocalDate?>(LocalDate.of(2026, 3, 10))
        rule.setContent { ShadcnTheme { Calendar(day, { day = it }, locale = java.util.Locale.US) } }
        rule.onNodeWithText("March 2026").assertExists()
        rule.onNodeWithText("15").performClick()
        assertEquals(LocalDate.of(2026, 3, 15), day)
        rule.onNodeWithContentDescription("Next month").performClick()
        rule.onNodeWithText("April 2026").assertExists()
    }

    @Test
    fun tabsSelect() {
        var tab by mutableStateOf("a")
        rule.setContent { ShadcnTheme { Tabs(listOf(TabItem("a", "Account"), TabItem("b", "Password")), tab, { tab = it }) { Text("panel-$it") } } }
        rule.onNodeWithText("Password").performClick()
        rule.onNodeWithText("panel-b").assertExists()
        rule.onNodeWithText("Password").assertIsSelected()
    }

    @Test
    fun toastShowsAndExpires() {
        val state = ToastState(3)
        rule.setContent { ShadcnTheme { Toaster(state) } }
        rule.runOnUiThread { state.success("Saved") }
        rule.onNodeWithText("Saved").assertExists()
        rule.mainClock.advanceTimeBy(5000)
        rule.waitForIdle()
        assertEquals(0, state.visible.size)
    }

    @Test
    fun inputOtpAcceptsDigitsOnly() {
        var code by mutableStateOf("")
        var done by mutableStateOf<String?>(null)
        rule.setContent { ShadcnTheme { InputOTP(code, { code = it }, 4, onComplete = { done = it }) } }
        rule.onNode(androidx.compose.ui.test.hasSetTextAction()).performTextInput("1a2b34")
        assertEquals("1234", code)
        assertEquals("1234", done)
    }
}
