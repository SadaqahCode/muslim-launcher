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
import com.sadaqahcode.muslimlauncher.util.tr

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
    val currency = state.preferences.currency

    CalculatorSection(
        title = calculatorEstimatedCostLabel(language),
        description = description,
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

private fun KaffarahResult.Fasting.formatKaffarahDuration(
    language: String,
): String {

    val count = duration.formatCalculatorCount(
        language,
    )

    return when (unit) {

        FastingDurationUnit.DAY ->

            tr(
                language,
                en = if (duration == 1) {
                    "$count day"
                } else {
                    "$count days"
                },
                id = "$count hari",
                ar = when (duration) {
                    1 -> "يوم واحد"
                    2 -> "يومان"
                    in 3..10 -> "$count أيام"
                    else -> "$count يومًا"
                },
                ms = "$count hari",
                ur = "$count دن",
                hi = "$count दिन",
            )

        FastingDurationUnit.LUNAR_MONTH ->

            tr(
                language,
                en = if (duration == 1) {
                    "$count lunar month"
                } else {
                    "$count lunar months"
                },
                id = "$count bulan Hijriah",
                ar = when (duration) {
                    1 -> "شهر قمري واحد"
                    2 -> "شهران قمريان"
                    in 3..10 -> "$count أشهر قمرية"
                    else -> "$count شهرًا قمريًا"
                },
                ms = "$count bulan Hijrah",
                ur = "$count قمری مہینے",
                hi = "$count हिजरी महीने",
            )
    }
}

// ──────────────────────────────────────────────
// Kaffarah information
// ──────────────────────────────────────────────

private fun kaffarahInformationLabel(
    language: String,
): String =
    tr(
        language,
        en = "Kaffarah information",
        id = "Informasi kafarat",
        ar = "معلومات الكفارة",
        ms = "Maklumat kafarah",
        ur = "کفارے کی معلومات",
        hi = "कफ़्फ़ारे की जानकारी",
    )

private fun kaffarahScopeDescription(
    language: String,
): String =
    tr(
        language,
        en = "This calculator supports one confirmed kaffarah obligation at a time. It does not determine whether a particular act requires kaffarah.",
        id = "Kalkulator ini mendukung satu kewajiban kafarat yang telah dipastikan dalam setiap perhitungan. Kalkulator ini tidak menentukan apakah suatu perbuatan mewajibkan kafarat.",
        ar = "تدعم هذه الحاسبة كفارة واحدة ثبت وجوبها في كل مرة، ولا تحدد ما إذا كان فعل معين يوجب الكفارة.",
        ms = "Kalkulator ini menyokong satu kewajipan kafarah yang telah dipastikan bagi setiap pengiraan. Kalkulator ini tidak menentukan sama ada sesuatu perbuatan mewajibkan kafarah.",
        ur = "یہ کیلکولیٹر ایک وقت میں ایک تصدیق شدہ واجب کفارے کا حساب کرتا ہے۔ یہ اس بات کا تعین نہیں کرتا کہ کسی خاص عمل سے کفارہ لازم ہوتا ہے یا نہیں۔",
        hi = "यह कैलकुलेटर एक बार में एक पुष्टि किए गए कफ़्फ़ारे की गणना करता है। यह तय नहीं करता कि किसी विशेष कार्य से कफ़्फ़ारा अनिवार्य होता है या नहीं।",
    )

private fun kaffarahTypeLabel(
    language: String,
): String =
    tr(
        language,
        en = "Type of kaffarah",
        id = "Jenis kafarat",
        ar = "نوع الكفارة",
        ms = "Jenis kafarah",
        ur = "کفارے کی قسم",
        hi = "कफ़्फ़ारे का प्रकार",
    )

private fun KaffarahType.kaffarahTypeLabel(
    language: String,
): String =
    when (this) {

        KaffarahType.OATH ->
            tr(
                language,
                en = "Broken oath",
                id = "Pelanggaran sumpah",
                ar = "الحنث في اليمين",
                ms = "Pelanggaran sumpah",
                ur = "قسم توڑنا",
                hi = "क़सम तोड़ना",
            )

        KaffarahType.RAMADAN_INTERCOURSE ->
            tr(
                language,
                en = "Intercourse during Ramadan fasting",
                id = "Hubungan seksual saat berpuasa Ramadan",
                ar = "الجماع أثناء صيام رمضان",
                ms = "Hubungan seksual ketika berpuasa Ramadan",
                ur = "رمضان کے روزے کے دوران جماع",
                hi = "रमज़ान के रोज़े के दौरान संभोग",
            )
    }

private fun KaffarahType.kaffarahTypeDescription(
    language: String,
): String =
    when (this) {

        KaffarahType.OATH ->
            tr(
                language,
                en = "Kaffarah for breaking an oath that requires expiation. Reference: Quran 5:89.",
                id = "Kafarat karena melanggar sumpah yang mewajibkan kafarat. Referensi: Al-Maidah 5:89.",
                ar = "كفارة الحنث في اليمين التي تجب فيها الكفارة. المرجع: سورة المائدة ٨٩.",
                ms = "Kafarah kerana melanggar sumpah yang mewajibkan kafarah. Rujukan: Al-Maidah 5:89.",
                ur = "ایسی قسم توڑنے کا کفارہ جس پر کفارہ لازم ہوتا ہے۔ حوالہ: المائدہ 5:89۔",
                hi = "ऐसी क़सम तोड़ने का कफ़्फ़ारा जिस पर कफ़्फ़ारा अनिवार्य हो। संदर्भ: अल-माइदा 5:89।",
            )

        KaffarahType.RAMADAN_INTERCOURSE ->
            tr(
                language,
                en = "Kaffarah for intercourse during Ramadan fasting when the conditions of obligation are fulfilled. Reference: Sahih al-Bukhari 1936.",
                id = "Kafarat karena hubungan seksual saat berpuasa Ramadan apabila syarat kewajibannya terpenuhi. Referensi: Sahih al-Bukhari 1936.",
                ar = "كفارة الجماع أثناء صيام رمضان عند تحقق شروط وجوبها. المرجع: صحيح البخاري 1936.",
                ms = "Kafarah kerana hubungan seksual ketika berpuasa Ramadan apabila syarat kewajipannya dipenuhi. Rujukan: Sahih al-Bukhari 1936.",
                ur = "رمضان کے روزے کے دوران جماع کا کفارہ، جب اس کے وجوب کی شرائط پوری ہوں۔ حوالہ: صحیح البخاری 1936۔",
                hi = "रमज़ान के रोज़े के दौरान संभोग का कफ़्फ़ारा, जब उसकी अनिवार्यता की शर्तें पूरी हों। संदर्भ: सहीह अल-बुख़ारी 1936।",
            )
    }

private fun kaffarahObligationQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Have you confirmed that this kaffarah is obligatory for you?",
        id = "Apakah sudah dipastikan bahwa kafarat ini wajib bagimu?",
        ar = "هل تحققت من وجوب هذه الكفارة عليك؟",
        ms = "Adakah telah dipastikan bahawa kafarah ini wajib bagimu?",
        ur = "کیا آپ نے تصدیق کر لی ہے کہ یہ کفارہ آپ پر واجب ہے؟",
        hi = "क्या आपने पुष्टि कर ली है कि यह कफ़्फ़ारा आप पर अनिवार्य है?",
    )

