package com.sadaqahcode.muslimlauncher.ui.home.components

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.ui.calendar.localizedLabel
import com.sadaqahcode.muslimlauncher.ui.home.HeroCalendarStatus
import com.sadaqahcode.muslimlauncher.ui.home.PrayerHeroState
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.theme.withHalo

enum class PrayerRowState { Started, Current, Upcoming }

@Composable
private fun Modifier.reservePopulatedHeight(
    hasData: Boolean,
    textScale: AppTextSize,
): Modifier {
    val density = LocalDensity.current
    val configuration = LocalResources.current.configuration
    val lastPopulatedHeightPx = rememberSaveable(
        textScale,
        density.density,
        density.fontScale,
        configuration.screenWidthDp,
        configuration.locales[0],
    ) {
        mutableIntStateOf(0)
    }

    return if (hasData) {
        onSizeChanged { size ->
            if (size.height > 0) {
                lastPopulatedHeightPx.intValue = size.height
            }
        }
    } else {
        val minHeight = with(density) {
            lastPopulatedHeightPx.intValue.toDp()
        }
        heightIn(min = minHeight)
    }
}

@Composable
private fun prayerName(prayerKey: String): String {
    val nameRes = when (prayerKey) {
        "Fajr" -> R.string.prayer_name_fajr
        "Dhuhr" -> R.string.prayer_name_dhuhr
        "Asr" -> R.string.prayer_name_asr
        "Maghrib" -> R.string.prayer_name_maghrib
        "Isha" -> R.string.prayer_name_isha
        else -> return prayerKey
    }
    return stringResource(nameRes)
}

@Composable
private fun formatPrayerDuration(totalMinutes: Long): String {
    val locale = LocalResources.current.configuration.locales[0]
    val useFullHour = locale.language == "id" ||
            locale.language == "in" ||
            locale.language == "ms"

    val shortFormat = remember(locale) {
        MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.SHORT)
    }
    val hourFormat = remember(locale, shortFormat) {
        if (useFullHour) {
            MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.WIDE)
        } else {
            shortFormat
        }
    }

    return remember(locale, shortFormat, hourFormat, totalMinutes) {
        val remaining = totalMinutes.coerceAtLeast(1)
        val hours = remaining / 60
        val minutes = remaining % 60
        val hour = Measure(hours, MeasureUnit.HOUR)
        val minute = Measure(minutes, MeasureUnit.MINUTE)

        when {
            hours == 0L -> shortFormat.formatMeasures(minute)
            minutes == 0L -> hourFormat.formatMeasures(hour)
            useFullHour -> "${hourFormat.formatMeasures(hour)} ${shortFormat.formatMeasures(minute)}"
            else -> shortFormat.formatMeasures(hour, minute)
        }
    }
}

@Composable
private fun prayerStartTiming(minutesElapsed: Long): String =
    if (minutesElapsed == 0L) {
        stringResource(R.string.prayer_hero_just_started)
    } else {
        stringResource(R.string.prayer_hero_elapsed, formatPrayerDuration(minutesElapsed))
    }

@Composable
private fun HeroSourceLabel(
    label: String,
    textScale: AppTextSize,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLegibleColors.current

    Text(
        text = label,
        modifier = modifier,
        style = textScale.scaled(
            MaterialTheme.typography.bodySmall
                .copy(fontSize = 10.sp, lineHeight = 14.sp)
                .withHalo(colors.halo),
        ),
        color = colors.scheme.onBackground.copy(alpha = 0.58f),
        textAlign = TextAlign.End,
    )
}

@Composable
private fun HeroCalendarTitle(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            style = style,
            color = color,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            modifier = Modifier.size(10.dp),
            tint = color.copy(alpha = 0.44f),
        )
    }
}

