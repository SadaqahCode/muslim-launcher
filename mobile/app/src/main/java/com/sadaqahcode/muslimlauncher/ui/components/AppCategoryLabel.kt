package com.sadaqahcode.muslimlauncher.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory

@Composable
internal fun AppCategory.localizedLabel(compact: Boolean = false): String = stringResource(
    when (this) {
        AppCategory.DEEN -> R.string.app_opening_category_deen
        AppCategory.DUNYA_NECESSARY -> if (compact) R.string.app_category_necessary_short
            else R.string.app_opening_category_necessary
        AppCategory.DUNYA_OPTIONAL -> if (compact) R.string.app_category_optional_short
            else R.string.app_opening_category_optional
        AppCategory.FITNAH_RISK -> R.string.app_opening_category_fitnah
    },
)

@Composable
internal fun AppCategory.localizedDrawerLabel(compact: Boolean = false): String =
    if (this == AppCategory.DEEN) stringResource(R.string.app_category_deen_drawer)
    else localizedLabel(compact)

@Composable
internal fun AppCategory.localizedDescription(): String = stringResource(
    when (this) {
        AppCategory.DEEN -> R.string.app_category_deen_description
        AppCategory.DUNYA_NECESSARY -> R.string.app_category_necessary_description
        AppCategory.DUNYA_OPTIONAL -> R.string.app_category_optional_description
        AppCategory.FITNAH_RISK -> R.string.app_category_fitnah_description
    },
)
