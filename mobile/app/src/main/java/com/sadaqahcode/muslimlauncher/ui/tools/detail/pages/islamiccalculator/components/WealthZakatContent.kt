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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatResult
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
internal fun WealthZakatContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.wealthZakatForm

    val currency = state.preferences.currency

    val currencyCode = currency?.currencyCode

    val selectedBasis =
        form.nisabBasis
            ?: state.preferences.preferredNisabBasis

    val enabled =
        currency != null &&
                !state.isPreferencesLoading

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        WealthZakatResultContent(
            result = state.wealthZakatResult,
            hasCurrency = currency != null,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Calculation settings
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatSettingsLabel(language),
            colors = colors,
        ) {

            CalculatorCurrencySelector(
                currency = currency,
                onCurrencyChange = {
                    actions.onCurrencyChange(it)
                },
                language = language,
                colors = colors,
                enabled = !state.isPreferencesLoading,
                confirmChange = currency != null,
            )
        }

        // ──────────────────────────────────────
        // Zakatable assets
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatAssetsLabel(language),
            description = wealthZakatAssetsDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.cash,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            cash = value,
                        ),
                    )
                },
                label = wealthZakatCashLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.savings,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            savings = value,
                        ),
                    )
                },
                label = wealthZakatSavingsLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.goldValue,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            goldValue = value,
                        ),
                    )
                },
                label = wealthZakatGoldValueLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.silverValue,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            silverValue = value,
                        ),
                    )
                },
                label = wealthZakatSilverValueLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            Text(
                text = wealthZakatMetalsDescription(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        // ──────────────────────────────────────
        // Deductible liabilities
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatDeductionsLabel(language),
            description =
                wealthZakatDeductionsDescription(
                    language,
                ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.deductibleLiabilities,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            deductibleLiabilities = value,
                        ),
                    )
                },
                label = wealthZakatLiabilitiesLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )
        }

        // ──────────────────────────────────────
        // Nisab and haul
        // ──────────────────────────────────────

        CalculatorSection(
            title = wealthZakatConditionsLabel(language),
            description = wealthZakatMethodDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorOptionSelector(
                title = wealthZakatNisabBasisLabel(
                    language,
                ),
                options = NisabBasis
                    .values()
                    .toList(),

                selected = selectedBasis,

                optionLabel = {
                    it.wealthZakatNisabBasisLabel(
                        language,
                    )
                },

                onSelect = { basis ->

                    if (basis != selectedBasis) {

                        actions.onWealthZakatFormChange(
                            form.copy(
                                nisabBasis = basis,
                                nisabAmount = "",
                            ),
                        )

                        // Save only the preferred basis.
                        // The entered nisab amount is session-only.
                        actions.onNisabBasisChange(basis)
                    }
                },

                colors = colors,
                enabled = !state.isPreferencesLoading,
            )

            CalculatorAmountField(
                value = form.nisabAmount,
                onValueChange = { value ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            nisabBasis = selectedBasis,
                            nisabAmount = value,
                        ),
                    )
                },
                label = wealthZakatNisabAmountLabel(
                    language,
                ).withWealthCurrency(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled &&
                        selectedBasis != null,
                supportingText =
                    wealthZakatNisabDescription(
                        language,
                    ),
            )

            CalculatorOptionSelector(
                title = wealthZakatHaulLabel(language),
                options = listOf(
                    ConditionStatus.MET,
                    ConditionStatus.NOT_MET,
                    ConditionStatus.UNKNOWN,
                ),
                selected = form.haulStatus,
                optionLabel = {
                    it.wealthZakatConditionLabel(
                        language,
                    )
                },
                onSelect = { status ->

                    actions.onWealthZakatFormChange(
                        form.copy(
                            haulStatus = status,
                        ),
                    )
                },
                colors = colors,
            )

            Text(
                text = wealthZakatHaulDescription(
                    language,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.WEALTH_ZAKAT,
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
private fun WealthZakatResultContent(
    result: CalculationResult<WealthZakatResult>?,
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
                    wealthZakatCurrencyRequiredLabel(
                        language,
                    )
                },
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            WealthZakatCalculatedCard(
                result = result.value,
                title = wealthZakatResultLabel(language),
                description =
                    wealthZakatCalculatedDescription(
                        language,
                    ),
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            WealthZakatCalculatedCard(
                result = result.value,
                title = wealthZakatEstimatedLabel(
                    language,
                ),
                description =
                    wealthZakatEstimatedDescription(
                        language,
                    ),
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.NotDue -> {

            val description = result.reason
                .wealthZakatReasonLabel(language)

            val details = result.details

            if (details != null) {

                WealthZakatCalculatedCard(
                    result = details,
                    title = wealthZakatNotDueLabel(
                        language,
                    ),
                    description = description,
                    language = language,
                    colors = colors,
                )

            } else {

                CalculatorResultCard(
                    title = wealthZakatNotDueLabel(
                        language,
                    ),
                    value = null,
                    description = description,
                    colors = colors,
                )
            }
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = result.reason
                    .wealthZakatReasonLabel(language),
                colors = colors,
            )
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = result.reason
                    .wealthZakatReasonLabel(language),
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
private fun WealthZakatCalculatedCard(
    result: WealthZakatResult,
    title: String,
    language: String,
    colors: ColorScheme,
    description: String? = null,
) {
    val currency = result.currency

    val breakdown = listOf(

        wealthZakatTotalAssetsLabel(language) to
                formatCalculatorMoney(
                    amount = result.totalAssets,
                    currency = currency,
                    language = language,
                ),

        wealthZakatLiabilitiesLabel(language) to
                formatCalculatorMoney(
                    amount = result.deductibleLiabilities,
                    currency = currency,
                    language = language,
                ),

        wealthZakatNetAssetsLabel(language) to
                formatCalculatorMoney(
                    amount = result.netAssets,
                    currency = currency,
                    language = language,
                ),

        wealthZakatNisabBasisLabel(language) to
                result.nisabBasis
                    .wealthZakatNisabBasisLabel(language),

        wealthZakatNisabAmountLabel(language) to
                formatCalculatorMoney(
                    amount = result.nisabAmount,
                    currency = currency,
                    language = language,
                ),

        wealthZakatRateLabel(language) to
                formatCalculatorPercent(
                    rate = result.zakatRate,
                    language = language,
                ),
    )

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
// Currency label formatting
// ──────────────────────────────────────────────

private fun String.withWealthCurrency(
    currencyCode: String?,
): String =
    if (currencyCode.isNullOrBlank()) {
        this
    } else {
        "$this ($currencyCode)"
    }

// ──────────────────────────────────────────────
// Settings
// ──────────────────────────────────────────────

private fun wealthZakatSettingsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Calculation settings",
        id = "Pengaturan perhitungan",
        ar = "إعدادات الحساب",
        ms = "Tetapan pengiraan",
        ur = "حساب کی ترتیبات",
        hi = "गणना की सेटिंग्स",
    )

private fun wealthZakatCurrencyRequiredLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Choose a currency to begin.",
        id = "Pilih mata uang untuk memulai.",
        ar = "اختر العملة للبدء.",
        ms = "Pilih mata wang untuk bermula.",
        ur = "شروع کرنے کے لیے کرنسی منتخب کریں۔",
        hi = "शुरू करने के लिए मुद्रा चुनें।",
    )

// ──────────────────────────────────────────────
// Assets
// ──────────────────────────────────────────────

private fun wealthZakatAssetsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Zakatable assets",
        id = "Harta yang dikenai zakat",
        ar = "الأموال الخاضعة للزكاة",
        ms = "Harta yang dikenakan zakat",
        ur = "قابلِ زکوٰۃ اثاثے",
        hi = "ज़कात योग्य संपत्ति",
    )

private fun wealthZakatAssetsDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Enter eligible assets without counting any asset twice. Complete at least one asset field.",
        id = "Masukkan harta yang memenuhi ketentuan zakat tanpa menghitung harta yang sama dua kali. Isi minimal satu kolom harta.",
        ar = "أدخل الأموال التي تنطبق عليها أحكام الزكاة دون احتساب أي مال مرتين. املأ حقلًا واحدًا على الأقل.",
        ms = "Masukkan harta yang memenuhi ketetapan zakat tanpa mengira harta yang sama dua kali. Isi sekurang-kurangnya satu ruangan harta.",
        ur = "قابلِ زکوٰۃ اثاثے درج کریں اور کسی اثاثے کو دو مرتبہ شمار نہ کریں۔ کم از کم ایک خانہ پُر کریں۔",
        hi = "ज़कात योग्य संपत्ति दर्ज करें और किसी संपत्ति को दो बार न गिनें। कम से कम एक संपत्ति फ़ील्ड भरें।",
    )

private fun wealthZakatCashLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Cash",
        id = "Uang tunai",
        ar = "النقد",
        ms = "Wang tunai",
        ur = "نقد رقم",
        hi = "नकद राशि",
    )

