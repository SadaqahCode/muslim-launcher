package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationDirectory
import kotlinx.coroutines.flow.Flow

interface LocationDirectoryRepository {

    fun getDirectory(
        countryCode: String,
        forceRefresh: Boolean = false,
    ): Flow<Result<LocationDirectory>>
}
