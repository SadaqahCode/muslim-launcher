package com.sadaqahcode.muslimlauncher.domain.model.location

enum class LocationSetupMethod { Gps, Manual }

data class LocationPreference(
    val method: LocationSetupMethod,
    val point: GeoPoint,
    val name: String? = null,
    val region: String? = null,
    val countryName: String? = null,
    val countryCode: String? = null,
    val timezone: String? = null,
)