private fun wealthZakatSavingsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Savings",
        id = "Tabungan",
        ar = "المدخرات",
        ms = "Simpanan",
        ur = "بچت",
        hi = "बचत",
    )

private fun wealthZakatGoldValueLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Gold value",
        id = "Nilai emas",
        ar = "قيمة الذهب",
        ms = "Nilai emas",
        ur = "سونے کی مالیت",
        hi = "सोने का मूल्य",
    )

private fun wealthZakatSilverValueLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Silver value",
        id = "Nilai perak",
        ar = "قيمة الفضة",
        ms = "Nilai perak",
        ur = "چاندی کی مالیت",
        hi = "चाँदी का मूल्य",
    )

private fun wealthZakatMetalsDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Enter the monetary value of eligible gold and silver, not their weight.",
        id = "Masukkan nilai uang dari emas dan perak yang dikenai zakat, bukan beratnya.",
        ar = "أدخل القيمة النقدية للذهب والفضة الخاضعين للزكاة، وليس وزنهما.",
        ms = "Masukkan nilai wang bagi emas dan perak yang dikenakan zakat, bukan beratnya.",
        ur = "قابلِ زکوٰۃ سونے اور چاندی کی مالیت درج کریں، وزن نہیں۔",
        hi = "ज़कात योग्य सोने और चाँदी का मौद्रिक मूल्य दर्ज करें, उनका वज़न नहीं।",
    )