// ──────────────────────────────────────────────
// Fulfillment
// ──────────────────────────────────────────────

private fun kaffarahFulfillmentQuestion(
    language: String,
): String =
    tr(
        language,
        en = "How will you fulfill kaffarah?",
        id = "Bagaimana kafarat akan ditunaikan?",
        ar = "كيف ستؤدي الكفارة؟",
        ms = "Bagaimanakah kafarah akan ditunaikan?",
        ur = "آپ کفارہ کیسے ادا کریں گے؟",
        hi = "आप कफ़्फ़ारा कैसे अदा करेंगे?",
    )

private fun OathKaffarahFulfillment.kaffarahFulfillmentLabel(
    language: String,
): String =
    when (this) {

        OathKaffarahFulfillment.FEEDING ->
            tr(
                language,
                en = "Feeding",
                id = "Memberi makan",
                ar = "الإطعام",
                ms = "Memberi makan",
                ur = "کھانا کھلانا",
                hi = "भोजन कराना",
            )

        OathKaffarahFulfillment.CLOTHING ->
            tr(
                language,
                en = "Providing clothing",
                id = "Memberi pakaian",
                ar = "الكسوة",
                ms = "Memberi pakaian",
                ur = "کپڑے دینا",
                hi = "कपड़े देना",
            )

        OathKaffarahFulfillment.FASTING ->
            tr(
                language,
                en = "Fasting",
                id = "Berpuasa",
                ar = "الصيام",
                ms = "Berpuasa",
                ur = "روزہ رکھنا",
                hi = "रोज़ा रखना",
            )
    }

