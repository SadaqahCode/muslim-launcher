@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperMode
import com.sadaqahcode.muslimlauncher.domain.model.WallpaperTextMode
import com.sadaqahcode.muslimlauncher.ui.settings.ColorPresets
import com.sadaqahcode.muslimlauncher.ui.settings.GradientPresets
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import java.text.NumberFormat
import kotlin.math.roundToInt

internal fun LazyListScope.wallpaperSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
    atLeastAndroid12: Boolean,
    darkenPercent: Int,
    onDarkenPercentChange: (Int) -> Unit,
    onDarkenPercentChangeFinished: () -> Unit,
    schemeBackground: String,
    colors: ColorScheme,
    onPickImage: () -> Unit,
) {
    item(key = "wallpaper-preview") {

        SettingsGroup(
            title = "Current wallpaper",
        ) {

            SettingsWallpaperPreview {
                Wallpaper(
                    settings = s.copy(wallpaperDarkenPercent = darkenPercent),
                    modifier =
                        Modifier.fillMaxSize(),
                )
            }

            Text(
                text =
                    "Changes are applied as you customize your wallpaper.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    colors.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = RowGutter,
                    end = RowGutter,
                    bottom = 16.dp,
                ),
            )
        }
    }

    item(key = "wallpaper-source") {

        SettingsGroup(
            title = "Background",
        ) {

            ChoiceRow(
                title = "Wallpaper source",
                hint =
                    "Choose what appears behind your launcher content.",
                options = WallpaperMode.entries,
                selected = s.wallpaperMode,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {

                        WallpaperMode.System ->
                            "Use your device's wallpaper."

                        WallpaperMode.Color ->
                            "Use a single solid color."

                        WallpaperMode.Gradient ->
                            "Blend two colors vertically."

                        WallpaperMode.Image ->
                            "Use a photo from your gallery."
                    }
                },
                onSelect = { mode ->
                    viewModel.setWallpaperMode(
                        mode,
                        schemeBackground,
                    )
                },
            )
        }
    }

    when (s.wallpaperMode) {

        WallpaperMode.System -> Unit

        WallpaperMode.Color -> {

            item(key = "wallpaper-color") {

                SettingsGroup(
                    title = "Wallpaper color",
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RowGutter),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RowText(
                            title = "Solid color",
                            hint =
                                "Choose a background color. The theme also adjusts to its brightness.",
                        )

                        ColorSwatchGrid(
                            presets = ColorPresets,
                            selectedHex =
                                s.wallpaperColor,
                            onSelect =
                                viewModel::setWallpaperColor,
                        )
                    }
                }
            }
        }

        WallpaperMode.Gradient -> {

            item(key = "wallpaper-gradient") {

                SettingsGroup(
                    title = "Wallpaper gradient",
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RowGutter),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RowText(
                            title = "Color gradient",
                            hint =
                                "Choose a top-to-bottom color combination. The theme adjusts to its average brightness.",
                        )

                        GradientSwatchGrid(
                            presets = GradientPresets,
                            selectedStart =
                                s.wallpaperGradientStart,
                            selectedEnd =
                                s.wallpaperGradientEnd,
                            onSelect = { start, end ->

                                viewModel.setWallpaperGradient(
                                    start,
                                    end,
                                )
                            },
                        )
                    }
                }
            }
        }

        WallpaperMode.Image -> {

            item(key = "wallpaper-image") {

                SettingsGroup(
                    title = "Wallpaper image",
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RowGutter),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RowText(
                            title = "Choose a photo",
                            hint =
                                "Use an image from your device as the launcher background.",
                        )

                        FlowRow(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp),
                        ) {

                            Button(
                                onClick = onPickImage,
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Outlined.Image,
                                    contentDescription = null,
                                    modifier =
                                        Modifier.size(18.dp),
                                )

                                Spacer(
                                    Modifier.width(8.dp),
                                )

                                Text(
                                    text = if (
                                        s.wallpaperImageUri == null
                                    ) {
                                        "Pick image"
                                    } else {
                                        "Change image"
                                    },
                                )
                            }

                            if (
                                s.wallpaperImageUri != null
                            ) {

                                OutlinedButton(
                                    onClick = {
                                        viewModel
                                            .setWallpaperImageUri(null)
                                    },
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Outlined.Delete,
                                        contentDescription = null,
                                        modifier =
                                            Modifier.size(18.dp),
                                    )

                                    Spacer(
                                        Modifier.width(8.dp),
                                    )

                                    Text("Remove")
                                }
                            }
                        }
                    }
                }
            }

            item(key = "wallpaper-blur") {

                SettingsGroup(
                    title = "Image effects",
                ) {

                    SwitchRow(
                        title = "Blur wallpaper",
                        subtitle = if (
                            atLeastAndroid12
                        ) {
                            "Softens background details to make foreground content easier to see."
                        } else {
                            "Requires Android 12 or newer."
                        },
                        checked =
                            s.wallpaperBlurEnabled &&
                                    atLeastAndroid12,
                        enabled =
                            atLeastAndroid12,
                        onCheckedChange =
                            viewModel::setWallpaperBlurEnabled,
                    )

                    if (
                        atLeastAndroid12 &&
                        s.wallpaperBlurEnabled
                    ) {

                        RowDivider()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(RowGutter),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp),
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically,
                            ) {

                                Text(
                                    text = "Blur intensity",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyLarge,
                                    modifier =
                                        Modifier.weight(1f),
                                )

                                Text(
                                    text =
                                        "${s.wallpaperBlurRadius} dp",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyMedium,
                                    color =
                                        colors.onSurfaceVariant,
                                )
                            }

                            Slider(
                                value =
                                    s.wallpaperBlurRadius
                                        .toFloat(),
                                onValueChange = {
                                    viewModel
                                        .setWallpaperBlurRadius(
                                            it.toInt(),
                                        )
                                },
                                valueRange = 1f..50f,
                                steps = 48,
                            )
                        }
                    }

                    RowDivider()

                    SwitchRow(
                        title = stringResource(R.string.wallpaper_darken_title),
                        subtitle = stringResource(R.string.wallpaper_darken_hint),
                        checked = s.wallpaperDarkenEnabled,
                        onCheckedChange = viewModel::setWallpaperDarkenEnabled,
                    )

                    if (s.wallpaperDarkenEnabled) {
                        RowDivider()

                        val label = stringResource(R.string.wallpaper_darken_intensity)
                        val locale = LocalResources.current.configuration.locales[0]
                        val percentage = NumberFormat.getPercentInstance(locale).format(darkenPercent / 100.0)
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(RowGutter),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = percentage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Slider(
                                value = darkenPercent.toFloat(),
                                onValueChange = { onDarkenPercentChange(it.roundToInt()) },
                                onValueChangeFinished = onDarkenPercentChangeFinished,
                                valueRange = 0f..100f,
                                modifier = Modifier.semantics {
                                    contentDescription = label
                                    stateDescription = percentage
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    item(key = "wallpaper-text") {

        SettingsGroup(
            title = "Readability",
        ) {

            ChoiceRow(
                title = "Text over wallpaper",
                hint =
                    "Changes labels, icons and text placed directly over the wallpaper.",
                options =
                    WallpaperTextMode.entries,
                selected =
                    s.wallpaperTextMode,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {

                        WallpaperTextMode.Auto ->
                            "Choose based on wallpaper brightness."

                        WallpaperTextMode.Light ->
                            "Use light foreground text and icons."

                        WallpaperTextMode.Dark ->
                            "Use dark foreground text and icons."
                    }
                },
                onSelect =
                    viewModel::setWallpaperTextMode,
            )
        }
    }
}
