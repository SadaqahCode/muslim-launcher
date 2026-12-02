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
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatPeriod
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
internal fun IncomeZakatContent(
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    colors: ColorScheme,
    lcColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val form = state.incomeZakatForm

    val currency = state.preferences.currency

    val currencyCode = currency?.currencyCode

    val hasCurrency = currency != null

    val enabled =
        hasCurrency && !state.isPreferencesLoading

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        // ──────────────────────────────────────
        // Result
        // ──────────────────────────────────────

        IncomeZakatResultContent(
            result = state.incomeZakatResult,
            hasCurrency = hasCurrency,
            language = language,
            colors = colors,
        )

        // ──────────────────────────────────────
        // Calculation settings
        // ──────────────────────────────────────

        CalculatorSection(
            title = incomeZakatSettingsLabel(language),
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

            CalculatorOptionSelector(
                title = incomeZakatPeriodLabel(language),
                options = IncomeZakatPeriod
                    .values()
                    .toList(),
                selected = form.period,
                optionLabel = {
                    it.incomeZakatPeriodLabel(language)
                },
                onSelect = { period ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            period = period,
                        ),
                    )
                },
                colors = colors,
            )

            if (
                form.period == IncomeZakatPeriod.MONTHLY
            ) {

                Text(
                    text = incomeZakatMonthlyDescription(
                        language,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // ──────────────────────────────────────
        // Income
        // ──────────────────────────────────────

        CalculatorSection(
            title = incomeZakatIncomeLabel(language),
            description = incomeZakatMethodDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.regularIncome,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            regularIncome = value,
                        ),
                    )
                },
                label = incomeZakatRegularIncomeLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
            )

            CalculatorAmountField(
                value = form.additionalIncome,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            additionalIncome = value,
                        ),
                    )
                },
                label = incomeZakatAdditionalIncomeLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
            )

            CalculatorAmountField(
                value = form.deductibleExpenses,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            deductibleExpenses = value,
                        ),
                    )
                },
                label = incomeZakatDeductionsLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                optional = true,
                supportingText =
                    incomeZakatDeductionsDescription(
                        language,
                    ),
            )
        }

        // ──────────────────────────────────────
        // Nisab
        // ──────────────────────────────────────

        CalculatorSection(
            title = incomeZakatNisabLabel(language),
            description = incomeZakatNisabDescription(
                language,
            ),
            colors = colors,
        ) {

            CalculatorAmountField(
                value = form.annualNisab,
                onValueChange = { value ->

                    actions.onIncomeZakatFormChange(
                        form.copy(
                            annualNisab = value,
                        ),
                    )
                },
                label = incomeZakatAnnualNisabLabel(
                    language,
                ).withCurrencyCode(currencyCode),
                language = language,
                colors = colors,
                enabled = enabled,
                supportingText = incomeZakatNisabInputHint(
                    language,
                ),
            )
        }

        // ──────────────────────────────────────
        // Reset
        // ──────────────────────────────────────

        TextButton(
            onClick = {

                actions.onResetCalculator(
                    IslamicCalculatorType.INCOME_ZAKAT,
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
private fun IncomeZakatResultContent(
    result: CalculationResult<IncomeZakatResult>?,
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

                    incomeZakatCurrencyRequiredLabel(
                        language,
                    )
                },
                colors = colors,
            )
        }

        is CalculationResult.Calculated -> {

            IncomeZakatCalculatedCard(
                result = result.value,
                title = incomeZakatAnnualResultLabel(
                    language,
                ),
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.Estimated -> {

            val value = result.value

            val belowNisab =
                value.annualNetIncome < value.annualNisab

            IncomeZakatCalculatedCard(
                result = value,
                title = incomeZakatMonthlyResultLabel(
                    language,
                ),
                description = if (belowNisab) {

                    incomeZakatProjectedBelowNisabLabel(
                        language,
                    )

                } else {

                    incomeZakatMonthlyEstimateLabel(
                        language,
                    )
                },
                language = language,
                colors = colors,
            )
        }

        is CalculationResult.NotDue -> {

            val details = result.details

            if (details != null) {

                IncomeZakatCalculatedCard(
                    result = details,
                    title = incomeZakatNotDueLabel(
                        language,
                    ),
                    description =
                        incomeZakatNotDueDescription(
                            language,
                        ),
                    language = language,
                    colors = colors,
                )

            } else {

                CalculatorResultCard(
                    title = incomeZakatNotDueLabel(
                        language,
                    ),
                    value = null,
                    description =
                        incomeZakatNotDueDescription(
                            language,
                        ),
                    colors = colors,
                )
            }
        }

        is CalculationResult.Invalid -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description = result.reason
                    .incomeZakatErrorLabel(language),
                colors = colors,
                isError = true,
            )
        }

        is CalculationResult.Undetermined -> {

            CalculatorResultCard(
                title = calculatorResultLabel(language),
                value = null,
                description =
                    calculatorUndeterminedLabel(language),
                colors = colors,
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
private fun IncomeZakatCalculatedCard(
    result: IncomeZakatResult,
    title: String,
    language: String,
    colors: ColorScheme,
    description: String? = null,
) {
    val currency = result.currency

    val monthly =
        result.period == IncomeZakatPeriod.MONTHLY

    val breakdown = buildList {

        add(
            incomeZakatTotalIncomeLabel(language) to
                    formatCalculatorMoney(
                        amount = result.totalIncome,
                        currency = currency,
                        language = language,
                    ),
        )

        add(
            incomeZakatDeductionsLabel(language) to
                    formatCalculatorMoney(
                        amount = result.deductibleExpenses,
                        currency = currency,
                        language = language,
                    ),
        )

        add(
            incomeZakatNetIncomeLabel(language) to
                    formatCalculatorMoney(
                        amount = result.netIncome,
                        currency = currency,
                        language = language,
                    ),
        )

        if (monthly) {

            add(
                incomeZakatProjectedIncomeLabel(language) to
                        formatCalculatorMoney(
                            amount = result.annualNetIncome,
                            currency = currency,
                            language = language,
                        ),
            )
        }

        add(
            incomeZakatAnnualNisabLabel(language) to
                    formatCalculatorMoney(
                        amount = result.annualNisab,
                        currency = currency,
                        language = language,
                    ),
        )

        add(
            incomeZakatRateLabel(language) to
                    formatCalculatorPercent(
                        rate = result.zakatRate,
                        language = language,
                    ),
        )

        if (monthly) {

            add(
                incomeZakatProjectedZakatLabel(language) to
                        formatCalculatorMoney(
                            amount = result.annualZakatAmount,
                            currency = currency,
                            language = language,
                        ),
            )
        }
    }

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
// Label formatting
// ──────────────────────────────────────────────

private fun String.withCurrencyCode(
    currencyCode: String?,
): String =
    if (currencyCode.isNullOrBlank()) {
        this
    } else {
        "$this ($currencyCode)"
    }

// ──────────────────────────────────────────────
// Settings labels
// ──────────────────────────────────────────────

private fun incomeZakatSettingsLabel(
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

private fun incomeZakatPeriodLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Income period",
        id = "Periode penghasilan",
        ar = "فترة الدخل",
        ms = "Tempoh pendapatan",
        ur = "آمدنی کی مدت",
        hi = "आमदनी की अवधि",
    )

private fun IncomeZakatPeriod.incomeZakatPeriodLabel(
    language: String,
): String =
    when (this) {

        IncomeZakatPeriod.MONTHLY ->
            tr(
                language = language,
                en = "Monthly",
                id = "Bulanan",
                ar = "شهري",
                ms = "Bulanan",
                ur = "ماہانہ",
                hi = "मासिक",
            )

        IncomeZakatPeriod.ANNUAL ->
            tr(
                language = language,
                en = "Annual",
                id = "Tahunan",
                ar = "سنوي",
                ms = "Tahunan",
                ur = "سالانہ",
                hi = "वार्षिक",
            )
    }

private fun incomeZakatMonthlyDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Monthly estimates assume the same income and deductions for all twelve months.",
        id = "Estimasi bulanan mengasumsikan penghasilan dan pengurangan yang sama selama dua belas bulan.",
        ar = "يفترض التقدير الشهري ثبات الدخل والخصومات خلال الأشهر الاثني عشر.",
        ms = "Anggaran bulanan mengandaikan pendapatan dan potongan yang sama sepanjang dua belas bulan.",
        ur = "ماہانہ تخمینہ بارہ مہینوں میں یکساں آمدنی اور کٹوتیوں پر مبنی ہے۔",
        hi = "मासिक अनुमान बारह महीनों की समान आमदनी और कटौतियों पर आधारित है।",
    )

// ──────────────────────────────────────────────
// Income labels
// ──────────────────────────────────────────────

private fun incomeZakatIncomeLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Income",
        id = "Penghasilan",
        ar = "الدخل",
        ms = "Pendapatan",
        ur = "آمدنی",
        hi = "आमदनी",
    )

private fun incomeZakatRegularIncomeLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Regular income",
        id = "Penghasilan rutin",
        ar = "الدخل المنتظم",
        ms = "Pendapatan tetap",
        ur = "باقاعدہ آمدنی",
        hi = "नियमित आमदनी",
    )

private fun incomeZakatAdditionalIncomeLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Additional income",
        id = "Penghasilan tambahan",
        ar = "الدخل الإضافي",
        ms = "Pendapatan tambahan",
        ur = "اضافی آمدنی",
        hi = "अतिरिक्त आमदनी",
    )

