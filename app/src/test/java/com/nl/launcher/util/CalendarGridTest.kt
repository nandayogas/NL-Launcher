package com.nl.launcher.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class CalendarGridTest {

    private fun firstOf(year: Int, month: Int): Calendar =
        Calendar.getInstance(Locale.forLanguageTag("id-ID")).apply {
            firstDayOfWeek = Calendar.MONDAY
            clear()
            set(year, month, 1)
        }

    @Test
    fun everyWeekHasSevenCells() {
        val weeks = buildCalendarWeeks(firstOf(2026, Calendar.DECEMBER))
        assertTrue(weeks.all { it.size == 7 })
    }

    @Test
    fun december2026StartsOnTuesday() {
        // 1 Desember 2026 jatuh pada hari Selasa, jadi ada satu sel kosong di kolom Senin.
        val weeks = buildCalendarWeeks(firstOf(2026, Calendar.DECEMBER))
        assertNull(weeks[0][0])
        assertEquals(1, weeks[0][1])
        assertEquals(6, weeks[0][6])
    }

    @Test
    fun december2026HasAllDaysAndPadsLastWeek() {
        val weeks = buildCalendarWeeks(firstOf(2026, Calendar.DECEMBER))
        val days = weeks.flatten().filterNotNull()
        assertEquals((1..31).toList(), days)
        // Hari ke-31 ada di baris kelima kolom keempat; sisanya kosong.
        assertEquals(31, weeks[4][3])
        assertNull(weeks[4][4])
        assertNull(weeks[4][6])
    }

    @Test
    fun februaryNonLeapYearHas28Days() {
        // 1 Februari 2027 jatuh pada hari Senin, tidak ada sel kosong di depan.
        val weeks = buildCalendarWeeks(firstOf(2027, Calendar.FEBRUARY))
        assertEquals(1, weeks[0][0])
        assertEquals(28, weeks.flatten().filterNotNull().size)
    }
}
