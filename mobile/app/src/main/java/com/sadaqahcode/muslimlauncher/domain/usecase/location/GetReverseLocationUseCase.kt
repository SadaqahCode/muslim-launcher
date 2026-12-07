package com.sadaqahcode.muslimlauncher.domain.usecase.location

import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.ReverseLocation
import com.sadaqahcode.muslimlauncher.domain.repository.ReverseLocationRepository
import javax.inject.Inject

class GetReverseLocationUseCase @Inject constructor(
    private val repository: ReverseLocationRepository,
) {

    suspend operator fun invoke(point: GeoPoint, language: String): ReverseLocation =
        repository.getLocation(point, language)
}
