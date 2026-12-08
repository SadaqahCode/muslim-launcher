package com.sadaqahcode.muslimlauncher.ui.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import com.sadaqahcode.muslimlauncher.ui.components.localizedLabel
import com.sadaqahcode.muslimlauncher.ui.home.AppOpeningConfirmation
import com.sadaqahcode.muslimlauncher.ui.home.AppOpeningDayPart
import com.sadaqahcode.muslimlauncher.ui.home.AppOpeningPrayerContext
import kotlinx.coroutines.delay

@Composable
internal fun AppOpeningConfirmationDialog(
    request: AppOpeningConfirmation,
    textScale: AppTextSize,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
) {
    val app = request.app
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val appearance = remember(request) { Animatable(0f) }
    var canOpen by remember(request) { mutableStateOf(false) }
    val buttonState = stringResource(
        if (canOpen) R.string.app_opening_ready else R.string.app_opening_wait,
    )

    ScrimDialog(onDismiss = onDismiss, maxWidth = 440.dp) {
        LaunchedEffect(request) {
            appearance.animateTo(1f, animationSpec = tween(durationMillis = 180))
            delay(request.openDelayMillis)
            canOpen = true
        }

        Surface(
            modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = appearance.value },
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surface,
            contentColor = colors.onSurface,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(app.icon, contentDescription = null, modifier = Modifier.size(44.dp))
                        Column {
                            Text(app.label, style = textScale.scaled(typography.titleLarge))
                            Text(
                                app.category.localizedLabel(),
                                style = textScale.scaled(typography.labelMedium),
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Text(
                        text = appOpeningMessage(request),
                        style = textScale.scaled(typography.titleMedium),
                    )

                    request.prayer?.let { prayer ->
                        Text(
                            text = prayerContextText(prayer),
                            style = textScale.scaled(typography.bodySmall),
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_opening_cancel),
                            style = textScale.scaled(typography.labelLarge),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Button(
                        enabled = canOpen,
                        onClick = onOpen,
                        modifier = Modifier.weight(1f).semantics {
                            stateDescription = buttonState
                            liveRegion = LiveRegionMode.Polite
                        },
                    ) {
                        Text(
                            text = stringResource(R.string.app_opening_open),
                            style = textScale.scaled(typography.labelLarge),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun appOpeningMessage(request: AppOpeningConfirmation): String {
    val messages = stringArrayResource(
        when (request.app.category) {
            AppCategory.DEEN -> R.array.app_opening_messages_deen
            AppCategory.DUNYA_NECESSARY -> R.array.app_opening_messages_necessary
            AppCategory.DUNYA_OPTIONAL -> R.array.app_opening_messages_optional
            AppCategory.FITNAH_RISK -> R.array.app_opening_messages_fitnah
        },
    )
    val dayPart = stringResource(
        when (request.dayPart) {
            AppOpeningDayPart.EarlyHours -> R.string.app_opening_early_hours
            AppOpeningDayPart.Morning -> R.string.app_opening_morning
            AppOpeningDayPart.Midday -> R.string.app_opening_midday
            AppOpeningDayPart.LateAfternoon -> R.string.app_opening_late_afternoon
            AppOpeningDayPart.Night -> R.string.app_opening_night
        },
    )
    val locale = LocalResources.current.configuration.locales[0]
    return String.format(locale, messages[request.messageVariant], dayPart)
}

@Composable
private fun prayerContextText(prayer: AppOpeningPrayerContext): String {
    val name = prayerName(prayer.prayer)
    val minutes = prayer.minutesUntilStart
    return when {
        minutes > 0 -> stringResource(R.string.app_opening_prayer_before, name, formatPrayerDuration(minutes))
        minutes < 0 -> stringResource(R.string.app_opening_prayer_after, name, formatPrayerDuration(-minutes))
        else -> stringResource(R.string.app_opening_prayer_now, name)
    }
}
