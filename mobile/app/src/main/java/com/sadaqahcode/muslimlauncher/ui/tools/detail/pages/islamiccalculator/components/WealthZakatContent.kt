package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationReason
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatResult
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
internal fun WealthZakatContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.wealthZakatForm

    val currency = state.currency

    val currencyCode = currency?.currencyCode

    val selectedBasis =
        form.nisabBasis
            ?: state.preferences.preferredNisabBasis

    val enabled =
        currency != null &&
                !state.isPreferencesLoading

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        WealthZakatResultContent(
            result = state.wealthZakatResult,
            hasCurrency = currency != null,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Zakatable assets
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatAssetsLabel(language),
            description = wealthZakatAssetsDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.cash,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            cash = value,
                        ),
                    )
                },
                label = wealthZakatCashLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.savings,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            savings = value,
                        ),
                    )
                },
                label = wealthZakatSavingsLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.goldValue,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            goldValue = value,
                        ),
                    )
                },
                label = wealthZakatGoldValueLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.silverValue,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            silverValue = value,
                        ),
                    )
                },
                label = wealthZakatSilverValueLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            Text(
                text = wealthZakatMetalsDescription(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        // ──────────────────────────────────────
        // Deductible liabilities
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatDeductionsLabel(language),
            description =
                wealthZakatDeductionsDescription(
                    language,
                ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.deductibleLiabilities,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            deductibleLiabilities = value,
                        ),
                    )
                },
                label = wealthZakatLiabilitiesLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )
        }

        // ──────────────────────────────────────
        // Nisab and haul
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatConditionsLabel(language),
            description = wealthZakatMethodDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = wealthZakatNisabBasisLabel(
                    language,
                ),
                options = NisabBasis
                    .values()
                    .toList(),

                selected = selectedBasis,

                optionLabel = {
                    it.wealthZakatNisabBasisLabel(
                        language,
                    )
                },

                onSelect = { basis ->

                    if (basis != selectedBasis) {

                        actions.onWealthZakatFormChange(
                            form.copy(
                                nisabBasis = basis,
                                nisabAmount = "",
                            ),
                        )

                        // Save only the preferred basis.
                        // The entered nisab amount is session-only.
                        actions.onNisabBasisChange(basis)
                    }
                },

                colors = colors,
                enabled = !state.isPreferencesLoading,
            )

            CalculatorAmountField(
                value = form.nisabAmount,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            nisabBasis = selectedBasis,
                            nisabAmount = value,
                        ),
                    )
                },
                label = wealthZakatNisabAmountLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled &&
                        selectedBasis != null,
                supportingText =
                    wealthZakatNisabDescription(
                        language,
                    ),
            )

            CalculatorOptionSelector(
                title = wealthZakatHaulLabel(language),
                options = listOf(
                    ConditionStatus.MET,
                    ConditionStatus.NOT_MET,
                    ConditionStatus.UNKNOWN,
                ),
                selected = form.haulStatus,
                optionLabel = {
                    it.wealthZakatConditionLabel(
                        language,
                    )
                },
                onSelect = { status ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            haulStatus = status,
                        ),
                    )
                },
                colors = colors,
            )

            Text(
                text = wealthZakatHaulDescription(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.WEALTH_ZAKAT,
                )
            },
            colors = ButtonDefaults.textButtonColors(
                contentColor = lcColors.onSurface,
            ),
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(
                text = calculatorResetLabel(language),
            )
        }
    }
}

// ──────────────────────────────────────────────
// Result states
// ──────────────────────────────────────────────

