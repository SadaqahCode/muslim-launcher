package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.mapper.toDomain
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.ReverseLocation
import com.sadaqahcode.muslimlauncher.domain.repository.ReverseLocationRepository
import javax.inject.Inject

class ReverseLocationRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
) : ReverseLocationRepository {

    override suspend fun getLocation(point: GeoPoint, language: String): ReverseLocation =
        apiService.getReverseLocation(
            latitude = point.lat,
            longitude = point.lon,
            language = language,
        ).data.toDomain()
}
