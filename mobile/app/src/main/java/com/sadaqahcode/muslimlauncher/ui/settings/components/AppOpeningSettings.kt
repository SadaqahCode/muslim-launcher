package com.sadaqahcode.muslimlauncher.ui.settings.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDayPart
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningMessageStyle
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicies
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicy
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.components.localizedLabel
import com.sadaqahcode.muslimlauncher.ui.home.openingMessagesRes
import java.time.LocalTime

internal fun LazyListScope.appOpeningSettings(
    policies: AppOpeningPolicies,
    settings: UserSettings,
    onChange: (AppCategory, AppOpeningPolicy) -> Unit,
    onChangeDayPart: (AppOpeningDayPart, LocalTime) -> Unit,
    onChangeMessageStyle: (AppOpeningMessageStyle) -> Unit,
    onResetDayParts: () -> Unit,
    onReset: () -> Unit,
    onOpenCategories: () -> Unit,
) {
    item(key = "opening-policies") {
        val resources = LocalResources.current
        SettingsGroup(title = stringResource(R.string.app_opening_policy_heading)) {
            AppCategory.entries.forEachIndexed { index, category ->
                if (index > 0) RowDivider()
                if (category.isLowFriction) {
                    ChoiceRow(
                        title = category.localizedLabel(),
                        hint = null,
                        options = AppOpeningPolicy.entries,
                        selected = policies.resolve(category),
                        label = {
                            resources.getString(
                                when (it) {
                                    AppOpeningPolicy.Direct -> R.string.app_opening_direct
                                    AppOpeningPolicy.Confirm -> R.string.app_opening_confirm
                                },
                            )
                        },
                        onSelect = { onChange(category, it) },
                        compact = true,
                    )
                } else {
                    RowText(
                        title = category.localizedLabel(),
                        hint = stringResource(R.string.app_opening_always_confirm),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    )
                }
            }

            RowDivider()
            TextButton(
                onClick = onReset,
                enabled = policies != AppOpeningPolicies(),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(stringResource(R.string.app_opening_reset))
            }
        }
    }

    item(key = "opening-details") {
        Text(
            text = stringResource(R.string.app_opening_policy_details),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }

    item(key = "opening-message-style") {
        val resources = LocalResources.current
        val locale = resources.configuration.locales[0]
        val night = stringResource(R.string.app_opening_night)
        SettingsGroup(title = stringResource(R.string.app_opening_message_style)) {
            ChoiceRow(
                title = stringResource(R.string.app_opening_message_style_preferred),
                hint = stringResource(R.string.app_opening_message_style_mix_hint),
                options = AppOpeningMessageStyle.entries,
                selected = settings.appOpeningMessageStyle,
                label = { style ->
                    resources.getString(
                        when (style) {
                            AppOpeningMessageStyle.Brief -> R.string.app_opening_message_style_brief
                            AppOpeningMessageStyle.Islamic -> R.string.app_opening_message_style_islamic
                            AppOpeningMessageStyle.Casual -> R.string.app_opening_message_style_casual
                        },
                    )
                },
                optionDescription = { style ->
                    val template = resources.getStringArray(AppCategory.DUNYA_OPTIONAL.openingMessagesRes(style)).first()
                    String.format(locale, template, night)
                },
                onSelect = onChangeMessageStyle,
            )
        }
    }

    item(key = "opening-day-periods") {
        AppOpeningDayPeriodSettings(settings, onChangeDayPart, onResetDayParts)
    }

    item(key = "opening-categories") {
        SettingsGroup(title = stringResource(R.string.app_categories_title)) {
            SettingsNavigationRow(
                icon = Icons.Outlined.Apps,
                title = stringResource(R.string.app_categories_manage),
                description = stringResource(R.string.app_categories_description),
                summary = null,
                onClick = onOpenCategories,
            )
        }
    }
}
