package com.sadaqahcode.muslimlauncher.domain.model.location

data class LocationDirectory(
    val countryCode: String,
    val regions: List<String>,
    val timezones: List<String>,
    val locations: List<DirectoryLocation>,
)

data class DirectoryLocation(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
)
