package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.fallback.DefaultAdhkarItems
import com.sadaqahcode.muslimlauncher.data.local.store.AdhkarPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.forTimeSlot
import com.sadaqahcode.muslimlauncher.domain.repository.AdhkarRepository
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetAdhkarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdhkarUiState(
    val isRefreshing: Boolean = false,
    val hasLoaded: Boolean = false,
    val error: String? = null,

    // Dependency loading
    val isSettingsLoading: Boolean = true,
    val isPrefsLoading: Boolean = true,

    // Catalogue
    val items: List<Adhkar> = DefaultAdhkarItems.ALL,

    // Time slot
    val timeSlot: AdhkarTimeSlot = AdhkarTimeSlot.Morning,

    // Selection
    val selectedMorningId: Int? = null,
    val selectedEveningId: Int? = null,

    // Favorites
    val favorites: Set<Int> = emptySet(),
    val showingFavoritesOnly: Boolean = false,
) {

    // ──────────────────────────────────────────────
    // Time slot
    // ──────────────────────────────────────────────

    val isMorning: Boolean
        get() = timeSlot == AdhkarTimeSlot.Morning

    val isEvening: Boolean
        get() = timeSlot == AdhkarTimeSlot.Evening

    val morningItems: List<Adhkar>
        get() = items.forTimeSlot(AdhkarTimeSlot.Morning)

    val eveningItems: List<Adhkar>
        get() = items.forTimeSlot(AdhkarTimeSlot.Evening)

    val morningCount: Int
        get() = morningItems.size

    val eveningCount: Int
        get() = eveningItems.size

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    val activeItems: List<Adhkar>
        get() = items.forTimeSlot(timeSlot)

    val displayList: List<Adhkar>
        get() {
            val base = if (showingFavoritesOnly) {
                activeItems.filter { it.id in favorites }
            } else {
                activeItems
            }

            return base.sortedByDescending {
                it.id in favorites
            }
        }

    // ──────────────────────────────────────────────
    // Selection
    // ──────────────────────────────────────────────

    val selectedId: Int?
        get() = when (timeSlot) {
            AdhkarTimeSlot.Morning -> selectedMorningId
            AdhkarTimeSlot.Evening -> selectedEveningId
            AdhkarTimeSlot.Both -> null
        }

    val selected: Adhkar?
        get() = activeItems.firstOrNull {
            it.id == selectedId
        } ?: activeItems.firstOrNull()

    val isFavoriteCurrent: Boolean
        get() = selected?.id?.let {
            it in favorites
        } ?: false

    // ──────────────────────────────────────────────
    // Navigation
    // ──────────────────────────────────────────────

    val selectedIndex: Int
        get() = activeItems.indexOfFirst {
            it.id == selected?.id
        }

    val hasPrevious: Boolean
        get() = selectedIndex > 0

    val hasNext: Boolean
        get() = selectedIndex >= 0 &&
                selectedIndex < activeItems.lastIndex

    val currentPosition: Int
        get() = if (selectedIndex >= 0) {
            selectedIndex + 1
        } else {
            0
        }

    val totalItems: Int
        get() = activeItems.size

    // ──────────────────────────────────────────────
    // Loading
    // ──────────────────────────────────────────────

    val isInitialLoading: Boolean
        get() = !hasLoaded &&
                items.isEmpty() &&
                error == null

    val isLoading: Boolean
        get() = isInitialLoading ||
                isRefreshing ||
                isSettingsLoading ||
                isPrefsLoading
}