private fun kaffarahOathFulfillmentDescription(
    language: String,
): String =
    tr(
        language,
        en = "Among the options supported here, feeding or providing clothing takes precedence over fasting when one is able.",
        id = "Di antara pilihan yang didukung kalkulator ini, memberi makan atau pakaian didahulukan daripada berpuasa apabila mampu.",
        ar = "من بين الخيارات التي تدعمها هذه الحاسبة، يقدم الإطعام أو الكسوة على الصيام عند القدرة.",
        ms = "Antara pilihan yang disokong kalkulator ini, memberi makan atau pakaian didahulukan daripada berpuasa apabila mampu.",
        ur = "اس کیلکولیٹر میں دستیاب صورتوں میں استطاعت ہونے پر کھانا کھلانے یا کپڑے دینے کو روزے پر مقدم رکھا جاتا ہے۔",
        hi = "इस कैलकुलेटर में उपलब्ध विकल्पों में सामर्थ्य होने पर भोजन कराने या कपड़े देने को रोज़े से पहले रखा जाता है।",
    )

private fun kaffarahRamadanFulfillmentDescription(
    language: String,
): String =
    tr(
        language,
        en = "Within the supported calculation scope, fasting takes precedence over feeding. Feeding is considered when one is unable to fulfill the required fasting.",
        id = "Dalam cakupan perhitungan yang didukung, berpuasa didahulukan daripada memberi makan. Pemberian makan dipertimbangkan apabila tidak mampu menunaikan puasa yang diwajibkan.",
        ar = "ضمن نطاق الحساب المدعوم، يقدم الصيام على الإطعام، وينتقل إلى الإطعام عند العجز عن الصيام الواجب.",
        ms = "Dalam skop pengiraan yang disokong, berpuasa didahulukan daripada memberi makan. Pemberian makanan dipertimbangkan apabila tidak mampu menunaikan puasa yang diwajibkan.",
        ur = "اس حساب کے دائرے میں روزے کو کھانا کھلانے پر مقدم رکھا جاتا ہے۔ واجب روزوں کی استطاعت نہ ہونے پر کھانا کھلانے کی صورت دیکھی جاتی ہے۔",
        hi = "समर्थित गणना के दायरे में रोज़े को भोजन कराने से पहले रखा जाता है। आवश्यक रोज़े रखने में असमर्थ होने पर भोजन कराने पर विचार किया जाता है।",
    )

// ──────────────────────────────────────────────
// Ability questions
// ──────────────────────────────────────────────

private fun kaffarahFeedingAbilityQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Are you able to fulfill kaffarah by feeding the poor?",
        id = "Apakah mampu menunaikan kafarat dengan memberi makan orang miskin?",
        ar = "هل تستطيع أداء الكفارة بإطعام المساكين؟",
        ms = "Adakah mampu menunaikan kafarah dengan memberi makan orang miskin?",
        ur = "کیا آپ مسکینوں کو کھانا کھلا کر کفارہ ادا کرنے کی استطاعت رکھتے ہیں؟",
        hi = "क्या आप ज़रूरतमंदों को भोजन कराकर कफ़्फ़ारा अदा करने में सक्षम हैं?",
    )

private fun kaffarahClothingAbilityQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Are you able to fulfill kaffarah by providing clothing to the poor?",
        id = "Apakah mampu menunaikan kafarat dengan memberi pakaian kepada orang miskin?",
        ar = "هل تستطيع أداء الكفارة بكسوة المساكين؟",
        ms = "Adakah mampu menunaikan kafarah dengan memberi pakaian kepada orang miskin?",
        ur = "کیا آپ مسکینوں کو کپڑے دے کر کفارہ ادا کرنے کی استطاعت رکھتے ہیں؟",
        hi = "क्या आप ज़रूरतमंदों को कपड़े देकर कफ़्फ़ारा अदा करने में सक्षम हैं?",
    )

private fun kaffarahFastingAbilityQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Are you able to fulfill the required fasting?",
        id = "Apakah mampu menunaikan puasa yang diwajibkan?",
        ar = "هل تستطيع أداء الصيام الواجب؟",
        ms = "Adakah mampu menunaikan puasa yang diwajibkan?",
        ur = "کیا آپ واجب روزے رکھنے کی استطاعت رکھتے ہیں؟",
        hi = "क्या आप आवश्यक रोज़े रखने में सक्षम हैं?",
    )

private fun kaffarahConsecutiveFastingQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Are you able to fast for two consecutive lunar months?",
        id = "Apakah mampu berpuasa selama dua bulan Hijriah berturut-turut?",
        ar = "هل تستطيع صيام شهرين قمريين متتابعين؟",
        ms = "Adakah mampu berpuasa selama dua bulan Hijrah berturut-turut?",
        ur = "کیا آپ مسلسل دو قمری مہینے روزے رکھنے کی استطاعت رکھتے ہیں؟",
        hi = "क्या आप लगातार दो हिजरी महीने रोज़े रखने में सक्षम हैं?",
    )

private fun kaffarahOathFastingNotice(
    language: String,
): String =
    tr(
        language,
        en = "Fasting is applicable within this calculator only when inability to provide both food and clothing has been confirmed.",
        id = "Puasa dapat dipilih dalam kalkulator ini hanya apabila ketidakmampuan memberi makan maupun pakaian telah dipastikan.",
        ar = "يطبق الصيام في هذه الحاسبة عند تحقق العجز عن الإطعام والكسوة كليهما.",
        ms = "Puasa boleh dipilih dalam kalkulator ini hanya apabila ketidakmampuan memberi makan dan pakaian telah dipastikan.",
        ur = "اس کیلکولیٹر میں روزے کی صورت اسی وقت لاگو ہوتی ہے جب کھانا کھلانے اور کپڑے دینے دونوں کی عدم استطاعت کی تصدیق ہو۔",
        hi = "इस कैलकुलेटर में रोज़े का विकल्प तभी लागू होता है जब भोजन कराने और कपड़े देने दोनों में असमर्थता की पुष्टि हो।",
    )

// ──────────────────────────────────────────────
// Food and clothing parameters
// ──────────────────────────────────────────────

private fun kaffarahFoodQuantityLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food quantity",
        id = "Kuantitas makanan",
        ar = "مقدار الطعام",
        ms = "Kuantiti makanan",
        ur = "کھانے کی مقدار",
        hi = "भोजन की मात्रा",
    )

private fun kaffarahFoodQuantityDescription(
    language: String,
): String =
    tr(
        language,
        en = "Enter the applicable food quantity per recipient if known. No automatic unit conversion is performed.",
        id = "Masukkan kadar makanan yang berlaku untuk setiap penerima jika diketahui. Tidak ada konversi satuan otomatis.",
        ar = "أدخل مقدار الطعام المعتمد لكل مسكين إذا كنت تعرفه. لا يتم تحويل الوحدات تلقائيًا.",
        ms = "Masukkan kadar makanan yang berkenaan bagi setiap penerima jika diketahui. Tiada penukaran unit automatik.",
        ur = "معلوم ہونے کی صورت میں فی مستحق کھانے کی متعلقہ مقدار درج کریں۔ اکائیوں کی خودکار تبدیلی نہیں ہوتی۔",
        hi = "यदि ज्ञात हो तो प्रति प्राप्तकर्ता भोजन की लागू मात्रा दर्ज करें। इकाइयों का स्वचालित रूपांतरण नहीं होता।",
    )

private fun kaffarahFoodCostLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food cost per recipient",
        id = "Biaya makanan per penerima",
        ar = "تكلفة الطعام لكل مسكين",
        ms = "Kos makanan setiap penerima",
        ur = "فی مستحق کھانے کی لاگت",
        hi = "प्रति प्राप्तकर्ता भोजन का खर्च",
    )

private fun kaffarahClothingCostLabel(
    language: String,
): String =
    tr(
        language,
        en = "Clothing cost per recipient",
        id = "Biaya pakaian per penerima",
        ar = "تكلفة الكسوة لكل مسكين",
        ms = "Kos pakaian setiap penerima",
        ur = "فی مستحق کپڑوں کی لاگت",
        hi = "प्रति प्राप्तकर्ता कपड़ों का खर्च",
    )

