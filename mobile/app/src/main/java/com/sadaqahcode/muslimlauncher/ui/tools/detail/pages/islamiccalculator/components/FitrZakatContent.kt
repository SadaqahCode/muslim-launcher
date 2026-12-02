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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FitrZakatForm
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.FitrZakatFulfillment
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.fitrZakatFoodUnits
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
internal fun FitrZakatContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.fitrZakatForm

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        FitrZakatResultContent(
            result = state.fitrZakatResult,
            form = form,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Eligibility
        // ──────────────────────────────────────

        CalculatorSection(
            title = fitrZakatEligibilitySectionLabel(
                language,
            ),
            description = fitrZakatEligibilityDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.peopleCount,
                onValueChange = { value ->

                    actions.onFitrZakatFormChange(
                        form.copy(
                            peopleCount = value,
                        ),
                    )
                },
                label = calculatorPeopleCountLabel(
                    language,
                ),
                language = language,
                colors = colors,
                integerOnly = true,
            )

            CalculatorConditionSelector(
                title = fitrZakatEligibilityQuestion(
                    language,
                ),
                selected = form.eligibility,
                onSelect = { status ->

                    actions.onFitrZakatFormChange(
                        form.copy(
                            eligibility = status,
                        ),
                    )
                },
                language = language,
                colors = colors,
            )
        }

        // ──────────────────────────────────────
        // Fulfillment
        // ──────────────────────────────────────

        CalculatorSection(
            title = calculatorFulfillmentLabel(
                language,
            ),
            description = fitrZakatFulfillmentDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = fitrZakatFulfillmentMethodLabel(
                    language,
                ),

                options = FitrZakatFulfillment
                    .values()
                    .toList(),

                selected = form.fulfillment,

                optionLabel = {

                    when (it) {

                        FitrZakatFulfillment.FOOD ->
                            calculatorFoodLabel(language)

                        FitrZakatFulfillment.CASH ->
                            calculatorCashLabel(language)
                    }
                },

                onSelect = { fulfillment ->

                    if (fulfillment != form.fulfillment) {

                        actions.onFitrZakatFormChange(
                            form.copy(
                                fulfillment = fulfillment,
                            ),
                        )
                    }
                },

                colors = colors,
            )

            when (form.fulfillment) {

                FitrZakatFulfillment.FOOD -> {

                    FitrZakatFoodFields(
                        state = state,
                        language = language,
                        actions = actions,
                        colors = colors,
                    )
                }

                FitrZakatFulfillment.CASH -> {

                    FitrZakatCashFields(
                        state = state,
                        language = language,
                        actions = actions,
                        colors = colors,
                    )
                }
            }
        }

        // ──────────────────────────────────────
        // Optional food cost estimate
        // ──────────────────────────────────────

        if (
            form.fulfillment ==
            FitrZakatFulfillment.FOOD
        ) {

            FitrZakatFoodCostSection(
                state = state,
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
                    IslamicCalculatorType.FITR_ZAKAT,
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
private fun FitrZakatFoodFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fitrZakatForm

    val selectedUnit = form.effectiveFoodUnit(
        preferredUnit =
            state.preferences.preferredFoodUnit,
    )

    CalculatorOptionSelector(
        title = calculatorFoodUnitLabel(language),

        options = fitrZakatFoodUnits,

        selected = selectedUnit,

        optionLabel = {
            it.calculatorUnitLabel(language)
        },

        onSelect = { unit ->

            if (unit != selectedUnit) {

                actions.onFitrZakatFormChange(
                    form.copy(
                        foodUnit = unit,
                        foodQuantityPerPerson = "",
                        estimatedCostPerPerson = "",
                    ),
                )

                actions.onFoodUnitChange(unit)
            }
        },

        colors = colors,
    )

    if (selectedUnit == FoodUnit.SA) {

        Text(
            text = fitrZakatOneSaDescription(
                language,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
        )

    } else {

        CalculatorAmountField(
            value = form.foodQuantityPerPerson,

            onValueChange = { value ->

                actions.onFitrZakatFormChange(
                    form.copy(
                        foodUnit = selectedUnit,
                        foodQuantityPerPerson = value,
                    ),
                )
            },

            label = "${calculatorQuantityPerPersonLabel(language)}" +
                    " (${selectedUnit.calculatorUnitSymbol(language)})",

            language = language,
            colors = colors,

            supportingText =
                fitrZakatFoodQuantityDescription(
                    language,
                ),
        )
    }
}

// ──────────────────────────────────────────────
// Cash fulfillment
// ──────────────────────────────────────────────

@Composable
private fun FitrZakatCashFields(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fitrZakatForm

    val currency = state.preferences.currency

    CalculatorConditionSelector(
        title = calculatorCashPermissionLabel(
            language,
        ),

        selected = form.cashPermission,

        onSelect = { status ->

            actions.onFitrZakatFormChange(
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
                text =
                    calculatorCashPermissionUnknownLabel(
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

                confirmChange =
                    currency != null,
            )

            CalculatorAmountField(
                value = form.cashAmountPerPerson,

                onValueChange = { value ->

                    actions.onFitrZakatFormChange(
                        form.copy(
                            cashAmountPerPerson = value,
                        ),
                    )
                },

                label = calculatorAmountPerPersonLabel(
                    language,
                ).withFitrCurrency(
                    currency?.currencyCode,
                ),

                language = language,
                colors = colors,

                enabled =
                    currency != null &&
                            !state.isPreferencesLoading,

                supportingText =
                    fitrZakatCashAmountDescription(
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
private fun FitrZakatFoodCostSection(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
) {
    val form = state.fitrZakatForm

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

            confirmChange =
                currency != null,
        )

        CalculatorAmountField(
            value = form.estimatedCostPerPerson,

            onValueChange = { value ->

                actions.onFitrZakatFormChange(
                    form.copy(
                        estimatedCostPerPerson = value,
                    ),
                )
            },

            label = fitrZakatCostPerPersonLabel(
                language,
            ).withFitrCurrency(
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
private fun FitrZakatResultContent(
    result: CalculationResult<FitrZakatResult>?,
    form: FitrZakatForm,
    language: String,
    colors: ColorScheme,
) {

    when (result) {

        null -> {

            val description = when {

                form.fulfillment ==
                        FitrZakatFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.NOT_MET -> {

                    calculatorCashNotPermittedLabel(
                        language,
                    )
                }

                form.fulfillment ==
                        FitrZakatFulfillment.CASH &&
                        form.cashPermission ==
                        ConditionStatus.UNKNOWN -> {

                    calculatorCashPermissionUnknownLabel(
                        language,
                    )
                }

                else ->
                    calculatorIncompleteLabel(language)
            }

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = description,
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            FitrZakatCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            FitrZakatCalculatedCard(
                result = result.value,
                language = language,
                colors = colors,
                estimated = true,
            )
        }

        is CalculationResult.NotDue -> {

            CalculatorResultCard(
                title = fitrZakatNotDueLabel(language),

                value = null,

                description =
                    fitrZakatNotDueDescription(
                        language,
                    ),

                colors = colors,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description =
                    fitrZakatEligibilityUnknownLabel(
                        language,
                    ),

                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description = result.reason
                    .fitrZakatErrorLabel(language),

                colors = colors,

                isError = true,
            )
        }

        is CalculationResult.Unsupported -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),

                value = null,

                description =
                    calculatorUnsupportedLabel(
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
private fun FitrZakatCalculatedCard(
    result: FitrZakatResult,
    language: String,
    colors: ColorScheme,
    estimated: Boolean = false,
) {

    val title = if (estimated) {

        fitrZakatEstimatedResultLabel(language)

    } else {

        fitrZakatResultLabel(language)
    }

    when (result) {

        is FitrZakatResult.Food -> {

            val breakdown = buildList {

                add(
                    calculatorPeopleCountLabel(language) to
                            result.peopleCount
                                .formatCalculatorCount(language),
                )

                add(
                    calculatorQuantityPerPersonLabel(language) to
                            result.quantityPerPerson
                                .formatCalculatorQuantity(language),
                )

                add(
                    calculatorFulfillmentLabel(language) to
                            calculatorFoodLabel(language),
                )

                result.estimatedTotalCost?.let { cost ->

                    add(
                        calculatorEstimatedCostLabel(language) to
                                cost.formatCalculatorAmount(
                                    language,
                                ),
                    )
                }
            }

            val description = if (estimated) {

                fitrZakatEstimateNotice(language)

            } else if (
                result.estimatedTotalCost != null
            ) {

                calculatorFoodCostNotice(language)

            } else {

                null
            }

            CalculatorResultCard(
                title = title,

                value = result.totalQuantity
                    .formatCalculatorQuantity(language),

                description = description,

                breakdownTitle =
                    calculatorBreakdownLabel(language),

                breakdown = breakdown,

                colors = colors,
            )
        }

        is FitrZakatResult.Cash -> {

            val breakdown = listOf(

                calculatorPeopleCountLabel(language) to
                        result.peopleCount
                            .formatCalculatorCount(language),

                calculatorAmountPerPersonLabel(language) to
                        result.amountPerPerson
                            .formatCalculatorAmount(language),

                calculatorFulfillmentLabel(language) to
                        calculatorCashLabel(language),
            )

            CalculatorResultCard(
                title = title,

                value = result.totalAmount
                    .formatCalculatorAmount(language),

                description = if (estimated) {

                    fitrZakatEstimateNotice(language)

                } else {

                    fitrZakatCashResultDescription(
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
// Currency label
// ──────────────────────────────────────────────

private fun String.withFitrCurrency(
    currencyCode: String?,
): String =
    if (currencyCode.isNullOrBlank()) {
        this
    } else {
        "$this ($currencyCode)"
    }

// ──────────────────────────────────────────────
// Eligibility labels
// ──────────────────────────────────────────────

private fun fitrZakatEligibilitySectionLabel(
    language: String,
): String =
    tr(
        language,
        en = "Eligibility",
        id = "Informasi kewajiban",
        ar = "شروط الوجوب",
        ms = "Maklumat kewajipan",
        ur = "وجوب کی معلومات",
        hi = "दायित्व की जानकारी",
    )

private fun fitrZakatEligibilityQuestion(
    language: String,
): String =
    tr(
        language,
        en = "Are the conditions for zakat al-fitr fulfilled?",
        id = "Apakah syarat wajib zakat fitrah telah terpenuhi?",
        ar = "هل تحققت شروط وجوب زكاة الفطر؟",
        ms = "Adakah syarat wajib zakat fitrah telah dipenuhi?",
        ur = "کیا زکوٰۃ الفطر کے وجوب کی شرائط پوری ہیں؟",
        hi = "क्या ज़कात-उल-फ़ित्र की अनिवार्यता की शर्तें पूरी हैं?",
    )

private fun fitrZakatEligibilityDescription(
    language: String,
): String =
    tr(
        language,
        en = "Include only people whose zakat al-fitr you are responsible for. Confirm the applicable conditions, including financial ability and the relevant time of obligation.",
        id = "Masukkan orang yang zakat fitrahnya menjadi tanggung jawabmu. Pastikan ketentuan yang berlaku, termasuk kemampuan finansial dan waktu mulai wajibnya zakat.",
        ar = "أدخل عدد الأشخاص الذين تجب عليك زكاة فطرهم، وتحقق من الشروط المعتمدة بما فيها القدرة المالية ووقت الوجوب.",
        ms = "Masukkan orang yang zakat fitrahnya menjadi tanggungjawabmu. Pastikan ketetapan yang berkenaan, termasuk kemampuan kewangan dan waktu wajib zakat.",
        ur = "صرف ان افراد کو شامل کریں جن کی زکوٰۃ الفطر آپ کے ذمے ہے۔ مالی استطاعت اور وقتِ وجوب سمیت متعلقہ شرائط کی تصدیق کریں۔",
        hi = "केवल उन लोगों को शामिल करें जिनकी ज़कात-उल-फ़ित्र आपके ज़िम्मे है। आर्थिक सामर्थ्य और दायित्व के समय सहित लागू शर्तों की पुष्टि करें।",
    )

// ──────────────────────────────────────────────
// Fulfillment labels
// ──────────────────────────────────────────────

private fun fitrZakatFulfillmentMethodLabel(
    language: String,
): String =
    tr(
        language,
        en = "How will you fulfill it?",
        id = "Bagaimana zakat akan ditunaikan?",
        ar = "كيف ستؤدي الزكاة؟",
        ms = "Bagaimanakah zakat akan ditunaikan?",
        ur = "آپ زکوٰۃ کیسے ادا کریں گے؟",
        hi = "आप ज़कात कैसे अदा करेंगे?",
    )

private fun fitrZakatFulfillmentDescription(
    language: String,
): String =
    tr(
        language,
        en = "The supported food calculation is based on one sa' per person. Scholars differ on payment in money.",
        id = "Perhitungan makanan yang didukung menggunakan kadar satu sha' per orang. Ulama berbeda pendapat mengenai pembayaran dengan uang.",
        ar = "يعتمد حساب الطعام المدعوم على صاع لكل شخص، وقد اختلف العلماء في دفع القيمة نقدًا.",
        ms = "Pengiraan makanan yang disokong menggunakan kadar satu sa' setiap orang. Ulama berbeza pandangan tentang pembayaran dengan wang.",
        ur = "کھانے کے حساب میں فی فرد ایک صاع کی مقدار استعمال ہوتی ہے۔ نقد ادائیگی کے بارے میں علما کی آرا مختلف ہیں۔",
        hi = "समर्थित भोजन गणना प्रति व्यक्ति एक सा की मात्रा पर आधारित है। नकद अदायगी पर विद्वानों के अलग-अलग मत हैं।",
    )

private fun fitrZakatOneSaDescription(
    language: String,
): String =
    tr(
        language,
        en = "1 sa' of food per person. Reference: Sahih al-Bukhari 1503.",
        id = "1 sha' makanan per orang. Referensi: Sahih al-Bukhari 1503.",
        ar = "صاع واحد من الطعام لكل شخص. المرجع: صحيح البخاري 1503.",
        ms = "1 sa' makanan bagi setiap orang. Rujukan: Sahih al-Bukhari 1503.",
        ur = "فی فرد ایک صاع کھانا۔ حوالہ: صحیح البخاری 1503۔",
        hi = "प्रति व्यक्ति एक सा भोजन। संदर्भ: सहीह अल-बुख़ारी 1503।",
    )

private fun fitrZakatFoodQuantityDescription(
    language: String,
): String =
    tr(
        language,
        en = "Enter the applicable equivalent of one sa' for the selected food and unit. No automatic conversion is performed.",
        id = "Masukkan nilai setara satu sha' yang berlaku untuk makanan dan satuan yang dipilih. Tidak ada konversi otomatis.",
        ar = "أدخل ما يعادل صاعًا وفق نوع الطعام ووحدة القياس المختارة. لا يتم التحويل تلقائيًا.",
        ms = "Masukkan nilai setara satu sa' yang berkenaan bagi makanan dan unit yang dipilih. Tiada penukaran automatik.",
        ur = "منتخب کھانے اور اکائی کے مطابق ایک صاع کے مساوی مقدار درج کریں۔ خودکار تبدیلی نہیں ہوتی۔",
        hi = "चुने गए भोजन और इकाई के अनुसार एक सा के बराबर मात्रा दर्ज करें। स्वचालित रूपांतरण नहीं होता।",
    )

private fun fitrZakatCashAmountDescription(
    language: String,
): String =
    tr(
        language,
        en = "Enter the applicable zakat al-fitr amount per person in the selected currency.",
        id = "Masukkan nominal zakat fitrah per orang yang berlaku dalam mata uang pilihan.",
        ar = "أدخل قيمة زكاة الفطر المعتمدة لكل شخص بالعملة المختارة.",
        ms = "Masukkan amaun zakat fitrah setiap orang yang berkenaan dalam mata wang pilihan.",
        ur = "منتخب کرنسی میں فی فرد زکوٰۃ الفطر کی متعلقہ رقم درج کریں۔",
        hi = "चुनी गई मुद्रा में प्रति व्यक्ति लागू ज़कात-उल-फ़ित्र की राशि दर्ज करें।",
    )

private fun fitrZakatCostPerPersonLabel(
    language: String,
): String =
    tr(
        language,
        en = "Food cost per person",
        id = "Biaya makanan per orang",
        ar = "تكلفة الطعام لكل شخص",
        ms = "Kos makanan setiap orang",
        ur = "فی فرد کھانے کی لاگت",
        hi = "प्रति व्यक्ति भोजन का खर्च",
    )

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

private fun fitrZakatResultLabel(
    language: String,
): String =
    tr(
        language,
        en = "Total zakat al-fitr",
        id = "Total zakat fitrah",
        ar = "إجمالي زكاة الفطر",
        ms = "Jumlah zakat fitrah",
        ur = "کل زکوٰۃ الفطر",
        hi = "कुल ज़कात-उल-फ़ित्र",
    )

private fun fitrZakatEstimatedResultLabel(
    language: String,
): String =
    tr(
        language,
        en = "Estimated zakat al-fitr",
        id = "Estimasi zakat fitrah",
        ar = "زكاة الفطر المقدرة",
        ms = "Anggaran zakat fitrah",
        ur = "تخمینی زکوٰۃ الفطر",
        hi = "अनुमानित ज़कात-उल-फ़ित्र",
    )

private fun fitrZakatEstimateNotice(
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

private fun fitrZakatCashResultDescription(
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

private fun fitrZakatNotDueLabel(
    language: String,
): String =
    tr(
        language,
        en = "Zakat al-fitr not due",
        id = "Zakat fitrah belum wajib",
        ar = "زكاة الفطر غير واجبة",
        ms = "Zakat fitrah belum wajib",
        ur = "زکوٰۃ الفطر واجب نہیں",
        hi = "ज़कात-उल-फ़ित्र अनिवार्य नहीं है",
    )

private fun fitrZakatNotDueDescription(
    language: String,
): String =
    tr(
        language,
        en = "The conditions of obligation are not fulfilled according to your confirmation.",
        id = "Syarat wajib zakat fitrah belum terpenuhi berdasarkan konfirmasimu.",
        ar = "لم تتحقق شروط الوجوب بناءً على إجابتك.",
        ms = "Syarat wajib zakat fitrah belum dipenuhi berdasarkan pengesahanmu.",
        ur = "آپ کی تصدیق کے مطابق وجوب کی شرائط پوری نہیں ہیں۔",
        hi = "आपकी पुष्टि के अनुसार दायित्व की शर्तें पूरी नहीं हैं।",
    )

private fun fitrZakatEligibilityUnknownLabel(
    language: String,
): String =
    tr(
        language,
        en = "Confirm the conditions of obligation before determining zakat al-fitr.",
        id = "Pastikan syarat wajib sebelum menentukan kewajiban zakat fitrah.",
        ar = "تحقق من شروط الوجوب قبل تحديد زكاة الفطر.",
        ms = "Pastikan syarat wajib sebelum menentukan kewajipan zakat fitrah.",
        ur = "زکوٰۃ الفطر کا تعین کرنے سے پہلے وجوب کی شرائط کی تصدیق کریں۔",
        hi = "ज़कात-उल-फ़ित्र का दायित्व निर्धारित करने से पहले उसकी शर्तों की पुष्टि करें।",
    )

// ──────────────────────────────────────────────
// Validation labels
// ──────────────────────────────────────────────

private fun CalculationReason.fitrZakatErrorLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.INVALID_QUANTITY ->
            tr(
                language,
                en = "The number of people must be greater than zero.",
                id = "Jumlah orang harus lebih besar dari nol.",
                ar = "يجب أن يكون عدد الأشخاص أكبر من صفر.",
                ms = "Bilangan orang mestilah lebih besar daripada sifar.",
                ur = "افراد کی تعداد صفر سے زیادہ ہونی چاہیے۔",
                hi = "लोगों की संख्या शून्य से अधिक होनी चाहिए।",
            )

        CalculationReason.PAYMENT_NOT_PERMITTED ->
            calculatorCashNotPermittedLabel(
                language,
            )

        else ->
            calculatorInvalidParametersLabel(
                language,
            )
    }