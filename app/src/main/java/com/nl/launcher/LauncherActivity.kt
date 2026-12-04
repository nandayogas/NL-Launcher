package com.nl.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nl.launcher.ui.theme.NlColors
import com.nl.launcher.ui.theme.NlLauncherTheme

/**
 * Home screen NL Launcher. Pada Tahap 1 hanya placeholder;
 * tampilan Home premium dibangun di Tahap 2.
 */
class LauncherActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NlLauncherTheme {
                LauncherPlaceholder()
            }
        }
    }
}

@Composable
private fun LauncherPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NlColors.Obsidian),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NL LAUNCHER",
            style = MaterialTheme.typography.headlineMedium,
            color = NlColors.Cyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Home screen akan dibangun di Tahap 2",
            style = MaterialTheme.typography.bodyMedium,
            color = NlColors.Silver
        )
    }
}
