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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaCondition
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FidyaForm
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FidyaFulfillment
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
internal fun FidyaContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.fidyaForm

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        FidyaResultContent(
            result = state.fidyaResult,
            form = form,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Fasting information
        // ──────────────────────────────────────

        CalculatorSection(
            title = fidyaFastingInformationLabel(language),
            description = fidyaScopeDescription(language),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = fidyaConditionLabel(language),

                options = FidyaCondition
                    .values()
                    .toList(),

                selected = form.condition,

                optionLabel = {
                    it.fidyaConditionLabel(language)
                },

                onSelect = { condition ->

                    if (condition != form.condition) {

                        actions.onFidyaFormChange(
                            form.copy(
                                condition = condition,
                                financialAbility =
                                    ConditionStatus.UNKNOWN,
                            ),
                        )
                    }
                },

                colors = colors,
            )

            CalculatorAmountField(
                value = form.missedDays,

                onValueChange = { value ->

                    actions.onFidyaFormChange(
                        form.copy(
                            missedDays = value,
                        ),
                    )
                },

                label = fidyaMissedDaysLabel(language),

                language = language,
                colors = colors,
                integerOnly = true,
            )
        }

        // ──────────────────────────────────────
        // Financial ability
        // ──────────────────────────────────────

        if (form.isSupportedCondition) {

            CalculatorSection(
                title = fidyaFinancialAbilityLabel(
                    language,
                ),
                colors = colors,
            ) {

                CalculatorConditionSelector(
                    title = fidyaFinancialAbilityQuestion(
                        language,
                    ),

                    selected = form.financialAbility,

                    onSelect = { status ->

                        actions.onFidyaFormChange(
                            form.copy(
                                financialAbility = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )

                if (
                    form.financialAbility ==
                    ConditionStatus.NOT_MET
                ) {

                    Text(
                        text = fidyaUnableDescription(
                            language,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        // ──────────────────────────────────────
        // Fulfillment
        // ──────────────────────────────────────

        if (form.canConfigureFulfillment) {

            CalculatorSection(
                title = calculatorFulfillmentLabel(
                    language,
                ),
                description = fidyaFulfillmentDescription(
                    language,
                ),
                colors = colors,
            ) {

                CalculatorOptionSelector(
                    title = fidyaFulfillmentQuestion(
                        language,
                    ),

                    options = FidyaFulfillment
                        .values()
                        .toList(),

                    selected = form.fulfillment,

                    optionLabel = {

                        when (it) {

                            FidyaFulfillment.FEEDING ->
                                fidyaFeedingLabel(language)

                            FidyaFulfillment.CASH ->
                                calculatorCashLabel(language)
                        }
                    },

                    onSelect = { fulfillment ->

                        actions.onFidyaFormChange(
                            form.copy(
                                fulfillment = fulfillment,
                            ),
                        )
                    },

                    colors = colors,
                )

                when (form.fulfillment) {

                    FidyaFulfillment.FEEDING -> {

                        FidyaFoodFields(
                            state = state,
                            language = language,
                            actions = actions,
                            colors = colors,
                        )
                    }

                    FidyaFulfillment.CASH -> {

                        FidyaCashFields(
                            state = state,
                            language = language,
                            actions = actions,
                            colors = colors,
                        )
                    }
                }
            }

            // Optional monetary estimate for feeding.

            if (
                form.fulfillment ==
                FidyaFulfillment.FEEDING
            ) {

                FidyaFoodCostSection(
                    state = state,
                    language = language,
                    actions = actions,
                    colors = colors,
                )
            }
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.FIDYA,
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
// Food fulfillment
// ──────────────────────────────────────────────

@Composable
private fun FidyaFoodFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fidyaForm

    val selectedUnit = form.effectiveFoodUnit(
        preferredUnit =
            state.preferences.preferredFoodUnit,
    )

    Text(
        text = fidyaFoodQuantityDescription(language),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
    )

    CalculatorOptionSelector(
        title = calculatorFoodUnitLabel(language),

        options = FoodUnit
            .values()
            .toList(),

        selected = selectedUnit,

        optionLabel = {
            it.calculatorUnitLabel(language)
        },

        onSelect = { unit ->

            if (unit != selectedUnit) {

                actions.onFidyaFormChange(
                    form.copy(
                        foodUnit = unit,
                        foodQuantityPerDay = "",
                        estimatedCostPerDay = "",
                    ),
                )

                actions.onFoodUnitChange(unit)
            }
        },

        colors = colors,
    )

    val unitSymbol = selectedUnit
        ?.calculatorUnitSymbol(language)

    CalculatorAmountField(
        value = form.foodQuantityPerDay,

        onValueChange = { value ->

            actions.onFidyaFormChange(
                form.copy(
                    foodUnit = selectedUnit,
                    foodQuantityPerDay = value,
                ),
            )
        },

        label = fidyaQuantityPerDayLabel(
            language,
        ).withFidyaUnit(unitSymbol),

        language = language,
        colors = colors,

        enabled = selectedUnit != null,

        optional = true,
    )
}

// ──────────────────────────────────────────────
// Cash fulfillment
// ──────────────────────────────────────────────

@Composable
private fun FidyaCashFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fidyaForm

    val currency = state.preferences.currency

    CalculatorConditionSelector(
        title = calculatorCashPermissionLabel(
            language,
        ),

        selected = form.cashPermission,

        onSelect = { status ->

            actions.onFidyaFormChange(
                form.copy(
                    cashPermission = status,
                ),
            )
        },

        language = language,
        colors = colors,
    )

    when (form.cashPermission) {

        ConditionStatus.NOT_MET -> {

            Text(
                text = calculatorCashNotPermittedLabel(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        ConditionStatus.UNKNOWN -> {

            Text(
                text = calculatorCashPermissionUnknownLabel(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        ConditionStatus.MET -> {

            CalculatorCurrencySelector(
                currency = currency,

                onCurrencyChange = {
                    actions.onCurrencyChange(it)
                },

                language = language,
                colors = colors,

                enabled =
                    !state.isPreferencesLoading,

                confirmChange = currency != null,
            )

            CalculatorAmountField(
                value = form.cashAmountPerDay,

                onValueChange = { value ->

                    actions.onFidyaFormChange(
                        form.copy(
                            cashAmountPerDay = value,
                        ),
                    )
                },

                label = fidyaAmountPerDayLabel(
                    language,
                ).withFidyaUnit(
                    currency?.currencyCode,
                ),

                language = language,
                colors = colors,

                enabled =
                    currency != null &&
                            !state.isPreferencesLoading,

                supportingText =
                    fidyaCashAmountDescription(
                        language,
                    ),
            )
        }
    }
}

// ──────────────────────────────────────────────
// Optional food cost estimate
// ──────────────────────────────────────────────

@Composable
private fun FidyaFoodCostSection(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fidyaForm

    val currency = state.preferences.currency

    CalculatorSection(
        title = calculatorEstimatedCostLabel(language),

        description = calculatorFoodCostNotice(
            language,
        ),

        colors = colors,
    ) {

        CalculatorCurrencySelector(
            currency = currency,

            onCurrencyChange = {
                actions.onCurrencyChange(it)
            },

            language = language,
            colors = colors,

            enabled =
                !state.isPreferencesLoading,

            confirmChange = currency != null,
        )

        CalculatorAmountField(
            value = form.estimatedCostPerDay,

            onValueChange = { value ->

                actions.onFidyaFormChange(
                    form.copy(
                        estimatedCostPerDay = value,
                    ),
                )
            },

            label = fidyaCostPerDayLabel(
                language,
            ).withFidyaUnit(
                currency?.currencyCode,
            ),

            language = language,
            colors = colors,

            optional = true,

            enabled =
                currency != null &&
                        !state.isPreferencesLoading,
        )
    }
}

// ──────────────────────────────────────────────
// Result states
// ──────────────────────────────────────────────

@Composable
private fun FidyaResultContent(
    result: CalculationResult<FidyaResult>?,
    form: FidyaForm,
    language: String,
    colors: ColorScheme,
) {

    when (result) {

        null -> {

            val description = when {

                form.missedDays.isBlank() ->

                    calculatorIncompleteLabel(
                        language,
                    )

                form.canConfigureFulfillment &&
                        form.fulfillment ==
                        FidyaFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.NOT_MET ->

                    calculatorCashNotPermittedLabel(
                        language,
                    )

                form.canConfigureFulfillment &&
                        form.fulfillment ==
                        FidyaFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.UNKNOWN ->

                    calculatorCashPermissionUnknownLabel(
                        language,
                    )

                else ->

                    calculatorIncompleteLabel(
                        language,
                    )
            }

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = description,
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            FidyaCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            FidyaCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
                estimated = true,
            )
        }

        is CalculationResult.NotDue -> {

            val requiresQada =
                result.reason ==
                        CalculationReason.QADA_REQUIRED

            CalculatorResultCard(
                title = if (requiresQada) {

                    fidyaQadaRequiredLabel(
                        language,
                    )

                } else {

                    fidyaNotDueLabel(
                        language,
                    )
                },

                value = null,

                description = result.reason
                    .fidyaReasonLabel(language),

                colors = colors,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .fidyaReasonLabel(language),

                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .fidyaReasonLabel(language),

                colors = colors,

                isError = true,
            )
        }

        is CalculationResult.Unsupported -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = fidyaUnsupportedDescription(
                    language,
                ),

                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Calculated result
// ──────────────────────────────────────────────

@Composable
private fun FidyaCalculatedCard(
    result: FidyaResult,
    language: String,
    colors: ColorScheme,
    estimated: Boolean = false,
) {

    when (result) {

        is FidyaResult.Feeding -> {

            val breakdown = buildList {

                add(
                    fidyaMissedDaysLabel(language) to
                            result.missedDays
                                .formatCalculatorCount(
                                    language,
                                ),
                )

                add(
                    calculatorFulfillmentLabel(language) to
                            fidyaFeedingLabel(language),
                )

                result.quantityPerDay?.let { quantity ->

                    add(
                        fidyaQuantityPerDayLabel(language) to
                                quantity
                                    .formatCalculatorQuantity(
                                        language,
                                    ),
                    )
                }

                result.totalQuantity?.let { quantity ->

                    add(
                        fidyaTotalFoodLabel(language) to
                                quantity
                                    .formatCalculatorQuantity(
                                        language,
                                    ),
                    )
                }

                result.estimatedTotalCost?.let { cost ->

                    add(
                        calculatorEstimatedCostLabel(language) to
                                cost.formatCalculatorAmount(
                                    language,
                                ),
                    )
                }
            }

            val description = listOfNotNull(

                if (estimated) {
                    fidyaEstimateNotice(language)
                } else {
                    null
                },

                if (result.estimatedTotalCost != null) {
                    calculatorFoodCostNotice(language)
                } else {
                    null
                },

                ).joinToString("\n\n")
                .takeIf { it.isNotBlank() }

            CalculatorResultCard(
                title = if (estimated) {

                    fidyaEstimatedResultLabel(
                        language,
                    )

                } else {

                    fidyaFeedingCountLabel(
                        language,
                    )
                },

                value = fidyaFeedingCountValue(
                    count = result.feedingCount,
                    language = language,
                ),

                description = description,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }

        is FidyaResult.Cash -> {

            val breakdown = listOf(

                fidyaMissedDaysLabel(language) to
                        result.missedDays
                            .formatCalculatorCount(language),

                fidyaAmountPerDayLabel(language) to
                        result.amountPerDay
                            .formatCalculatorAmount(language),

                calculatorFulfillmentLabel(language) to
                        calculatorCashLabel(language),
            )

            CalculatorResultCard(
                title = if (estimated) {

                    fidyaEstimatedResultLabel(
                        language,
                    )

                } else {

                    fidyaTotalCashLabel(
                        language,
                    )
                },

                value = result.totalAmount
                    .formatCalculatorAmount(language),

                description = if (estimated) {

                    fidyaEstimateNotice(language)

                } else {

                    fidyaCashResultDescription(
                        language,
                    )
                },

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Label formatting
// ──────────────────────────────────────────────

private fun String.withFidyaUnit(
    unit: String?,
): String =
    if (unit.isNullOrBlank()) {
        this
    } else {
        "$this ($unit)"
    }

private fun fidyaFeedingCountValue(
    count: Int,
    language: String,
): String {

    val value = count.formatCalculatorCount(
        language,
    )

    return tr(
        language = language,
        en = if (count == 1) {
            "$value feeding"
        } else {
            "$value feedings"
        },
        id = "$value kali",
        ar = value,
        ms = "$value kali",
        ur = "$value مرتبہ",
        hi = "$value बार",
    )
}

// ──────────────────────────────────────────────
// Fasting information labels
// ──────────────────────────────────────────────

private fun fidyaFastingInformationLabel(
    language: String,
): String =
    tr(
        language,
        en = "Fasting information",
        id = "Informasi puasa",
        ar = "معلومات الصيام",
        ms = "Maklumat puasa",
        ur = "روزے کی معلومات",
        hi = "रोज़े की जानकारी",
    )

private fun fidyaScopeDescription(
    language: String,
): String =
    tr(
        language,
        en = "This calculator supports fidya for confirmed permanent inability to fast. Other cases may have different rulings.",
        id = "Kalkulator ini mendukung fidyah untuk ketidakmampuan berpuasa secara permanen yang telah dipastikan. Kondisi lainnya dapat memiliki ketentuan berbeda.",
        ar = "تدعم هذه الحاسبة الفدية عند تحقق العجز الدائم عن الصيام. وقد تختلف أحكام الحالات الأخرى.",
        ms = "Kalkulator ini menyokong fidyah bagi ketidakmampuan berpuasa secara kekal yang telah dipastikan. Keadaan lain mungkin mempunyai hukum yang berbeza.",
        ur = "یہ کیلکولیٹر روزہ رکھنے کی مستقل اور تصدیق شدہ عدم استطاعت کی صورت میں فدیے کا حساب کرتا ہے۔ دوسری صورتوں کے احکام مختلف ہو سکتے ہیں۔",
        hi = "यह कैलकुलेटर रोज़ा रखने की पुष्टि की गई स्थायी असमर्थता के लिए फ़िदया की गणना करता है। अन्य स्थितियों के नियम अलग हो सकते हैं।",
    )

private fun fidyaConditionLabel(
    language: String,
): String =
    tr(
        language,
        en = "Reason for missed fasts",
        id = "Alasan meninggalkan puasa",
        ar = "سبب ترك الصيام",
        ms = "Sebab meninggalkan puasa",
        ur = "روزے چھوڑنے کی وجہ",
        hi = "रोज़े छूटने का कारण",
    )

private fun FidyaCondition.fidyaConditionLabel(
    language: String,
): String =
    when (this) {

        FidyaCondition.OLD_AGE ->
            tr(
                language,
                en = "Unable to fast due to old age",
                id = "Tidak mampu berpuasa karena usia lanjut",
                ar = "العجز عن الصيام بسبب كبر السن",
                ms = "Tidak mampu berpuasa kerana usia lanjut",
                ur = "بڑھاپے کی وجہ سے روزہ رکھنے سے معذوری",
                hi = "बुढ़ापे के कारण रोज़ा रखने में असमर्थता",
            )

        FidyaCondition.PERMANENT_INABILITY ->
            tr(
                language,
                en = "Permanent inability to fast",
                id = "Ketidakmampuan berpuasa secara permanen",
                ar = "العجز الدائم عن الصيام",
                ms = "Ketidakmampuan berpuasa secara kekal",
                ur = "روزہ رکھنے کی مستقل عدم استطاعت",
                hi = "रोज़ा रखने में स्थायी असमर्थता",
            )

        FidyaCondition.TEMPORARY_ILLNESS ->
            tr(
                language,
                en = "Temporary illness",
                id = "Sakit sementara",
                ar = "مرض مؤقت",
                ms = "Sakit sementara",
                ur = "عارضی بیماری",
                hi = "अस्थायी बीमारी",
            )

        FidyaCondition.TRAVEL ->
            tr(
                language,
                en = "Travel",
                id = "Perjalanan",
                ar = "السفر",
                ms = "Musafir",
                ur = "سفر",
                hi = "सफ़र",
            )

        FidyaCondition.OTHER ->
            tr(
                language,
                en = "Other condition",
                id = "Kondisi lainnya",
                ar = "حالة أخرى",
                ms = "Keadaan lain",
                ur = "دیگر صورت",
                hi = "अन्य स्थिति",
            )

        FidyaCondition.UNKNOWN ->
            tr(
                language,
                en = "Not sure",
                id = "Tidak tahu",
                ar = "غير متأكد",
                ms = "Tidak pasti",
                ur = "یقین نہیں",
                hi = "पता नहीं",
            )
    }

private fun fidyaMissedDaysLabel(
    language: String,
): String =
    tr(
        language,
        en = "Days of missed fasting",
        id = "Jumlah hari puasa yang ditinggalkan",
        ar = "عدد أيام الصيام المتروكة",
        ms = "Bilangan hari puasa yang ditinggalkan",
        ur = "چھوڑے گئے روزوں کے دنوں کی تعداد",
        hi = "छूटे हुए रोज़ों के दिनों की संख्या",
    )

// ──────────────────────────────────────────────
// Financial ability labels
// ──────────────────────────────────────────────

private fun fidyaFinancialAbilityLabel(
    language: String,
): String =
    tr(
        language,
        en = "Financial ability",
        id = "Kemampuan finansial",
        ar = "القدرة المالية",
        ms = "Kemampuan kewangan",
        ur = "مالی استطاعت",
        hi = "आर्थिक सामर्थ्य",
    )

private fun fidyaFinancialAbilityQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Are you financially able to fulfill fidya?",
        id = "Apakah mampu secara finansial untuk menunaikan fidyah?",
        ar = "هل لديك القدرة المالية على أداء الفدية؟",
        ms = "Adakah anda mampu dari segi kewangan untuk menunaikan fidyah?",
        ur = "کیا آپ فدیہ ادا کرنے کی مالی استطاعت رکھتے ہیں؟",
        hi = "क्या आप फ़िदया अदा करने में आर्थिक रूप से सक्षम हैं?",
    )

private fun fidyaUnableDescription(
    language: String,
): String =
    tr(
        language,
        en = "Financial inability may have different rulings. This calculator does not determine whether the obligation is waived.",
        id = "Ketidakmampuan finansial dapat memiliki ketentuan berbeda. Kalkulator ini tidak menentukan apakah kewajiban fidyah gugur.",
        ar = "قد تختلف أحكام العجز المالي. ولا تحدد هذه الحاسبة ما إذا كانت الفدية تسقط.",
        ms = "Ketidakmampuan kewangan mungkin mempunyai hukum yang berbeza. Kalkulator ini tidak menentukan sama ada kewajipan fidyah gugur.",
        ur = "مالی عدم استطاعت کے احکام مختلف ہو سکتے ہیں۔ یہ کیلکولیٹر فدیے کے ساقط ہونے کا فیصلہ نہیں کرتا۔",
        hi = "आर्थिक असमर्थता के नियम अलग हो सकते हैं। यह कैलकुलेटर तय नहीं करता कि फ़िदया का दायित्व समाप्त हो गया है या नहीं।",
    )

// ──────────────────────────────────────────────
// Fulfillment labels
// ──────────────────────────────────────────────

private fun fidyaFulfillmentQuestion(
    language: String,
): String =
    tr(
        language,
        en = "How will you fulfill fidya?",
        id = "Bagaimana fidyah akan ditunaikan?",
        ar = "كيف ستؤدي الفدية؟",
        ms = "Bagaimanakah fidyah akan ditunaikan?",
        ur = "آپ فدیہ کیسے ادا کریں گے؟",
        hi = "आप फ़िदया कैसे अदा करेंगे?",
    )

private fun fidyaFulfillmentDescription(
    language: String,
): String =
    tr(
        language,
        en = "Use the food quantity or monetary amount prescribed by the method you follow.",
        id = "Gunakan kadar makanan atau nominal uang sesuai ketentuan metode fikih yang diikuti.",
        ar = "استخدم مقدار الطعام أو المبلغ النقدي وفق القول الفقهي الذي تتبعه.",
        ms = "Gunakan kadar makanan atau amaun wang mengikut ketetapan kaedah fiqh yang diikuti.",
        ur = "اپنے اختیار کردہ فقہی طریقے کے مطابق کھانے کی مقدار یا رقم استعمال کریں۔",
        hi = "अपनी अपनाई हुई फ़िक़्ही पद्धति के अनुसार भोजन की मात्रा या राशि का उपयोग करें।",
    )

private fun fidyaFeedingLabel(
    language: String,
): String =
    tr(
        language,
        en = "Feeding",
        id = "Memberi makan",
        ar = "الإطعام",
        ms = "Memberi makan",
        ur = "کھانا کھلانا",
        hi = "भोजन कराना",
    )

private fun fidyaFoodQuantityDescription(
    language: String,
): String =
    tr(
        language,
        en = "Food quantity is optional. Enter the applicable quantity per missed day if known. No automatic unit conversion is performed.",
        id = "Kuantitas makanan bersifat opsional. Masukkan kadar yang berlaku untuk setiap hari puasa yang ditinggalkan jika diketahui. Tidak ada konversi satuan otomatis.",
        ar = "إدخال مقدار الطعام اختياري. أدخل المقدار المعتمد لكل يوم إذا كنت تعرفه. لا يتم تحويل الوحدات تلقائيًا.",
        ms = "Kuantiti makanan adalah pilihan. Masukkan kadar yang berkenaan bagi setiap hari jika diketahui. Tiada penukaran unit automatik.",
        ur = "کھانے کی مقدار درج کرنا اختیاری ہے۔ معلوم ہونے کی صورت میں فی دن متعلقہ مقدار درج کریں۔ اکائیوں کی خودکار تبدیلی نہیں ہوتی۔",
        hi = "भोजन की मात्रा दर्ज करना वैकल्पिक है। यदि ज्ञात हो तो प्रति छूटे दिन की लागू मात्रा दर्ज करें। इकाइयों का स्वचालित रूपांतरण नहीं होता।",
    )

private fun fidyaQuantityPerDayLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food quantity per day",
        id = "Kadar makanan per hari",
        ar = "مقدار الطعام لكل يوم",
        ms = "Kadar makanan setiap hari",
        ur = "فی دن کھانے کی مقدار",
        hi = "प्रति दिन भोजन की मात्रा",
    )

private fun fidyaAmountPerDayLabel(
    language: String,
): String =
    tr(
        language,
        en = "Fidya amount per day",
        id = "Nominal fidyah per hari",
        ar = "مبلغ الفدية لكل يوم",
        ms = "Amaun fidyah setiap hari",
        ur = "فی دن فدیے کی رقم",
        hi = "प्रति दिन फ़िदया की राशि",
    )

private fun fidyaCostPerDayLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food cost per day",
        id = "Biaya makanan per hari",
        ar = "تكلفة الطعام لكل يوم",
        ms = "Kos makanan setiap hari",
        ur = "فی دن کھانے کی لاگت",
        hi = "प्रति दिन भोजन का खर्च",
    )

private fun fidyaCashAmountDescription(
    language: String,
): String =
    tr(
        language,
        en = "Enter the applicable fidya amount per missed day in the selected currency.",
        id = "Masukkan nominal fidyah yang berlaku untuk setiap hari puasa yang ditinggalkan dalam mata uang pilihan.",
        ar = "أدخل مبلغ الفدية المعتمد لكل يوم بالعملة المختارة.",
        ms = "Masukkan amaun fidyah yang berkenaan bagi setiap hari puasa yang ditinggalkan dalam mata wang pilihan.",
        ur = "منتخب کرنسی میں ہر چھوڑے گئے روزے کے لیے متعلقہ فدیے کی رقم درج کریں۔",
        hi = "चुनी गई मुद्रा में प्रति छूटे रोज़े के लिए लागू फ़िदया की राशि दर्ज करें।",
    )

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

private fun fidyaFeedingCountLabel(
    language: String,
): String =
    tr(
        language,
        en = "Number of feedings",
        id = "Jumlah pemberian makan",
        ar = "عدد مرات الإطعام",
        ms = "Bilangan pemberian makanan",
        ur = "کھانا کھلانے کی تعداد",
        hi = "भोजन कराने की संख्या",
    )

private fun fidyaTotalFoodLabel(
    language: String,
): String =
    tr(
        language,
        en = "Total food quantity",
        id = "Total kuantitas makanan",
        ar = "إجمالي مقدار الطعام",
        ms = "Jumlah kuantiti makanan",
        ur = "کھانے کی کل مقدار",
        hi = "भोजन की कुल मात्रा",
    )

private fun fidyaTotalCashLabel(
    language: String,
): String =
    tr(
        language,
        en = "Total fidya amount",
        id = "Total nominal fidyah",
        ar = "إجمالي مبلغ الفدية",
        ms = "Jumlah amaun fidyah",
        ur = "فدیے کی کل رقم",
        hi = "फ़िदया की कुल राशि",
    )

private fun fidyaEstimatedResultLabel(
    language: String,
): String =
    tr(
        language,
        en = "Estimated fidya",
        id = "Estimasi fidyah",
        ar = "الفدية المقدرة",
        ms = "Anggaran fidyah",
        ur = "تخمینی فدیہ",
        hi = "अनुमानित फ़िदया",
    )

private fun fidyaEstimateNotice(
    language: String,
): String =
    tr(
        language,
        en = "An estimate, not a confirmed obligation.",
        id = "Estimasi, bukan kewajiban yang telah dipastikan.",
        ar = "تقدير وليس واجبًا مؤكدًا.",
        ms = "Anggaran, bukan kewajipan yang telah dipastikan.",
        ur = "یہ تخمینہ ہے، حتمی واجب نہیں۔",
        hi = "यह एक अनुमान है, निश्चित दायित्व नहीं।",
    )

private fun fidyaCashResultDescription(
    language: String,
): String =
    tr(
        language,
        en = "Based on the entered amount and your confirmation that payment in money is permitted.",
        id = "Berdasarkan nominal yang dimasukkan dan konfirmasi bahwa pembayaran dengan uang diperbolehkan.",
        ar = "بناءً على المبلغ المدخل وتأكيدك جواز الدفع نقدًا.",
        ms = "Berdasarkan amaun yang dimasukkan dan pengesahan bahawa pembayaran dengan wang dibenarkan.",
        ur = "درج کردہ رقم اور نقد ادائیگی کے جائز ہونے کی آپ کی تصدیق کی بنیاد پر۔",
        hi = "दर्ज राशि और नकद अदायगी की अनुमति की आपकी पुष्टि के आधार पर।",
    )

private fun fidyaQadaRequiredLabel(
    language: String,
): String =
    tr(
        language,
        en = "Make-up fasting required",
        id = "Wajib mengqada puasa",
        ar = "يجب قضاء الصيام",
        ms = "Wajib qada puasa",
        ur = "روزوں کی قضا لازم ہے",
        hi = "रोज़ों की क़ज़ा ज़रूरी है",
    )

private fun fidyaQadaDescription(
    language: String,
): String =
    tr(
        language,
        en = "For the selected temporary condition, missed fasts are to be made up when able. This calculator does not replace make-up fasting with fidya.",
        id = "Untuk kondisi sementara yang dipilih, puasa yang ditinggalkan perlu diqada ketika mampu. Kalkulator ini tidak mengganti kewajiban qada dengan fidyah.",
        ar = "في الحالة المؤقتة المختارة يجب قضاء الصيام عند القدرة. ولا تستبدل هذه الحاسبة القضاء بالفدية.",
        ms = "Bagi keadaan sementara yang dipilih, puasa yang ditinggalkan perlu diqada apabila mampu. Kalkulator ini tidak menggantikan qada dengan fidyah.",
        ur = "منتخب عارضی صورت میں استطاعت ہونے پر چھوڑے گئے روزوں کی قضا کی جائے گی۔ یہ کیلکولیٹر قضا کو فدیے سے تبدیل نہیں کرتا۔",
        hi = "चुनी गई अस्थायी स्थिति में सक्षम होने पर छूटे रोज़ों की क़ज़ा करनी होगी। यह कैलकुलेटर क़ज़ा की जगह फ़िदया नहीं देता।",
    )

private fun fidyaNotDueLabel(
    language: String,
): String =
    tr(
        language,
        en = "Fidya not due",
        id = "Fidyah tidak wajib",
        ar = "الفدية غير واجبة",
        ms = "Fidyah tidak wajib",
        ur = "فدیہ واجب نہیں",
        hi = "फ़िदया अनिवार्य नहीं है",
    )

private fun fidyaEligibilityUnknownDescription(
    language: String,
): String =
    tr(
        language,
        en = "Confirm the reason for missed fasts and, where applicable, financial ability.",
        id = "Pastikan alasan meninggalkan puasa dan kemampuan finansial jika diperlukan.",
        ar = "تحقق من سبب ترك الصيام والقدرة المالية عند الاقتضاء.",
        ms = "Pastikan sebab meninggalkan puasa dan kemampuan kewangan jika diperlukan.",
        ur = "روزے چھوڑنے کی وجہ اور جہاں ضروری ہو مالی استطاعت کی تصدیق کریں۔",
        hi = "रोज़े छूटने के कारण और जहाँ आवश्यक हो आर्थिक सामर्थ्य की पुष्टि करें।",
    )

private fun fidyaUnsupportedDescription(
    language: String,
): String =
    tr(
        language,
        en = "This condition is outside the supported calculation scope. See the additional guidance before determining your obligation.",
        id = "Kondisi ini berada di luar cakupan perhitungan. Pelajari ketentuan lebih lanjut sebelum menentukan kewajiban.",
        ar = "هذه الحالة خارج نطاق الحساب المدعوم. راجع الإرشادات الإضافية قبل تحديد الواجب.",
        ms = "Keadaan ini di luar skop pengiraan yang disokong. Rujuk panduan lanjut sebelum menentukan kewajipan.",
        ur = "یہ صورت معاون حساب کے دائرے سے باہر ہے۔ واجب کا تعین کرنے سے پہلے مزید رہنمائی حاصل کریں۔",
        hi = "यह स्थिति समर्थित गणना के दायरे से बाहर है। दायित्व निर्धारित करने से पहले अतिरिक्त मार्गदर्शन देखें।",
    )

private fun fidyaInvalidDaysDescription(
    language: String,
): String =
    tr(
        language,
        en = "The number of days must be greater than zero.",
        id = "Jumlah hari harus lebih besar dari nol.",
        ar = "يجب أن يكون عدد الأيام أكبر من صفر.",
        ms = "Bilangan hari mestilah lebih besar daripada sifar.",
        ur = "دنوں کی تعداد صفر سے زیادہ ہونی چاہیے۔",
        hi = "दिनों की संख्या शून्य से अधिक होनी चाहिए।",
    )

// ──────────────────────────────────────────────
// Calculation reasons
// ──────────────────────────────────────────────

private fun CalculationReason.fidyaReasonLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.QADA_REQUIRED ->
            fidyaQadaDescription(language)

        CalculationReason.UNABLE_TO_FULFILL ->
            fidyaUnableDescription(language)

        CalculationReason.ELIGIBILITY_UNKNOWN ->
            fidyaEligibilityUnknownDescription(language)

        CalculationReason.ELIGIBILITY_NOT_MET ->
            fidyaNotDueLabel(language)

        CalculationReason.UNSUPPORTED_CONDITION ->
            fidyaUnsupportedDescription(language)

        CalculationReason.INVALID_QUANTITY ->
            fidyaInvalidDaysDescription(language)

        CalculationReason.PAYMENT_NOT_PERMITTED ->
            calculatorCashNotPermittedLabel(language)

        else ->
            calculatorInvalidParametersLabel(language)
    }