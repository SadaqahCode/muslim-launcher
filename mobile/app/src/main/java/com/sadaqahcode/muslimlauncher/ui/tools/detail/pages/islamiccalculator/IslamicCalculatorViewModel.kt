package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.CalculationResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorPreferences
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahResult
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatResult
import com.sadaqahcode.muslimlauncher.domain.repository.IslamicCalculatorPreferencesRepository
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.CalculateFidyaUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.CalculateFitrZakatUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.CalculateIncomeZakatUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.CalculateKaffarahUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.CalculateWealthZakatUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Currency
import javax.inject.Inject

data class IslamicCalculatorUiState(

    val isSettingsLoading: Boolean = true,

    val isPreferencesLoading: Boolean = true,

    val hasPreferencesReadError: Boolean = false,

    val hasPreferencesWriteError: Boolean = false,

    val items: List<IslamicCalculatorType> =
        IslamicCalculatorType.values().toList(),

    val selectedType: IslamicCalculatorType? = null,

    val preferences: IslamicCalculatorPreferences =
        IslamicCalculatorPreferences(),

    val defaultCurrency: Currency? = null,

    // Income zakat

    val incomeZakatForm: IncomeZakatForm =
        IncomeZakatForm(),

    val incomeZakatInput: IncomeZakatInput? = null,

    val incomeZakatResult:
    CalculationResult<IncomeZakatResult>? = null,

    // Wealth zakat

    val wealthZakatForm: WealthZakatForm =
        WealthZakatForm(),

    val wealthZakatInput: WealthZakatInput? = null,

    val wealthZakatResult:
    CalculationResult<WealthZakatResult>? = null,

    // Zakat al-fitr

    val fitrZakatForm: FitrZakatForm =
        FitrZakatForm(),

    val fitrZakatInput: FitrZakatInput? = null,

    val fitrZakatResult:
    CalculationResult<FitrZakatResult>? = null,

    // Fidya

    val fidyaForm: FidyaForm =
        FidyaForm(),

    val fidyaInput: FidyaInput? = null,

    val fidyaResult:
    CalculationResult<FidyaResult>? = null,

    // Kaffarah

    val kaffarahForm: KaffarahForm =
        KaffarahForm(),

    val kaffarahInput: KaffarahInput? = null,

    val kaffarahResult:
    CalculationResult<KaffarahResult>? = null,

    ) {

    val isLoading: Boolean
        get() = isSettingsLoading || isPreferencesLoading

    val currency: Currency?
        get() = preferences.currency ?: defaultCurrency

    val totalCount: Int
        get() = items.size

    val hasSelection: Boolean
        get() = selectedType != null

    val hasCalculation: Boolean
        get() = incomeZakatResult != null ||
                wealthZakatResult != null ||
                fitrZakatResult != null ||
                fidyaResult != null ||
                kaffarahResult != null
}

