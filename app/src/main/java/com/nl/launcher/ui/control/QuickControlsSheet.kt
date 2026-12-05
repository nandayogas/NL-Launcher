package com.nl.launcher.ui.control

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nl.launcher.ui.theme.NlColors

private fun findTorchCamera(manager: CameraManager): String? = runCatching {
    manager.cameraIdList.firstOrNull { id ->
        manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }
}.getOrNull()

private fun openSystemSettings(context: Context, action: String) {
    runCatching {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickControlsSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val cameraManager = remember { context.getSystemService(CameraManager::class.java) }
    val torchCamera = remember(cameraManager) { cameraManager?.let { findTorchCamera(it) } }

    var torchOn by remember { mutableStateOf(false) }

    // Ikuti status senter dari sumber mana pun (termasuk saat dimatikan dari panel sistem).
    DisposableEffect(cameraManager, torchCamera) {
        if (cameraManager == null || torchCamera == null) {
            onDispose { }
        } else {
            val callback = object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                    if (cameraId == torchCamera) torchOn = enabled
                }
            }
            cameraManager.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
            onDispose { cameraManager.unregisterTorchCallback(callback) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NlColors.Graphite,
        contentColor = NlColors.SoftWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Kontrol cepat",
                style = MaterialTheme.typography.titleMedium,
                color = NlColors.SoftWhite
            )
            Spacer(Modifier.height(12.dp))

            // Senter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (torchOn) NlColors.CyanDim else NlColors.GraphiteLight)
                    .clickable(enabled = torchCamera != null) {
                        cameraManager?.let { manager ->
                            torchCamera?.let { id ->
                                runCatching { manager.setTorchMode(id, !torchOn) }
                            }
                        }
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Senter",
                    style = MaterialTheme.typography.bodyLarge,
                    color = NlColors.SoftWhite
                )
                Text(
                    text = when {
                        torchCamera == null -> "Tidak tersedia"
                        torchOn -> "Menyala"
                        else -> "Mati"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (torchOn) NlColors.Cyan else NlColors.Silver
                )
            }

            Spacer(Modifier.height(16.dp))

            // Jalan pintas ke pengaturan sistem (aplikasi biasa tidak bisa mengubah Wi-Fi atau Bluetooth langsung).
            ShortcutRow("Wi-Fi") { openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS) }
            ShortcutRow("Bluetooth") { openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) }
            ShortcutRow("Mode pesawat") { openSystemSettings(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS) }
            ShortcutRow("Hotspot dan tethering") { openSystemSettings(context, Settings.ACTION_WIRELESS_SETTINGS) }
            ShortcutRow("Jaringan seluler") { openSystemSettings(context, Settings.ACTION_DATA_ROAMING_SETTINGS) }
        }
    }
}

@Composable
private fun ShortcutRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = NlColors.SoftWhite,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "›",
            style = MaterialTheme.typography.titleMedium,
            color = NlColors.Silver
        )
    }
}
