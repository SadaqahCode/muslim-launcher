package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.runtime.Composable
import java.util.Locale

internal fun isAsmaulHusnaArabicLocale(
    language: String,
): Boolean =
    language
        .trim()
        .replace('_', '-')
        .substringBefore('-')
        .lowercase(Locale.ROOT) == "ar"

@Composable
internal fun asmaulHusnaSearchLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_search_names)

@Composable
internal fun asmaulHusnaClearSearchLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_clear_search)

@Composable
internal fun asmaulHusnaCountLabel(
    count: Int,
    language: String,
): String =
    pluralStringResource(R.plurals.asmaul_husna_name_count, count, count)

@Composable
internal fun asmaulHusnaResultCountLabel(
    count: Int,
    total: Int,
    language: String,
): String =
    stringResource(R.string.asmaul_husna_search_count, count, total)

@Composable
internal fun asmaulHusnaEmptyLabel(
    searching: Boolean,
    language: String,
): String =
    if (searching) {
        stringResource(R.string.asmaul_husna_no_matching_names)
    } else {
        stringResource(R.string.asmaul_husna_no_names_available)
    }

@Composable
internal fun asmaulHusnaChooseLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_select_a_name)

@Composable
internal fun asmaulHusnaPreviousLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_previous_name)

@Composable
internal fun asmaulHusnaNextLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_next_name)

@Composable
internal fun asmaulHusnaScrollTopLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_scroll_to_top)

@Composable
internal fun asmaulHusnaDescriptionLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_explanation)

@Composable
internal fun asmaulHusnaReferencesLabel(
    language: String,
): String =
    stringResource(R.string.asmaul_husna_references)