// ──────────────────────────────────────────────
// Deductions
// ──────────────────────────────────────────────

private fun wealthZakatDeductionsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Deductions",
        id = "Pengurangan",
        ar = "الخصومات",
        ms = "Potongan",
        ur = "کٹوتیاں",
        hi = "कटौतियाँ",
    )

private fun wealthZakatLiabilitiesLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Deductible liabilities",
        id = "Utang yang dapat dikurangkan",
        ar = "الديون القابلة للخصم",
        ms = "Hutang yang boleh ditolak",
        ur = "قابلِ کٹوتی قرض",
        hi = "कटौती योग्य कर्ज़",
    )

private fun wealthZakatDeductionsDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Include only liabilities that may be deducted under the applicable zakat method.",
        id = "Masukkan hanya utang yang boleh dikurangkan menurut metode zakat yang berlaku.",
        ar = "أدخل فقط الديون التي يجوز خصمها وفق طريقة حساب الزكاة المعتمدة.",
        ms = "Masukkan hanya hutang yang boleh ditolak mengikut kaedah zakat yang berkenaan.",
        ur = "صرف وہ قرض درج کریں جن کی کٹوتی متعلقہ طریقۂ زکوٰۃ کے مطابق جائز ہے۔",
        hi = "केवल वही कर्ज़ दर्ज करें जिनकी कटौती लागू ज़कात पद्धति के अनुसार अनुमत है।",
    )

// ──────────────────────────────────────────────
// Nisab and haul
// ──────────────────────────────────────────────

