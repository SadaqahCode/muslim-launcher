package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.sadaqahcode.muslimlauncher.domain.model.location.GeoPoint
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LocationPrefsDataStoreTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun savesManualLocationAndReplacesItWithAnUnresolvedGpsLocation() = runTest {
        val store = LocationPrefsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "location.preferences_pb")
            },
        )
        val manual = LocationPreference(
            method = LocationSetupMethod.Manual,
            point = GeoPoint(-2.5964, 140.6324),
            name = "Abepura",
            region = "Papua",
            countryCode = "ID",
            timezone = "Asia/Jayapura",
        )
        val gps = LocationPreference(
            method = LocationSetupMethod.Gps,
            point = GeoPoint(-7.965, 110.6, 120.0),
        )

        assertNull(store.location.first())
        store.save(manual)
        assertEquals(manual, store.location.first())
        store.save(gps)
        assertEquals(gps, store.location.first())
    }
}
