package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import com.sadaqahcode.muslimlauncher.util.tr
import java.util.Currency
import java.util.Locale

@Composable
internal fun CalculatorCurrencySelector(
    currency: Currency?,
    onCurrencyChange: (Currency) -> Unit,
    language: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    confirmChange: Boolean = true,
) {
    val locale = remember(language) {
        calculatorLocale(language)
    }

    var showPicker by remember {
        mutableStateOf(false)
    }

    var pendingCurrency by remember {
        mutableStateOf<Currency?>(null)
    }

    MaterialTheme(
        colorScheme = colors,
    ) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = calculatorCurrencyLabel(language),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
                fontWeight = FontWeight.Medium,
            )

            OutlinedButton(
                onClick = {
                    showPicker = true
                },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = currency?.let {
                        "${it.currencyCode} — ${it.getDisplayName(locale)}"
                    } ?: calculatorChooseCurrencyLabel(language),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                )

                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                )
            }
        }

        // ──────────────────────────────────────
        // Currency picker
        // ──────────────────────────────────────

        if (showPicker) {

            CalculatorCurrencyDialog(
                selected = currency,
                language = language,
                locale = locale,
                onDismiss = {
                    showPicker = false
                },
                onSelect = { selected ->

                    showPicker = false

                    if (selected != currency) {

                        if (confirmChange) {
                            pendingCurrency = selected
                        } else {
                            onCurrencyChange(selected)
                        }
                    }
                },
            )
        }

        // ──────────────────────────────────────
        // Change confirmation
        // ──────────────────────────────────────

        pendingCurrency?.let { selected ->

            CalculatorCurrencyConfirmationDialog(
                language = language,
                onDismiss = {
                    pendingCurrency = null
                },
                onConfirm = {

                    pendingCurrency = null

                    onCurrencyChange(selected)
                },
            )
        }
    }
}

// ──────────────────────────────────────────────
// Currency picker dialog
// ──────────────────────────────────────────────

