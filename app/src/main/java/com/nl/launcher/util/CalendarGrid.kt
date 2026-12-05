package com.nl.launcher.util

import java.util.Calendar

/**
 * Susun hari dalam satu bulan menjadi baris minggu, Senin di awal.
 * Sel kosong (null) menandai hari di luar bulan. Setiap baris selalu berisi 7 sel.
 *
 * [firstOfMonth] harus berada pada tanggal 1 bulan yang diinginkan.
 */
fun buildCalendarWeeks(firstOfMonth: Calendar): List<List<Int?>> {
    val cells = mutableListOf<Int?>()
    val leading = (firstOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    repeat(leading) { cells.add(null) }
    val days = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (day in 1..days) cells.add(day)
    while (cells.size % 7 != 0) cells.add(null)
    return cells.chunked(7)
}
