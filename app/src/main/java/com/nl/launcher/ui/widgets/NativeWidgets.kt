package com.nl.launcher.ui.widgets

import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nl.launcher.data.NativeWidgetKind
import com.nl.launcher.ui.theme.NlColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NativeWidgetView(kind: NativeWidgetKind, modifier: Modifier = Modifier) {
    when (kind) {
        NativeWidgetKind.CLOCK -> ClockWidget(modifier)
        NativeWidgetKind.BATTERY -> BatteryWidget(modifier)
        NativeWidgetKind.CALENDAR -> CalendarWidget(modifier)
    }
}

private fun Modifier.widgetCard(): Modifier = this
    .fillMaxSize()
    .clip(RoundedCornerShape(24.dp))
    .background(NlColors.Graphite.copy(alpha = 0.88f))
    .padding(14.dp)

@Composable
private fun ClockWidget(modifier: Modifier) {
    // Perbarui tepat di setiap pergantian menit.
    val now by produceState(initialValue = Date()) {
        while (true) {
            value = Date()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEE, d MMM", Locale.forLanguageTag("id-ID")) }

    Column(
        modifier = modifier.widgetCard(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = timeFormat.format(now),
            fontSize = 46.sp,
            fontWeight = FontWeight.Light,
            color = NlColors.SoftWhite,
            maxLines = 1
        )
        Text(
            text = dateFormat.format(now),
            style = MaterialTheme.typography.labelMedium,
            color = NlColors.Silver
        )
    }
}

@Composable
private fun BatteryWidget(modifier: Modifier) {
    val context = LocalContext.current
    val battery by produceState<Pair<Int, Boolean>?>(initialValue = null) {
        while (true) {
            val manager = context.getSystemService(BatteryManager::class.java)
            value = manager?.let {
                it.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) to it.isCharging
            }
            delay(30_000L)
        }
    }

    Column(
        modifier = modifier.widgetCard(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Baterai",
            style = MaterialTheme.typography.labelMedium,
            color = NlColors.Silver
        )
        val (percent, charging) = battery ?: (0 to false)
        Text(
            text = if (battery == null) "--" else "$percent%",
            fontSize = 38.sp,
            fontWeight = FontWeight.Light,
            color = NlColors.SoftWhite
        )
        Text(
            text = when {
                battery == null -> "Membaca status"
                charging -> "Sedang mengisi"
                else -> "Tidak sedang mengisi"
            },
            style = MaterialTheme.typography.labelSmall,
            color = NlColors.Cyan
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(NlColors.GraphiteLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                    .fillMaxHeight()
                    .background(NlColors.Cyan)
            )
        }
    }
}

@Composable
private fun CalendarWidget(modifier: Modifier) {
    val locale = remember { Locale.forLanguageTag("id-ID") }
    val today = remember { Calendar.getInstance(locale) }
    val firstOfMonth = remember {
        Calendar.getInstance(locale).apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val monthTitle = remember {
        SimpleDateFormat("MMMM yyyy", locale).format(firstOfMonth.time)
            .replaceFirstChar { it.uppercaseChar() }
    }
    val weeks = remember { buildWeeks(firstOfMonth) }
    val todayDay = today.get(Calendar.DAY_OF_MONTH)
    val isThisMonth = today.get(Calendar.MONTH) == firstOfMonth.get(Calendar.MONTH) &&
        today.get(Calendar.YEAR) == firstOfMonth.get(Calendar.YEAR)
    val weekdays = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    Column(modifier = modifier.widgetCard()) {
        Text(
            text = monthTitle,
            style = MaterialTheme.typography.titleSmall,
            color = NlColors.SoftWhite
        )
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall,
                    color = NlColors.Silver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    val isToday = isThisMonth && day == todayDay
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day != null) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isToday) NlColors.Cyan else NlColors.Graphite),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) NlColors.Obsidian else NlColors.SoftWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Susun hari dalam bulan menjadi baris minggu (Senin di awal), kosong di sel yang tidak termasuk bulan. */
private fun buildWeeks(firstOfMonth: Calendar): List<List<Int?>> {
    val cells = mutableListOf<Int?>()
    val leading = (firstOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    repeat(leading) { cells.add(null) }
    val days = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (day in 1..days) cells.add(day)
    while (cells.size % 7 != 0) cells.add(null)
    return cells.chunked(7)
}
