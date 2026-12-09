package com.sadaqahcode.muslimlauncher.ui.calendar

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.BuildConfig
import com.sadaqahcode.muslimlauncher.data.local.store.LocationPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.repository.CalendarRepository
import com.sadaqahcode.muslimlauncher.data.repository.SalatApiException
import com.sadaqahcode.muslimlauncher.domain.model.calendar.AnnualCoverage
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarChoice
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarProvider
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.service.CalendarSyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class CalendarSetupState(
    val location: LocationPreference? = null,
    val year: Int? = null,
    val providers: List<CalendarProvider> = emptyList(),
    val provider: CalendarProvider? = null,
    val configuration: JsonObject = JsonObject(emptyMap()),
    val isLoading: Boolean = true,
    val isApplying: Boolean = false,
    val providerLoadFailed: Boolean = false,
    val coverage: AnnualCoverage? = null,
) {
    val canApply: Boolean
        get() {
            val selected = provider ?: return false
            val targetYear = year ?: return false
            if (isLoading || isApplying || location?.countryCode == null) return false
            return selected.options.all { (key, choices) ->
                val option = choices.firstOrNull { it.id == configuration[key] }
                option == null || option.supports(targetYear)
            }
        }
}

internal enum class CalendarSetupNotice {
    ProviderLoadFailed, CachedProviders, ApplyFailed, SalatLocationNotResolved, Saved, PartialSaved,
}

@HiltViewModel
class CalendarSetupViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: CalendarRepository,
    private val calendarSync: CalendarSyncScheduler,
    locations: LocationPrefsDataStore,
    settings: SettingsDataStore,
) : ViewModel() {
    val kind = CalendarKind.valueOf(checkNotNull(savedState.get<String>("kind")))
    private val _state = MutableStateFlow(CalendarSetupState())
    val state = _state.asStateFlow()
    val userSettings = settings.settings
    val activeSource = repository.activeData.map { data ->
        val today = LocalDate.now(data.calendarZone)
        when (kind) {
            CalendarKind.Salat -> data.salatSourceOn(today)
            CalendarKind.Hijri -> data.hijriSourceOn(today)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    private val reload = MutableStateFlow(0)
    private val pendingNotices = Channel<CalendarSetupNotice>(Channel.BUFFERED)
    internal val notices = pendingNotices.receiveAsFlow()

    init {
        viewModelScope.launch {
            var lastRetry = reload.value
            combine(locations.location, userSettings, reload) { location, prefs, retry ->
                Triple(location, prefs.language.code, retry)
            }.distinctUntilChanged().collectLatest { (location, language, retry) ->
                val forceRefresh = retry != lastRetry
                lastRetry = retry
                val country = location?.countryCode
                val year = location?.timezone?.let {
                    try {
                        LocalDate.now(ZoneId.of(it)).year
                    } catch (_: java.time.DateTimeException) {
                        null
                    }
                }
                _state.update { state ->
                    if (forceRefresh && state.location == location) {
                        state.copy(
                            year = year,
                            isLoading = country != null && state.providers.isEmpty(),
                            providerLoadFailed = false,
                        )
                    } else {
                        CalendarSetupState(location = location, year = year, isLoading = country != null)
                    }
                }
                if (country == null) return@collectLatest

                try {
                    val choice = repository.choice(kind)?.takeIf { it.countryCode == country }
                    repository.providers(kind, country, language, forceRefresh).collect { catalog ->
                        _state.update { state ->
                            val selected = state.provider
                            val provider = catalog.providers.firstOrNull {
                                it.id == (selected?.id ?: choice?.provider)
                            }
                            val configuration = when {
                                provider == null -> JsonObject(emptyMap())
                                selected?.id == provider.id -> state.configuration
                                else -> provider.initialConfiguration(kind, choice?.configuration)
                            }
                            state.copy(
                                providers = catalog.providers,
                                provider = provider,
                                configuration = configuration,
                                isLoading = false,
                                providerLoadFailed = catalog.refreshFailed && catalog.providers.isEmpty(),
                            )
                        }
                        if (catalog.refreshFailed) pendingNotices.trySend(CalendarSetupNotice.CachedProviders)
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    _state.update { it.copy(isLoading = false, providerLoadFailed = true) }
                    pendingNotices.trySend(CalendarSetupNotice.ProviderLoadFailed)
                }
            }
        }
    }

    fun retryProviders() {
        if (!_state.value.isApplying) reload.update { it + 1 }
    }

    fun selectProvider(provider: CalendarProvider) {
        _state.update {
            if (it.isApplying || provider == it.provider) it
            else it.copy(
                provider = provider,
                configuration = provider.initialConfiguration(kind),
                coverage = null,
            )
        }
    }

    fun selectOption(key: String, value: JsonPrimitive) {
        _state.update {
            val option = it.provider?.options?.get(key)?.firstOrNull { option -> option.id == value }
            val year = it.year
            if (it.isApplying || option == null || year == null || !option.supports(year)) it
            else it.copy(configuration = JsonObject(it.configuration + (key to value)), coverage = null)
        }
    }

    fun apply() {
        val current = _state.value
        val provider = current.provider ?: return
        val location = current.location ?: return
        val country = location.countryCode ?: return
        if (!current.canApply) return
        val selectedRules = provider.options.mapNotNull { (key, options) ->
            options.firstOrNull { it.id == current.configuration[key] }
        }
        val choice = CalendarChoice(
            countryCode = country,
            provider = provider.id,
            name = provider.name,
            configuration = current.configuration,
            calendarMethod = provider.calendarMethod,
            methodName = listOf("method", "calculationMethod").firstNotNullOfOrNull { key ->
                provider.options[key]?.firstOrNull { it.id == current.configuration[key] }?.name
            },
            minYear = selectedRules.mapNotNull { it.minYear }.maxOrNull(),
            maxYear = selectedRules.mapNotNull { it.maxYear }.minOrNull(),
        )

        _state.update { it.copy(isApplying = true) }
        viewModelScope.launch {
            try {
                val coverage = repository.apply(kind, choice, location)
                _state.update {
                    if (it.isApplying && it.location == location) {
                        it.copy(isApplying = false, coverage = coverage)
                    } else it
                }
                pendingNotices.trySend(
                    if (coverage.complete) CalendarSetupNotice.Saved else CalendarSetupNotice.PartialSaved,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (BuildConfig.DEBUG) {
                    val reason = error.message?.lineSequence()?.firstOrNull()?.substringBefore("JSON input:")
                    Log.w("CalendarSetup", "Failed to load ${kind.name} (${provider.id}, ${current.year}): ${error.javaClass.simpleName} ${reason?.take(160).orEmpty()}")
                }
                _state.update {
                    if (it.isApplying && it.location == location) {
                        it.copy(isApplying = false)
                    } else it
                }
                val notice = if ((error as? SalatApiException)?.code == SalatApiException.LOCATION_NOT_RESOLVED) {
                    CalendarSetupNotice.SalatLocationNotResolved
                } else {
                    CalendarSetupNotice.ApplyFailed
                }
                pendingNotices.trySend(notice)
                return@launch
            }
            calendarSync.enqueueNow()
        }
    }
}
