package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.ui.calendar.localizedLabel
import com.sadaqahcode.muslimlauncher.ui.home.HeroCalendarStatus
import com.sadaqahcode.muslimlauncher.ui.home.PrayerHeroState
import com.sadaqahcode.muslimlauncher.ui.home.components.formatPrayerDuration
import com.sadaqahcode.muslimlauncher.ui.home.components.prayerName
import com.sadaqahcode.muslimlauncher.ui.home.components.prayerStartTiming
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay

@Composable
internal fun IbadahHomeHeader(
    hero: PrayerHeroState,
    textScale: AppTextSize,
    clockFormat: ClockFormat,
    compact: Boolean,
    onOpenSalatSetup: () -> Unit,
    onRetrySalat: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val locale = LocalResources.current.configuration.locales[0]
    val timeFormat = remember(locale, clockFormat) { clockFormat.formatter(locale) }
    val clock by produceState(
        initialValue = timeFormat.format(Instant.now().atZone(ZoneId.systemDefault())),
        key1 = timeFormat,
    ) {
        while (true) {
            val now = System.currentTimeMillis()
            value = timeFormat.format(Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()))
            delay(60_000L - Math.floorMod(now, 60_000L))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = if (compact) 4.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(R.string.ibadah_mode_title),
            style = textScale.scaled(typography.labelLarge),
            color = colors.onSurfaceVariant,
        )
        Text(clock, style = textScale.scaled(if (compact) typography.headlineLarge else typography.displayLarge))
        hero.gregorianDate.takeIf { it.isNotBlank() }?.let { date ->
            Text(date, style = textScale.scaled(typography.bodyMedium), textAlign = TextAlign.Center)
        }
        IbadahPrayerSummary(hero, textScale, onOpenSalatSetup, onRetrySalat)
    }
}

@Composable
private fun IbadahPrayerSummary(
    hero: PrayerHeroState,
    textScale: AppTextSize,
    onOpenSalatSetup: () -> Unit,
    onRetrySalat: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val setupLabel = stringResource(R.string.prayer_hero_setup_salat)
    val recent = hero.recentlyStartedPrayer

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClickLabel = setupLabel, onClick = onOpenSalatSetup)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            val name = if (hero.salatStatus == HeroCalendarStatus.Ready) {
                prayerName(recent?.name ?: hero.nextPrayerName.orEmpty())
            } else {
                ""
            }
            val label = when (hero.salatStatus) {
                HeroCalendarStatus.NeedsSetup -> stringResource(R.string.prayer_hero_salat_setup_needed)
                HeroCalendarStatus.Loading -> stringResource(R.string.prayer_hero_salat_loading)
                HeroCalendarStatus.Unavailable -> stringResource(R.string.prayer_hero_salat_unavailable)
                HeroCalendarStatus.Ready -> {
                    if (recent != null) {
                        "$name · ${recent.time}"
                    } else {
                        stringResource(R.string.ibadah_mode_next_prayer, name, hero.nextPrayerTime)
                    }
                }
            }
            val prayerLabel = buildAnnotatedString {
                append(label)
                val start = label.indexOf(name)
                if (name.isNotEmpty() && start >= 0) {
                    addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, start + name.length)
                }
            }
            Text(
                prayerLabel,
                style = textScale.scaled(typography.bodyMedium),
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            val supporting = when (hero.salatStatus) {
                HeroCalendarStatus.NeedsSetup -> setupLabel
                HeroCalendarStatus.Ready -> if (recent != null) {
                    prayerStartTiming(recent.minutesElapsed)
                } else {
                    hero.minutesRemaining?.let { stringResource(R.string.calendar_time_remaining, formatPrayerDuration(it)) }
                }
                else -> null
            }
            if (supporting != null) {
                Text(supporting, style = textScale.scaled(typography.bodySmall), color = colors.primary, textAlign = TextAlign.Center)
            }
            hero.salatSource?.let { source ->
                Text(
                    source.localizedLabel(),
                    style = textScale.scaled(typography.bodySmall),
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (hero.salatStatus == HeroCalendarStatus.Unavailable) {
            TextButton(onClick = onRetrySalat) {
                Text(stringResource(R.string.location_setup_retry), style = textScale.scaled(typography.labelLarge))
            }
        }
    }
}
