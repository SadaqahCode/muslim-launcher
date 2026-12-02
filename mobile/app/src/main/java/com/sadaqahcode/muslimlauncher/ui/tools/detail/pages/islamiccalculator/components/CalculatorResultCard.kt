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
import com.sadaqahcode.muslimlauncher.util.tr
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

internal fun calculatorResultLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Calculation result",
        id = "Hasil perhitungan",
        ar = "نتيجة الحساب",
        ms = "Hasil pengiraan",
        ur = "حساب کا نتیجہ",
        hi = "गणना का परिणाम",
    )

internal fun calculatorBreakdownLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Calculation breakdown",
        id = "Rincian perhitungan",
        ar = "تفاصيل الحساب",
        ms = "Butiran pengiraan",
        ur = "حساب کی تفصیلات",
        hi = "गणना का विवरण",
    )

internal fun calculatorIncompleteLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Complete the required information.",
        id = "Lengkapi informasi yang diperlukan.",
        ar = "أكمل المعلومات المطلوبة.",
        ms = "Lengkapkan maklumat yang diperlukan.",
        ur = "درکار معلومات مکمل کریں۔",
        hi = "आवश्यक जानकारी पूरी करें।",
    )

internal fun calculatorUndeterminedLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "The obligation cannot be determined.",
        id = "Kewajiban belum dapat ditentukan.",
        ar = "لا يمكن تحديد الواجب.",
        ms = "Kewajipan belum dapat ditentukan.",
        ur = "واجب ہونے کا تعین نہیں کیا جا سکتا۔",
        hi = "दायित्व निर्धारित नहीं किया जा सकता।",
    )

internal fun calculatorUnsupportedLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "This condition is not supported by the calculator.",
        id = "Kondisi ini belum didukung oleh kalkulator.",
        ar = "هذه الحالة غير مدعومة في الحاسبة.",
        ms = "Keadaan ini tidak disokong oleh kalkulator.",
        ur = "کیلکولیٹر اس صورت کو سپورٹ نہیں کرتا۔",
        hi = "यह स्थिति कैलकुलेटर में समर्थित नहीं है।",
    )