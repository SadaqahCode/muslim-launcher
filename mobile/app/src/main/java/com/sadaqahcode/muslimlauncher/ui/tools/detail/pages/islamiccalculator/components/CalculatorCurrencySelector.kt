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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import java.util.Currency
import java.util.Locale

@Composable
internal fun CalculatorCurrencyAction(
    currency: Currency?,
    onClick: () -> Unit,
    colors: ColorScheme,
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface),
    ) {
        currency?.let { Text(it.currencyCode) }
        Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = stringResource(R.string.calculator_change_currency),
        )
    }
}

@Composable
internal fun CalculatorCurrencyPicker(
    visible: Boolean,
    currency: Currency?,
    defaultCurrency: Currency?,
    hasCurrencyOverride: Boolean,
    onDismiss: () -> Unit,
    onCurrencyChange: (Currency) -> Unit,
    language: String,
    colors: ColorScheme,
) {
    val locale = remember(language) { calculatorLocale(language) }
    var pendingCurrencyCode by rememberSaveable { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = colors) {
        if (visible) {
            CalculatorCurrencyDialog(
                selected = currency,
                preferredCurrency = defaultCurrency?.currencyCode,
                language = language,
                locale = locale,
                onDismiss = onDismiss,
                onSelect = { selected ->
                    onDismiss()
                    if (currency != null && selected != currency) {
                        pendingCurrencyCode = selected.currencyCode
                    } else if (!hasCurrencyOverride) {
                        onCurrencyChange(selected)
                    }
                },
            )
        }

        pendingCurrencyCode?.let { selectedCode ->
            CalculatorCurrencyConfirmationDialog(
                language = language,
                onDismiss = { pendingCurrencyCode = null },
                onConfirm = {
                    pendingCurrencyCode = null
                    onCurrencyChange(Currency.getInstance(selectedCode))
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
    preferredCurrency: String?,
    language: String,
    locale: Locale,
    onDismiss: () -> Unit,
    onSelect: (Currency) -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    val currencies = remember(preferredCurrency) {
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

@Composable
private fun calculatorChooseCurrencyLabel(
    language: String,
): String =
    stringResource(R.string.calculator_choose_currency)

@Composable
private fun calculatorSearchCurrencyLabel(
    language: String,
): String =
    stringResource(R.string.calculator_search_currency)

@Composable
private fun calculatorNoCurrencyFoundLabel(
    language: String,
): String =
    stringResource(R.string.calculator_no_currency_found)

@Composable
private fun calculatorChangeCurrencyLabel(
    language: String,
): String =
    stringResource(R.string.calculator_change_currency)

@Composable
private fun calculatorChangeCurrencyDescription(
    language: String,
): String =
    stringResource(R.string.calculator_all_current_calculations_and_inputs_will)

@Composable
private fun calculatorContinueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_continue)

@Composable
internal fun calculatorCancelLabel(
    language: String,
): String =
    stringResource(R.string.calculator_cancel)