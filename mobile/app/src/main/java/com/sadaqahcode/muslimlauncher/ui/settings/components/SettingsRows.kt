@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass

internal val RowGutter = 16.dp
private val GroupShape = RoundedCornerShape(24.dp)

@Composable
internal fun SettingsPageIntroduction(
    description: String,
) {
    Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            horizontal = 4.dp,
        ),
    )
}

// ──────────────────────────────────────────────
// Settings navigation row
// ──────────────────────────────────────────────

@Composable
internal fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    description: String? = null,
    onClick: () -> Unit,
    summary: String? = null,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = RowGutter,
                vertical = 16.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(14.dp),
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(4.dp),
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )

            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            if (!summary.isNullOrBlank()) {

                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        }

        Icon(
            imageVector =
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ──────────────────────────────────────────────
// Settings group
// ──────────────────────────────────────────────

@Composable
internal fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = RowGutter,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(GroupShape)
                .clip(GroupShape)
                .animateContentSize(),
            content = content,
        )
    }
}

@Composable
internal fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(
            horizontal = RowGutter,
        ),
        color = MaterialTheme.colorScheme
            .outlineVariant.copy(alpha = 0.5f),
    )
}

// ──────────────────────────────────────────────
// Row text
// ──────────────────────────────────────────────

@Composable
internal fun RowText(
    title: String,
    hint: String?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
        )

        if (!hint.isNullOrBlank()) {

            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Choice row
// ──────────────────────────────────────────────

@Composable
internal fun <T> ChoiceRow(
    title: String,
    hint: String?,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    optionDescription: (@Composable (T) -> String)? = null,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = RowGutter,
                vertical = 16.dp,
            ),
        verticalArrangement =
            Arrangement.spacedBy(12.dp),
    ) {

        RowText(
            title = title,
            hint = hint,
        )

        if (compact && optionDescription == null) {

            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),
                verticalArrangement =
                    Arrangement.spacedBy(4.dp),
            ) {

                options.forEach { option ->

                    FilterChip(
                        selected = option == selected,
                        onClick = {
                            onSelect(option)
                        },
                        label = {
                            Text(label(option))
                        },
                    )
                }
            }

        } else {

            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement =
                    Arrangement.spacedBy(6.dp),
            ) {

                options.forEach { option ->

                    val isSelected =
                        option == selected

                    val shape =
                        RoundedCornerShape(16.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(shape)
                            .background(
                                if (isSelected) {
                                    colors.primaryContainer.copy(
                                        alpha = 0.55f,
                                    )
                                } else {
                                    Color.Transparent
                                },
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = {
                                    onSelect(option)
                                },
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 12.dp,
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp),
                        ) {

                            Text(
                                text = label(option),
                                style =
                                    MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = colors.onSurface,
                            )

                            optionDescription
                                ?.invoke(option)
                                ?.let { description ->

                                    Text(
                                        text = description,
                                        style =
                                            MaterialTheme.typography.bodySmall,
                                        color =
                                            colors.onSurfaceVariant,
                                    )
                                }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Switch row
// ──────────────────────────────────────────────

@Composable
internal fun SwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme

    val alpha = if (enabled) {
        1f
    } else {
        0.5f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(
                horizontal = RowGutter,
                vertical = 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(16.dp),
    ) {

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement =
                Arrangement.spacedBy(4.dp),
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface.copy(
                    alpha = alpha,
                ),
            )

            if (!subtitle.isNullOrBlank()) {

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(
                        alpha = alpha,
                    ),
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
    }
}
