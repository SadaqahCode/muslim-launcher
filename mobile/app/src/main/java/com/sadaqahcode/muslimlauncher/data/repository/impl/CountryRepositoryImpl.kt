package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.sadaqahcode.muslimlauncher.data.local.defaults.CountryDefaults
import com.sadaqahcode.muslimlauncher.domain.model.location.Country
import com.sadaqahcode.muslimlauncher.domain.repository.CountryRepository
import javax.inject.Inject

class CountryRepositoryImpl @Inject constructor() : CountryRepository {

    override fun getAll(languageTag: String): List<Country> =
        CountryDefaults.getAll(languageTag)
}
