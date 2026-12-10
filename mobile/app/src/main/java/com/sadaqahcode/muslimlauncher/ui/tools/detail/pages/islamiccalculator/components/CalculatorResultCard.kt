package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

// ──────────────────────────────────────────────
// Result card
// ──────────────────────────────────────────────

@Composable
internal fun CalculatorResultCard(
    title: String,
    value: String?,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    description: String? = null,
    breakdownTitle: String? = null,
    breakdown: List<Pair<String, String>> = emptyList(),
    isError: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(24.dp),
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )

        Text(
            text = value ?: "—",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = when {
                isError -> colors.error
                value == null -> colors.onSurfaceVariant
                else -> colors.primary
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (!description.isNullOrBlank()) {

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) {
                    colors.error
                } else {
                    colors.onSurfaceVariant
                },
            )
        }

        if (breakdown.isNotEmpty()) {

            HorizontalDivider(
                color = colors.outlineVariant.copy(
                    alpha = 0.5f,
                ),
            )

            if (!breakdownTitle.isNullOrBlank()) {

                Text(
                    text = breakdownTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp),
            ) {

                breakdown.forEach { (label, amount) ->

                    CalculatorBreakdownRow(
                        label = label,
                        value = amount,
                        colors = colors,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorBreakdownRow(
    label: String,
    value: String,
    colors: ColorScheme,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

// ──────────────────────────────────────────────
// Number formatting
// ──────────────────────────────────────────────

internal fun formatCalculatorNumber(
    amount: BigDecimal,
    language: String,
): String {

    val fractionDigits = amount
        .stripTrailingZeros()
        .scale()
        .coerceAtLeast(0)

    return NumberFormat.getNumberInstance(
        calculatorLocale(language),
    ).apply {

        isGroupingUsed = true

        minimumFractionDigits = 0

        maximumFractionDigits = fractionDigits

    }.format(amount)
}

internal fun formatCalculatorMoney(
    amount: BigDecimal,
    currency: Currency,
    language: String,
): String {

    val formatted = formatCalculatorNumber(
        amount = amount,
        language = language,
    )

    return "${currency.currencyCode} $formatted"
}

internal fun formatCalculatorPercent(
    rate: BigDecimal,
    language: String,
): String {

    val fractionDigits = rate
        .movePointRight(2)
        .stripTrailingZeros()
        .scale()
        .coerceAtLeast(0)

    return NumberFormat.getPercentInstance(
        calculatorLocale(language),
    ).apply {

        minimumFractionDigits = 0

        maximumFractionDigits = fractionDigits

    }.format(rate)
}

// ──────────────────────────────────────────────
// Shared labels
// ──────────────────────────────────────────────

@Composable
internal fun calculatorResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_calculation_result)

@Composable
internal fun calculatorBreakdownLabel(
    language: String,
): String =
    stringResource(R.string.calculator_calculation_breakdown)

@Composable
internal fun calculatorIncompleteLabel(
    language: String,
): String =
    stringResource(R.string.calculator_complete_the_required_information)

@Composable
internal fun calculatorUndeterminedLabel(
    language: String,
): String =
    stringResource(R.string.calculator_the_obligation_cannot_be_determined)

@Composable
internal fun calculatorUnsupportedLabel(
    language: String,
): String =
    stringResource(R.string.calculator_this_condition_is_not_supported_by)