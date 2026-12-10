package com.sadaqahcode.muslimlauncher.data.repository

import com.sadaqahcode.muslimlauncher.data.local.store.AnnualCalendarStore
import com.sadaqahcode.muslimlauncher.data.local.store.CachedCalendar
import com.sadaqahcode.muslimlauncher.data.local.store.CachedCalendarProviders
import com.sadaqahcode.muslimlauncher.data.local.store.CalendarProviderCacheKey
import com.sadaqahcode.muslimlauncher.data.local.store.CalendarProviderCacheStore
import com.sadaqahcode.muslimlauncher.data.local.store.CalendarSnapshot
import com.sadaqahcode.muslimlauncher.data.local.store.LocationPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.remote.api.ApiService
import com.sadaqahcode.muslimlauncher.data.remote.dto.AnnualDataResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarRequestDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatRequestDto
import com.sadaqahcode.muslimlauncher.data.remote.mapper.toDomain
import com.sadaqahcode.muslimlauncher.data.remote.mapper.toSalatRequestLocation
import com.sadaqahcode.muslimlauncher.di.IoDispatcher
import com.sadaqahcode.muslimlauncher.domain.model.calendar.AnnualCoverage
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarChoice
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarOption
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarProvider
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriCalendar
import com.sadaqahcode.muslimlauncher.domain.model.calendar.HijriPatch
import com.sadaqahcode.muslimlauncher.domain.model.calendar.SalatSchedule
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import retrofit2.HttpException
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class ActiveCalendarData(
    val location: LocationPreference?,
    val salat: Map<Int, SalatSchedule> = emptyMap(),
    val hijri: Map<Int, HijriCalendar> = emptyMap(),
    val patches: Map<String, List<HijriPatch>> = emptyMap(),
    val salatChoice: CalendarChoice? = null,
    val hijriChoice: CalendarChoice? = null,
)

data class CalendarProviderCatalog(
    val providers: List<CalendarProvider>,
    val refreshFailed: Boolean = false,
)

internal enum class CalendarRefreshResult {
    Updated, NeedsLocation, NeedsProvider, UnsupportedYear, NoCoverage, LocationNotResolved, Failed,
}