private fun kaffarahClothingCostNotice(
    language: String,
): String =
    tr(
        language,
        en = "The estimated clothing cost is for budgeting. It is not permission to substitute clothing with money.",
        id = "Estimasi biaya pakaian digunakan untuk memperkirakan pengeluaran, bukan izin mengganti pakaian dengan uang.",
        ar = "التكلفة المقدرة للكسوة لأغراض تقدير النفقات، وليست إذنًا باستبدال الكسوة بالنقود.",
        ms = "Anggaran kos pakaian digunakan untuk menganggarkan perbelanjaan, bukan keizinan menggantikan pakaian dengan wang.",
        ur = "کپڑوں کی تخمینی لاگت اخراجات کے اندازے کے لیے ہے، کپڑوں کی جگہ رقم دینے کی اجازت نہیں۔",
        hi = "कपड़ों का अनुमानित खर्च बजट के लिए है, कपड़ों की जगह राशि देने की अनुमति नहीं।",
    )

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

private fun kaffarahFeedingResultLabel(
    language: String,
): String =
    tr(
        language,
        en = "Number of poor people to feed",
        id = "Jumlah orang miskin yang diberi makan",
        ar = "عدد المساكين المطلوب إطعامهم",
        ms = "Bilangan orang miskin yang diberi makan",
        ur = "کھانا کھلانے کے لیے مسکینوں کی تعداد",
        hi = "भोजन कराने के लिए ज़रूरतमंदों की संख्या",
    )

private fun kaffarahClothingResultLabel(
    language: String,
): String =
    tr(
        language,
        en = "Number of poor people to clothe",
        id = "Jumlah orang miskin yang diberi pakaian",
        ar = "عدد المساكين المطلوب كسوتهم",
        ms = "Bilangan orang miskin yang diberi pakaian",
        ur = "کپڑے دینے کے لیے مسکینوں کی تعداد",
        hi = "कपड़े देने के लिए ज़रूरतमंदों की संख्या",
    )

private fun kaffarahFastingResultLabel(
    language: String,
): String =
    tr(
        language,
        en = "Fasting duration",
        id = "Durasi puasa",
        ar = "مدة الصيام",
        ms = "Tempoh puasa",
        ur = "روزوں کی مدت",
        hi = "रोज़ों की अवधि",
    )