private fun wealthZakatConditionsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Nisab and haul",
        id = "Nisab dan haul",
        ar = "النصاب والحول",
        ms = "Nisab dan haul",
        ur = "نصاب اور حول",
        hi = "निसाब और हौल",
    )

private fun wealthZakatMethodDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "This calculator combines eligible assets and applies the entered nisab after permitted deductions.",
        id = "Kalkulator ini menggabungkan harta yang memenuhi ketentuan dan menggunakan nilai nisab yang dimasukkan setelah pengurangan yang diperbolehkan.",
        ar = "تجمع هذه الحاسبة الأموال المستوفية للشروط وتقارن قيمتها بالنصاب المدخل بعد الخصومات المسموح بها.",
        ms = "Kalkulator ini menggabungkan harta yang memenuhi syarat dan menggunakan nilai nisab yang dimasukkan selepas potongan yang dibenarkan.",
        ur = "یہ کیلکولیٹر قابلِ زکوٰۃ اثاثوں کو جمع کرتا ہے اور جائز کٹوتیوں کے بعد درج کردہ نصاب استعمال کرتا ہے۔",
        hi = "यह कैलकुलेटर योग्य संपत्ति को जोड़ता है और अनुमत कटौतियों के बाद दर्ज किए गए निसाब का उपयोग करता है।",
    )

private fun wealthZakatNisabBasisLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Nisab basis",
        id = "Dasar nisab",
        ar = "أساس النصاب",
        ms = "Asas nisab",
        ur = "نصاب کی بنیاد",
        hi = "निसाब का आधार",
    )

private fun NisabBasis.wealthZakatNisabBasisLabel(
    language: String,
): String =
    when (this) {

        NisabBasis.GOLD ->
            tr(
                language = language,
                en = "Gold",
                id = "Emas",
                ar = "الذهب",
                ms = "Emas",
                ur = "سونا",
                hi = "सोना",
            )

        NisabBasis.SILVER ->
            tr(
                language = language,
                en = "Silver",
                id = "Perak",
                ar = "الفضة",
                ms = "Perak",
                ur = "چاندی",
                hi = "चाँदी",
            )
    }

private fun wealthZakatNisabAmountLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Nisab amount",
        id = "Nilai nisab",
        ar = "قيمة النصاب",
        ms = "Nilai nisab",
        ur = "نصاب کی مالیت",
        hi = "निसाब की राशि",
    )

private fun wealthZakatNisabDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Enter the applicable nisab value in the selected currency. Use the value corresponding to the selected basis.",
        id = "Masukkan nilai nisab yang berlaku dalam mata uang pilihan sesuai dasar nisab yang dipilih.",
        ar = "أدخل قيمة النصاب المعتمدة بالعملة المختارة وفق أساس النصاب المحدد.",
        ms = "Masukkan nilai nisab yang berkenaan dalam mata wang pilihan mengikut asas nisab yang dipilih.",
        ur = "منتخب کرنسی میں منتخب بنیاد کے مطابق نصاب کی مالیت درج کریں۔",
        hi = "चुनी गई मुद्रा में चयनित आधार के अनुसार लागू निसाब की राशि दर्ज करें।",
    )

private fun wealthZakatHaulLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Has the required haul been completed?",
        id = "Apakah haul telah terpenuhi?",
        ar = "هل اكتمل الحول المطلوب؟",
        ms = "Adakah haul telah mencukupi?",
        ur = "کیا مطلوبہ حول مکمل ہو چکا ہے؟",
        hi = "क्या आवश्यक हौल पूरा हो गया है?",
    )

