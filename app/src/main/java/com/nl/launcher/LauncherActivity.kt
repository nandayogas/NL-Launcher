package com.nl.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nl.launcher.ui.home.HomeScreen
import com.nl.launcher.ui.theme.NlLauncherTheme

/** Home screen NL Launcher. */
class LauncherActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NlLauncherTheme {
                HomeScreen()
            }
        }
    }
}
