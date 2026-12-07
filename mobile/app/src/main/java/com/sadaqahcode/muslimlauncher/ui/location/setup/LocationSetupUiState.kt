package com.sadaqahcode.muslimlauncher.ui.location.setup

import com.sadaqahcode.muslimlauncher.domain.model.location.Country
import com.sadaqahcode.muslimlauncher.domain.model.location.DirectoryLocation
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationDirectory
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod

enum class GpsLocationIssue { PermissionRequired, LocationDisabled, Unavailable }

data class LocationSetupUiState(
    val method: LocationSetupMethod? = null,
    val selection: LocationPreference? = null,
    val savedLocation: LocationPreference? = null,
    val isRestoringLocation: Boolean = true,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
    val isGpsLoading: Boolean = false,
    val gpsIssue: GpsLocationIssue? = null,
    val isReverseLocationLoading: Boolean = false,
    val reverseLocationLoadFailed: Boolean = false,
    val countries: List<Country> = emptyList(),
    val selectedCountryCode: String? = null,
    val directory: LocationDirectory? = null,
    val isDirectoryLoading: Boolean = false,
    val directoryLoadFailed: Boolean = false,
) {
    val isSelectionSaved: Boolean
        get() = selection != null && selection == savedLocation

    val canSave: Boolean
        get() = selection != null && !isSelectionSaved &&
            !isRestoringLocation && !isSaving && !isGpsLoading && !isReverseLocationLoading
}

internal fun DirectoryLocation.toPreference(countryCode: String): LocationPreference =
    LocationPreference(
        method = LocationSetupMethod.Manual,
        point = GeoPoint(latitude, longitude),
        name = name,
        region = region,
        countryCode = countryCode,
        timezone = timezone,
    )
