package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.HeroPrayer
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHighlightDuration
import com.sadaqahcode.muslimlauncher.ui.home.components.prayerName

internal fun LazyListScope.prayerHighlightSettings(
    durations: Map<HeroPrayer, PrayerHighlightDuration>,
    onChange: (HeroPrayer, PrayerHighlightDuration) -> Unit,
) {
    item(key = "prayer-highlight-durations") {
        val resources = LocalResources.current
        SettingsGroup(title = stringResource(R.string.prayer_hero_settings)) {
            HeroPrayer.entries.forEachIndexed { index, prayer ->
                if (index > 0) RowDivider()
                ChoiceRow(
                    title = prayerName(prayer.key),
                    hint = null,
                    options = PrayerHighlightDuration.entries,
                    selected = durations[prayer] ?: prayer.defaultHighlightDuration,
                    label = { resources.getString(R.string.prayer_highlight_minutes, it.minutes) },
                    onSelect = { onChange(prayer, it) },
                    compact = true,
                )
            }
        }
    }
}