@HiltViewModel
class AdhkarViewModel @Inject constructor(
    private val getAdhkar: GetAdhkarUseCase,
    private val prefs: AdhkarPrefsDataStore,
    private val settingsDs: SettingsDataStore,
) : ViewModel() {

    private companion object {
        const val ERROR_LOAD_FAILED =
            "Failed to load adhkar content."
    }

    private val _state = MutableStateFlow(AdhkarUiState())

    val state: StateFlow<AdhkarUiState> =
        _state.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())

    val settings: StateFlow<UserSettings> =
        _settings.asStateFlow()

    private var loadJob: Job? = null
    private var loadGeneration: Long = 0L

    /**
     * Preserve preferred selections independently
     * from the temporary fallback catalogue.
     */
    private var preferredMorningId: Int? = null
    private var preferredEveningId: Int? = null
    private var preferredTimeSlot: AdhkarTimeSlot? = null

    init {
        observeSettings()
        observePreferences()
        load()
    }

    // ──────────────────────────────────────────────
    // Settings
    // ──────────────────────────────────────────────

    private fun observeSettings() {
        viewModelScope.launch {
            try {
                settingsDs.settings.collect { settings ->

                    _settings.value = settings

                    _state.update {
                        it.copy(isSettingsLoading = false)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSettingsLoading = false)
                }
            }
        }
    }

    // ──────────────────────────────────────────────
    // Preferences
    // ──────────────────────────────────────────────

    private fun observePreferences() {
        viewModelScope.launch {
            try {
                combine(
                    prefs.favoriteIds,
                    prefs.lastTimeSlot,
                    prefs.lastMorningSelectedId,
                    prefs.lastEveningSelectedId,
                ) { favorites, timeSlot, morningId, eveningId ->

                    AdhkarPreferences(
                        favorites = favorites,
                        timeSlot = timeSlot,
                        morningId = morningId,
                        eveningId = eveningId,
                    )

                }.collect { saved ->

                    if (_state.value.isPrefsLoading) {

                        preferredTimeSlot =
                            preferredTimeSlot ?: saved.timeSlot

                        preferredMorningId =
                            preferredMorningId ?: saved.morningId

                        preferredEveningId =
                            preferredEveningId ?: saved.eveningId
                    }

                    _state.update { current ->

                        val slot = preferredTimeSlot
                            ?: current.timeSlot

                        val morningId = resolveSelectedId(
                            items = current.morningItems,
                            preferredId = preferredMorningId,
                            currentId = current.selectedMorningId,
                        )

                        val eveningId = resolveSelectedId(
                            items = current.eveningItems,
                            preferredId = preferredEveningId,
                            currentId = current.selectedEveningId,
                        )

                        current.copy(
                            timeSlot = slot,
                            favorites = saved.favorites,
                            selectedMorningId = morningId,
                            selectedEveningId = eveningId,
                            isPrefsLoading = false,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(isPrefsLoading = false)
                }
            }
        }
    }

    // ──────────────────────────────────────────────
    // Catalogue loading
    // ──────────────────────────────────────────────

    fun retry() = load(tryOnlineFirst = true)

    fun load(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            AdhkarRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ) {
        val generation = ++loadGeneration

        loadJob?.cancel()

        _state.update {
            it.copy(
                isRefreshing = true,
                error = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                getAdhkar(
                    tryOnlineFirst = tryOnlineFirst,
                    cacheValiditySeconds = cacheValiditySeconds,
                ).collect { result ->

                    if (generation != loadGeneration) {
                        return@collect
                    }

                    when (result) {
                        Result.Loading -> Unit

                        is Result.Success -> {
                            applyCatalogue(result.data)
                        }

                        is Result.Error -> {
                            handleLoadError(
                                result.message ?: ERROR_LOAD_FAILED
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == loadGeneration) {
                    handleLoadError(
                        e.message ?: ERROR_LOAD_FAILED
                    )
                }
            } finally {
                if (generation == loadGeneration) {
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            hasLoaded = true,
                        )
                    }
                }
            }
        }
    }

    private fun applyCatalogue(items: List<Adhkar>) {
        if (items.isEmpty()) {
            handleLoadError(ERROR_LOAD_FAILED)
            return
        }

        val morningItems =
            items.forTimeSlot(AdhkarTimeSlot.Morning)

        val eveningItems =
            items.forTimeSlot(AdhkarTimeSlot.Evening)

        _state.update { current ->

            val morningId = resolveSelectedId(
                items = morningItems,
                preferredId = preferredMorningId,
                currentId = current.selectedMorningId,
            )

            val eveningId = resolveSelectedId(
                items = eveningItems,
                preferredId = preferredEveningId,
                currentId = current.selectedEveningId,
            )

            current.copy(
                items = items,
                selectedMorningId = morningId,
                selectedEveningId = eveningId,
                hasLoaded = true,
                error = null,
            )
        }
    }

    private fun handleLoadError(message: String) {
        _state.update { current ->
            current.copy(
                hasLoaded = true,
                error = message,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Time slot
    // ──────────────────────────────────────────────

    fun selectTimeSlot(slot: AdhkarTimeSlot) {
        if (slot == AdhkarTimeSlot.Both) return

        if (_state.value.timeSlot == slot) return

        preferredTimeSlot = slot

        _state.update {
            it.copy(timeSlot = slot)
        }

        viewModelScope.launch {
            prefs.saveLastTimeSlot(slot)
        }
    }

    fun selectMorning() {
        selectTimeSlot(AdhkarTimeSlot.Morning)
    }

    fun selectEvening() {
        selectTimeSlot(AdhkarTimeSlot.Evening)
    }

    // ──────────────────────────────────────────────
    // Selection
    // ──────────────────────────────────────────────

    private fun resolveSelectedId(
        items: List<Adhkar>,
        preferredId: Int?,
        currentId: Int?,
    ): Int? =
        preferredId
            ?.takeIf { id ->
                items.any { it.id == id }
            }
            ?: currentId
                ?.takeIf { id ->
                    items.any { it.id == id }
                }
            ?: items.firstOrNull()?.id

    fun select(id: Int) {
        val current = _state.value

        if (current.activeItems.none { it.id == id }) {
            return
        }

        val slot = current.timeSlot

        when (slot) {
            AdhkarTimeSlot.Morning -> {
                preferredMorningId = id

                _state.update {
                    it.copy(selectedMorningId = id)
                }
            }

            AdhkarTimeSlot.Evening -> {
                preferredEveningId = id

                _state.update {
                    it.copy(selectedEveningId = id)
                }
            }

            AdhkarTimeSlot.Both -> return
        }

        viewModelScope.launch {
            prefs.saveLastSelected(
                slot = slot,
                id = id,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Navigation
    // ──────────────────────────────────────────────

    fun previous() {
        move(-1)
    }

    fun next() {
        move(1)
    }

    fun move(delta: Int) {
        val current = _state.value
        val items = current.activeItems

        if (items.isEmpty()) return

        val index = current.selectedIndex

        if (index < 0) return

        val targetIndex = (index.toLong() + delta)
            .coerceIn(0L, items.lastIndex.toLong())
            .toInt()

        if (targetIndex == index) return

        select(items[targetIndex].id)
    }

    // ──────────────────────────────────────────────
    // Favorites
    // ──────────────────────────────────────────────

    fun toggleFavorite(id: Int) {
        if (_state.value.items.none { it.id == id }) {
            return
        }

        viewModelScope.launch {
            prefs.toggleFavorite(id)
        }
    }

    fun toggleCurrentFavorite() {
        val id = _state.value.selected?.id ?: return

        toggleFavorite(id)
    }

    fun toggleFavoritesOnly() {
        _state.update {
            it.copy(
                showingFavoritesOnly = !it.showingFavoritesOnly,
            )
        }
    }

    fun setFavoritesOnly(enabled: Boolean) {
        _state.update {
            it.copy(showingFavoritesOnly = enabled)
        }
    }

    // ──────────────────────────────────────────────
    // Lifecycle
    // ──────────────────────────────────────────────

    override fun onCleared() {
        loadJob?.cancel()

        super.onCleared()
    }

    private data class AdhkarPreferences(
        val favorites: Set<Int>,
        val timeSlot: AdhkarTimeSlot?,
        val morningId: Int?,
        val eveningId: Int?,
    )
}