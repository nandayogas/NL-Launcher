package com.nl.launcher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nl.launcher.ui.theme.NlColors
import com.nl.launcher.ui.theme.NlLauncherTheme
import com.nl.launcher.util.DefaultLauncherHelper

class SetupActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NlLauncherTheme {
                SetupScreen(
                    onOpenHome = {
                        startActivity(Intent(this, LauncherActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
private fun SetupScreen(onOpenHome: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isDefault by remember {
        mutableStateOf(DefaultLauncherHelper.isDefaultLauncher(context))
    }

    // Perbarui status setiap layar kembali aktif (misalnya setelah pengguna memilih Home).
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefault = DefaultLauncherHelper.isDefaultLauncher(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestRole = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefault = DefaultLauncherHelper.isDefaultLauncher(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NlColors.Obsidian)
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NL LAUNCHER",
            style = MaterialTheme.typography.headlineMedium,
            color = NlColors.SoftWhite,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Redefine Your Android Experience.",
            style = MaterialTheme.typography.bodyLarge,
            color = NlColors.Silver
        )
        Spacer(Modifier.height(40.dp))
        Text(
            text = if (isDefault) {
                "NL Launcher sudah menjadi Home default."
            } else {
                "NL Launcher belum menjadi Home default."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = NlColors.SoftWhite
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                if (isDefault) {
                    onOpenHome()
                } else {
                    requestRole.launch(DefaultLauncherHelper.createRequestIntent(context))
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = NlColors.Cyan,
                contentColor = NlColors.Obsidian
            )
        ) {
            Text(if (isDefault) "Buka Home" else "Jadikan Default Home")
        }
    }
}