private fun incomeZakatDeductionsLabel(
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

private fun incomeZakatDeductionsDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Include only deductions permitted by the applicable zakat method.",
        id = "Masukkan hanya pengurangan yang diperbolehkan menurut metode zakat yang berlaku.",
        ar = "أدخل فقط الخصومات المسموح بها وفق طريقة حساب الزكاة المعتمدة.",
        ms = "Masukkan hanya potongan yang dibenarkan mengikut kaedah zakat yang berkenaan.",
        ur = "صرف متعلقہ طریقۂ زکوٰۃ کے تحت جائز کٹوتیاں شامل کریں۔",
        hi = "केवल लागू ज़कात पद्धति के अनुसार अनुमत कटौतियाँ शामिल करें।",
    )

private fun incomeZakatMethodDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "This calculator uses the annual net-income method. Enter amounts for the selected period.",
        id = "Kalkulator ini menggunakan metode penghasilan bersih tahunan. Masukkan nominal sesuai periode yang dipilih.",
        ar = "تستخدم هذه الحاسبة طريقة صافي الدخل السنوي. أدخل المبالغ حسب الفترة المختارة.",
        ms = "Kalkulator ini menggunakan kaedah pendapatan bersih tahunan. Masukkan amaun mengikut tempoh yang dipilih.",
        ur = "یہ کیلکولیٹر خالص سالانہ آمدنی کا طریقہ استعمال کرتا ہے۔ منتخب مدت کے مطابق رقوم درج کریں۔",
        hi = "यह कैलकुलेटर शुद्ध वार्षिक आमदनी की पद्धति का उपयोग करता है। चुनी गई अवधि के अनुसार राशि दर्ज करें।",
    )

