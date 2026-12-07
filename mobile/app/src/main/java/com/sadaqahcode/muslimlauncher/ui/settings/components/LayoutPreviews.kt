package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.AppItemLayout
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout

@Composable
internal fun DrawerLayoutPreview(
    layout: DrawerLayout,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter),
        verticalArrangement =
            Arrangement.spacedBy(12.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceContainer)
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {

            when (layout) {

                DrawerLayout.List -> {

                    repeat(3) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp),
                        ) {

                            PreviewAppIcon()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        colors.onSurfaceVariant.copy(
                                            alpha = 0.2f,
                                        ),
                                    ),
                            )
                        }
                    }
                }

                DrawerLayout.Grid -> {

                    repeat(2) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceEvenly,
                        ) {

                            repeat(3) {

                                Column(
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.spacedBy(6.dp),
                                ) {

                                    PreviewAppIcon()

                                    Box(
                                        modifier = Modifier
                                            .width(30.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                colors.onSurfaceVariant.copy(
                                                    alpha = 0.2f,
                                                ),
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                DrawerLayout.HorizontalScroll -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceEvenly,
                    ) {

                        repeat(3) {
                            PreviewAppIcon()
                        }

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Text(
            text = layout.settingsLabel(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ──────────────────────────────────────────────
// App label illustration
// ──────────────────────────────────────────────

@Composable
internal fun AppLabelPreview(
    layout: AppItemLayout,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter)
            .heightIn(min = 140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceContainer)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {

        when (layout) {

            AppItemLayout.TextBelow -> {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp),
                ) {

                    PreviewAppIcon(
                        modifier = Modifier.size(52.dp),
                    )

                    Text(
                        text = "App name",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }

            AppItemLayout.TextBeside -> {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),
                ) {

                    PreviewAppIcon(
                        modifier = Modifier.size(52.dp),
                    )

                    Text(
                        text = "App name",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }

            AppItemLayout.IconOnly -> {

                PreviewAppIcon(
                    modifier = Modifier.size(52.dp),
                )
            }
        }
    }
}

@Composable
private fun PreviewAppIcon(
    modifier: Modifier = Modifier.size(40.dp),
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {

        Icon(
            imageVector = Icons.Outlined.Apps,
            contentDescription = null,
            tint = colors.onPrimaryContainer,
            modifier = Modifier.size(20.dp),
        )
    }
}
