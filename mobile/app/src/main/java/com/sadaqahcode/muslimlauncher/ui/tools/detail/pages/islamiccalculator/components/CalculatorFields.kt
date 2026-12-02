package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.ConditionStatus
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

// ──────────────────────────────────────────────
// Section
// ──────────────────────────────────────────────

@Composable
internal fun CalculatorSection(
    title: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(24.dp),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
        )

        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        content()
    }
}

// ──────────────────────────────────────────────
// Numeric input
// ──────────────────────────────────────────────

@Composable
internal fun CalculatorAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    language: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    optional: Boolean = false,
    integerOnly: Boolean = false,
    supportingText: String? = null,
) {
    val locale = remember(language) {
        calculatorLocale(language)
    }

    val symbols = remember(locale) {
        DecimalFormatSymbols.getInstance(locale)
    }

    val decimalSeparator = symbols.decimalSeparator

    val visualTransformation = remember(locale) {
        CalculatorNumberVisualTransformation(locale)
    }

    var hasInputError by remember(value, language) {
        mutableStateOf(false)
    }

    // Localize the decimal separator only.
    // Grouping is handled by VisualTransformation.

    val displayValue = value.replace(
        oldChar = '.',
        newChar = decimalSeparator,
    )

    val fieldLabel = if (optional) {
        "$label (${calculatorOptionalLabel(language)})"
    } else {
        label
    }

    MaterialTheme(
        colorScheme = colors,
    ) {
        OutlinedTextField(
            value = displayValue,

            onValueChange = { newValue ->

                val normalized = normalizeDecimalInput(
                    value = newValue,
                    decimalSeparator = decimalSeparator,
                )?.takeIf { candidate ->

                    !integerOnly ||
                            candidate.isEmpty() ||
                            (
                                    '.' !in candidate &&
                                            candidate.toIntOrNull() != null
                                    )
                }

                if (normalized == null) {

                    hasInputError = true

                } else {

                    hasInputError = false

                    onValueChange(normalized)
                }
            },

            modifier = modifier.fillMaxWidth(),

            enabled = enabled,

            singleLine = true,

            isError = hasInputError,

            visualTransformation = visualTransformation,

            label = {
                Text(text = fieldLabel)
            },

            supportingText = {
                Text(
                    text = if (hasInputError) {

                        calculatorInvalidNumberLabel(
                            language,
                        )

                    } else {

                        supportingText ?: if (integerOnly) {

                            calculatorIntegerHint(language)

                        } else {

                            calculatorNumberHint(
                                language = language,
                                separator = decimalSeparator,
                            )
                        }
                    },
                )
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = if (integerOnly) {
                    KeyboardType.Number
                } else {
                    KeyboardType.Decimal
                },
            ),

            shape = RoundedCornerShape(14.dp),
        )
    }
}

// ──────────────────────────────────────────────
// Number visual transformation
// ──────────────────────────────────────────────

/**
 * Adds locale-aware digit grouping without changing
 * the underlying editable value.
 *
 * Preserves:
 * - Empty input
 * - Leading zeroes
 * - Trailing decimal separators
 * - Fractional digits
 * - Cursor and selection offset mapping
 */
private class CalculatorNumberVisualTransformation(
    locale: Locale,
) : VisualTransformation {

    private val symbols =
        DecimalFormatSymbols.getInstance(locale)

    private val decimalSeparator =
        symbols.decimalSeparator

    private val groupingSeparator =
        symbols.groupingSeparator

    // Derive grouping sizes from the runtime locale.
    // Supports both regular and secondary grouping patterns.

    private val groupingSizes =
        resolveGroupingSizes(locale, groupingSeparator)

    private val primaryGroupingSize =
        groupingSizes.first

    private val secondaryGroupingSize =
        groupingSizes.second

    override fun filter(
        text: AnnotatedString,
    ): TransformedText {

        val raw = text.text

        if (raw.isEmpty()) {
            return TransformedText(
                text = text,
                offsetMapping = OffsetMapping.Identity,
            )
        }

        val integerEnd = raw
            .indexOf(decimalSeparator)
            .let { index ->

                if (index == -1) {
                    raw.length
                } else {
                    index
                }
            }

        val formatted = StringBuilder()

        val originalOffsets = IntArray(
            raw.length + 1,
        )

        val transformedOffsets = mutableListOf(0)

        for (index in raw.indices) {

            val remainingIntegerDigits =
                integerEnd - index

            val insertGrouping =
                index > 0 &&
                        index < integerEnd &&
                        shouldInsertGrouping(
                            remainingDigits =
                                remainingIntegerDigits,
                        )

            if (insertGrouping) {

                formatted.append(
                    groupingSeparator,
                )

                // An inserted separator does not
                // consume an original character.

                transformedOffsets.add(index)
            }

            originalOffsets[index] =
                formatted.length

            formatted.append(raw[index])

            transformedOffsets.add(
                index + 1,
            )
        }

        originalOffsets[raw.length] =
            formatted.length

        val offsetMapping = object : OffsetMapping {

            override fun originalToTransformed(
                offset: Int,
            ): Int =
                originalOffsets[
                    offset.coerceIn(
                        0,
                        originalOffsets.lastIndex,
                    )
                ]

            override fun transformedToOriginal(
                offset: Int,
            ): Int =
                transformedOffsets[
                    offset.coerceIn(
                        0,
                        transformedOffsets.lastIndex,
                    )
                ]
        }

        return TransformedText(
            text = AnnotatedString(
                formatted.toString(),
            ),
            offsetMapping = offsetMapping,
        )
    }

    private fun shouldInsertGrouping(
        remainingDigits: Int,
    ): Boolean {

        if (remainingDigits < primaryGroupingSize) {
            return false
        }

        return (
                remainingDigits - primaryGroupingSize
                ) % secondaryGroupingSize == 0
    }
}

