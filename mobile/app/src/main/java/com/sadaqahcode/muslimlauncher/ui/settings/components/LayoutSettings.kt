package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.ClockFormat
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout
import com.sadaqahcode.muslimlauncher.domain.model.PrayerCountdownInterval
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHeroDisplay
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.settings.SettingsViewModel

internal fun LazyListScope.layoutSettings(
    s: UserSettings,
    viewModel: SettingsViewModel,
    onOpenPrayerHighlight: () -> Unit,
) {
    item(key = "widget-page") {
        SettingsGroup(title = stringResource(R.string.settings_home_screen)) {
            SwitchRow(
                title = stringResource(R.string.settings_widget_page_title),
                subtitle = stringResource(R.string.settings_widget_page_hint),
                checked = s.widgetPageEnabled,
                onCheckedChange = viewModel::setWidgetPageEnabled,
            )
        }
    }

    item(key = "prayer-hero") {
        val resources = LocalResources.current
        SettingsGroup(title = stringResource(R.string.prayer_hero_settings)) {
            ChoiceRow(
                title = stringResource(R.string.clock_format_title),
                hint = stringResource(R.string.clock_format_hint),
                options = ClockFormat.entries,
                selected = s.clockFormat,
                label = {
                    resources.getString(
                        when (it) {
                            ClockFormat.TwentyFourHour -> R.string.clock_format_24_hour
                            ClockFormat.TwelveHour -> R.string.clock_format_12_hour
                        },
                    )
                },
                onSelect = viewModel::setClockFormat,
                compact = true,
            )

            RowDivider()

            ChoiceRow(
                title = stringResource(R.string.prayer_countdown_interval),
                hint = stringResource(R.string.prayer_countdown_interval_hint),
                options = PrayerCountdownInterval.entries,
                selected = s.prayerCountdownInterval,
                label = {
                    resources.getQuantityString(
                        R.plurals.prayer_countdown_every_minutes,
                        it.minutes,
                        it.minutes,
                    )
                },
                onSelect = { viewModel.setPrayerCountdownInterval(it) },
                compact = true,
            )

            RowDivider()

            ChoiceRow(
                title = stringResource(R.string.prayer_hero_display),
                hint = stringResource(R.string.prayer_hero_display_hint),
                options = PrayerHeroDisplay.entries,
                selected = s.prayerHeroDisplay,
                label = {
                    resources.getString(
                        when (it) {
                            PrayerHeroDisplay.Clean -> R.string.prayer_hero_clean
                            PrayerHeroDisplay.Detailed -> R.string.prayer_hero_detailed
                        },
                    )
                },
                onSelect = { viewModel.setPrayerHeroDisplay(it) },
                compact = true,
            )

            RowDivider()

            SettingsNavigationRow(
                icon = Icons.Outlined.Schedule,
                title = stringResource(R.string.prayer_highlight_title),
                description = stringResource(R.string.prayer_highlight_description),
                onClick = onOpenPrayerHighlight,
            )
        }
    }

    item(key = "drawer-preview") {

        SettingsGroup(
            title = "Layout illustration",
        ) {

            DrawerLayoutPreview(
                layout = s.drawerLayout,
            )
        }
    }

    item(key = "drawer-layout") {

        SettingsGroup(
            title = "App drawer",
        ) {

            ChoiceRow(
                title = "Drawer layout",
                hint =
                    "Changes how your installed apps are arranged in the app drawer.",
                options = DrawerLayout.entries,
                selected = s.drawerLayout,
                label = {
                    it.settingsLabel()
                },
                optionDescription = {
                    when (it) {

                        DrawerLayout.List ->
                            "Display apps in a vertical list."

                        DrawerLayout.Grid ->
                            "Arrange apps in rows and columns."

                        DrawerLayout.HorizontalScroll ->
                            "Browse apps horizontally."
                    }
                },
                onSelect =
                    viewModel::setDrawerLayout,
            )
        }
    }

    item(key = "screen-spacing") {

        SettingsGroup(
            title = "Screen spacing",
        ) {

            SwitchRow(
                title = "Extra top spacing",
                subtitle =
                    "Adds more space above content on supported screens.",
                checked =
                    s.paddingTopEnabled,
                onCheckedChange =
                    viewModel::setPaddingTopEnabled,
            )
        }
    }
}
