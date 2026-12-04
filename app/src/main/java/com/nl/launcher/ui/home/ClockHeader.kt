package com.nl.launcher.ui.home

import android.content.Context
import android.os.BatteryManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nl.launcher.ui.theme.NlColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockHeader(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Perbarui tepat di setiap pergantian menit agar tidak membebani CPU.
    val now by produceState(initialValue = Date()) {
        while (true) {
            value = Date()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")) }

    val battery by produceState<Int?>(initialValue = null) {
        while (true) {
            val level = batteryPercent(context)
            value = if (level >= 0) level else null
            delay(60_000L)
        }
    }

    Column(modifier = modifier.padding(start = 28.dp, end = 28.dp, top = 40.dp)) {
        AnimatedContent(
            targetState = timeFormat.format(now),
            transitionSpec = {
                (slideInVertically { height -> height / 3 } + fadeIn()) togetherWith
                    (slideOutVertically { height -> -height / 3 } + fadeOut())
            },
            label = "clockAnimation"
        ) { time ->
            Text(
                text = time,
                fontSize = 88.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-3).sp,
                color = NlColors.SoftWhite,
                maxLines = 1
            )
        }

        Text(
            text = dateFormat.format(now).replaceFirstChar { it.uppercaseChar() },
            style = MaterialTheme.typography.titleMedium,
            color = NlColors.Silver
        )

        battery?.let { level ->
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Baterai $level%",
                style = MaterialTheme.typography.labelMedium,
                color = NlColors.Cyan
            )
        }
    }
}

private fun batteryPercent(context: Context): Int =
    context.getSystemService(BatteryManager::class.java)
        ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        ?: -1