// ──────────────────────────────────────────────
// Nisab labels
// ──────────────────────────────────────────────

private fun incomeZakatNisabLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Nisab",
        id = "Nisab",
        ar = "النصاب",
        ms = "Nisab",
        ur = "نصاب",
        hi = "निसाब",
    )

private fun incomeZakatAnnualNisabLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Annual nisab",
        id = "Nisab tahunan",
        ar = "النصاب السنوي",
        ms = "Nisab tahunan",
        ur = "سالانہ نصاب",
        hi = "वार्षिक निसाब",
    )

private fun incomeZakatNisabDescription(
    language: String,
): String =
    tr(
        language = language,

        en = "Nisab is the minimum income threshold for zakat to become obligatory. It is used to determine whether your annual net income has reached the required threshold under the calculation method used.",

        id = "Nisab adalah batas minimum penghasilan yang menjadi salah satu syarat wajib zakat. Nilai ini digunakan untuk menentukan apakah penghasilan bersih tahunan telah mencapai batas wajib zakat berdasarkan metode perhitungan yang digunakan.",

        ar = "النصاب هو الحد الأدنى للدخل الذي يعد بلوغه أحد شروط وجوب الزكاة. ويستخدم لتحديد ما إذا كان صافي الدخل السنوي قد بلغ الحد المطلوب وفق طريقة الحساب المستخدمة.",

        ms = "Nisab ialah had minimum pendapatan yang menjadi salah satu syarat wajib zakat. Nilai ini digunakan untuk menentukan sama ada pendapatan bersih tahunan telah mencapai had wajib zakat berdasarkan kaedah pengiraan yang digunakan.",

        ur = "نصاب آمدنی کی وہ کم از کم حد ہے جس تک پہنچنا زکوٰۃ کے وجوب کی شرائط میں سے ایک ہے۔ اس سے معلوم کیا جاتا ہے کہ اختیار کردہ طریقۂ حساب کے مطابق خالص سالانہ آمدنی مطلوبہ حد تک پہنچی ہے یا نہیں۔",

        hi = "निसाब आमदनी की वह न्यूनतम सीमा है जिस तक पहुँचना ज़कात अनिवार्य होने की शर्तों में से एक है। इससे पता चलता है कि अपनाई गई गणना पद्धति के अनुसार शुद्ध वार्षिक आमदनी आवश्यक सीमा तक पहुँची है या नहीं।",
    )

