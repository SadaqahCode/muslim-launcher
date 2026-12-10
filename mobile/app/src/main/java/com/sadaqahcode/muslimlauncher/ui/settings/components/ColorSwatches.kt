@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.sadaqahcode.muslimlauncher.ui.settings.ColorPreset
import com.sadaqahcode.muslimlauncher.ui.settings.GradientPreset

@Composable
internal fun ColorSwatchGrid(
    presets: List<ColorPreset>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement =
            Arrangement.spacedBy(4.dp),
        verticalArrangement =
            Arrangement.spacedBy(4.dp),
    ) {

        presets.forEachIndexed { index, preset ->

            val color = runCatching {
                Color(preset.hex.toColorInt())
            }.getOrNull()
                ?: return@forEachIndexed

            SwatchFrame(
                selected = preset.hex.equals(
                    selectedHex,
                    ignoreCase = true,
                ),
                description =
                    stringResource(R.string.settings_color_swatch, index + 1, presets.size),
                outerShape = CircleShape,
                innerShape = CircleShape,
                fill = Modifier.background(color),
                onClick = {
                    onSelect(preset.hex)
                },
            )
        }
    }
}

// ──────────────────────────────────────────────
// Gradient swatch picker
// ──────────────────────────────────────────────

@Composable
internal fun GradientSwatchGrid(
    presets: List<GradientPreset>,
    selectedStart: String,
    selectedEnd: String,
    onSelect: (String, String) -> Unit,
) {
    FlowRow(
        horizontalArrangement =
            Arrangement.spacedBy(4.dp),
        verticalArrangement =
            Arrangement.spacedBy(4.dp),
    ) {

        presets.forEachIndexed { index, preset ->

            val start = runCatching {
                Color(preset.start.toColorInt())
            }.getOrNull()
                ?: return@forEachIndexed

            val end = runCatching {
                Color(preset.end.toColorInt())
            }.getOrNull()
                ?: return@forEachIndexed

            SwatchFrame(
                selected =
                    preset.start.equals(
                        selectedStart,
                        ignoreCase = true,
                    ) &&
                            preset.end.equals(
                                selectedEnd,
                                ignoreCase = true,
                            ),
                description =
                    stringResource(R.string.settings_gradient_swatch, index + 1, presets.size),
                outerShape = RoundedCornerShape(16.dp),
                innerShape = RoundedCornerShape(11.dp),
                fill = Modifier.background(
                    Brush.verticalGradient(
                        listOf(start, end),
                    ),
                ),
                onClick = {
                    onSelect(
                        preset.start,
                        preset.end,
                    )
                },
            )
        }
    }
}

@Composable
private fun SwatchFrame(
    selected: Boolean,
    description: String,
    outerShape: Shape,
    innerShape: Shape,
    fill: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(outerShape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .semantics {
                contentDescription = description
            }
            .then(
                if (selected) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = outerShape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(6.dp)
            .clip(innerShape)
            .then(fill),
    )
}
