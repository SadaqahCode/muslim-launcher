@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.sadaqahcode.muslimlauncher.ui.theme.rememberLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.withHalo
import com.sadaqahcode.muslimlauncher.util.isDarkColor
import com.sadaqahcode.muslimlauncher.util.isDarkGradient
import com.sadaqahcode.muslimlauncher.util.isDarkImage
import kotlinx.coroutines.delay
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
            title = stringResource(R.string.settings_wallpaper_current),
        ) {

            WallpaperPreviewWithText(s.copy(wallpaperDarkenPercent = darkenPercent))

            Text(
                text =
                    stringResource(R.string.settings_wallpaper_preview_hint),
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
            title = stringResource(R.string.settings_wallpaper_background),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_wallpaper_source),
                hint =
                    stringResource(R.string.settings_wallpaper_source_hint),
                options = WallpaperMode.entries,
                selected = s.wallpaperMode,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {

                        WallpaperMode.System ->
                            stringResource(R.string.settings_wallpaper_system_hint)

                        WallpaperMode.Color ->
                            stringResource(R.string.settings_wallpaper_solid_hint)

                        WallpaperMode.Gradient ->
                            stringResource(R.string.settings_wallpaper_gradient_hint)

                        WallpaperMode.Image ->
                            stringResource(R.string.settings_wallpaper_image_hint)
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
                    title = stringResource(R.string.settings_wallpaper_color_group),
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RowGutter),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RowText(
                            title = stringResource(R.string.settings_wallpaper_solid),
                            hint =
                                stringResource(R.string.settings_wallpaper_color_hint),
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
                    title = stringResource(R.string.settings_wallpaper_gradient_group),
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RowGutter),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RowText(
                            title = stringResource(R.string.settings_wallpaper_gradient_choice),
                            hint =
                                stringResource(R.string.settings_wallpaper_gradient_colors_hint),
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
                    title = stringResource(R.string.settings_wallpaper_image_group),
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RowGutter),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {

                        RowText(
                            title = stringResource(R.string.settings_wallpaper_photo),
                            hint =
                                stringResource(R.string.settings_wallpaper_photo_hint),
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
                                        stringResource(R.string.settings_wallpaper_pick_image)
                                    } else {
                                        stringResource(R.string.settings_wallpaper_change_image)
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

                                    Text(stringResource(R.string.settings_wallpaper_remove_image))
                                }
                            }
                        }
                    }
                }
            }

            item(key = "wallpaper-blur") {

                SettingsGroup(
                    title = stringResource(R.string.settings_wallpaper_effects),
                ) {

                    SwitchRow(
                        title = stringResource(R.string.settings_wallpaper_blur),
                        subtitle = if (
                            atLeastAndroid12
                        ) {
                            stringResource(R.string.settings_wallpaper_blur_hint)
                        } else {
                            stringResource(R.string.settings_wallpaper_blur_min_version)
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
                                    text = stringResource(R.string.settings_wallpaper_blur_intensity),
                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyLarge,
                                    modifier =
                                        Modifier.weight(1f),
                                )

                                Text(
                                    text =
                                        stringResource(R.string.settings_wallpaper_blur_value, s.wallpaperBlurRadius),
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
            title = stringResource(R.string.settings_wallpaper_readability),
        ) {

            ChoiceRow(
                title = stringResource(R.string.settings_wallpaper_text),
                hint =
                    stringResource(R.string.settings_wallpaper_text_hint),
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
                            stringResource(R.string.settings_wallpaper_text_auto_hint)

                        WallpaperTextMode.Light ->
                            stringResource(R.string.settings_wallpaper_text_light_hint)

                        WallpaperTextMode.Dark ->
                            stringResource(R.string.settings_wallpaper_text_dark_hint)
                    }
                },
                onSelect =
                    viewModel::setWallpaperTextMode,
            )
        }
    }
}

@Composable
private fun WallpaperPreviewWithText(settings: UserSettings) {
    val wallpaperIsDark = when (settings.wallpaperMode) {
        WallpaperMode.Color -> isDarkColor(settings.wallpaperColor)
        WallpaperMode.Gradient -> isDarkGradient(settings.wallpaperGradientStart, settings.wallpaperGradientEnd)
        WallpaperMode.Image -> {
            val context = LocalContext.current
            val uri = settings.wallpaperImageUri
            val darkenAlpha = settings.wallpaperDarkenAlpha
            produceState(initialValue = true, context, uri, darkenAlpha) {
                if (uri == null) {
                    value = true
                } else {
                    // Coalesce slider changes before sampling the image off the UI thread.
                    delay(120)
                    value = isDarkImage(context, uri, darkenAlpha)
                }
            }.value
        }
        WallpaperMode.System -> false
    }
    val legibleColors = rememberLegibleColors(
        wallpaperIsDark = wallpaperIsDark,
        mode = settings.wallpaperTextMode,
        needsHalo = settings.wallpaperMode == WallpaperMode.Image,
        adaptToWallpaper = settings.wallpaperMode != WallpaperMode.System,
    )

    SettingsWallpaperPreview {
        Box(Modifier.fillMaxSize()) {
            Wallpaper(settings = settings)
            Text(
                text = stringResource(R.string.settings_wallpaper_sample_text),
                style = settings.textSize.scaled(MaterialTheme.typography.titleMedium.withHalo(legibleColors.halo)),
                color = legibleColors.onWallpaper,
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
            )
        }
    }
}
