package com.sadaqahcode.muslimlauncher.domain.usecase.location

import com.sadaqahcode.muslimlauncher.domain.repository.LocationDirectoryRepository
import javax.inject.Inject

class GetLocationDirectoryUseCase @Inject constructor(
    private val repository: LocationDirectoryRepository,
) {

    operator fun invoke(
        countryCode: String,
        forceRefresh: Boolean = false,
    ) = repository.getDirectory(
        countryCode = countryCode,
        forceRefresh = forceRefresh,
    )
}