@Composable
private fun WealthZakatResultContent(
    result: CalculationResult<WealthZakatResult>?,
    hasCurrency: Boolean,
    language: String,
    colors: ColorScheme,
) {
    when (result) {

        null -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = if (hasCurrency) {
                    calculatorIncompleteLabel(language)
                } else {
                    wealthZakatCurrencyRequiredLabel(
                        language,
                    )
                },
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            WealthZakatCalculatedCard(
                result = result.value,
                title = wealthZakatResultLabel(language),
                description =
                    wealthZakatCalculatedDescription(
                        language,
                    ),
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            WealthZakatCalculatedCard(
                result = result.value,
                title = wealthZakatEstimatedLabel(
                    language,
                ),
                description =
                    wealthZakatEstimatedDescription(
                        language,
                    ),
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.NotDue -> {

            val description = result.reason
                .wealthZakatReasonLabel(language)

            val details = result.details

            if (details != null) {

                WealthZakatCalculatedCard(
                    result = details,
                    title = wealthZakatNotDueLabel(
                        language,
                    ),
                    description = description,
                    language = language,
                    colors = colors,
                )

            } else {

                CalculatorResultCard(
                    title = wealthZakatNotDueLabel(
                        language,
                    ),
                    value = null,
                    description = description,
                    colors = colors,
                )
            }
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = result.reason
                    .wealthZakatReasonLabel(language),
                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = result.reason
                    .wealthZakatReasonLabel(language),
                colors = colors,
                isError = true,
            )
        }

        is CalculationResult.Unsupported -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description =
                    calculatorUnsupportedLabel(language),
                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Calculated result
// ──────────────────────────────────────────────

@Composable
private fun WealthZakatCalculatedCard(
    result: WealthZakatResult,
    title: String,
    language: String,
    colors: ColorScheme,
    description: String? = null,
) {
    val currency = result.currency

    val breakdown = listOf(

        wealthZakatTotalAssetsLabel(language) to
                formatCalculatorMoney(
                    amount = result.totalAssets,
                    currency = currency,
                    language = language,
                ),

        wealthZakatLiabilitiesLabel(language) to
                formatCalculatorMoney(
                    amount = result.deductibleLiabilities,
                    currency = currency,
                    language = language,
                ),

        wealthZakatNetAssetsLabel(language) to
                formatCalculatorMoney(
                    amount = result.netAssets,
                    currency = currency,
                    language = language,
                ),

        wealthZakatNisabBasisLabel(language) to
                result.nisabBasis
                    .wealthZakatNisabBasisLabel(language),

        wealthZakatNisabAmountLabel(language) to
                formatCalculatorMoney(
                    amount = result.nisabAmount,
                    currency = currency,
                    language = language,
                ),

        wealthZakatRateLabel(language) to
                formatCalculatorPercent(
                    rate = result.zakatRate,
                    language = language,
                ),
    )

    CalculatorResultCard(
        title = title,
        value = formatCalculatorMoney(
            amount = result.zakatAmount,
            currency = currency,
            language = language,
        ),
        description = description,
        breakdownTitle =
            calculatorBreakdownLabel(language),
        breakdown = breakdown,
        colors = colors,
    )
}

// ──────────────────────────────────────────────
// Currency label formatting
// ──────────────────────────────────────────────

private fun String.withWealthCurrency(
    currencyCode: String?,
): String =
    if (currencyCode.isNullOrBlank()) {
        this
    } else {
        "$this ($currencyCode)"
    }

// ──────────────────────────────────────────────
// Settings
// ──────────────────────────────────────────────

@Composable
private fun wealthZakatCurrencyRequiredLabel(
    language: String,
): String =
    stringResource(R.string.calculator_choose_a_currency_to_begin)

// ──────────────────────────────────────────────
// Assets
// ──────────────────────────────────────────────

@Composable
private fun wealthZakatAssetsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakatable_assets)

@Composable
private fun wealthZakatAssetsDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_eligible_assets_without_counting_any)

@Composable
private fun wealthZakatCashLabel(
    language: String,
): String =
    stringResource(R.string.calculator_cash)

@Composable
private fun wealthZakatSavingsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_savings)

@Composable
private fun wealthZakatGoldValueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_gold_value)

@Composable
private fun wealthZakatSilverValueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_silver_value)

@Composable
private fun wealthZakatMetalsDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_the_monetary_value_of_eligible)

