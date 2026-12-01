package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
fun CountdownHeader(
    toolTitle: String,
    language: String,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    showSidebar: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PageHeader(
                language = language,
                onClose = onClose,
                showSidebar = showSidebar,
                scheme = colors,
            ) {
                Text(
                    text = toolTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                )
            }
        }

        IconButton(
            onClick = onRefresh,
            enabled = !refreshing,
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = tr(
                    language = language,
                    en = "Refresh",
                    id = "Perbarui",
                    ar = "تحديث",
                    ms = "Muat semula",
                    ur = "تازہ کریں",
                    hi = "रीफ़्रेश करें",
                ),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}