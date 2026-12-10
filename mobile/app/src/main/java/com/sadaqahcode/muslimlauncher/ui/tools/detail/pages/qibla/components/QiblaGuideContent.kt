package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.QiblaCalculator
import kotlin.math.roundToInt
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun QiblaGuideContent(
    language: AppLanguage,
    onClose: (() -> Unit)?,
    defaultScheme: ColorScheme,
    modifier: Modifier = Modifier,
    headerModifier: Modifier = Modifier,
) {
    val softScrollbar = rememberSoftScrollbarSettings()
    val listState = rememberLazyListState()
    val exampleBearing = remember(language) {
        val city = when (language) {
            AppLanguage.English -> GeoPoint(51.51, -0.13) // London
            AppLanguage.Indonesian -> GeoPoint(-6.21, 106.85) // Jakarta
            AppLanguage.Arabic -> GeoPoint(24.71, 46.68) // Riyadh
            AppLanguage.Malay -> GeoPoint(3.14, 101.69) // Kuala Lumpur
            AppLanguage.Urdu -> GeoPoint(33.69, 73.05) // Islamabad
            AppLanguage.Hindi -> GeoPoint(28.61, 77.21) // New Delhi
        }
        QiblaCalculator.bearing(city.lat, city.lon).roundToInt() % 360
    }

    Surface(
        color = defaultScheme.background,
        contentColor = defaultScheme.onBackground,
        modifier = modifier,
    ) {
        Column(Modifier.fillMaxSize()) {

            // header
            Row(
                headerModifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onClose != null) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBackIos,
                            contentDescription = stringResource(R.string.commons_close),
                            tint = defaultScheme.onSurface,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.qibla_qibla_guide),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = defaultScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = if (onClose == null) 16.dp else 4.dp, end = 16.dp),
                )
            }

            LazyColumnScrollbar(
                state = listState,
                settings = softScrollbar,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_how_to_use),
                            body = stringResource(R.string.qibla_1_lay_the_device_flat_away),
                            scheme = defaultScheme,
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            GuideSection(
                                title = stringResource(R.string.qibla_calibrate_move_in_a_figure_8),
                                body = stringResource(R.string.qibla_the_compass_is_a_magnetic_sensor),
                                scheme = defaultScheme,
                            )
                            FigureEightDemo(scheme = defaultScheme)
                        }
                    }

                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_why_location_is_needed),
                            body = stringResource(
                                R.string.qibla_the_qibla_direction_depends_on_where,
                                stringResource(R.string.qibla_example_city),
                                exampleBearing,
                            ),
                            scheme = defaultScheme,
                        )
                    }

                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_battery_and_data),
                            body = stringResource(R.string.qibla_location_is_requested_only_when_you),
                            scheme = defaultScheme,
                        )
                    }

                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_if_your_phone_has_no_google),
                            body = stringResource(R.string.qibla_this_app_tries_two_paths_to),
                            scheme = defaultScheme,
                        )
                    }

                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_direction_tolerance),
                            body = stringResource(R.string.qibla_for_prayer_you_do_not_need),
                            scheme = defaultScheme,
                        )
                    }

                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_if_there_is_no_compass),
                            body = stringResource(R.string.qibla_some_devices_have_no_compass_sensor),
                            scheme = defaultScheme,
                        )
                    }

                    item {
                        GuideSection(
                            title = stringResource(R.string.qibla_if_the_direction_feels_wrong),
                            body = stringResource(R.string.qibla_1_check_that_the_location_on),
                            scheme = defaultScheme,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideSection(
    title: String,
    body: String,
    scheme: ColorScheme,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurface,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
        )
    }
}