// ──────────────────────────────────────────────
// Deductions
// ──────────────────────────────────────────────

@Composable
private fun wealthZakatDeductionsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_deductions)

@Composable
private fun wealthZakatLiabilitiesLabel(
    language: String,
): String =
    stringResource(R.string.calculator_deductible_liabilities)

@Composable
private fun wealthZakatDeductionsDescription(
    language: String,
): String =
    stringResource(R.string.calculator_include_only_liabilities_that_may_be)

// ──────────────────────────────────────────────
// Nisab and haul
// ──────────────────────────────────────────────

@Composable
private fun wealthZakatConditionsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_nisab_and_haul)

@Composable
private fun wealthZakatMethodDescription(
    language: String,
): String =
    stringResource(R.string.calculator_this_calculator_combines_eligible_assets_and)

@Composable
private fun wealthZakatNisabBasisLabel(
    language: String,
): String =
    stringResource(R.string.calculator_nisab_basis)

@Composable
private fun NisabBasis.wealthZakatNisabBasisLabel(
    language: String,
): String =
    when (this) {

        NisabBasis.GOLD ->
            stringResource(R.string.calculator_gold)

        NisabBasis.SILVER ->
            stringResource(R.string.calculator_silver)
    }

@Composable
private fun wealthZakatNisabAmountLabel(
    language: String,
): String =
    stringResource(R.string.calculator_nisab_amount)

@Composable
private fun wealthZakatNisabDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_the_applicable_nisab_value_in)

@Composable
private fun wealthZakatHaulLabel(
    language: String,
): String =
    stringResource(R.string.calculator_has_the_required_haul_been_completed)

@Composable
private fun wealthZakatHaulDescription(
    language: String,
): String =
    stringResource(R.string.calculator_haul_refers_to_the_required_lunar)

@Composable
private fun ConditionStatus.wealthZakatConditionLabel(
    language: String,
): String =
    when (this) {

        ConditionStatus.MET ->
            stringResource(R.string.calculator_yes)

        ConditionStatus.NOT_MET ->
            stringResource(R.string.calculator_no)

        ConditionStatus.UNKNOWN ->
            stringResource(R.string.calculator_not_sure)
    }

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

@Composable
private fun wealthZakatResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakat_amount)

@Composable
private fun wealthZakatCalculatedDescription(
    language: String,
): String =
    stringResource(R.string.calculator_based_on_the_entered_assets_nisab)

@Composable
private fun wealthZakatEstimatedLabel(
    language: String,
): String =
    stringResource(R.string.calculator_estimated_zakat)

@Composable
private fun wealthZakatEstimatedDescription(
    language: String,
): String =
    stringResource(R.string.calculator_an_estimate_not_a_confirmed_obligation)

@Composable
private fun wealthZakatNotDueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakat_not_due)

// ──────────────────────────────────────────────
// Breakdown labels
// ──────────────────────────────────────────────

@Composable
private fun wealthZakatTotalAssetsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_total_assets)

@Composable
private fun wealthZakatNetAssetsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_net_assets)

@Composable
private fun wealthZakatRateLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakat_rate)

// ──────────────────────────────────────────────
// Calculation reasons
// ──────────────────────────────────────────────

@Composable
private fun CalculationReason.wealthZakatReasonLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.BELOW_NISAB ->
            stringResource(R.string.calculator_net_assets_are_below_the_entered)

        CalculationReason.HAUL_NOT_MET ->
            stringResource(R.string.calculator_the_required_haul_has_not_been)

        CalculationReason.ELIGIBILITY_UNKNOWN ->
            stringResource(R.string.calculator_confirm_the_haul_before_determining_whether)

        CalculationReason.INVALID_NISAB ->
            stringResource(R.string.calculator_nisab_must_be_greater_than_zero)

        CalculationReason.INVALID_AMOUNT ->
            stringResource(R.string.calculator_assets_and_liabilities_cannot_be_negative)

        else ->
            stringResource(R.string.calculator_check_the_calculation_parameters)
    }