private fun wealthZakatHaulDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Haul refers to the required lunar-year period. Confirm that the included wealth satisfies the applicable conditions.",
        id = "Haul mengacu pada jangka waktu satu tahun Hijriah yang disyaratkan. Pastikan harta yang dimasukkan memenuhi ketentuan yang berlaku.",
        ar = "الحول هو المدة القمرية المطلوبة. تأكد من أن الأموال المدخلة تستوفي الشروط المعتمدة.",
        ms = "Haul merujuk kepada tempoh satu tahun Hijrah yang disyaratkan. Pastikan harta yang dimasukkan memenuhi ketetapan yang berkenaan.",
        ur = "حول سے مراد مطلوبہ قمری سال کی مدت ہے۔ یقینی بنائیں کہ درج کردہ مال متعلقہ شرائط پوری کرتا ہے۔",
        hi = "हौल से आशय आवश्यक हिजरी वर्ष की अवधि है। सुनिश्चित करें कि दर्ज संपत्ति लागू शर्तों को पूरा करती है।",
    )

private fun ConditionStatus.wealthZakatConditionLabel(
    language: String,
): String =
    when (this) {

        ConditionStatus.MET ->
            tr(
                language = language,
                en = "Yes",
                id = "Ya",
                ar = "نعم",
                ms = "Ya",
                ur = "ہاں",
                hi = "हाँ",
            )

        ConditionStatus.NOT_MET ->
            tr(
                language = language,
                en = "No",
                id = "Tidak",
                ar = "لا",
                ms = "Tidak",
                ur = "نہیں",
                hi = "नहीं",
            )

        ConditionStatus.UNKNOWN ->
            tr(
                language = language,
                en = "Not sure",
                id = "Tidak tahu",
                ar = "غير متأكد",
                ms = "Tidak pasti",
                ur = "یقین نہیں",
                hi = "पता नहीं",
            )
    }

// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

private fun wealthZakatResultLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Zakat amount",
        id = "Jumlah zakat",
        ar = "مقدار الزكاة",
        ms = "Jumlah zakat",
        ur = "زکوٰۃ کی رقم",
        hi = "ज़कात की राशि",
    )

private fun wealthZakatCalculatedDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Based on the entered assets, nisab, deductions, and confirmed haul.",
        id = "Berdasarkan harta, nisab, pengurangan, dan haul yang telah dikonfirmasi.",
        ar = "بناءً على الأموال والنصاب والخصومات المدخلة والحول المؤكد.",
        ms = "Berdasarkan harta, nisab, potongan dan haul yang telah disahkan.",
        ur = "درج کردہ اثاثوں، نصاب، کٹوتیوں اور تصدیق شدہ حول کی بنیاد پر۔",
        hi = "दर्ज संपत्ति, निसाब, कटौतियों और पुष्टि किए गए हौल के आधार पर।",
    )

private fun wealthZakatEstimatedLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Estimated zakat",
        id = "Estimasi zakat",
        ar = "الزكاة المقدرة",
        ms = "Anggaran zakat",
        ur = "تخمینی زکوٰۃ",
        hi = "अनुमानित ज़कात",
    )

private fun wealthZakatEstimatedDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "An estimate, not a confirmed obligation.",
        id = "Estimasi, bukan kewajiban yang telah dipastikan.",
        ar = "تقدير وليس واجبًا مؤكدًا.",
        ms = "Anggaran, bukan kewajipan yang telah dipastikan.",
        ur = "یہ تخمینہ ہے، حتمی واجب نہیں۔",
        hi = "यह एक अनुमान है, निश्चित दायित्व नहीं।",
    )

private fun wealthZakatNotDueLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Zakat not due",
        id = "Zakat belum wajib",
        ar = "الزكاة غير واجبة",
        ms = "Zakat belum wajib",
        ur = "زکوٰۃ واجب نہیں",
        hi = "ज़कात अनिवार्य नहीं है",
    )

// ──────────────────────────────────────────────
// Breakdown labels
// ──────────────────────────────────────────────

private fun wealthZakatTotalAssetsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Total assets",
        id = "Total harta",
        ar = "إجمالي الأموال",
        ms = "Jumlah harta",
        ur = "کل اثاثے",
        hi = "कुल संपत्ति",
    )

private fun wealthZakatNetAssetsLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Net assets",
        id = "Harta bersih",
        ar = "صافي الأموال",
        ms = "Harta bersih",
        ur = "خالص اثاثے",
        hi = "शुद्ध संपत्ति",
    )

private fun wealthZakatRateLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Zakat rate",
        id = "Kadar zakat",
        ar = "نسبة الزكاة",
        ms = "Kadar zakat",
        ur = "شرح زکوٰۃ",
        hi = "ज़कात की दर",
    )

// ──────────────────────────────────────────────
// Calculation reasons
// ──────────────────────────────────────────────

private fun CalculationReason.wealthZakatReasonLabel(
    language: String,
): String =
    when (this) {

        CalculationReason.BELOW_NISAB ->
            tr(
                language = language,
                en = "Net assets are below the entered nisab under this calculation method.",
                id = "Harta bersih belum mencapai nisab yang dimasukkan berdasarkan metode perhitungan ini.",
                ar = "صافي الأموال دون النصاب المدخل وفق طريقة الحساب هذه.",
                ms = "Harta bersih belum mencapai nisab yang dimasukkan berdasarkan kaedah pengiraan ini.",
                ur = "اس طریقۂ حساب کے مطابق خالص اثاثے درج کردہ نصاب سے کم ہیں۔",
                hi = "इस गणना पद्धति के अनुसार शुद्ध संपत्ति दर्ज किए गए निसाब से कम है।",
            )

        CalculationReason.HAUL_NOT_MET ->
            tr(
                language = language,
                en = "The required haul has not been completed.",
                id = "Haul yang disyaratkan belum terpenuhi.",
                ar = "لم يكتمل الحول المطلوب.",
                ms = "Haul yang disyaratkan belum mencukupi.",
                ur = "مطلوبہ حول ابھی مکمل نہیں ہوا۔",
                hi = "आवश्यक हौल अभी पूरा नहीं हुआ है।",
            )

        CalculationReason.ELIGIBILITY_UNKNOWN ->
            tr(
                language = language,
                en = "Confirm the haul before determining whether zakat is due.",
                id = "Pastikan status haul sebelum menentukan kewajiban zakat.",
                ar = "تحقق من اكتمال الحول قبل تحديد وجوب الزكاة.",
                ms = "Pastikan status haul sebelum menentukan kewajipan zakat.",
                ur = "زکوٰۃ کے وجوب کا تعین کرنے سے پہلے حول کی تصدیق کریں۔",
                hi = "ज़कात का दायित्व निर्धारित करने से पहले हौल की पुष्टि करें।",
            )

        CalculationReason.INVALID_NISAB ->
            tr(
                language = language,
                en = "Nisab must be greater than zero.",
                id = "Nisab harus lebih besar dari nol.",
                ar = "يجب أن يكون النصاب أكبر من صفر.",
                ms = "Nisab mestilah lebih besar daripada sifar.",
                ur = "نصاب صفر سے زیادہ ہونا چاہیے۔",
                hi = "निसाब शून्य से अधिक होना चाहिए।",
            )

        CalculationReason.INVALID_AMOUNT ->
            tr(
                language = language,
                en = "Assets and liabilities cannot be negative.",
                id = "Harta dan utang tidak boleh bernilai negatif.",
                ar = "لا يجوز أن تكون قيم الأموال والديون سالبة.",
                ms = "Harta dan hutang tidak boleh bernilai negatif.",
                ur = "اثاثوں اور قرض کی مالیت منفی نہیں ہو سکتی۔",
                hi = "संपत्ति और कर्ज़ की राशि ऋणात्मक नहीं हो सकती।",
            )

        else ->
            tr(
                language = language,
                en = "Check the calculation parameters.",
                id = "Periksa kembali parameter perhitungan.",
                ar = "تحقق من معلمات الحساب.",
                ms = "Semak semula parameter pengiraan.",
                ur = "حساب کے پیرامیٹرز دوبارہ چیک کریں۔",
                hi = "गणना के पैरामीटर दोबारा जाँचें।",
            )
    }