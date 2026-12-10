package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flagodna.debugprint.debugPrint
import com.sadaqahcode.muslimlauncher.data.local.source.DeviceLocationResult
import com.sadaqahcode.muslimlauncher.data.local.source.DeviceLocationSource
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "QiblaLocationSource"

enum class LocationOrigin { Device, Manual }

data class SavedLocation(
    val point: GeoPoint,
    val label: String?,
    val savedAtMillis: Long,
    val origin: LocationOrigin,
)

private val Context.qiblaDataStore: DataStore<Preferences> by preferencesDataStore(name = "qibla_location")

@Singleton
class QiblaLocationSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val deviceLocationSource: DeviceLocationSource,
) {
    private object Keys {
        val Lat = doublePreferencesKey("lat")
        val Lon = doublePreferencesKey("lon")
        val Alt = doublePreferencesKey("alt")
        val Label = stringPreferencesKey("label")
        val SavedAt = longPreferencesKey("saved_at")
        val Origin = stringPreferencesKey("origin")
        val OnboardingDone = booleanPreferencesKey("onboarding_done")
    }

    private val preferences = context.qiblaDataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    val onboardingDone: Flow<Boolean> = preferences
        .map { it[Keys.OnboardingDone] ?: false }
        .distinctUntilChanged()

    suspend fun markOnboardingDone() {
        context.qiblaDataStore.edit { it[Keys.OnboardingDone] = true }
    }

    val saved: Flow<SavedLocation?> = preferences
        .map { p ->
            val lat = p[Keys.Lat]
            val lon = p[Keys.Lon]
            if (lat == null || lon == null) {
                null
            } else {
                SavedLocation(
                    point = GeoPoint(lat, lon, p[Keys.Alt] ?: 0.0),
                    label = p[Keys.Label],
                    savedAtMillis = p[Keys.SavedAt] ?: 0L,
                    origin = if (p[Keys.Origin] == LocationOrigin.Manual.name) {
                        LocationOrigin.Manual
                    } else {
                        LocationOrigin.Device
                    },
                )
            }
        }
        .distinctUntilChanged()

    suspend fun save(
        point: GeoPoint,
        label: String?,
        origin: LocationOrigin,
        savedAtMillis: Long = System.currentTimeMillis(),
    ): SavedLocation {
        val value = SavedLocation(point, label?.takeIf { it.isNotBlank() }, savedAtMillis, origin)
        debugPrint.d(TAG, "save point=$point label=$label origin=$origin savedAt=$savedAtMillis")
        context.qiblaDataStore.edit { p ->
            p[Keys.Lat] = point.lat
            p[Keys.Lon] = point.lon
            p[Keys.Alt] = point.altitude
            if (value.label != null) p[Keys.Label] = value.label else p.remove(Keys.Label)
            p[Keys.SavedAt] = value.savedAtMillis
            p[Keys.Origin] = origin.name
        }
        return value
    }

    fun hasFinePermission(): Boolean = deviceLocationSource.hasFinePermission()

    fun hasPermission(): Boolean = deviceLocationSource.hasPermission()

    fun isLocationEnabled(): Boolean = deviceLocationSource.isLocationEnabled()

    suspend fun refresh(timeoutMs: Long): DeviceLocationResult {
        val result = deviceLocationSource.getCurrentLocation(timeoutMs)
        if (result is DeviceLocationResult.Success) {
            save(result.point, label = null, origin = LocationOrigin.Device)
        }
        return result
    }
}
