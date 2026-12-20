package io.github.canacar.shadcn.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class LogicTest {
    @Test
    fun monthGridStartsOnFirstDayAndCoversMonth() {
        val grid = monthGrid(YearMonth.of(2026, 2), DayOfWeek.MONDAY)
        assertEquals(DayOfWeek.MONDAY, grid.first().dayOfWeek)
        assertEquals(LocalDate.of(2026, 1, 26), grid.first())
        assertTrue(LocalDate.of(2026, 2, 28) in grid)
        assertEquals(0, grid.size % 7)
        val sunday = monthGrid(YearMonth.of(2026, 2), DayOfWeek.SUNDAY)
        assertEquals(LocalDate.of(2026, 2, 1), sunday.first())
        assertEquals(28, sunday.size)
    }

    @Test
    fun paginationWindowCollapsesWithEllipsis() {
        assertEquals(listOf(1, 2, 3, 4, 5), paginationWindow(3, 5))
        assertEquals(listOf(1, null, 4, 5, 6, null, 10), paginationWindow(5, 10))
        assertEquals(listOf(1, 2, null, 10), paginationWindow(1, 10))
        assertEquals(listOf(1, null, 9, 10), paginationWindow(10, 10))
        assertEquals(listOf(1, null, 10), paginationWindow(1, 10, 0))
        assertEquals(listOf(1, 2, null, 10), paginationWindow(2, 10, 0))
        assertEquals(listOf(1, null, 5, null, 10), paginationWindow(5, 10, 0))
        assertEquals(listOf(1, 2, 3), paginationWindow(2, 3, 0))
    }

    @Test
    fun themeClassesCompareByValue() {
        val c = io.github.canacar.shadcn.theme.ShadcnColors.light()
        assertEquals(c.copy(primary = androidx.compose.ui.graphics.Color.Red), c.copy(primary = androidx.compose.ui.graphics.Color.Red))
        assertEquals(io.github.canacar.shadcn.theme.ShadcnShapes(12.dp()), io.github.canacar.shadcn.theme.ShadcnShapes(12.dp()))
        assertFalse(c == io.github.canacar.shadcn.theme.ShadcnColors.dark())
    }

    private fun Int.dp() = androidx.compose.ui.unit.Dp(toFloat())

    @Test
    fun matchesQueryIgnoresCaseAndDiacritics() {
        assertTrue(matchesQuery("Işık Çalışması", "isik cal"))
        assertTrue(matchesQuery("Pompa", ""))
        assertFalse(matchesQuery("Pompa", "vana"))
    }

    @Test
    fun initialsFromName() {
        assertEquals("CA", initials("can  acar"))
        assertEquals("AL", initials("Ali"))
        assertEquals("", initials("  "))
    }
}
