package com.sadaqahcode.muslimlauncher.ui.location.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.source.DeviceLocationResult
import com.sadaqahcode.muslimlauncher.data.local.source.DeviceLocationSource
import com.sadaqahcode.muslimlauncher.data.local.store.LocationPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.location.DirectoryLocation
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationPreference
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import com.sadaqahcode.muslimlauncher.domain.usecase.location.GetCountriesUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.location.GetLocationDirectoryUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.location.GetReverseLocationUseCase
import com.sadaqahcode.muslimlauncher.service.CalendarSyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

internal enum class LocationSaveNotice { Saved, Failed }

@HiltViewModel
class LocationSetupViewModel @Inject constructor(
    private val deviceLocationSource: DeviceLocationSource,
    private val getCountries: GetCountriesUseCase,
    private val getLocationDirectory: GetLocationDirectoryUseCase,
    private val getReverseLocation: GetReverseLocationUseCase,
    private val locationPrefs: LocationPrefsDataStore,
    private val calendarSync: CalendarSyncScheduler,
    settingsDataStore: SettingsDataStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationSetupUiState())
    val uiState = _uiState.asStateFlow()
    val userSettings = settingsDataStore.settings
    private val saveNotices = Channel<LocationSaveNotice>(Channel.BUFFERED)
    internal val notices = saveNotices.receiveAsFlow()

    private var gpsJob: Job? = null
    private var directoryJob: Job? = null

    private val appLanguage = userSettings
        .map { it.language }
        .catch { error ->
            if (error is IOException) emit(AppLanguage.English) else throw error
        }
        .distinctUntilChanged()

    init {
        viewModelScope.launch {
            val saved = locationPrefs.location.first()
            val manualCountry = saved?.takeIf { it.method == LocationSetupMethod.Manual }?.countryCode
            _uiState.update {
                it.copy(
                    method = saved?.method,
                    selection = saved,
                    savedLocation = saved,
                    selectedCountryCode = manualCountry,
                    isRestoringLocation = false,
                )
            }
            if (manualCountry != null) loadDirectory(manualCountry, forceRefresh = false)
        }
        viewModelScope.launch {
            appLanguage.collect { language ->
                val countries = getCountries(language.code)
                _uiState.update { it.copy(countries = countries) }
            }
        }
    }

    fun saveLocation() {
        val state = _uiState.value
        val selection = state.selection ?: return
        if (!state.canSave) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                locationPrefs.save(selection)
                _uiState.update { it.copy(savedLocation = selection, isSaving = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
                saveNotices.trySend(LocationSaveNotice.Failed)
                return@launch
            }
            saveNotices.trySend(LocationSaveNotice.Saved)
            calendarSync.enqueueNow()
        }
    }

    fun selectGps() {
        _uiState.update {
            if (it.method == LocationSetupMethod.Gps) it
            else it.copy(method = LocationSetupMethod.Gps, selection = null)
        }
        requestGpsLocation()
    }

    // The screen can call this again after the Android permission result.
    fun requestGpsLocation() {
        if (_uiState.value.method != LocationSetupMethod.Gps || gpsJob?.isActive == true) return

        _uiState.update { it.copy(isGpsLoading = true, gpsIssue = null) }
        gpsJob = viewModelScope.launch {
            val result = try {
                deviceLocationSource.getCurrentLocation()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                DeviceLocationResult.Unavailable
            }

            currentCoroutineContext().ensureActive()
            val issue = when (result) {
                is DeviceLocationResult.Success -> {
                    resolveGpsLocation(LocationPreference(LocationSetupMethod.Gps, result.point))
                    return@launch
                }

                DeviceLocationResult.NoPermission -> GpsLocationIssue.PermissionRequired
                DeviceLocationResult.LocationOff -> GpsLocationIssue.LocationDisabled
                DeviceLocationResult.Unavailable -> GpsLocationIssue.Unavailable
            }
            _uiState.update { it.copy(isGpsLoading = false, gpsIssue = issue) }
        }
    }

    fun retryReverseLocation() {
        val state = _uiState.value
        if (state.method != LocationSetupMethod.Gps || gpsJob?.isActive == true) return
        val selection = state.selection?.takeIf { it.method == LocationSetupMethod.Gps } ?: return

        gpsJob = viewModelScope.launch { resolveGpsLocation(selection) }
    }

    private suspend fun resolveGpsLocation(selection: LocationPreference) {
        _uiState.update {
            it.copy(
                selection = selection,
                isGpsLoading = false,
                gpsIssue = null,
                isReverseLocationLoading = true,
                reverseLocationLoadFailed = false,
            )
        }
        val location = try {
            getReverseLocation(selection.point, appLanguage.first().code)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }

        currentCoroutineContext().ensureActive()
        val resolved = location?.let {
            selection.copy(
                name = listOf(it.name, it.city, it.locality, it.district, it.county, it.state)
                    .firstOrNull { name -> !name.isNullOrBlank() },
                region = it.state,
                countryName = it.country,
                countryCode = it.countryCode,
                timezone = it.timezone,
            )
        }
        _uiState.update {
            it.copy(
                selection = resolved ?: selection,
                isReverseLocationLoading = false,
                reverseLocationLoadFailed = location == null,
            )
        }
    }

    fun selectManual() {
        if (_uiState.value.method == LocationSetupMethod.Manual) return

        gpsJob?.cancel()
        gpsJob = null
        _uiState.update {
            it.copy(
                method = LocationSetupMethod.Manual,
                selection = null,
                isGpsLoading = false,
                gpsIssue = null,
                isReverseLocationLoading = false,
                reverseLocationLoadFailed = false,
            )
        }
    }

    fun selectCountry(countryCode: String) {
        val state = _uiState.value
        if (
            state.method != LocationSetupMethod.Manual ||
            state.selectedCountryCode == countryCode ||
            state.countries.none { it.code == countryCode }
        ) return

        loadDirectory(countryCode, forceRefresh = false)
    }

    fun retryDirectory() {
        val state = _uiState.value
        if (state.method != LocationSetupMethod.Manual || state.isDirectoryLoading) return
        val country = state.selectedCountryCode ?: return

        loadDirectory(country, forceRefresh = true)
    }

    fun selectLocation(location: DirectoryLocation) {
        _uiState.update { state ->
            val directory = state.directory
            if (state.method == LocationSetupMethod.Manual && directory != null &&
                location in directory.locations
            ) {
                state.copy(selection = location.toPreference(directory.countryCode))
            } else {
                state
            }
        }
    }

    private fun loadDirectory(countryCode: String, forceRefresh: Boolean) {
        directoryJob?.cancel()
        _uiState.update {
            val sameCountry = it.selectedCountryCode == countryCode
            it.copy(
                selectedCountryCode = countryCode,
                directory = it.directory.takeIf { sameCountry },
                selection = it.selection.takeIf { sameCountry },
                isDirectoryLoading = true,
                directoryLoadFailed = false,
            )
        }

        directoryJob = viewModelScope.launch {
            getLocationDirectory(countryCode, forceRefresh)
                .catch { error -> emit(Result.Error(error)) }
                .onCompletion { cause ->
                    if (cause == null) _uiState.update { it.copy(isDirectoryLoading = false) }
                }
                .collect { result ->
                    _uiState.update { state ->
                        when (result) {
                            Result.Loading -> state
                            is Result.Success -> state.copy(directory = result.data)
                            is Result.Error -> state.copy(directoryLoadFailed = true)
                        }
                    }
                }
        }
    }
}