@Composable
private fun CalculatorCurrencyDialog(
    selected: Currency?,
    language: String,
    locale: Locale,
    onDismiss: () -> Unit,
    onSelect: (Currency) -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    val currencies = remember(locale) {

        val preferredCurrency = when (locale.language) {
            "en" -> "USD"
            "id", "in" -> "IDR"
            "ar" -> "SAR"
            "ms" -> "MYR"
            "ur" -> "PKR"
            "hi" -> "INR"
            else -> null
        }

        val priorityCodes = (
                listOfNotNull(preferredCurrency) +
                        listOf(
                            "USD",
                            "IDR",
                            "SAR",
                            "MYR",
                            "PKR",
                            "INR",
                        )
                ).distinct()

        Currency.getAvailableCurrencies()
            .filter {
                it.defaultFractionDigits >= 0
            }
            .sortedWith(
                compareBy<Currency> { currency ->

                    val index = priorityCodes.indexOf(
                        currency.currencyCode,
                    )

                    if (index >= 0) {
                        index
                    } else {
                        Int.MAX_VALUE
                    }
                }.thenBy {
                    it.currencyCode
                },
            )
    }

    var query by remember {
        mutableStateOf("")
    }

    val filteredCurrencies = remember(
        currencies,
        query,
        locale,
    ) {

        val search = query.trim()

        if (search.isBlank()) {

            currencies

        } else {

            currencies.filter { currency ->

                currency.currencyCode.contains(
                    other = search,
                    ignoreCase = true,
                ) ||
                        currency.getDisplayName(locale)
                            .contains(
                                other = search,
                                ignoreCase = true,
                            )
            }
        }
    }

    ScrimDialog(
        onDismiss = onDismiss,
        maxWidth = 480.dp,
    ) {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .imePadding()
                .padding(vertical = 16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surface,
            contentColor = colors.onSurface,
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement =
                    Arrangement.spacedBy(16.dp),
            ) {

                // Title

                Text(
                    text = calculatorChooseCurrencyLabel(
                        language,
                    ),
                    style =
                        MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                )

                // Search

                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(
                            text = calculatorSearchCurrencyLabel(
                                language,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                )

                // Currency list

                if (filteredCurrencies.isEmpty()) {

                    Text(
                        text = calculatorNoCurrencyFoundLabel(
                            language,
                        ),
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(
                            vertical = 12.dp,
                        ),
                    )

                } else {

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(
                                weight = 1f,
                                fill = false,
                            )
                            .heightIn(max = 320.dp)
                            .selectableGroup(),
                    ) {

                        items(
                            items = filteredCurrencies,
                            key = {
                                it.currencyCode
                            },
                        ) { currency ->

                            val isSelected =
                                currency == selected

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .selectable(
                                        selected = isSelected,
                                        role = Role.RadioButton,
                                        onClick = {
                                            onSelect(currency)
                                        },
                                    )
                                    .padding(vertical = 8.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically,
                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp),
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement =
                                        Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = currency.currencyCode,
                                        style =
                                            MaterialTheme.typography.bodyMedium,
                                        fontWeight =
                                            FontWeight.SemiBold,
                                        color = colors.onSurface,
                                    )

                                    Text(
                                        text =
                                            currency.getDisplayName(locale),
                                        style =
                                            MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Actions

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {

                    TextButton(
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = calculatorCancelLabel(
                                language,
                            ),
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Currency change confirmation dialog
// ──────────────────────────────────────────────

@Composable
private fun CalculatorCurrencyConfirmationDialog(
    language: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    ScrimDialog(
        onDismiss = onDismiss,
        maxWidth = 480.dp,
    ) {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(vertical = 16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surface,
            contentColor = colors.onSurface,
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement =
                    Arrangement.spacedBy(16.dp),
            ) {

                // Title

                Text(
                    text = calculatorChangeCurrencyLabel(
                        language,
                    ),
                    style =
                        MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                )

                // Description

                Text(
                    text = calculatorChangeCurrencyDescription(
                        language,
                    ),
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )

                // Actions

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            space = 8.dp,
                            alignment = Alignment.End,
                        ),
                ) {

                    TextButton(
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = calculatorCancelLabel(
                                language,
                            ),
                        )
                    }

                    TextButton(
                        onClick = onConfirm,
                    ) {
                        Text(
                            text = calculatorContinueLabel(
                                language,
                            ),
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Localized labels
// ──────────────────────────────────────────────

internal fun calculatorCurrencyLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Currency",
        id = "Mata uang",
        ar = "العملة",
        ms = "Mata wang",
        ur = "کرنسی",
        hi = "मुद्रा",
    )

private fun calculatorChooseCurrencyLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Choose currency",
        id = "Pilih mata uang",
        ar = "اختر العملة",
        ms = "Pilih mata wang",
        ur = "کرنسی منتخب کریں",
        hi = "मुद्रा चुनें",
    )

private fun calculatorSearchCurrencyLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Search currency",
        id = "Cari mata uang",
        ar = "ابحث عن عملة",
        ms = "Cari mata wang",
        ur = "کرنسی تلاش کریں",
        hi = "मुद्रा खोजें",
    )

private fun calculatorNoCurrencyFoundLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "No currency found",
        id = "Mata uang tidak ditemukan",
        ar = "لم يتم العثور على عملة",
        ms = "Mata wang tidak ditemui",
        ur = "کوئی کرنسی نہیں ملی",
        hi = "कोई मुद्रा नहीं मिली",
    )

private fun calculatorChangeCurrencyLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Change currency?",
        id = "Ganti mata uang?",
        ar = "تغيير العملة؟",
        ms = "Tukar mata wang?",
        ur = "کرنسی تبدیل کریں؟",
        hi = "मुद्रा बदलें?",
    )

private fun calculatorChangeCurrencyDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "All current calculations and inputs will be cleared. Amounts will not be converted.",
        id = "Semua input dan perhitungan saat ini akan dihapus. Nominal tidak akan dikonversi.",
        ar = "سيتم مسح جميع المدخلات والحسابات الحالية دون تحويل المبالغ.",
        ms = "Semua input dan pengiraan semasa akan dikosongkan. Amaun tidak akan ditukar.",
        ur = "تمام موجودہ اندراجات اور حسابات مٹا دیے جائیں گے۔ رقوم تبدیل نہیں ہوں گی۔",
        hi = "सभी मौजूदा इनपुट और गणनाएँ मिटा दी जाएँगी। राशियों का रूपांतरण नहीं होगा।",
    )

private fun calculatorContinueLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Continue",
        id = "Lanjutkan",
        ar = "متابعة",
        ms = "Teruskan",
        ur = "جاری رکھیں",
        hi = "जारी रखें",
    )

internal fun calculatorCancelLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Cancel",
        id = "Batal",
        ar = "إلغاء",
        ms = "Batal",
        ur = "منسوخ کریں",
        hi = "रद्द करें",
    )