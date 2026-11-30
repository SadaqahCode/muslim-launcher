package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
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
fun AdhkarHeader(
    toolTitle: String,
    slotLabel: String,
    language: String,
    refreshing: Boolean,
    showSidebar: Boolean,
    onRefresh: () -> Unit,
    onOpenList: (() -> Unit)?,
    onScrollToTop: () -> Unit,
    onClose: () -> Unit,
    colors: ColorScheme,
    compact: Boolean = false,
) {
    Row(
        modifier = Modifier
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
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            onClickLabel = tr(
                                language = language,
                                en = "Scroll to top",
                                id = "Kembali ke atas",
                                ar = "العودة إلى الأعلى",
                                ms = "Kembali ke atas",
                                ur = "اوپر جائیں",
                                hi = "ऊपर जाएँ",
                            ),
                            onClick = onScrollToTop,
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (compact) {
                            slotLabel
                        } else {
                            "$toolTitle · $slotLabel"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
                    id = "Muat ulang",
                    ar = "تحديث",
                    ms = "Muat semula",
                    ur = "تازہ کریں",
                    hi = "रीफ़्रेश करें",
                ),
                tint = colors.onSurfaceVariant,
            )
        }

        if (onOpenList != null) {
            IconButton(onClick = onOpenList) {
                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.FormatListBulleted,
                    contentDescription = tr(
                        language = language,
                        en = "Open list",
                        id = "Buka daftar",
                        ar = "فتح القائمة",
                        ms = "Buka senarai",
                        ur = "فہرست کھولیں",
                        hi = "सूची खोलें",
                    ),
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}