/**
 * Resolves the primary and secondary grouping sizes
 * using the locale's integer formatter.
 *
 * Examples:
 * Western grouping: 123,456,789 -> 3, 3
 * Indian grouping: 12,34,56,789 -> 3, 2
 */
private fun resolveGroupingSizes(
    locale: Locale,
    separator: Char,
): Pair<Int, Int> {

    val sample = NumberFormat.getIntegerInstance(
        locale,
    ).apply {
        isGroupingUsed = true
    }.format(
        123456789012345L,
    )

    val groups = sample
        .split(separator)
        .map { group ->

            group.count { character ->
                Character.digit(
                    character,
                    10,
                ) >= 0
            }
        }
        .filter { it > 0 }

    if (groups.size < 2) {
        return 3 to 3
    }

    val primary = groups.last()

    val secondary = if (groups.size >= 3) {

        groups[groups.lastIndex - 1]

    } else {

        primary
    }

    return primary to secondary
}

// ──────────────────────────────────────────────
// Option selector
// ──────────────────────────────────────────────

@Composable
internal fun <T> CalculatorOptionSelector(
    title: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
        )

        MaterialTheme(
            colorScheme = colors,
        ) {
            Column(
                modifier = Modifier.selectableGroup(),
            ) {

                options.forEach { option ->

                    val isSelected =
                        selected == option

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = isSelected,
                                enabled = enabled,
                                role = Role.RadioButton,
                                onClick = {
                                    onSelect(option)
                                },
                            )
                            .padding(
                                horizontal = 4.dp,
                                vertical = 8.dp,
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(
                            selected = isSelected,
                            enabled = enabled,
                            onClick = null,
                        )

                        Text(
                            text = optionLabel(option),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface.copy(
                                alpha = if (enabled) {
                                    1f
                                } else {
                                    0.38f
                                },
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Condition selector
// ──────────────────────────────────────────────

@Composable
internal fun CalculatorConditionSelector(
    title: String,
    selected: ConditionStatus,
    onSelect: (ConditionStatus) -> Unit,
    language: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    CalculatorOptionSelector(
        title = title,

        options = listOf(
            ConditionStatus.MET,
            ConditionStatus.NOT_MET,
            ConditionStatus.UNKNOWN,
        ),

        selected = selected,

        optionLabel = {
            it.calculatorConditionLabel(language)
        },

        onSelect = onSelect,

        colors = colors,

        modifier = modifier,

        enabled = enabled,
    )
}

// ──────────────────────────────────────────────
// Locale resolution
// ──────────────────────────────────────────────

internal fun calculatorLocale(
    language: String,
): Locale {

    val tag = language
        .trim()
        .replace('_', '-')

    return if (tag.isBlank()) {

        Locale.ENGLISH

    } else {

        Locale.forLanguageTag(tag)
            .takeIf {
                it.language.isNotBlank()
            }
            ?: Locale.ENGLISH
    }
}

// ──────────────────────────────────────────────
// Input normalization
// ──────────────────────────────────────────────

/**
 * Accepts localized decimal digits and one decimal separator.
 *
 * Returns ASCII digits and a canonical decimal point.
 *
 * Grouping separators are generated visually and
 * are not part of the editable value.
 */
private fun normalizeDecimalInput(
    value: String,
    decimalSeparator: Char,
): String? {

    val result = StringBuilder()

    var hasSeparator = false

    var integerDigits = 0

    var fractionalDigits = 0

    for (character in value) {

        val digit = Character.digit(
            character,
            10,
        )

        when {

            digit >= 0 -> {

                if (hasSeparator) {

                    fractionalDigits++

                    if (fractionalDigits > 8) {
                        return null
                    }

                } else {

                    integerDigits++

                    if (integerDigits > 24) {
                        return null
                    }
                }

                result.append(digit)
            }

            character == decimalSeparator -> {

                if (hasSeparator) {
                    return null
                }

                hasSeparator = true

                result.append('.')
            }

            else -> return null
        }
    }

    return result.toString()
}

// ──────────────────────────────────────────────
// Localized field labels
// ──────────────────────────────────────────────

private fun calculatorOptionalLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Optional",
        id = "Opsional",
        ar = "اختياري",
        ms = "Pilihan",
        ur = "اختیاری",
        hi = "वैकल्पिक",
    )

private fun calculatorInvalidNumberLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Invalid number or input limit exceeded.",
        id = "Angka tidak valid atau melebihi batas input.",
        ar = "رقم غير صالح أو تجاوز الحد المسموح للإدخال.",
        ms = "Nombor tidak sah atau melebihi had input.",
        ur = "غلط عدد یا اندراج کی حد سے تجاوز۔",
        hi = "अमान्य संख्या या इनपुट सीमा पार हो गई है।",
    )

private fun calculatorIntegerHint(
    language: String,
): String =
    tr(
        language = language,
        en = "Enter a whole number.",
        id = "Masukkan bilangan bulat.",
        ar = "أدخل عددًا صحيحًا.",
        ms = "Masukkan nombor bulat.",
        ur = "صحیح عدد درج کریں۔",
        hi = "पूर्ण संख्या दर्ज करें।",
    )

private fun calculatorNumberHint(
    language: String,
    separator: Char,
): String =
    tr(
        language = language,
        en = "Use $separator for decimals.",
        id = "Gunakan $separator untuk desimal.",
        ar = "استخدم $separator للفاصلة العشرية.",
        ms = "Gunakan $separator untuk perpuluhan.",
        ur = "اعشاریہ کے لیے $separator استعمال کریں۔",
        hi = "दशमलव के लिए $separator का उपयोग करें।",
    )