package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorCategory
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.runtime.Composable

// ──────────────────────────────────────────────
// Categories
// ──────────────────────────────────────────────

@Composable
internal fun IslamicCalculatorCategory.calculatorLabel(
    language: String,
): String =
    when (this) {

        IslamicCalculatorCategory.ZAKAT ->
            stringResource(R.string.calculator_zakat)

        IslamicCalculatorCategory.RELIGIOUS_OBLIGATIONS ->
            stringResource(R.string.calculator_other_obligations)
    }

// ──────────────────────────────────────────────
// Calculator titles
// ──────────────────────────────────────────────

@Composable
internal fun IslamicCalculatorType.calculatorTitle(
    language: String,
): String =
    when (this) {

        IslamicCalculatorType.INCOME_ZAKAT ->
            stringResource(R.string.calculator_income_zakat)

        IslamicCalculatorType.WEALTH_ZAKAT ->
            stringResource(R.string.calculator_wealth_zakat)

        IslamicCalculatorType.FITR_ZAKAT ->
            stringResource(R.string.calculator_zakat_al_fitr)

        IslamicCalculatorType.FIDYA ->
            stringResource(R.string.calculator_fidya)

        IslamicCalculatorType.KAFFARAH ->
            stringResource(R.string.calculator_kaffarah)
    }

// ──────────────────────────────────────────────
// Calculator descriptions
// ──────────────────────────────────────────────

@Composable
internal fun IslamicCalculatorType.calculatorDescription(
    language: String,
): String =
    when (this) {

        IslamicCalculatorType.INCOME_ZAKAT ->
            stringResource(R.string.calculator_calculate_zakat_on_income)

        IslamicCalculatorType.WEALTH_ZAKAT ->
            stringResource(R.string.calculator_calculate_zakat_on_wealth)

        IslamicCalculatorType.FITR_ZAKAT ->
            stringResource(R.string.calculator_calculate_zakat_al_fitr)

        IslamicCalculatorType.FIDYA ->
            stringResource(R.string.calculator_calculate_fidya_for_eligible_missed_fasts)

        IslamicCalculatorType.KAFFARAH ->
            stringResource(R.string.calculator_calculate_kaffarah_for_supported_cases)
    }

// ──────────────────────────────────────────────
// Selection
// ──────────────────────────────────────────────

@Composable
internal fun calculatorChooseLabel(
    language: String,
): String =
    stringResource(R.string.calculator_choose_a_calculator)

// ──────────────────────────────────────────────
// Extended educational content
// ──────────────────────────────────────────────

@Composable
internal fun calculatorLearnMoreLabel(
    language: String,
): String =
    stringResource(R.string.calculator_learn_more)

@Composable
internal fun calculatorLearnMoreDescription(
    language: String,
): String =
    stringResource(R.string.calculator_types_conditions_and_islamic_rulings)

@Composable
internal fun calculatorExternalBrowserLabel(
    language: String,
): String =
    stringResource(R.string.calculator_opens_in_your_browser)

@Composable
internal fun calculatorOpenLinkErrorLabel(
    language: String,
): String =
    stringResource(R.string.calculator_unable_to_open_the_link)

// ──────────────────────────────────────────────
// Preferences
// ──────────────────────────────────────────────

@Composable
internal fun calculatorPreferencesReadErrorLabel(
    language: String,
): String =
    stringResource(R.string.calculator_unable_to_load_calculator_preferences)

@Composable
internal fun calculatorPreferencesWriteErrorLabel(
    language: String,
): String =
    stringResource(R.string.calculator_unable_to_save_calculator_preferences)

@Composable
internal fun calculatorRetryLabel(
    language: String,
): String =
    stringResource(R.string.calculator_retry)

@Composable
internal fun calculatorDismissLabel(
    language: String,
): String =
    stringResource(R.string.calculator_dismiss)

@Composable
internal fun calculatorResetLabel(
    language: String,
): String =
    stringResource(R.string.calculator_reset)