package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.ReverseLocation

interface ReverseLocationRepository {

    suspend fun getLocation(point: GeoPoint, language: String): ReverseLocation
}
