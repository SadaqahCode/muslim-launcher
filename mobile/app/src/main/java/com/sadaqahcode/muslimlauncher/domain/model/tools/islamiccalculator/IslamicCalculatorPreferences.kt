package com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator

import java.util.Currency

/**
 * Calculator preferences only.
 * No financial inputs or calculation results.
 */
data class IslamicCalculatorPreferences(
    val currency: Currency? = null,
    val preferredNisabBasis: NisabBasis? = null,
    val preferredFoodUnit: FoodUnit? = null,
)