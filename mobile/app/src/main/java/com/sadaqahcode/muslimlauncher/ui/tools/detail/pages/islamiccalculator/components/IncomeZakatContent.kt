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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatPeriod
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
internal fun IncomeZakatContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.incomeZakatForm

    val currency = state.currency

    val currencyCode = currency?.currencyCode

    val hasCurrency = currency != null

    val enabled =
        hasCurrency && !state.isPreferencesLoading

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        IncomeZakatResultContent(
            result = state.incomeZakatResult,
            hasCurrency = hasCurrency,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Calculation settings
        // ──────────────────────────────────────

        CalculatorSection(
            title = incomeZakatSettingsLabel(language),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = incomeZakatPeriodLabel(language),
                options = IncomeZakatPeriod
                    .values()
                    .toList(),
                selected = form.period,
                optionLabel = {
                    it.incomeZakatPeriodLabel(language)
                },
                onSelect = { period ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            period = period,
                        ),
                    )
                },
                colors = colors,
            )

            if (
                form.period == IncomeZakatPeriod.MONTHLY
            ) {

                Text(
                    text = incomeZakatMonthlyDescription(
                        language,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // ──────────────────────────────────────
        // Income
        // ──────────────────────────────────────

        CalculatorSection(
            title = incomeZakatIncomeLabel(language),
            description = incomeZakatMethodDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.regularIncome,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            regularIncome = value,
                        ),
                    )
                },
                label = incomeZakatRegularIncomeLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
            )

            CalculatorAmountField(
                value = form.additionalIncome,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            additionalIncome = value,
                        ),
                    )
                },
                label = incomeZakatAdditionalIncomeLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.deductibleExpenses,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            deductibleExpenses = value,
                        ),
                    )
                },
                label = incomeZakatDeductionsLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
                supportingText =
                    incomeZakatDeductionsDescription(
                        language,
                    ),
            )
        }

        // ──────────────────────────────────────
        // Nisab
        // ──────────────────────────────────────

        CalculatorSection(
            title = incomeZakatNisabLabel(language),
            description = incomeZakatNisabDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.annualNisab,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            annualNisab = value,
                        ),
                    )
                },
                label = incomeZakatAnnualNisabLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                supportingText = incomeZakatNisabInputHint(
                    language,
                ),
            )
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.INCOME_ZAKAT,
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
private fun IncomeZakatResultContent(
    result: CalculationResult<IncomeZakatResult>?,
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

                    incomeZakatCurrencyRequiredLabel(
                        language,
                    )
                },
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            IncomeZakatCalculatedCard(
                result = result.value,
                title = incomeZakatAnnualResultLabel(
                    language,
                ),
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            val value = result.value

            val belowNisab =
                value.annualNetIncome < value.annualNisab

            IncomeZakatCalculatedCard(
                result = value,
                title = incomeZakatMonthlyResultLabel(
                    language,
                ),
                description = if (belowNisab) {

                    incomeZakatProjectedBelowNisabLabel(
                        language,
                    )

                } else {

                    incomeZakatMonthlyEstimateLabel(
                        language,
                    )
                },
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.NotDue -> {

            val details = result.details

            if (details != null) {

                IncomeZakatCalculatedCard(
                    result = details,
                    title = incomeZakatNotDueLabel(
                        language,
                    ),
                    description =
                        incomeZakatNotDueDescription(
                            language,
                        ),
                    language = language,
                    colors = colors,
                )

            } else {

                CalculatorResultCard(
                    title = incomeZakatNotDueLabel(
                        language,
                    ),
                    value = null,
                    description =
                        incomeZakatNotDueDescription(
                            language,
                        ),
                    colors = colors,
                )
            }
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = result.reason
                    .incomeZakatErrorLabel(language),
                colors = colors,
                isError = true,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description =
                    calculatorUndeterminedLabel(language),
                colors = colors,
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
private fun IncomeZakatCalculatedCard(
    result: IncomeZakatResult,
    title: String,
    language: String,
    colors: ColorScheme,
    description: String? = null,
) {
    val currency = result.currency

    val monthly =
        result.period == IncomeZakatPeriod.MONTHLY

    val breakdown = buildList {

        add(
            incomeZakatTotalIncomeLabel(language) to
                    formatCalculatorMoney(
                        amount = result.totalIncome,
                        currency = currency,
                        language = language,
                    ),
        )

        add(
            incomeZakatDeductionsLabel(language) to
                    formatCalculatorMoney(
                        amount = result.deductibleExpenses,
                        currency = currency,
                        language = language,
                    ),
        )

        add(
            incomeZakatNetIncomeLabel(language) to
                    formatCalculatorMoney(
                        amount = result.netIncome,
                        currency = currency,
                        language = language,
                    ),
        )

        if (monthly) {

            add(
                incomeZakatProjectedIncomeLabel(language) to
                        formatCalculatorMoney(
                            amount = result.annualNetIncome,
                            currency = currency,
                            language = language,
                        ),
            )
        }

        add(
            incomeZakatAnnualNisabLabel(language) to
                    formatCalculatorMoney(
                        amount = result.annualNisab,
                        currency = currency,
                        language = language,
                    ),
        )

        add(
            incomeZakatRateLabel(language) to
                    formatCalculatorPercent(
                        rate = result.zakatRate,
                        language = language,
                    ),
        )

        if (monthly) {

            add(
                incomeZakatProjectedZakatLabel(language) to
                        formatCalculatorMoney(
                            amount = result.annualZakatAmount,
                            currency = currency,
                            language = language,
                        ),
            )
        }
    }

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
// Label formatting
// ──────────────────────────────────────────────

private fun String.withCurrencyCode(
    currencyCode: String?,
): String =
    if (currencyCode.isNullOrBlank()) {
        this
    } else {
        "$this ($currencyCode)"
    }

// ──────────────────────────────────────────────
// Settings labels
// ──────────────────────────────────────────────

@Composable
private fun incomeZakatSettingsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_calculation_settings)

@Composable
private fun incomeZakatPeriodLabel(
    language: String,
): String =
    stringResource(R.string.calculator_income_period)

@Composable
private fun IncomeZakatPeriod.incomeZakatPeriodLabel(
    language: String,
): String =
    when (this) {

        IncomeZakatPeriod.MONTHLY ->
            stringResource(R.string.calculator_monthly)

        IncomeZakatPeriod.ANNUAL ->
            stringResource(R.string.calculator_annual)
    }

@Composable
private fun incomeZakatMonthlyDescription(
    language: String,
): String =
    stringResource(R.string.calculator_monthly_estimates_assume_the_same_income)

// ──────────────────────────────────────────────
// Income labels
// ──────────────────────────────────────────────

@Composable
private fun incomeZakatIncomeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_income)

@Composable
private fun incomeZakatRegularIncomeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_regular_income)

@Composable
private fun incomeZakatAdditionalIncomeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_additional_income)

