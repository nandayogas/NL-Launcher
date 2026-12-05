package com.nl.launcher.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.NativeWidgetKind
import com.nl.launcher.ui.theme.NlColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetPickerSheet(
    providers: List<ProviderItem>,
    onPickNative: (NativeWidgetKind) -> Unit,
    onPickProvider: (ProviderItem) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NlColors.Graphite,
        contentColor = NlColors.SoftWhite
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
        ) {
            item {
                SectionTitle("Bawaan NL Launcher")
            }
            items(NativeWidgetKind.entries) { kind ->
                PickerRow(
                    title = kind.label,
                    subtitle = "Data langsung dari perangkat",
                    onClick = { onPickNative(kind) }
                )
            }

            item {
                SectionTitle("Widget aplikasi")
            }
            if (providers.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada widget aplikasi yang terpasang. Pasang aplikasi yang punya widget (misalnya cuaca) lalu coba lagi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NlColors.Silver,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(providers, key = { it.key }) { item ->
                    PickerRow(
                        title = item.label,
                        subtitle = item.subtitle,
                        onClick = { onPickProvider(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = NlColors.Cyan,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun PickerRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = NlColors.SoftWhite
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = NlColors.Silver
        )
    }
}