private fun kaffarahTotalFoodLabel(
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

private fun kaffarahConsecutiveLabel(
    language: String,
): String =
    tr(
        language,
        en = "Consecutive fasting",
        id = "Puasa berturut-turut",
        ar = "تتابع الصيام",
        ms = "Puasa berturut-turut",
        ur = "مسلسل روزے",
        hi = "लगातार रोज़े",
    )

private fun kaffarahConsecutiveValue(
    required: Boolean,
    language: String,
): String =
    if (required) {

        tr(
            language,
            en = "Required",
            id = "Wajib",
            ar = "واجب",
            ms = "Wajib",
            ur = "واجب",
            hi = "अनिवार्य",
        )

    } else {

        tr(
            language,
            en = "Not required under the supported opinion",
            id = "Tidak diwajibkan menurut pendapat yang digunakan",
            ar = "غير واجب وفق القول المعتمد في الحاسبة",
            ms = "Tidak diwajibkan menurut pandangan yang digunakan",
            ur = "اختیار کردہ فقہی رائے کے مطابق لازم نہیں",
            hi = "अपनाए गए फ़िक़्ही मत के अनुसार अनिवार्य नहीं",
        )
    }

private fun kaffarahNotDueLabel(
    language: String,
): String =
    tr(
        language,
        en = "Kaffarah not due",
        id = "Kafarat tidak wajib",
        ar = "الكفارة غير واجبة",
        ms = "Kafarah tidak wajib",
        ur = "کفارہ واجب نہیں",
        hi = "कफ़्फ़ारा अनिवार्य नहीं है",
    )

private fun kaffarahEstimateNotice(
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

// ──────────────────────────────────────────────
// Calculation reasons
// ──────────────────────────────────────────────

private fun CalculationReason.kaffarahReasonLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.ELIGIBILITY_NOT_MET ->
            tr(
                language,
                en = "Based on your confirmation, the conditions of obligation are not fulfilled.",
                id = "Berdasarkan konfirmasimu, syarat kewajiban kafarat tidak terpenuhi.",
                ar = "بناءً على إجابتك، لم تتحقق شروط وجوب الكفارة.",
                ms = "Berdasarkan pengesahanmu, syarat kewajipan kafarah tidak dipenuhi.",
                ur = "آپ کی تصدیق کے مطابق کفارے کے وجوب کی شرائط پوری نہیں ہیں۔",
                hi = "आपकी पुष्टि के अनुसार कफ़्फ़ारे की अनिवार्यता की शर्तें पूरी नहीं हैं।",
            )

        CalculationReason.ELIGIBILITY_UNKNOWN ->
            tr(
                language,
                en = "Confirm the obligation and relevant ability conditions before determining fulfillment.",
                id = "Pastikan kewajiban kafarat dan kemampuan yang terkait sebelum menentukan bentuk penunaian.",
                ar = "تحقق من وجوب الكفارة والقدرة على أدائها قبل تحديد طريقة الأداء.",
                ms = "Pastikan kewajipan kafarah dan kemampuan yang berkaitan sebelum menentukan cara penunaian.",
                ur = "ادائیگی کی صورت طے کرنے سے پہلے کفارے کے وجوب اور متعلقہ استطاعت کی تصدیق کریں۔",
                hi = "अदायगी का तरीका निर्धारित करने से पहले कफ़्फ़ारे के दायित्व और संबंधित सामर्थ्य की पुष्टि करें।",
            )

        CalculationReason.PAYMENT_NOT_PERMITTED ->
            tr(
                language,
                en = "Fasting cannot replace feeding or clothing while you are able to fulfill either of them under the supported method.",
                id = "Menurut metode yang digunakan, puasa tidak dapat menggantikan pemberian makan atau pakaian selama masih mampu menunaikan salah satunya.",
                ar = "وفق القول المعتمد في الحاسبة، لا ينتقل إلى الصيام مع القدرة على الإطعام أو الكسوة.",
                ms = "Menurut kaedah yang digunakan, puasa tidak boleh menggantikan pemberian makanan atau pakaian selagi mampu menunaikan salah satunya.",
                ur = "اختیار کردہ طریقے کے مطابق کھانا کھلانے یا کپڑے دینے کی استطاعت ہونے پر روزہ ان کی جگہ نہیں لے سکتا۔",
                hi = "अपनाई गई पद्धति के अनुसार भोजन कराने या कपड़े देने में सक्षम होने पर रोज़ा उनकी जगह नहीं ले सकता।",
            )

        CalculationReason.UNABLE_TO_FULFILL ->
            tr(
                language,
                en = "The selected form of fulfillment cannot be completed based on your answers. Consider other permitted options or seek further guidance. This does not mean the obligation is waived.",
                id = "Berdasarkan jawabanmu, bentuk penunaian yang dipilih tidak dapat dilakukan. Pertimbangkan pilihan lain yang diperbolehkan atau cari panduan lebih lanjut. Ini tidak berarti kewajiban kafarat gugur.",
                ar = "بناءً على إجاباتك، يتعذر أداء الكفارة بالطريقة المختارة. انظر في الخيارات الأخرى الجائزة أو اطلب مزيدًا من الإرشاد. ولا يعني ذلك سقوط الكفارة.",
                ms = "Berdasarkan jawapanmu, cara penunaian yang dipilih tidak dapat dilakukan. Pertimbangkan pilihan lain yang dibenarkan atau dapatkan panduan lanjut. Ini tidak bermakna kewajipan kafarah gugur.",
                ur = "آپ کے جوابات کے مطابق ادائیگی کی منتخب صورت ممکن نہیں۔ دیگر جائز صورتوں پر غور کریں یا مزید رہنمائی حاصل کریں۔ اس کا مطلب یہ نہیں کہ کفارہ ساقط ہو گیا ہے۔",
                hi = "आपके उत्तरों के अनुसार अदायगी का चुना हुआ तरीका संभव नहीं है। अन्य अनुमत विकल्पों पर विचार करें या अतिरिक्त मार्गदर्शन लें। इसका अर्थ यह नहीं कि कफ़्फ़ारे का दायित्व समाप्त हो गया है।",
            )

        CalculationReason.UNSUPPORTED_CONDITION ->
            calculatorUnsupportedLabel(language)

        else ->
            calculatorInvalidParametersLabel(language)
    }