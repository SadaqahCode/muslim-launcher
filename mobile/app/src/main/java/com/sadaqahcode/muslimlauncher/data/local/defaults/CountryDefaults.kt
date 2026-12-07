package com.sadaqahcode.muslimlauncher.data.local.defaults

import com.sadaqahcode.muslimlauncher.domain.model.location.Country
import java.text.Collator
import java.util.Locale

object CountryDefaults {

    private val countryCodes = Locale.getISOCountries()

    fun getAll(languageTag: String): List<Country> {
        val locale = Locale.forLanguageTag(languageTag.trim().replace('_', '-'))
            .takeIf { it.language.isNotEmpty() } ?: Locale.ENGLISH
        val collator = Collator.getInstance(locale)

        return countryCodes.map { code ->
            val name = Locale.Builder().setRegion(code).build().getDisplayCountry(locale)
            Country(code = code, name = name)
        }.sortedWith(compareBy(collator) { country: Country -> country.name }.thenBy { it.code })
    }
}
