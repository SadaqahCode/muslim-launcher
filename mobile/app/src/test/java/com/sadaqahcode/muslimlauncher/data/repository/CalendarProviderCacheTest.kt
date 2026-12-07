package com.sadaqahcode.muslimlauncher.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.sadaqahcode.muslimlauncher.data.local.store.AnnualCalendarStore
import com.sadaqahcode.muslimlauncher.data.local.store.CachedCalendarProviders
import com.sadaqahcode.muslimlauncher.data.local.store.CalendarProviderCacheKey
import com.sadaqahcode.muslimlauncher.data.local.store.CalendarProviderCacheStore
import com.sadaqahcode.muslimlauncher.data.local.store.LocationPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriProviderDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriProvidersResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatCapabilitiesDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatProviderDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatProvidersResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.lang.reflect.Proxy

class CalendarProviderCacheTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun providerCatalogUsesFreshCacheAndFallsBackToExpiredCache() = runTest {
        val json = Json
        fun store(name: String) = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "$name.preferences_pb")
        }

        val cacheStore = CalendarProviderCacheStore(store("providers"), json)
        var calls = 0
        var fail = false
        val api = Proxy.newProxyInstance(ApiService::class.java.classLoader, arrayOf(ApiService::class.java)) { _, method, args ->
            calls++
            check(!fail) { "Offline" }
            val label = "${args[0]} ${args[1]}"
            when (method.name) {
                "getSalatProviders" -> SalatProvidersResponseDto(
                    listOf(SalatProviderDto("salat", label, sourceType = "calculated", locationType = "coordinates",
                        capabilities = SalatCapabilitiesDto(annual = true))),
                )
                "getHijriProviders" -> HijriProvidersResponseDto(
                    listOf(HijriProviderDto("hijri", label, calendarMethod = "UAQ", scope = "global")),
                )
                else -> error("Unexpected API method: ${method.name}")
            }
        } as ApiService

        val repository = CalendarRepository(
            api,
            AnnualCalendarStore(store("annual"), json),
            cacheStore,
            LocationPrefsDataStore(store("locations")),
            json,
            StandardTestDispatcher(testScheduler),
        )

        val first = repository.providers(CalendarKind.Salat, "ID", "id").toList().single()
        assertEquals(first, repository.providers(CalendarKind.Salat, "id", "ID").toList().single())
        assertEquals(1, calls)

        assertEquals("ID en", repository.providers(CalendarKind.Salat, "ID", "en").toList().single().providers.single().name)
        assertEquals("MY id", repository.providers(CalendarKind.Salat, "MY", "id").toList().single().providers.single().name)
        assertEquals("hijri", repository.providers(CalendarKind.Hijri, "ID", "id").toList().single().providers.single().id)
        assertEquals(4, calls)

        repository.providers(CalendarKind.Salat, "ID", "id", forceRefresh = true).toList()
        assertEquals(5, calls)

        val key = CalendarProviderCacheKey(CalendarKind.Salat, "ID", "id")
        cacheStore.save(key, CachedCalendarProviders(first.providers, System.currentTimeMillis() - 3_600_000L))
        fail = true
        val offline = repository.providers(CalendarKind.Salat, "ID", "id").toList()

        assertEquals(listOf(first, first.copy(refreshFailed = true)), offline)
        assertEquals(6, calls)
    }

    @Test
    fun providerCacheExpiresAtOneHour() {
        val entry = CachedCalendarProviders(emptyList(), fetchedAtMillis = 1_000L)
        assertTrue(entry.isFresh(3_600_999L))
        assertFalse(entry.isFresh(3_601_000L))
        assertFalse(entry.isFresh(999L))
    }
}
