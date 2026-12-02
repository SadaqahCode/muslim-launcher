package com.sadaqahcode.muslimlauncher.data.repository.impl

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.di.ToolsPreferencesDataStore
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorPreferences
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import com.sadaqahcode.muslimlauncher.domain.repository.IslamicCalculatorPreferencesRepository
import java.util.Currency
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class IslamicCalculatorPreferencesRepositoryImpl @Inject constructor(
    @ToolsPreferencesDataStore
    private val dataStore: DataStore<Preferences>,
) : IslamicCalculatorPreferencesRepository {

    private object Keys {

        val currency = stringPreferencesKey(
            "islamic_calculator_currency",
        )

        val nisabBasis = stringPreferencesKey(
            "islamic_calculator_nisab_basis",
        )

        val foodUnit = stringPreferencesKey(
            "islamic_calculator_food_unit",
        )
    }

    override fun observe(): Flow<IslamicCalculatorPreferences> =

        dataStore.data
            .map { preferences ->

                IslamicCalculatorPreferences(

                    currency = preferences[Keys.currency]
                        ?.let { code ->
                            try {
                                Currency.getInstance(code)
                                    .takeIf {
                                        it.defaultFractionDigits >= 0
                                    }
                            } catch (_: IllegalArgumentException) {
                                null
                            }
                        },

                    preferredNisabBasis = preferences[Keys.nisabBasis]
                        ?.let { value ->
                            NisabBasis.values().firstOrNull {
                                it.name == value
                            }
                        },

                    preferredFoodUnit = preferences[Keys.foodUnit]
                        ?.let { value ->
                            FoodUnit.values().firstOrNull {
                                it.name == value
                            }
                        },
                )
            }
            .distinctUntilChanged()

    override suspend fun setCurrency(
        currency: Currency?,
    ) {
        require(
            currency == null ||
                    currency.defaultFractionDigits >= 0,
        )

        write(
            key = Keys.currency,
            value = currency?.currencyCode,
        )
    }

    override suspend fun setPreferredNisabBasis(
        basis: NisabBasis?,
    ) {
        write(
            key = Keys.nisabBasis,
            value = basis?.name,
        )
    }

    override suspend fun setPreferredFoodUnit(
        unit: FoodUnit?,
    ) {
        write(
            key = Keys.foodUnit,
            value = unit?.name,
        )
    }

    private suspend fun write(
        key: Preferences.Key<String>,
        value: String?,
    ) {
        dataStore.edit { preferences ->

            if (value == null) {
                preferences.remove(key)
            } else {
                preferences[key] = value
            }
        }
    }
}