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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FastingDurationUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.OathKaffarahFulfillment
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.KaffarahForm
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
internal fun KaffarahContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.kaffarahForm

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        KaffarahResultContent(
            result = state.kaffarahResult,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Kaffarah type and eligibility
        // ──────────────────────────────────────

        CalculatorSection(
            title = kaffarahInformationLabel(language),
            description = kaffarahScopeDescription(language),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = kaffarahTypeLabel(language),

                options = KaffarahType
                    .values()
                    .toList(),

                selected = form.type,

                optionLabel = {
                    it.kaffarahTypeLabel(language)
                },

                onSelect = { type ->

                    if (type != form.type) {

                        // Different obligations must not reuse
                        // previous eligibility answers.

                        actions.onKaffarahFormChange(
                            KaffarahForm(
                                type = type,
                            ),
                        )
                    }
                },

                colors = colors,
            )

            if (form.type != null) {

                Text(
                    text = form.type
                        .kaffarahTypeDescription(language),

                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )

                CalculatorConditionSelector(
                    title = kaffarahObligationQuestion(
                        language,
                    ),

                    selected = form.obligationConfirmed,

                    onSelect = { status ->

                        actions.onKaffarahFormChange(
                            form.copy(
                                obligationConfirmed = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )
            }
        }

        // ──────────────────────────────────────
        // Fulfillment conditions
        // ──────────────────────────────────────

        if (form.canConfigureFulfillment) {

            when (form.type) {

                KaffarahType.OATH -> {

                    OathKaffarahFields(
                        form = form,
                        language = language,
                        actions = actions,
                        colors = colors,
                    )
                }

                KaffarahType.RAMADAN_INTERCOURSE -> {

                    RamadanKaffarahFields(
                        form = form,
                        language = language,
                        actions = actions,
                        colors = colors,
                    )
                }

                null -> Unit
            }
        }

        // ──────────────────────────────────────
        // Food parameters
        // ──────────────────────────────────────

        if (form.requiresFeedingParameters) {

            KaffarahFoodFields(
                state = state,
                language = language,
                actions = actions,
                colors = colors,
            )

            KaffarahCostSection(
                state = state,

                value =
                    form.estimatedFoodCostPerRecipient,

                label =
                    kaffarahFoodCostLabel(language),

                description =
                    calculatorFoodCostNotice(language),

                onValueChange = { value ->

                    actions.onKaffarahFormChange(
                        form.copy(
                            estimatedFoodCostPerRecipient =
                                value,
                        ),
                    )
                },

                language = language,
                actions = actions,
                colors = colors,
            )
        }

        // ──────────────────────────────────────
        // Clothing parameters
        // ──────────────────────────────────────

        if (form.requiresClothingParameters) {

            KaffarahCostSection(
                state = state,

                value =
                    form.estimatedClothingCostPerRecipient,

                label =
                    kaffarahClothingCostLabel(language),

                description =
                    kaffarahClothingCostNotice(language),

                onValueChange = { value ->

                    actions.onKaffarahFormChange(
                        form.copy(
                            estimatedClothingCostPerRecipient =
                                value,
                        ),
                    )
                },

                language = language,
                actions = actions,
                colors = colors,
            )
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.KAFFARAH,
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
// Oath kaffarah
// ──────────────────────────────────────────────

@Composable
private fun OathKaffarahFields(
    form: KaffarahForm,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    CalculatorSection(
        title = calculatorFulfillmentLabel(language),
        description = kaffarahOathFulfillmentDescription(
            language,
        ),
        colors = colors,
    ) {

        CalculatorOptionSelector(
            title = kaffarahFulfillmentQuestion(
                language,
            ),

            options = OathKaffarahFulfillment
                .values()
                .toList(),

            selected = form.oathFulfillment,

            optionLabel = {
                it.kaffarahFulfillmentLabel(language)
            },

            onSelect = { fulfillment ->

                actions.onKaffarahFormChange(
                    form.copy(
                        oathFulfillment = fulfillment,
                    ),
                )
            },

            colors = colors,
        )

        when (form.oathFulfillment) {

            OathKaffarahFulfillment.FEEDING -> {

                CalculatorConditionSelector(
                    title = kaffarahFeedingAbilityQuestion(
                        language,
                    ),

                    selected = form.feedingAbility,

                    onSelect = { status ->

                        actions.onKaffarahFormChange(
                            form.copy(
                                feedingAbility = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )
            }

            OathKaffarahFulfillment.CLOTHING -> {

                CalculatorConditionSelector(
                    title = kaffarahClothingAbilityQuestion(
                        language,
                    ),

                    selected = form.clothingAbility,

                    onSelect = { status ->

                        actions.onKaffarahFormChange(
                            form.copy(
                                clothingAbility = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )
            }

            OathKaffarahFulfillment.FASTING -> {

                CalculatorConditionSelector(
                    title = kaffarahFeedingAbilityQuestion(
                        language,
                    ),

                    selected = form.feedingAbility,

                    onSelect = { status ->

                        actions.onKaffarahFormChange(
                            form.copy(
                                feedingAbility = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )

                CalculatorConditionSelector(
                    title = kaffarahClothingAbilityQuestion(
                        language,
                    ),

                    selected = form.clothingAbility,

                    onSelect = { status ->

                        actions.onKaffarahFormChange(
                            form.copy(
                                clothingAbility = status,
                            ),
                        )
                    },

                    language = language,
                    colors = colors,
                )

                val canProceedToFasting =
                    form.feedingAbility ==
                            ConditionStatus.NOT_MET &&
                            form.clothingAbility ==
                            ConditionStatus.NOT_MET

                if (canProceedToFasting) {

                    CalculatorConditionSelector(
                        title = kaffarahFastingAbilityQuestion(
                            language,
                        ),

                        selected = form.fastingAbility,

                        onSelect = { status ->

                            actions.onKaffarahFormChange(
                                form.copy(
                                    fastingAbility = status,
                                ),
                            )
                        },

                        language = language,
                        colors = colors,
                    )

                } else {

                    Text(
                        text = kaffarahOathFastingNotice(
                            language,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Ramadan kaffarah
// ──────────────────────────────────────────────

@Composable
private fun RamadanKaffarahFields(
    form: KaffarahForm,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    CalculatorSection(
        title = calculatorFulfillmentLabel(language),
        description = kaffarahRamadanFulfillmentDescription(
            language,
        ),
        colors = colors,
    ) {

        CalculatorConditionSelector(
            title = kaffarahConsecutiveFastingQuestion(
                language,
            ),

            selected = form.fastingAbility,

            onSelect = { status ->

                actions.onKaffarahFormChange(
                    form.copy(
                        fastingAbility = status,
                    ),
                )
            },

            language = language,
            colors = colors,
        )

        if (
            form.fastingAbility ==
            ConditionStatus.NOT_MET
        ) {

            CalculatorConditionSelector(
                title = kaffarahFeedingAbilityQuestion(
                    language,
                ),

                selected = form.feedingAbility,

                onSelect = { status ->

                    actions.onKaffarahFormChange(
                        form.copy(
                            feedingAbility = status,
                        ),
                    )
                },

                language = language,
                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Food quantity
// ──────────────────────────────────────────────

@Composable
private fun KaffarahFoodFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.kaffarahForm

    val selectedUnit = form.effectiveFoodUnit(
        preferredUnit =
            state.preferences.preferredFoodUnit,
    )

    CalculatorSection(
        title = kaffarahFoodQuantityLabel(language),

        description = kaffarahFoodQuantityDescription(
            language,
        ),

        colors = colors,
    ) {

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

                    actions.onKaffarahFormChange(
                        form.copy(
                            foodUnit = unit,
                            foodQuantityPerRecipient = "",
                            estimatedFoodCostPerRecipient = "",
                        ),
                    )

                    actions.onFoodUnitChange(unit)
                }
            },

            colors = colors,
        )

        CalculatorAmountField(
            value = form.foodQuantityPerRecipient,

            onValueChange = { value ->

                actions.onKaffarahFormChange(
                    form.copy(
                        foodUnit = selectedUnit,
                        foodQuantityPerRecipient = value,
                    ),
                )
            },

            label = calculatorQuantityPerPersonLabel(
                language,
            ).withKaffarahUnit(
                selectedUnit?.calculatorUnitSymbol(language),
            ),

            language = language,
            colors = colors,

            enabled = selectedUnit != null,

            optional = true,
        )
    }
}

// ──────────────────────────────────────────────
// Optional fulfillment cost
// ──────────────────────────────────────────────

@Composable
private fun KaffarahCostSection(
    state: IslamicCalculatorUiState,
    value: String,
    label: String,
    description: String,
    onValueChange: (String) -> Unit,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val currency = state.currency

    CalculatorSection(
        title = calculatorEstimatedCostLabel(language),
        description = description,
        colors = colors,
    ) {

        CalculatorAmountField(
            value = value,

            onValueChange = onValueChange,

            label = label.withKaffarahUnit(
                currency?.currencyCode,
            ),

            language = language,
            colors = colors,

            enabled =
                currency != null &&
                        !state.isPreferencesLoading,

            optional = true,
        )
    }
}

// ──────────────────────────────────────────────
// Result states
// ──────────────────────────────────────────────

@Composable
private fun KaffarahResultContent(
    result: CalculationResult<KaffarahResult>?,
    language: String,
    colors: ColorScheme,
) {

    when (result) {

        null -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description =
                    calculatorIncompleteLabel(language),
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            KaffarahCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            KaffarahCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
                estimated = true,
            )
        }

        is CalculationResult.NotDue -> {

            CalculatorResultCard(
                title = kaffarahNotDueLabel(language),

                value = null,

                description = result.reason
                    .kaffarahReasonLabel(language),

                colors = colors,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .kaffarahReasonLabel(language),

                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .kaffarahReasonLabel(language),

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
private fun KaffarahCalculatedCard(
    result: KaffarahResult,
    language: String,
    colors: ColorScheme,
    estimated: Boolean = false,
) {

    val estimateNotice = if (estimated) {

        kaffarahEstimateNotice(language)

    } else {

        null
    }

    when (result) {

        // ──────────────────────────────────
        // Feeding
        // ──────────────────────────────────

        is KaffarahResult.Feeding -> {

            val breakdown = buildList {

                add(
                    kaffarahTypeLabel(language) to
                            result.type
                                .kaffarahTypeLabel(language),
                )

                add(
                    calculatorFulfillmentLabel(language) to
                            OathKaffarahFulfillment.FEEDING
                                .kaffarahFulfillmentLabel(
                                    language,
                                ),
                )

                result.foodPerRecipient?.let { quantity ->

                    add(
                        calculatorQuantityPerPersonLabel(language) to
                                quantity
                                    .formatCalculatorQuantity(
                                        language,
                                    ),
                    )
                }

                result.totalFoodQuantity?.let { quantity ->

                    add(
                        kaffarahTotalFoodLabel(language) to
                                quantity
                                    .formatCalculatorQuantity(
                                        language,
                                    ),
                    )
                }

                result.estimatedTotalCost?.let { cost ->

                    add(
                        calculatorEstimatedCostLabel(language) to
                                cost
                                    .formatCalculatorAmount(
                                        language,
                                    ),
                    )
                }
            }

            val description = listOfNotNull(
                estimateNotice,

                if (result.estimatedTotalCost != null) {
                    calculatorFoodCostNotice(language)
                } else {
                    null
                },

                ).joinToString("\n\n")
                .takeIf { it.isNotBlank() }

            CalculatorResultCard(
                title = kaffarahFeedingResultLabel(
                    language,
                ),

                value = result.recipientCount
                    .formatCalculatorCount(language),

                description = description,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }

        // ──────────────────────────────────
        // Clothing
        // ──────────────────────────────────

        is KaffarahResult.Clothing -> {

            val breakdown = buildList {

                add(
                    kaffarahTypeLabel(language) to
                            result.type
                                .kaffarahTypeLabel(language),
                )

                add(
                    calculatorFulfillmentLabel(language) to
                            OathKaffarahFulfillment.CLOTHING
                                .kaffarahFulfillmentLabel(
                                    language,
                                ),
                )

                result.estimatedTotalCost?.let { cost ->

                    add(
                        calculatorEstimatedCostLabel(language) to
                                cost
                                    .formatCalculatorAmount(
                                        language,
                                    ),
                    )
                }
            }

            val description = listOfNotNull(
                estimateNotice,

                if (result.estimatedTotalCost != null) {
                    kaffarahClothingCostNotice(language)
                } else {
                    null
                },

                ).joinToString("\n\n")
                .takeIf { it.isNotBlank() }

            CalculatorResultCard(
                title = kaffarahClothingResultLabel(
                    language,
                ),

                value = result.recipientCount
                    .formatCalculatorCount(language),

                description = description,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }

        // ──────────────────────────────────
        // Fasting
        // ──────────────────────────────────

        is KaffarahResult.Fasting -> {

            val breakdown = listOf(

                kaffarahTypeLabel(language) to
                        result.type
                            .kaffarahTypeLabel(language),

                calculatorFulfillmentLabel(language) to
                        OathKaffarahFulfillment.FASTING
                            .kaffarahFulfillmentLabel(
                                language,
                            ),

                kaffarahConsecutiveLabel(language) to
                        kaffarahConsecutiveValue(
                            required =
                                result.consecutiveRequired,
                            language = language,
                        ),
            )

            CalculatorResultCard(
                title = kaffarahFastingResultLabel(
                    language,
                ),

                value = result.formatKaffarahDuration(
                    language,
                ),

                description = estimateNotice,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Value formatting
// ──────────────────────────────────────────────

private fun String.withKaffarahUnit(
    unit: String?,
): String =
    if (unit.isNullOrBlank()) {
        this
    } else {
        "$this ($unit)"
    }

@Composable
private fun KaffarahResult.Fasting.formatKaffarahDuration(
    language: String,
): String {

    val count = duration.formatCalculatorCount(
        language,
    )

    return when (unit) {

        FastingDurationUnit.DAY ->

            pluralStringResource(R.plurals.calculator_kaffarah_fast_days, duration, count)

        FastingDurationUnit.LUNAR_MONTH ->

            pluralStringResource(R.plurals.calculator_kaffarah_lunar_months, duration, count)
    }
}

// ──────────────────────────────────────────────
// Kaffarah information
// ──────────────────────────────────────────────

@Composable
private fun kaffarahInformationLabel(
    language: String,
): String =
    stringResource(R.string.calculator_kaffarah_information)

@Composable
private fun kaffarahScopeDescription(
    language: String,
): String =
    stringResource(R.string.calculator_this_calculator_supports_one_confirmed_kaffarah)

@Composable
private fun kaffarahTypeLabel(
    language: String,
): String =
    stringResource(R.string.calculator_type_of_kaffarah)

@Composable
private fun KaffarahType.kaffarahTypeLabel(
    language: String,
): String =
    when (this) {

        KaffarahType.OATH ->
            stringResource(R.string.calculator_broken_oath)

        KaffarahType.RAMADAN_INTERCOURSE ->
            stringResource(R.string.calculator_intercourse_during_ramadan_fasting)
    }

@Composable
private fun KaffarahType.kaffarahTypeDescription(
    language: String,
): String =
    when (this) {

        KaffarahType.OATH ->
            stringResource(R.string.calculator_kaffarah_for_breaking_an_oath_that)

        KaffarahType.RAMADAN_INTERCOURSE ->
            stringResource(R.string.calculator_kaffarah_for_intercourse_during_ramadan_fasting)
    }

@Composable
private fun kaffarahObligationQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_have_you_confirmed_that_this_kaffarah)

// ──────────────────────────────────────────────
// Fulfillment
// ──────────────────────────────────────────────

@Composable
private fun kaffarahFulfillmentQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_how_will_you_fulfill_kaffarah)

@Composable
private fun OathKaffarahFulfillment.kaffarahFulfillmentLabel(
    language: String,
): String =
    when (this) {

        OathKaffarahFulfillment.FEEDING ->
            stringResource(R.string.calculator_feeding)

        OathKaffarahFulfillment.CLOTHING ->
            stringResource(R.string.calculator_providing_clothing)

        OathKaffarahFulfillment.FASTING ->
            stringResource(R.string.calculator_fasting)
    }

@Composable
private fun kaffarahOathFulfillmentDescription(
    language: String,
): String =
    stringResource(R.string.calculator_among_the_options_supported_here_feeding)

@Composable
private fun kaffarahRamadanFulfillmentDescription(
    language: String,
): String =
    stringResource(R.string.calculator_within_the_supported_calculation_scope_fasting)

// ──────────────────────────────────────────────
// Ability questions
// ──────────────────────────────────────────────

@Composable
private fun kaffarahFeedingAbilityQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_are_you_able_to_fulfill_kaffarah)

@Composable
private fun kaffarahClothingAbilityQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_are_you_able_to_fulfill_kaffarah_2)

@Composable
private fun kaffarahFastingAbilityQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_are_you_able_to_fulfill_the)

@Composable
private fun kaffarahConsecutiveFastingQuestion(
    language: String,
): String =
    stringResource(R.string.calculator_are_you_able_to_fast_for)

@Composable
private fun kaffarahOathFastingNotice(
    language: String,
): String =
    stringResource(R.string.calculator_fasting_is_applicable_within_this_calculator)

// ──────────────────────────────────────────────
// Food and clothing parameters
// ──────────────────────────────────────────────

@Composable
private fun kaffarahFoodQuantityLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food_quantity)

@Composable
private fun kaffarahFoodQuantityDescription(
    language: String,
): String =
    stringResource(R.string.calculator_enter_the_applicable_food_quantity_per)

@Composable
private fun kaffarahFoodCostLabel(
    language: String,
): String =
    stringResource(R.string.calculator_food_cost_per_recipient)

@Composable
private fun kaffarahClothingCostLabel(
    language: String,
): String =
    stringResource(R.string.calculator_clothing_cost_per_recipient)

@Composable
private fun kaffarahClothingCostNotice(
    language: String,
): String =
    stringResource(R.string.calculator_the_estimated_clothing_cost_is_for)

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

@Composable
private fun kaffarahFeedingResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_number_of_poor_people_to_feed)

@Composable
private fun kaffarahClothingResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_number_of_poor_people_to_clothe)

@Composable
private fun kaffarahFastingResultLabel(
    language: String,
): String =
    stringResource(R.string.calculator_fasting_duration)

@Composable
private fun kaffarahTotalFoodLabel(
    language: String,
): String =
    stringResource(R.string.calculator_total_food_quantity)

@Composable
private fun kaffarahConsecutiveLabel(
    language: String,
): String =
    stringResource(R.string.calculator_consecutive_fasting)

@Composable
private fun kaffarahConsecutiveValue(
    required: Boolean,
    language: String,
): String =
    if (required) {

        stringResource(R.string.calculator_required)

    } else {

        stringResource(R.string.calculator_not_required_under_the_supported_opinion)
    }

@Composable
private fun kaffarahNotDueLabel(
    language: String,
): String =
    stringResource(R.string.calculator_kaffarah_not_due)

@Composable
private fun kaffarahEstimateNotice(
    language: String,
): String =
    stringResource(R.string.calculator_an_estimate_not_a_confirmed_obligation)

// ──────────────────────────────────────────────
// Calculation reasons
// ──────────────────────────────────────────────

@Composable
private fun CalculationReason.kaffarahReasonLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.ELIGIBILITY_NOT_MET ->
            stringResource(R.string.calculator_based_on_your_confirmation_the_conditions)

        CalculationReason.ELIGIBILITY_UNKNOWN ->
            stringResource(R.string.calculator_confirm_the_obligation_and_relevant_ability)

        CalculationReason.PAYMENT_NOT_PERMITTED ->
            stringResource(R.string.calculator_fasting_cannot_replace_feeding_or_clothing)

        CalculationReason.UNABLE_TO_FULFILL ->
            stringResource(R.string.calculator_the_selected_form_of_fulfillment_cannot)

        CalculationReason.UNSUPPORTED_CONDITION ->
            calculatorUnsupportedLabel(language)

        else ->
            calculatorInvalidParametersLabel(language)
    }