@Composable
private fun incomeZakatDeductionsLabel(
    language: String,
): String =
    stringResource(R.string.calculator_deductions)

@Composable
private fun incomeZakatDeductionsDescription(
    language: String,
): String =
    stringResource(R.string.calculator_include_only_deductions_permitted_by_the)

@Composable
private fun incomeZakatMethodDescription(
    language: String,
): String =
    stringResource(R.string.calculator_this_calculator_uses_the_annual_net)

// ──────────────────────────────────────────────
// Nisab labels
// ──────────────────────────────────────────────

@Composable
private fun incomeZakatNisabLabel(
    language: String,
): String =
    stringResource(R.string.calculator_nisab)

@Composable
private fun incomeZakatAnnualNisabLabel(
    language: String,
): String =
    stringResource(R.string.calculator_annual_nisab)

@Composable
private fun incomeZakatNisabDescription(
    language: String,
): String =
    stringResource(R.string.calculator_nisab_is_the_minimum_income_threshold)

@Composable
private fun incomeZakatNisabInputHint(
    language: String,
): String =
    stringResource(R.string.calculator_use_the_annual_nisab_set_by)
// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

@Composable
private fun incomeZakatAnnualResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_annual_zakat)

@Composable
private fun incomeZakatMonthlyResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_estimated_monthly_zakat)

@Composable
private fun incomeZakatMonthlyEstimateLabel(
    language: String,
): String =
    stringResource(R.string.calculator_based_on_projected_annual_income_not)

@Composable
private fun incomeZakatProjectedBelowNisabLabel(
    language: String,
): String =
    stringResource(R.string.calculator_projected_annual_income_is_below_the)

@Composable
private fun incomeZakatNotDueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakat_not_due)

@Composable
private fun incomeZakatNotDueDescription(
    language: String,
): String =
    stringResource(R.string.calculator_annual_net_income_is_below_the)

// ──────────────────────────────────────────────
// Breakdown labels
// ──────────────────────────────────────────────

@Composable
private fun incomeZakatTotalIncomeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_total_income)

@Composable
private fun incomeZakatNetIncomeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_net_income)

@Composable
private fun incomeZakatProjectedIncomeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_projected_annual_income)

@Composable
private fun incomeZakatRateLabel(
    language: String,
): String =
    stringResource(R.string.calculator_zakat_rate)

@Composable
private fun incomeZakatProjectedZakatLabel(
    language: String,
): String =
    stringResource(R.string.calculator_estimated_annual_zakat)

// ──────────────────────────────────────────────
// Validation labels
// ──────────────────────────────────────────────

@Composable
private fun incomeZakatCurrencyRequiredLabel(
    language: String,
): String =
    stringResource(R.string.calculator_choose_a_currency_to_begin)

@Composable
private fun CalculationReason.incomeZakatErrorLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.INVALID_NISAB ->
            stringResource(R.string.calculator_nisab_must_be_greater_than_zero)

        CalculationReason.INVALID_AMOUNT ->
            stringResource(R.string.calculator_income_and_deductions_cannot_be_negative)

        else ->
            stringResource(R.string.calculator_check_the_calculation_parameters)
    }