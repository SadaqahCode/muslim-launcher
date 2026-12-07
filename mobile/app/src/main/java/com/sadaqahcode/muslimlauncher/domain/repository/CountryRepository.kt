package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.location.Country

interface CountryRepository {

    fun getAll(languageTag: String): List<Country>
}
