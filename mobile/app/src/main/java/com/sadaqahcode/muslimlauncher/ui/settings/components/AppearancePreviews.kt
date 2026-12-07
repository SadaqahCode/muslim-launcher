package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun AppearancePreview() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter),
        verticalArrangement =
            Arrangement.spacedBy(16.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.background)
                .border(
                    width = 1.dp,
                    color = colors.outlineVariant,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {

            Text(
                text = "Interface preview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
            )

            Text(
                text = "Sample text on the current background.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackground,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryContainer)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {

                    Text(
                        text = "Card",
                        style =
                            MaterialTheme.typography.labelLarge,
                        color = colors.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceContainerHigh)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {

                    Text(
                        text = "Surface",
                        style =
                            MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.primary)
                    .padding(
                        horizontal = 24.dp,
                        vertical = 12.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {

                Text(
                    text = "Primary action",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color = colors.onPrimary,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(8.dp),
        ) {

            PalettePreviewSwatch(
                label = "Primary",
                color = colors.primary,
                modifier = Modifier.weight(1f),
            )

            PalettePreviewSwatch(
                label = "Secondary",
                color = colors.secondary,
                modifier = Modifier.weight(1f),
            )

            PalettePreviewSwatch(
                label = "Tertiary",
                color = colors.tertiary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PalettePreviewSwatch(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement =
            Arrangement.spacedBy(6.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally,
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color),
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// ──────────────────────────────────────────────
// Wallpaper preview
// ──────────────────────────────────────────────

@Composable
internal fun SettingsWallpaperPreview(
    applying: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .height(200.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceContainer),
        contentAlignment = Alignment.Center,
    ) {

        content()

        if (applying) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        colors.scrim.copy(alpha = 0.45f),
                    ),
                contentAlignment = Alignment.Center,
            ) {

                Text(
                    text = "Applying…",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}