@HiltViewModel
class IslamicCalculatorViewModel @Inject constructor(
    private val calculateIncomeZakat: CalculateIncomeZakatUseCase,
    private val calculateWealthZakat: CalculateWealthZakatUseCase,
    private val calculateFitrZakat: CalculateFitrZakatUseCase,
    private val calculateFidya: CalculateFidyaUseCase,
    private val calculateKaffarah: CalculateKaffarahUseCase,
    private val preferencesRepository: IslamicCalculatorPreferencesRepository,
    private val settingsDs: SettingsDataStore,
) : ViewModel() {

    // ──────────────────────────────────────────────
    // Settings
    // ──────────────────────────────────────────────

    private val _settings = MutableStateFlow(
        UserSettings(),
    )

    val settings: StateFlow<UserSettings> =
        _settings.asStateFlow()

    // ──────────────────────────────────────────────
    // UI state
    // ──────────────────────────────────────────────

    private val _state = MutableStateFlow(
        IslamicCalculatorUiState(),
    )

    val state: StateFlow<IslamicCalculatorUiState> =
        _state.asStateFlow()

    // ──────────────────────────────────────────────
    // Preferences observation
    // ──────────────────────────────────────────────

    private var preferencesJob: Job? = null

    init {
        observeSettings()
        observePreferences()
    }

    // ──────────────────────────────────────────────
    // Settings observation
    // ──────────────────────────────────────────────

    private fun observeSettings() {
        viewModelScope.launch {

            settingsDs.settings.collect { settings ->

                _settings.value = settings

                val defaultCurrency = settings.language.calculatorDefaultCurrency()
                _state.update { current ->
                    current.copy(
                        isSettingsLoading = false,
                        defaultCurrency = defaultCurrency,
                    ).clearIfCurrencyChangedFrom(current)
                }
            }
        }
    }

    // ──────────────────────────────────────────────
    // Preferences observation
    // ──────────────────────────────────────────────

    private fun observePreferences() {

        preferencesJob?.cancel()

        _state.update {
            it.copy(
                isPreferencesLoading = true,
                hasPreferencesReadError = false,
            )
        }

        preferencesJob = viewModelScope.launch {

            preferencesRepository.observe()
                .catch { throwable ->

                    if (throwable is IOException) {

                        _state.update {
                            it.copy(
                                isPreferencesLoading = false,
                                hasPreferencesReadError = true,
                            )
                        }

                    } else {
                        throw throwable
                    }
                }
                .collect { preferences ->

                    _state.update { current ->

                        current.copy(
                            preferences = preferences,
                            isPreferencesLoading = false,
                            hasPreferencesReadError = false,
                        ).clearIfCurrencyChangedFrom(current)
                    }
                }
        }
    }

    fun retryPreferences() {
        observePreferences()
    }

    // ──────────────────────────────────────────────
    // Preferences
    // ──────────────────────────────────────────────

    fun setCurrency(
        currency: Currency?,
    ) {
        if (
            currency != null &&
            currency.defaultFractionDigits < 0
        ) {
            _state.update {
                it.copy(
                    hasPreferencesWriteError = true,
                )
            }

            return
        }

        writePreference {
            preferencesRepository.setCurrency(currency)
        }
    }

    fun setPreferredNisabBasis(
        basis: NisabBasis?,
    ) {
        writePreference {
            preferencesRepository.setPreferredNisabBasis(
                basis,
            )
        }
    }

    fun setPreferredFoodUnit(
        unit: FoodUnit?,
    ) {
        writePreference {
            preferencesRepository.setPreferredFoodUnit(
                unit,
            )
        }
    }

    private fun writePreference(
        write: suspend () -> Unit,
    ) {
        viewModelScope.launch {

            _state.update {
                it.copy(
                    hasPreferencesWriteError = false,
                )
            }

            try {

                write()

            } catch (_: IOException) {

                _state.update {
                    it.copy(
                        hasPreferencesWriteError = true,
                    )
                }
            }
        }
    }

    fun clearPreferencesWriteError() {
        _state.update {
            it.copy(
                hasPreferencesWriteError = false,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Calculator selection
    // ──────────────────────────────────────────────

    fun select(
        type: IslamicCalculatorType,
    ) {
        _state.update { current ->

            if (
                current.selectedType == type ||
                type !in current.items
            ) {
                current
            } else {
                current.copy(
                    selectedType = type,
                )
            }
        }
    }

    fun selectFirst() {
        val first = _state.value.items.firstOrNull()
            ?: return

        select(first)
    }

    fun clearSelection() {
        _state.update {
            it.copy(
                selectedType = null,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Income zakat
    // ──────────────────────────────────────────────

    fun onIncomeZakatInputChanged(
        input: IncomeZakatInput?,
    ) {
        val result = input?.let {
            calculateIncomeZakat(it)
        }

        _state.update {
            it.copy(
                incomeZakatForm = input
                    ?.let { value ->
                        IncomeZakatForm.from(value)
                    }
                    ?: IncomeZakatForm(),
                incomeZakatInput = input,
                incomeZakatResult = result,
            )
        }
    }

    fun onIncomeZakatFormChanged(
        form: IncomeZakatForm,
    ) {
        _state.update { current ->

            val input = form.toInput(
                currency = current.currency,
            )

            val result = input?.let {
                calculateIncomeZakat(it)
            }

            current.copy(
                incomeZakatForm = form,
                incomeZakatInput = input,
                incomeZakatResult = result,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Wealth zakat
    // ──────────────────────────────────────────────

    fun onWealthZakatInputChanged(
        input: WealthZakatInput?,
    ) {
        val result = input?.let {
            calculateWealthZakat(it)
        }

        _state.update {
            it.copy(
                wealthZakatForm = input
                    ?.let { value ->
                        WealthZakatForm.from(value)
                    }
                    ?: WealthZakatForm(),

                wealthZakatInput = input,
                wealthZakatResult = result,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Zakat al-fitr
    // ──────────────────────────────────────────────

    fun onFitrZakatInputChanged(
        input: FitrZakatInput?,
    ) {
        val result = input?.let {
            calculateFitrZakat(it)
        }

        _state.update {
            it.copy(
                fitrZakatForm = input
                    ?.let { value ->
                        FitrZakatForm.from(value)
                    }
                    ?: FitrZakatForm(),

                fitrZakatInput = input,
                fitrZakatResult = result,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Fidya
    // ──────────────────────────────────────────────

    fun onFidyaInputChanged(
        input: FidyaInput?,
    ) {
        val result = input?.let {
            calculateFidya(it)
        }

        _state.update {
            it.copy(
                fidyaForm = input
                    ?.let { value ->
                        FidyaForm.from(value)
                    }
                    ?: FidyaForm(),

                fidyaInput = input,
                fidyaResult = result,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Kaffarah
    // ──────────────────────────────────────────────

    fun onKaffarahInputChanged(
        input: KaffarahInput?,
    ) {
        val result = input?.let {
            calculateKaffarah(it)
        }

        _state.update {
            it.copy(
                kaffarahForm = input
                    ?.let { value ->
                        KaffarahForm.from(value)
                    }
                    ?: KaffarahForm(),

                kaffarahInput = input,
                kaffarahResult = result,
            )
        }
    }

    fun onWealthZakatFormChanged(
        form: WealthZakatForm,
    ) {
        _state.update { current ->

            val previousBasis =
                current.wealthZakatForm.nisabBasis
                    ?: current.preferences.preferredNisabBasis

            val selectedBasis =
                form.nisabBasis
                    ?: current.preferences.preferredNisabBasis

            val basisChanged =
                previousBasis != selectedBasis

            val updatedForm = form.copy(
                nisabBasis = selectedBasis,

                // A gold-based nisab must not be reused
                // as a silver-based nisab, or vice versa.
                nisabAmount = if (basisChanged) {
                    ""
                } else {
                    form.nisabAmount
                },
            )

            val input = updatedForm.toInput(
                currency = current.currency,
            )

            val result = input?.let {
                calculateWealthZakat(it)
            }

            current.copy(
                wealthZakatForm = updatedForm,
                wealthZakatInput = input,
                wealthZakatResult = result,
            )
        }
    }

    fun onFitrZakatFormChanged(
        form: FitrZakatForm,
    ) {
        _state.update { current ->

            val preferredUnit =
                current.preferences.preferredFoodUnit

            val previousUnit =
                current.fitrZakatForm.effectiveFoodUnit(
                    preferredUnit,
                )

            val selectedUnit =
                form.effectiveFoodUnit(
                    preferredUnit,
                )

            val unitChanged =
                previousUnit != selectedUnit

            val updatedForm = form.copy(
                foodUnit = selectedUnit,

                foodQuantityPerPerson = when {
                    selectedUnit == FoodUnit.SA -> "1"
                    unitChanged -> ""
                    else -> form.foodQuantityPerPerson
                },

                estimatedCostPerPerson = if (unitChanged) {
                    ""
                } else {
                    form.estimatedCostPerPerson
                },
            )

            val input = updatedForm.toInput(
                currency = current.currency,
                preferredUnit = preferredUnit,
            )

            val result = input?.let {
                calculateFitrZakat(it)
            }

            current.copy(
                fitrZakatForm = updatedForm,
                fitrZakatInput = input,
                fitrZakatResult = result,
            )
        }
    }

    fun onFidyaFormChanged(
        form: FidyaForm,
    ) {
        _state.update { current ->

            val preferredUnit =
                current.preferences.preferredFoodUnit

            val previousUnit =
                current.fidyaForm.effectiveFoodUnit(
                    preferredUnit,
                )

            val selectedUnit =
                form.effectiveFoodUnit(
                    preferredUnit,
                )

            val unitChanged =
                previousUnit != selectedUnit

            val updatedForm = form.copy(
                foodUnit = selectedUnit,

                foodQuantityPerDay = if (unitChanged) {
                    ""
                } else {
                    form.foodQuantityPerDay
                },

                estimatedCostPerDay = if (unitChanged) {
                    ""
                } else {
                    form.estimatedCostPerDay
                },
            )

            val input = updatedForm.toInput(
                currency = current.currency,
                preferredUnit = preferredUnit,
            )

            val result = input?.let {
                calculateFidya(it)
            }

            current.copy(
                fidyaForm = updatedForm,
                fidyaInput = input,
                fidyaResult = result,
            )
        }
    }

    fun onKaffarahFormChanged(
        form: KaffarahForm,
    ) {
        _state.update { current ->

            val preferredUnit =
                current.preferences.preferredFoodUnit

            val previousUnit =
                current.kaffarahForm.effectiveFoodUnit(
                    preferredUnit,
                )

            val selectedUnit =
                form.effectiveFoodUnit(
                    preferredUnit,
                )

            val unitChanged =
                previousUnit != selectedUnit

            val updatedForm = form.copy(
                foodUnit = selectedUnit,

                foodQuantityPerRecipient = if (unitChanged) {
                    ""
                } else {
                    form.foodQuantityPerRecipient
                },

                estimatedFoodCostPerRecipient = if (unitChanged) {
                    ""
                } else {
                    form.estimatedFoodCostPerRecipient
                },
            )

            val input = updatedForm.toInput(
                currency = current.currency,
                preferredUnit = preferredUnit,
            )

            val result = input?.let {
                calculateKaffarah(it)
            }

            current.copy(
                kaffarahForm = updatedForm,
                kaffarahInput = input,
                kaffarahResult = result,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Reset
    // ──────────────────────────────────────────────

    fun resetCalculator(
        type: IslamicCalculatorType,
    ) {
        _state.update { current ->

            when (type) {

                IslamicCalculatorType.INCOME_ZAKAT -> {
                    current.copy(
                        incomeZakatForm = IncomeZakatForm(),
                        incomeZakatInput = null,
                        incomeZakatResult = null,
                    )
                }

                IslamicCalculatorType.WEALTH_ZAKAT -> {
                    current.copy(
                        wealthZakatForm = WealthZakatForm(),
                        wealthZakatInput = null,
                        wealthZakatResult = null,
                    )
                }

                IslamicCalculatorType.FITR_ZAKAT -> {
                    current.copy(
                        fitrZakatForm = FitrZakatForm(),
                        fitrZakatInput = null,
                        fitrZakatResult = null,
                    )
                }

                IslamicCalculatorType.FIDYA -> {
                    current.copy(
                        fidyaForm = FidyaForm(),
                        fidyaInput = null,
                        fidyaResult = null,
                    )
                }

                IslamicCalculatorType.KAFFARAH -> {
                    current.copy(
                        kaffarahForm = KaffarahForm(),
                        kaffarahInput = null,
                        kaffarahResult = null,
                    )
                }
            }
        }
    }

    fun resetSelectedCalculator() {
        val type = _state.value.selectedType
            ?: return

        resetCalculator(type)
    }

    fun resetAllCalculations() {
        _state.update {
            it.withoutCalculations()
        }
    }

    fun reset() {
        _state.update {
            it.withoutCalculations().copy(
                selectedType = null,
                hasPreferencesWriteError = false,
            )
        }
    }

    private fun IslamicCalculatorUiState.clearIfCurrencyChangedFrom(
        previous: IslamicCalculatorUiState,
    ): IslamicCalculatorUiState =
        if (previous.currency != null && currency != previous.currency) withoutCalculations()
        else this

    private fun IslamicCalculatorUiState.withoutCalculations():
            IslamicCalculatorUiState =

        copy(
            incomeZakatForm = IncomeZakatForm(),
            incomeZakatInput = null,
            incomeZakatResult = null,

            wealthZakatForm = WealthZakatForm(),
            wealthZakatInput = null,
            wealthZakatResult = null,

            fitrZakatForm = FitrZakatForm(),
            fitrZakatInput = null,
            fitrZakatResult = null,

            fidyaForm = FidyaForm(),
            fidyaInput = null,
            fidyaResult = null,

            kaffarahForm = KaffarahForm(),
            kaffarahInput = null,
            kaffarahResult = null,
        )
}

private fun AppLanguage.calculatorDefaultCurrency(): Currency = Currency.getInstance(
    when (this) {
        AppLanguage.English -> "USD"
        AppLanguage.Indonesian -> "IDR"
        AppLanguage.Arabic -> "SAR"
        AppLanguage.Malay -> "MYR"
        AppLanguage.Urdu -> "PKR"
        AppLanguage.Hindi -> "INR"
    },
)