@Composable
private fun HeroCalendarAction(
    status: HeroCalendarStatus,
    kind: CalendarKind,
    textScale: AppTextSize,
    onRetry: () -> Unit,
) {
    val colors = LocalLegibleColors.current
    val style = textScale.scaled(
        MaterialTheme.typography.labelLarge.withHalo(colors.halo),
    )

    when (status) {
        HeroCalendarStatus.NeedsSetup -> Text(
            text = heroSetupLabel(kind),
            style = style,
            color = colors.scheme.primary,
            modifier = Modifier.padding(top = 6.dp),
        )

        HeroCalendarStatus.Unavailable -> TextButton(onClick = onRetry) {
            Text(
                text = stringResource(R.string.location_setup_retry),
                style = style,
                color = colors.scheme.primary,
            )
        }

        HeroCalendarStatus.Loading, HeroCalendarStatus.Ready -> Unit
    }
}

@Composable
private fun heroSetupLabel(kind: CalendarKind) = stringResource(
    when (kind) {
        CalendarKind.Salat -> R.string.prayer_hero_setup_salat
        CalendarKind.Hijri -> R.string.prayer_hero_setup_hijri
    },
)

@Composable
internal fun HeroSection(
    state: PrayerHeroState,
    textScale: AppTextSize,
    modifier: Modifier = Modifier,
    onOpenSettings: (() -> Unit)? = null,
    onOpenSalatSetup: () -> Unit,
    onOpenHijriSetup: () -> Unit,
    onRetryCalendar: (CalendarKind) -> Unit,
) {
    val lc = LocalLegibleColors.current
    val c = lc.scheme
    val defaultColors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val recentPrayer = state.recentlyStartedPrayer
    val prayerKey = recentPrayer?.name ?: state.nextPrayerName
    val hasHijriData = state.hijriStatus == HeroCalendarStatus.Ready &&
            !state.hijriDate.isNullOrBlank()
    val hasSalatData = state.salatStatus == HeroCalendarStatus.Ready &&
            !prayerKey.isNullOrBlank()
    val hasPrayerTimes = state.prayerTimes.isNotEmpty()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .reservePopulatedHeight(hasHijriData, textScale),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = heroSetupLabel(CalendarKind.Hijri),
                            onClick = onOpenHijriSetup,
                        )
                        .padding(end = if (onOpenSettings != null) 8.dp else 0.dp)
                        .padding(vertical = 4.dp),
                ) {
                    HeroCalendarTitle(
                        text = when (state.hijriStatus) {
                            HeroCalendarStatus.Loading ->
                                stringResource(R.string.prayer_hero_hijri_loading)

                            HeroCalendarStatus.NeedsSetup ->
                                stringResource(R.string.prayer_hero_hijri_setup_needed)

                            HeroCalendarStatus.Unavailable ->
                                stringResource(R.string.prayer_hero_hijri_unavailable)

                            HeroCalendarStatus.Ready -> state.hijriDate.orEmpty()
                        },
                        style = textScale.scaled(typography.labelLarge.withHalo(lc.halo)),
                        color = c.onBackground,
                    )

                    Text(
                        text = state.gregorianDate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = textScale.scaled(typography.bodySmall.withHalo(lc.halo)),
                        color = c.onBackground.copy(alpha = 0.72f),
                    )

                    HeroCalendarAction(
                        state.hijriStatus,
                        CalendarKind.Hijri,
                        textScale,
                    ) {
                        onRetryCalendar(CalendarKind.Hijri)
                    }
                }

                if (onOpenSettings != null) {
                    Box(
                        modifier = Modifier
                            .glass(RoundedCornerShape(20.dp))
                            .size(38.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Theme settings",
                                tint = defaultColors.onBackground.copy(alpha = 0.65f),
                            )
                        }
                    }
                }
            }

            state.hijriSource?.let { source ->
                HeroSourceLabel(
                    label = source.localizedLabel(),
                    textScale = textScale,
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    role = Role.Button,
                    onClickLabel = heroSetupLabel(CalendarKind.Salat),
                    onClick = onOpenSalatSetup,
                )
                .padding(vertical = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .reservePopulatedHeight(hasSalatData, textScale),
            ) {
                val titleStyle = if (prayerKey == null) {
                    typography.titleLarge
                } else {
                    typography.bodySmall
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeroCalendarTitle(
                        text = stringResource(
                            when (state.salatStatus) {
                                HeroCalendarStatus.Loading -> R.string.prayer_hero_salat_loading
                                HeroCalendarStatus.NeedsSetup -> R.string.prayer_hero_salat_setup_needed
                                HeroCalendarStatus.Unavailable -> R.string.prayer_hero_salat_unavailable
                                HeroCalendarStatus.Ready -> if (recentPrayer != null) {
                                    R.string.prayer_hero_current_prayer
                                } else {
                                    R.string.calendar_next_prayer
                                }
                            },
                        ),
                        modifier = Modifier.weight(1f),
                        style = textScale.scaled(titleStyle.withHalo(lc.halo)),
                        color = if (prayerKey == null) {
                            c.onBackground
                        } else {
                            c.onBackground.copy(alpha = 0.72f)
                        },
                    )

                    state.salatSource?.let { source ->
                        HeroSourceLabel(
                            label = source.localizedLabel(),
                            textScale = textScale,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (prayerKey != null) {
                    Text(
                        text = prayerName(prayerKey),
                        style = textScale.scaled(
                            typography.displayMedium
                                .copy(fontWeight = FontWeight(350))
                                .withHalo(lc.halo),
                        ),
                        color = c.onBackground,
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = recentPrayer?.time ?: state.nextPrayerTime,
                            style = textScale.scaled(
                                typography.headlineSmall
                                    .copy(fontFeatureSettings = "tnum")
                                    .withHalo(lc.halo),
                            ),
                            color = c.onBackground,
                        )

                        val timing = if (recentPrayer != null) {
                            prayerStartTiming(recentPrayer.minutesElapsed)
                        } else {
                            state.minutesRemaining?.let { minutes ->
                                stringResource(R.string.calendar_time_remaining, formatPrayerDuration(minutes))
                            }
                        }
                        if (timing != null) {
                            Text(
                                text = timing,
                                style = textScale.scaled(typography.titleMedium.withHalo(lc.halo)),
                                color = c.primary,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                    }
                }

                if (state.salatStatus == HeroCalendarStatus.Loading &&
                    state.gregorianDate.isNotEmpty()
                ) {
                    Text(
                        text = "--:--",
                        style = textScale.scaled(typography.headlineSmall.withHalo(lc.halo)),
                        color = c.onBackground,
                    )
                }

                HeroCalendarAction(state.salatStatus, CalendarKind.Salat, textScale) {
                    onRetryCalendar(CalendarKind.Salat)
                }

                state.locationName?.let { locationName ->
                    Text(
                        text = locationName,
                        style = textScale.scaled(typography.bodySmall.withHalo(lc.halo)),
                        color = c.onBackground.copy(alpha = 0.88f),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .reservePopulatedHeight(hasPrayerTimes, textScale),
            ) {
                if (hasPrayerTimes) {
                    Spacer(Modifier.height(24.dp))

                    val currentIdx = state.prayerTimes.indexOfFirst {
                        it.first == state.currentWindow
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glass(RoundedCornerShape(20.dp)),
                    ) {
                        Row(modifier = Modifier.padding(6.dp)) {
                            state.prayerTimes.forEachIndexed { index, (name, time) ->
                                val rowState = when {
                                    index == currentIdx -> PrayerRowState.Current
                                    index < currentIdx -> PrayerRowState.Started
                                    else -> PrayerRowState.Upcoming
                                }

                                PrayerTimeItem(
                                    name = prayerName(name),
                                    time = time,
                                    rowState = rowState,
                                    textScale = textScale,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}