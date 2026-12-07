package com.sadaqahcode.muslimlauncher.domain.usecase.location

import com.sadaqahcode.muslimlauncher.domain.model.location.Country
import com.sadaqahcode.muslimlauncher.domain.repository.CountryRepository
import java.util.Locale
import javax.inject.Inject

class GetCountriesUseCase @Inject constructor(
    private val repository: CountryRepository,
) {

    operator fun invoke(languageTag: String = Locale.getDefault().toLanguageTag()): List<Country> =
        repository.getAll(languageTag)
}