private fun incomeZakatNisabInputHint(
    language: String,
): String =
    tr(
        language = language,
        en = "Use the annual nisab set by your zakat institution or religious authority in the selected currency. Not updated automatically.",
        id = "Gunakan nisab tahunan dari lembaga zakat atau otoritas keagamaan yang kamu ikuti sesuai mata uang pilihan. Nilai tidak diperbarui otomatis.",
        ar = "استخدم النصاب السنوي المعتمد لدى جهة الزكاة أو الجهة الشرعية التي تتبعها بالعملة المختارة. لا يُحدّث تلقائيًا.",
        ms = "Gunakan nisab tahunan daripada institusi zakat atau pihak berkuasa agama yang diikuti mengikut mata wang pilihan. Nilai tidak dikemas kini secara automatik.",
        ur = "منتخب کرنسی میں متعلقہ ادارۂ زکوٰۃ یا دینی مرجع کا مقرر کردہ سالانہ نصاب استعمال کریں۔ یہ خودکار طور پر اپ ڈیٹ نہیں ہوتا۔",
        hi = "चुनी गई मुद्रा में संबंधित ज़कात संस्था या धार्मिक प्राधिकरण द्वारा निर्धारित वार्षिक निसाब दर्ज करें। यह अपने आप अपडेट नहीं होता।",
    )
// ──────────────────────────────────────────────
// Result labels
// ──────────────────────────────────────────────

private fun incomeZakatAnnualResultLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Annual zakat",
        id = "Zakat tahunan",
        ar = "الزكاة السنوية",
        ms = "Zakat tahunan",
        ur = "سالانہ زکوٰۃ",
        hi = "वार्षिक ज़कात",
    )

private fun incomeZakatMonthlyResultLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Estimated monthly zakat",
        id = "Estimasi zakat bulanan",
        ar = "الزكاة الشهرية المقدرة",
        ms = "Anggaran zakat bulanan",
        ur = "تخمینی ماہانہ زکوٰۃ",
        hi = "अनुमानित मासिक ज़कात",
    )

private fun incomeZakatMonthlyEstimateLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Based on projected annual income, not a confirmed annual obligation.",
        id = "Berdasarkan proyeksi penghasilan tahunan, bukan kewajiban tahunan yang telah dipastikan.",
        ar = "يستند إلى الدخل السنوي المتوقع وليس إلى واجب سنوي مؤكد.",
        ms = "Berdasarkan unjuran pendapatan tahunan, bukan kewajipan tahunan yang telah dipastikan.",
        ur = "یہ متوقع سالانہ آمدنی پر مبنی ہے، حتمی سالانہ واجب پر نہیں۔",
        hi = "यह अनुमानित वार्षिक आमदनी पर आधारित है, निश्चित वार्षिक दायित्व पर नहीं।",
    )

private fun incomeZakatProjectedBelowNisabLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Projected annual income is below the nisab. Actual annual eligibility may differ.",
        id = "Proyeksi penghasilan tahunan belum mencapai nisab. Kewajiban berdasarkan penghasilan tahunan aktual dapat berbeda.",
        ar = "الدخل السنوي المتوقع دون النصاب. وقد يختلف الحكم بناءً على الدخل السنوي الفعلي.",
        ms = "Unjuran pendapatan tahunan belum mencapai nisab. Kewajipan berdasarkan pendapatan tahunan sebenar mungkin berbeza.",
        ur = "متوقع سالانہ آمدنی نصاب سے کم ہے۔ حقیقی سالانہ آمدنی کی بنیاد پر حکم مختلف ہو سکتا ہے۔",
        hi = "अनुमानित वार्षिक आमदनी निसाब से कम है। वास्तविक वार्षिक आमदनी के आधार पर दायित्व अलग हो सकता है।",
    )

private fun incomeZakatNotDueLabel(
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

private fun incomeZakatNotDueDescription(
    language: String,
): String =
    tr(
        language = language,
        en = "Annual net income is below the entered nisab under this calculation method.",
        id = "Penghasilan bersih tahunan belum mencapai nisab yang dimasukkan berdasarkan metode perhitungan ini.",
        ar = "صافي الدخل السنوي دون النصاب المدخل وفق طريقة الحساب هذه.",
        ms = "Pendapatan bersih tahunan belum mencapai nisab yang dimasukkan berdasarkan kaedah pengiraan ini.",
        ur = "اس طریقۂ حساب کے مطابق خالص سالانہ آمدنی درج کردہ نصاب سے کم ہے۔",
        hi = "इस गणना पद्धति के अनुसार शुद्ध वार्षिक आमदनी दर्ज किए गए निसाब से कम है।",
    )

// ──────────────────────────────────────────────
// Breakdown labels
// ──────────────────────────────────────────────

private fun incomeZakatTotalIncomeLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Total income",
        id = "Total penghasilan",
        ar = "إجمالي الدخل",
        ms = "Jumlah pendapatan",
        ur = "کل آمدنی",
        hi = "कुल आमदनी",
    )

private fun incomeZakatNetIncomeLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Net income",
        id = "Penghasilan bersih",
        ar = "صافي الدخل",
        ms = "Pendapatan bersih",
        ur = "خالص آمدنی",
        hi = "शुद्ध आमदनी",
    )

private fun incomeZakatProjectedIncomeLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Projected annual income",
        id = "Proyeksi penghasilan tahunan",
        ar = "الدخل السنوي المتوقع",
        ms = "Unjuran pendapatan tahunan",
        ur = "متوقع سالانہ آمدنی",
        hi = "अनुमानित वार्षिक आमदनी",
    )

private fun incomeZakatRateLabel(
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

private fun incomeZakatProjectedZakatLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Estimated annual zakat",
        id = "Estimasi zakat tahunan",
        ar = "الزكاة السنوية المقدرة",
        ms = "Anggaran zakat tahunan",
        ur = "تخمینی سالانہ زکوٰۃ",
        hi = "अनुमानित वार्षिक ज़कात",
    )

// ──────────────────────────────────────────────
// Validation labels
// ──────────────────────────────────────────────

private fun incomeZakatCurrencyRequiredLabel(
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

private fun CalculationReason.incomeZakatErrorLabel(
    language: String,
): String =
    when (this) {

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
                en = "Income and deductions cannot be negative.",
                id = "Penghasilan dan pengurangan tidak boleh bernilai negatif.",
                ar = "لا يجوز أن تكون قيم الدخل والخصومات سالبة.",
                ms = "Pendapatan dan potongan tidak boleh bernilai negatif.",
                ur = "آمدنی اور کٹوتیاں منفی نہیں ہو سکتیں۔",
                hi = "आमदनी और कटौतियाँ ऋणात्मक नहीं हो सकतीं।",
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