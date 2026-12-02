package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorPreferences
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import java.util.Currency
import kotlinx.coroutines.flow.Flow

interface IslamicCalculatorPreferencesRepository {

    fun observe(): Flow<IslamicCalculatorPreferences>

    suspend fun setCurrency(
        currency: Currency?,
    )

    suspend fun setPreferredNisabBasis(
        basis: NisabBasis?,
    )

    suspend fun setPreferredFoodUnit(
        unit: FoodUnit?,
    )
}