@Singleton
class CalendarRepository @Inject internal constructor(
    private val api: ApiService,
    private val store: AnnualCalendarStore,
    private val providerCache: CalendarProviderCacheStore,
    private val locations: LocationPrefsDataStore,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val refreshLock = Mutex()
    private val providerRefreshLock = Mutex()

    val activeData: Flow<ActiveCalendarData> = combine(locations.location, store.snapshots) { location, cache ->
        if (location?.countryCode == null || location.timezone == null) {
            return@combine ActiveCalendarData(location)
        }
        val salatChoice = cache.salatChoice?.takeIf { it.countryCode == location.countryCode }
        val hijriChoice = cache.hijriChoice?.takeIf { it.countryCode == location.countryCode }
        val salat = salatChoice?.let { choice ->
            cache.salat.mapNotNull { (year, entry) ->
                if (entry.requestKey == json.encodeToString(salatRequest(choice, location, year))) {
                    safely { entry.data.toDomain() }?.let { year to it }
                } else null
            }.toMap()
        }.orEmpty()
        val hijri = hijriChoice?.let { choice ->
            cache.hijri.mapNotNull { (year, entry) ->
                if (entry.requestKey == json.encodeToString(hijriRequest(choice, year))) {
                    safely { entry.data.toDomain() }?.let { year to it }
                } else null
            }.toMap()
        }.orEmpty()
        val patches = cache.patches.values.filter { entry ->
            entry.country == location.countryCode && entry.provider == cache.hijriChoice?.provider &&
                hijri.values.any { it.calendarMethod == entry.calendarMethod }
        }.groupBy { it.calendarMethod }.mapValues { (_, entries) ->
            entries.flatMap { entry -> safely { entry.toDomain().patches }.orEmpty() }
        }
        ActiveCalendarData(location, salat, hijri, patches, salatChoice, hijriChoice)
    }.flowOn(ioDispatcher)

    suspend fun choice(kind: CalendarKind): CalendarChoice? =
        withContext(ioDispatcher) { store.snapshots.first().choice(kind) }

    fun providers(
        kind: CalendarKind,
        country: String,
        language: String,
        forceRefresh: Boolean = false,
    ): Flow<CalendarProviderCatalog> = flow {
        val key = CalendarProviderCacheKey(
            kind,
            country.trim().uppercase(Locale.ROOT),
            language.trim().replace('_', '-').lowercase(Locale.ROOT),
        )
        val cached = safely { providerCache.read(key) }
        cached?.let { emit(CalendarProviderCatalog(it.providers)) }
        if (!forceRefresh && cached?.isFresh(System.currentTimeMillis()) == true) return@flow

        val providers = try {
            providerRefreshLock.withLock {
                val latest = safely { providerCache.read(key) }
                if (!forceRefresh && latest?.isFresh(System.currentTimeMillis()) == true) {
                    return@withLock latest.providers
                }

                val fetched = fetchProviders(key)
                safely { providerCache.save(key, CachedCalendarProviders(fetched, System.currentTimeMillis())) }
                fetched
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val fallback = cached ?: safely { providerCache.read(key) } ?: throw error
            emit(CalendarProviderCatalog(fallback.providers, refreshFailed = true))
            return@flow
        }

        if (providers != cached?.providers) emit(CalendarProviderCatalog(providers))
    }.flowOn(ioDispatcher)

    private suspend fun fetchProviders(key: CalendarProviderCacheKey): List<CalendarProvider> =
        when (key.kind) {
            CalendarKind.Salat -> api.getSalatProviders(key.country, key.language).data
                .filter { it.capabilities.annual }
                .map {
                    CalendarProvider(
                        it.id, it.name, it.description,
                        defaults = it.recommendedConfiguration,
                        options = options(it.configurationOptions),
                    )
                }

            CalendarKind.Hijri -> api.getHijriProviders(key.country, key.language).data.map {
                CalendarProvider(
                    it.id, it.name, it.description, it.calendarMethod,
                    it.recommendedConfiguration, options(it.configurationOptions),
                )
            }
        }

    suspend fun apply(kind: CalendarKind, choice: CalendarChoice, location: LocationPreference): AnnualCoverage =
        withContext(ioDispatcher) {
            refreshLock.withLock {
                require(locations.location.first() == location) { "Location changed" }
                require(choice.countryCode == location.countryCode)
                val today = LocalDate.now(ZoneId.of(requireNotNull(location.timezone)))
                require(choice.supports(today.year)) { "Selected calendar rules do not support this year" }
                val cache = store.snapshots.first()
                when (kind) {
                    CalendarKind.Salat -> fetchSalat(choice, location, today.year, cache, saveChoice = true)
                    CalendarKind.Hijri -> fetchHijri(choice, today.year, cache, saveChoice = true)
                }
            }
        }

    internal suspend fun refreshCurrent(kind: CalendarKind): CalendarRefreshResult = withContext(ioDispatcher) {
        try {
            refreshLock.withLock {
                val location = locations.location.first() ?: return@withLock CalendarRefreshResult.NeedsLocation
                val country = location.countryCode ?: return@withLock CalendarRefreshResult.NeedsLocation
                val zone = safely { ZoneId.of(location.timezone) } ?: return@withLock CalendarRefreshResult.NeedsLocation
                val today = LocalDate.now(zone)
                val cache = store.snapshots.first()
                val choice = cache.choice(kind)?.takeIf { it.countryCode == country }
                    ?: return@withLock CalendarRefreshResult.NeedsProvider
                if (!choice.supports(today.year)) return@withLock CalendarRefreshResult.UnsupportedYear

                val coverage = when (kind) {
                    CalendarKind.Salat -> fetchSalat(choice, location, today.year, cache)
                    CalendarKind.Hijri -> fetchHijri(choice, today.year, cache)
                }
                if (today !in coverage) return@withLock CalendarRefreshResult.NoCoverage

                val tomorrow = today.plusDays(1)
                if (kind == CalendarKind.Salat && tomorrow.year != today.year) {
                    if (!choice.supports(tomorrow.year)) return@withLock CalendarRefreshResult.UnsupportedYear
                    if (tomorrow !in fetchSalat(choice, location, tomorrow.year, cache)) {
                        return@withLock CalendarRefreshResult.NoCoverage
                    }
                }
                CalendarRefreshResult.Updated
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: SalatApiException) {
            if (error.code == SalatApiException.LOCATION_NOT_RESOLVED) CalendarRefreshResult.LocationNotResolved
            else CalendarRefreshResult.Failed
        } catch (_: Exception) {
            CalendarRefreshResult.Failed
        }
    }

    suspend fun sync(): Boolean = withContext(ioDispatcher) {
        refreshLock.withLock {
            val location = locations.location.first() ?: return@withLock true
            val country = location.countryCode ?: return@withLock true
            val zone = safely { ZoneId.of(location.timezone) } ?: return@withLock true
            val today = LocalDate.now(zone)
            val cache = store.snapshots.first()

            val salatOk = cache.salatChoice?.takeIf { it.countryCode == country && it.supports(today.year) }?.let { choice ->
                safely {
                    val entry = cache.salat[today.year]?.takeIf {
                        it.requestKey == json.encodeToString(salatRequest(choice, location, today.year))
                    }
                    val coverage = entry?.data?.toDomain()?.coverage
                    val current = if (coverage == null || today !in coverage || !coverage.complete) {
                        fetchSalat(choice, location, today.year, cache)
                    } else coverage
                    val nextYear = today.year + 1
                    if (shouldPrefetch(current, today) && choice.supports(nextYear)) {
                        val next = cache.salat[nextYear]?.takeIf {
                            it.requestKey == json.encodeToString(salatRequest(choice, location, nextYear))
                        }
                        if (next?.data?.complete != true) fetchSalat(choice, location, nextYear, cache)
                    }
                    true
                } ?: false
            } ?: true

            val hijriOk = cache.hijriChoice?.takeIf { it.countryCode == country && it.supports(today.year) }?.let { choice ->
                safely {
                    val entry = cache.hijri[today.year]?.takeIf {
                        it.requestKey == json.encodeToString(hijriRequest(choice, today.year))
                    }
                    val coverage = entry?.data?.toDomain()?.coverage
                    val current = if (coverage == null || today !in coverage || !coverage.complete) {
                        fetchHijri(choice, today.year, cache)
                    } else coverage
                    val nextYear = today.year + 1
                    if (shouldPrefetch(current, today) && choice.supports(nextYear)) {
                        val next = cache.hijri[nextYear]?.takeIf {
                            it.requestKey == json.encodeToString(hijriRequest(choice, nextYear))
                        }
                        if (next?.data?.complete != true) fetchHijri(choice, nextYear, cache)
                    }
                    syncPatches(choice, today, store.snapshots.first())
                    true
                } ?: false
            } ?: true
            salatOk && hijriOk
        }
    }

    private suspend fun fetchSalat(
        choice: CalendarChoice,
        location: LocationPreference,
        year: Int,
        cache: CalendarSnapshot,
        saveChoice: Boolean = false,
    ): AnnualCoverage {
        val request = salatRequest(choice, location, year)
        val key = json.encodeToString(request)
        val previous = cache.salat[year]?.takeIf { it.requestKey == key }?.data
        val response = try {
            api.getSalatSchedule(request)
        } catch (error: HttpException) {
            throw json.salatApiFailure(error) ?: error
        }
        response.requireSalatSuccess()
        val data = payload(response, previous) { it.revision }
        require(data.year == year && data.provider == choice.provider && data.countryCode == choice.countryCode)
        val coverage = data.toDomain().coverage
        if (saveChoice) require(locations.location.first() == location) { "Location changed" }
        store.saveSalat(year, CachedCalendar(key, data), choice.takeIf { saveChoice })
        return coverage
    }

    private suspend fun fetchHijri(
        choice: CalendarChoice,
        year: Int,
        cache: CalendarSnapshot,
        saveChoice: Boolean = false,
    ): AnnualCoverage {
        val request = hijriRequest(choice, year)
        val key = json.encodeToString(request)
        val previous = cache.hijri[year]?.takeIf { it.requestKey == key }?.data
        val data = payload(api.getHijriCalendar(request), previous) { it.revision }
        require(data.year == year && data.provider == choice.provider)
        val coverage = data.toDomain().coverage
        if (saveChoice) require(locations.location.first()?.countryCode == choice.countryCode) { "Country changed" }
        store.saveHijri(year, CachedCalendar(key, data), choice.takeIf { saveChoice })
        return coverage
    }

    private suspend fun syncPatches(choice: CalendarChoice, today: LocalDate, cache: CalendarSnapshot) {
        val targets = cache.hijri.values.mapNotNull { entry ->
            val calendar = entry.data
            calendar.takeIf { entry.requestKey == json.encodeToString(hijriRequest(choice, it.year)) }
        }.flatMap { calendar ->
            calendar.toDomain().months.filter { month ->
                month.hijriMonth in PATCH_MONTHS &&
                    today in month.gregorianStart.minusDays(3)..month.gregorianStart.plusDays(7)
            }.map { calendar.calendarMethod to it.gregorianStart.year }
        }.distinct()
        for ((method, year) in targets) {
            val checkKey = json.encodeToString(listOf(choice.countryCode, choice.provider, method, today.toString()))
            if (cache.patchChecks[year] == checkKey) continue

            val patch = api.getHijriPatches(choice.countryCode, choice.provider, method, year).data
            require(patch.country == choice.countryCode && patch.provider == choice.provider &&
                patch.calendarMethod == method && patch.year == year)
            patch.toDomain()
            store.savePatch(patch, checkKey)
        }
    }

    private fun salatRequest(choice: CalendarChoice, location: LocationPreference, year: Int) =
        SalatRequestDto(
            choice.provider, year, location.toSalatRequestLocation(choice.provider),
            JsonObject(choice.configuration.toSortedMap()),
        )

    private fun hijriRequest(choice: CalendarChoice, year: Int) =
        HijriCalendarRequestDto(choice.provider, year, JsonObject(choice.configuration.toSortedMap()))

    private fun shouldPrefetch(coverage: AnnualCoverage, today: LocalDate): Boolean =
        coverage.complete && today in coverage && !today.isBefore(coverage.end.minusDays(PREFETCH_DAYS))

    private fun <T : Any> payload(response: AnnualDataResponseDto<T>, previous: T?, revision: (T) -> Int): T {
        val data = response.data
        if (previous != null && (response.meta.unchanged || response.meta.stale ||
                (data != null && revision(data) < revision(previous)))
        ) return previous
        return requireNotNull(data) { "Missing calendar payload" }
    }

    private fun options(data: JsonObject): Map<String, List<CalendarOption>> =
        data.mapNotNull { (key, value) ->
            val entries = (value as? JsonArray)?.mapNotNull option@{ entry ->
                when (entry) {
                    is JsonPrimitive -> entry.takeIf { it.content != "null" }?.let { CalendarOption(it, it.content) }
                    is JsonObject -> {
                        val id = (entry["id"] as? JsonPrimitive)
                            ?.takeUnless { it is kotlinx.serialization.json.JsonNull } ?: return@option null
                        CalendarOption(
                            id = id,
                            name = (entry["name"] as? JsonPrimitive)?.content ?: id.content,
                            minYear = (entry["min_year"] as? JsonPrimitive)?.intOrNull,
                            maxYear = (entry["max_year"] as? JsonPrimitive)?.intOrNull,
                        )
                    }
                    else -> null
                }
            }.orEmpty()
            entries.takeIf { it.isNotEmpty() }?.let { key to it }
        }.toMap()

    private inline fun <T> safely(block: () -> T): T? = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        null
    }

    private companion object {
        const val PREFETCH_DAYS = 14L
        val PATCH_MONTHS = setOf(1, 9, 10, 12)
    }
}
