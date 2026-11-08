package com.example.apiapplication

import com.example.apiapplication.data.util.GregorianDate
import com.example.apiapplication.data.util.JalaliCalendar
import com.example.apiapplication.data.util.JalaliDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class JalaliCalendarTest {

    @Test
    fun `converts jalali 1400 new year to 2021-03-21`() {
        assertEquals(GregorianDate(2021, 3, 21), JalaliCalendar.toGregorian(1400, 1, 1))
    }

    @Test
    fun `converts jalali 1405 new year to 2026-03-21`() {
        assertEquals(GregorianDate(2026, 3, 21), JalaliCalendar.toGregorian(1405, 1, 1))
    }

    @Test
    fun `weekday matches java time calendar for a range of dates`() {
        for (y in 1400..1410) {
            for (m in 1..12) {
                for (d in intArrayOf(1, 9, 15, 27, 30)) {
                    if (d > JalaliCalendar.daysInMonth(y, m)) continue
                    val g = JalaliCalendar.toGregorian(y, m, d)
                    val isoWeekday = LocalDate.of(g.year, g.month, g.day).dayOfWeek.value
                    val persianWeekday = (isoWeekday + 1) % 7
                    assertEquals(
                        "Jalali $y-$m-$d",
                        persianWeekday,
                        JalaliCalendar.dayOfWeek(y, m, d)
                    )
                }
            }
        }
    }

    @Test
    fun `month lengths follow jalali structure`() {
        assertEquals(31, JalaliCalendar.daysInMonth(1405, 1))
        assertEquals(31, JalaliCalendar.daysInMonth(1405, 6))
        assertEquals(30, JalaliCalendar.daysInMonth(1405, 7))
        assertEquals(30, JalaliCalendar.daysInMonth(1405, 11))
        for (y in 1400..1420) {
            val expected = if (JalaliCalendar.isLeapYear(y)) 30 else 29
            assertEquals("Esfand $y", expected, JalaliCalendar.daysInMonth(y, 12))
        }
    }

    @Test
    fun `roundtrip through jdn preserves the date`() {
        for (y in 1400..1410) {
            for (m in 1..12) {
                listOf(1, 15, JalaliCalendar.daysInMonth(y, m)).forEach { d ->
                    val date = JalaliDate(y, m, d)
                    val jdn = JalaliCalendar.toJdn(date.year, date.month, date.day)
                    assertEquals("Jalali $y-$m-$d", date, JalaliCalendar.fromJdn(jdn))
                }
            }
        }
    }
}
