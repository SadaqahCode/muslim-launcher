package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flagodna.debugprint.dlog
import com.sadaqahcode.muslimlauncher.data.local.store.CountdownPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDateRange
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetCountdownCalendarsUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetCountdownDetailUseCase
import com.sadaqahcode.muslimlauncher.util.tr
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class CountdownViewModel @Inject constructor(
    private val getCountdownCalendars: GetCountdownCalendarsUseCase,
    private val getCountdownDetail: GetCountdownDetailUseCase,
    private val countdownPrefs: CountdownPrefsDataStore,
    private val settingsDs: SettingsDataStore,
) : ViewModel() {

    private companion object {
        const val TAG = "CountdownVM"
        const val DATE_CHECK_INTERVAL_MS = 30_000L
    }

    private val _uiState = MutableStateFlow(CountdownUiState())
    val uiState: StateFlow<CountdownUiState> = _uiState.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private var calendarsJob: Job? = null
    private var detailJob: Job? = null
    private var preferencesJob: Job? = null

    private var calendarsGeneration = 0L
    private var detailGeneration = 0L

    private var preferredCalendarId: String? = null
    private var requestedCalendar: CountdownCalendar? = null
    private var requestedRange: CountdownDateRange? = null

    private enum class CalendarFailure { LoadFailed, Empty }
    private var calendarFailure: CalendarFailure? = null
    private var deferDetailLoad = false

    init {
        observeSettings()
        loadCalendars()
        observeDate()
    }

    // Settings

    private fun observeSettings() {
        viewModelScope.launch {
            try {
                settingsDs.settings.collect { settings ->
                    _settings.value = settings
                    val language = settings.language.code
                    _uiState.update { current ->
                        current.copy(
                            isSettingsLoading = false,
                            calendarsError = calendarFailure?.let {
                                calendarErrorText(it, language)
                            },
                            detailError = current.detailError?.let {
                                detailErrorText(language)
                            },
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                dlog.e(TAG, "Settings read failed: ${e.message}")
            } finally {
                if (isActive) {
                    _uiState.update { it.copy(isSettingsLoading = false) }
                }
            }
        }
    }

    // Calendar catalogue

    private fun loadCalendars(forceRefresh: Boolean = false) {
        val generation = ++calendarsGeneration
        val startingDetailGeneration = detailGeneration
        calendarsJob?.cancel()
        deferDetailLoad = forceRefresh
        calendarFailure = null
        _uiState.update {
            it.copy(
                isCalendarsLoading = it.calendars.isEmpty(),
                calendarsError = null,
                isRefreshing = forceRefresh,
            )
        }

        calendarsJob = viewModelScope.launch {
            try {
                loadPreferences()
                getCountdownCalendars(forceRefresh = forceRefresh).collect { result ->
                    if (generation != calendarsGeneration) return@collect
                    when (result) {
                        Result.Loading -> {
                            _uiState.update {
                                it.copy(isCalendarsLoading = it.calendars.isEmpty())
                            }
                        }
                        is Result.Success -> applyCalendars(result.data)
                        is Result.Error -> handleCalendarFailure(CalendarFailure.LoadFailed)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == calendarsGeneration) {
                    dlog.e(TAG, "Calendar loading failed: ${e.message}")
                    handleCalendarFailure(CalendarFailure.LoadFailed)
                }
            } finally {
                if (generation == calendarsGeneration && isActive) {
                    deferDetailLoad = false
                    _uiState.update { it.copy(isCalendarsLoading = false) }
                    try {
                        if (forceRefresh) {
                            val calendar = _uiState.value.selectedCalendar
                            if (calendar != null) {
                                val range = getCountdownDetail.resolveRange(
                                    LocalDate.now(calendar.defaultTimezone),
                                )
                                // A selection or retry during refresh may have already
                                // requested the current calendar and range.
                                if (detailGeneration != startingDetailGeneration &&
                                    matchesRequest(calendar, range)
                                ) {
                                    detailJob?.join()
                                } else {
                                    loadDetail(calendar, forceRefresh = true).join()
                                }
                            }
                        }
                    } finally {
                        if (generation == calendarsGeneration && isActive) {
                            _uiState.update { it.copy(isRefreshing = false) }
                        }
                    }
                }
            }
        }
    }

    private suspend fun loadPreferences() {
        if (!_uiState.value.isPrefsLoading) return
        preferredCalendarId = try {
            countdownPrefs.selectedCalendarId.first()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dlog.e(TAG, "Preference read failed: ${e.message}")
            null
        }
        _uiState.update { it.copy(isPrefsLoading = false) }
    }

    private fun applyCalendars(calendars: List<CountdownCalendar>) {
        val items = calendars.sortedBy { it.position }
        if (items.isEmpty()) {
            invalidateDetail()
            calendarFailure = CalendarFailure.Empty
            _uiState.update {
                it.copy(
                    calendars = emptyList(),
                    selectedCalendarId = null,
                    detail = null,
                    today = null,
                    isCalendarsLoading = false,
                    isDetailLoading = false,
                    calendarsError = calendarErrorText(CalendarFailure.Empty),
                    detailError = null,
                )
            }
            return
        }

        val current = _uiState.value
        val selected = items.firstOrNull { it.id == preferredCalendarId }
            ?: items.firstOrNull { it.id == current.selectedCalendarId }
            ?: items.first()
        val today = LocalDate.now(selected.defaultTimezone)
        val range = getCountdownDetail.resolveRange(today)
        val requestChanged = !matchesRequest(selected, range)
        val retainedDetail = current.detail?.takeIf {
            it.calendar.id == selected.id && it.range == range &&
                    it.calendar.defaultTimezone == selected.defaultTimezone
        }
        val shouldLoadDetail = requestChanged ||
                (retainedDetail == null && detailJob?.isActive != true)

        if (requestChanged) invalidateDetail()
        calendarFailure = null
        _uiState.update {
            it.copy(
                calendars = items,
                selectedCalendarId = selected.id,
                today = today,
                detail = retainedDetail,
                isCalendarsLoading = false,
                calendarsError = null,
                isDetailLoading = retainedDetail == null &&
                        (shouldLoadDetail || it.isDetailLoading),
                detailError = if (requestChanged) null else it.detailError,
            )
        }
        if (shouldLoadDetail && !deferDetailLoad) loadDetail(selected)
    }

    private fun handleCalendarFailure(failure: CalendarFailure) {
        val visibleFailure = failure.takeIf { _uiState.value.calendars.isEmpty() }
        calendarFailure = visibleFailure
        _uiState.update {
            it.copy(
                isCalendarsLoading = false,
                calendarsError = visibleFailure?.let { calendarErrorText(it) },
            )
        }
    }

    // Calendar selection

    fun selectCalendar(calendarId: String) {
        val calendar = _uiState.value.calendars.firstOrNull {
            it.id == calendarId
        } ?: return

        persistCalendarSelection(calendarId)
        if (_uiState.value.selectedCalendarId == calendarId) return

        dlog.d(TAG, "Selecting calendar: $calendarId")
        invalidateDetail()
        _uiState.update {
            it.copy(
                selectedCalendarId = calendar.id,
                detail = null,
                detailError = null,
                today = LocalDate.now(calendar.defaultTimezone),
                isDetailLoading = true,
            )
        }
        loadDetail(calendar)
    }

    private fun persistCalendarSelection(calendarId: String) {
        preferredCalendarId = calendarId
        preferencesJob?.cancel()
        preferencesJob = viewModelScope.launch {
            try {
                countdownPrefs.saveSelectedCalendar(calendarId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                dlog.e(TAG, "Preference write failed: ${e.message}")
            }
        }
    }

    // Calendar detail

    private fun matchesRequest(calendar: CountdownCalendar, range: CountdownDateRange): Boolean =
        requestedCalendar?.id == calendar.id &&
                requestedCalendar?.defaultTimezone == calendar.defaultTimezone &&
                requestedRange == range

    private fun invalidateDetail() {
        ++detailGeneration
        detailJob?.cancel()
        detailJob = null
        requestedCalendar = null
        requestedRange = null
    }

    private fun loadDetail(
        calendar: CountdownCalendar,
        forceRefresh: Boolean = false,
    ): Job {
        val generation = ++detailGeneration
        detailJob?.cancel()
        val today = LocalDate.now(calendar.defaultTimezone)
        val range = getCountdownDetail.resolveRange(today)
        requestedCalendar = calendar
        requestedRange = range

        _uiState.update {
            val retainedDetail = it.detail?.takeIf { detail ->
                detail.calendar.id == calendar.id && detail.range == range &&
                        detail.calendar.defaultTimezone == calendar.defaultTimezone
            }
            it.copy(
                today = today,
                detail = retainedDetail,
                isDetailLoading = retainedDetail == null,
                detailError = null,
            )
        }

        val job = viewModelScope.launch {
            try {
                getCountdownDetail(
                    calendar = calendar,
                    range = range,
                    forceRefresh = forceRefresh,
                ).collect { result ->
                    if (generation != detailGeneration) return@collect
                    when (result) {
                        Result.Loading -> {
                            _uiState.update { it.copy(isDetailLoading = it.detail == null) }
                        }
                        is Result.Success -> {
                            _uiState.update {
                                it.copy(
                                    detail = result.data,
                                    today = LocalDate.now(calendar.defaultTimezone),
                                    isDetailLoading = false,
                                    detailError = null,
                                )
                            }
                        }
                        is Result.Error -> handleDetailFailure()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == detailGeneration) {
                    dlog.e(TAG, "Detail loading failed: ${calendar.id}, ${e.message}")
                    handleDetailFailure()
                }
            } finally {
                if (generation == detailGeneration && isActive) {
                    _uiState.update { it.copy(isDetailLoading = false) }
                }
            }
        }
        detailJob = job
        return job
    }

    private fun handleDetailFailure() {
        _uiState.update {
            it.copy(
                isDetailLoading = false,
                detailError = if (it.detail == null) detailErrorText() else null,
            )
        }
    }

    // Date observation

    private fun observeDate() {
        viewModelScope.launch {
            while (isActive) {
                updateToday()
                delay(DATE_CHECK_INTERVAL_MS)
            }
        }
    }

    fun updateToday() {
        val calendar = _uiState.value.selectedCalendar ?: return
        val today = LocalDate.now(calendar.defaultTimezone)
        if (_uiState.value.today != today) {
            _uiState.update { it.copy(today = today) }
        }
        val range = getCountdownDetail.resolveRange(today)
        if (!matchesRequest(calendar, range) && !deferDetailLoad) {
            dlog.i(TAG, "Countdown date range changed: $range")
            loadDetail(calendar)
        }
    }

    // Refresh and retry

    fun refresh() {
        if (_uiState.value.isRefreshing) return
        loadCalendars(forceRefresh = true)
    }

    fun retryCalendars() {
        if (_uiState.value.isRefreshing) return
        loadCalendars(forceRefresh = true)
    }

    fun retryDetail() {
        val calendar = _uiState.value.selectedCalendar ?: return
        loadDetail(calendar, forceRefresh = true)
    }

    // Localized errors

    private fun calendarErrorText(
        failure: CalendarFailure,
        language: String = _settings.value.language.code,
    ): String = when (failure) {
        CalendarFailure.LoadFailed -> tr(
            language = language,
            en = "Failed to load calendars",
            id = "Gagal memuat kalender",
            ar = "تعذّر تحميل التقاويم",
            ms = "Gagal memuatkan kalendar",
            ur = "کیلنڈر لوڈ نہیں ہو سکے",
            hi = "कैलेंडर लोड नहीं हो सके",
        )
        CalendarFailure.Empty -> tr(
            language = language,
            en = "No calendars available",
            id = "Tidak ada kalender yang tersedia",
            ar = "لا توجد تقاويم متاحة",
            ms = "Tiada kalendar tersedia",
            ur = "کوئی کیلنڈر دستیاب نہیں ہے",
            hi = "कोई कैलेंडर उपलब्ध नहीं है",
        )
    }

    private fun detailErrorText(language: String = _settings.value.language.code): String = tr(
        language = language,
        en = "Failed to load countdown events",
        id = "Gagal memuat agenda hitung mundur",
        ar = "تعذّر تحميل مناسبات العد التنازلي",
        ms = "Gagal memuatkan acara kira detik",
        ur = "تقریبات لوڈ نہیں ہو سکیں",
        hi = "कार्यक्रम लोड नहीं हो सके",
    )
}
