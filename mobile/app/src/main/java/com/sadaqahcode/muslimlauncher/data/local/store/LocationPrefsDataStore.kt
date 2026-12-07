package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.di.LocationPreferencesDataStore
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationPrefsDataStore @Inject constructor(
    @LocationPreferencesDataStore private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val Method = stringPreferencesKey("method")
        val Latitude = doublePreferencesKey("latitude")
        val Longitude = doublePreferencesKey("longitude")
        val Altitude = doublePreferencesKey("altitude")
        val Name = stringPreferencesKey("name")
        val Region = stringPreferencesKey("region")
        val CountryName = stringPreferencesKey("country_name")
        val CountryCode = stringPreferencesKey("country_code")
        val Timezone = stringPreferencesKey("timezone")
    }

    val location: Flow<LocationPreference?> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            val method = LocationSetupMethod.entries.firstOrNull { it.name == prefs[Keys.Method] }
                ?: return@map null
            val latitude = prefs[Keys.Latitude] ?: return@map null
            val longitude = prefs[Keys.Longitude] ?: return@map null
            if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return@map null

            LocationPreference(
                method = method,
                point = GeoPoint(latitude, longitude, prefs[Keys.Altitude] ?: 0.0),
                name = prefs[Keys.Name],
                region = prefs[Keys.Region],
                countryName = prefs[Keys.CountryName],
                countryCode = prefs[Keys.CountryCode],
                timezone = prefs[Keys.Timezone],
            )
        }
        .distinctUntilChanged()

    suspend fun save(location: LocationPreference) {
        require(location.point.lat in -90.0..90.0 && location.point.lon in -180.0..180.0)
        dataStore.edit { prefs ->
            prefs[Keys.Method] = location.method.name
            prefs[Keys.Latitude] = location.point.lat
            prefs[Keys.Longitude] = location.point.lon
            prefs[Keys.Altitude] = location.point.altitude
            prefs.putOrRemove(Keys.Name, location.name)
            prefs.putOrRemove(Keys.Region, location.region)
            prefs.putOrRemove(Keys.CountryName, location.countryName)
            prefs.putOrRemove(Keys.CountryCode, location.countryCode)
            prefs.putOrRemove(Keys.Timezone, location.timezone)
        }
    }

    private fun MutablePreferences.putOrRemove(key: Preferences.Key<String>, value: String?) {
        if (value == null) remove(key) else this[key] = value
    }
}
