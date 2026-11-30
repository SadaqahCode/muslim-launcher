package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.fallback.DefaultSalawatItems
import com.sadaqahcode.muslimlauncher.data.local.store.SalawatPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.Salawat
import com.sadaqahcode.muslimlauncher.domain.repository.SalawatRepository
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetSalawatUseCase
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

data class SalawatUiState(
    val isRefreshing: Boolean = false,
    val hasLoaded: Boolean = false,
    val error: String? = null,

    // Dependency loading
    val isSettingsLoading: Boolean = true,
    val isPrefsLoading: Boolean = true,

    // Catalogue
    val items: List<Salawat> = DefaultSalawatItems.ALL,

    // Selection
    val selectedId: Int? = null,

    // Favorites
    val favorites: Set<Int> = emptySet(),
    val showingFavoritesOnly: Boolean = false,
) {

    val selected: Salawat?
        get() = items.firstOrNull {
            it.id == selectedId
        } ?: items.firstOrNull()

    val displayList: List<Salawat>
        get() {
            val base = if (showingFavoritesOnly) {
                items.filter { it.id in favorites }
            } else {
                items
            }

            return base.sortedByDescending {
                it.id in favorites
            }
        }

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
class SalawatViewModel @Inject constructor(
    private val getSalawat: GetSalawatUseCase,
    private val prefs: SalawatPrefsDataStore,
    private val settingsDs: SettingsDataStore,
) : ViewModel() {

    private companion object {
        const val ERROR_LOAD_FAILED =
            "Failed to load salawat content."
    }

    private val _state = MutableStateFlow(SalawatUiState())
    val state: StateFlow<SalawatUiState> =
        _state.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> =
        _settings.asStateFlow()

    private var loadJob: Job? = null
    private var loadGeneration: Long = 0L

    /**
     * Preserve the preferred selection independently
     * of the currently available catalogue.
     */
    private var preferredSelectedId: Int? = null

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
                    prefs.lastSelectedId,
                ) { favorites, selectedId ->
                    favorites to selectedId
                }.collect { (favorites, savedId) ->

                    // Restore saved selection on the first emission.
                    // Do not overwrite an explicit user selection.
                    if (_state.value.isPrefsLoading) {
                        preferredSelectedId =
                            preferredSelectedId ?: savedId
                    }

                    _state.update { current ->

                        current.copy(
                            favorites = favorites,
                            selectedId = resolveSelectedId(
                                items = current.items,
                                currentSelectedId = current.selectedId,
                            ),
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
            SalawatRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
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
                getSalawat(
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

    /**
     * Replace the catalogue without losing the preferred
     * selection when temporary content is incomplete.
     */
    private fun applyCatalogue(items: List<Salawat>) {
        if (items.isEmpty()) {
            handleLoadError(ERROR_LOAD_FAILED)
            return
        }

        _state.update { current ->
            current.copy(
                items = items,
                selectedId = resolveSelectedId(
                    items = items,
                    currentSelectedId = current.selectedId,
                ),
                hasLoaded = true,
                error = null,
            )
        }
    }

    private fun handleLoadError(message: String) {
        _state.update { current ->
            current.copy(
                hasLoaded = true,
                error = if (current.items.isEmpty()) {
                    message
                } else {
                    null
                },
            )
        }
    }

    // ──────────────────────────────────────────────
    // Selection
    // ──────────────────────────────────────────────

    private fun resolveSelectedId(
        items: List<Salawat>,
        currentSelectedId: Int?,
    ): Int? {
        return preferredSelectedId
            ?.takeIf { id ->
                items.any { it.id == id }
            }
            ?: currentSelectedId
                ?.takeIf { id ->
                    items.any { it.id == id }
                }
            ?: items.firstOrNull()?.id
    }

    fun select(id: Int) {
        if (_state.value.items.none { it.id == id }) {
            return
        }

        preferredSelectedId = id

        _state.update {
            it.copy(selectedId = id)
        }

        viewModelScope.launch {
            prefs.saveLastSelected(id)
        }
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

    fun toggleFavoritesOnly() {
        _state.update {
            it.copy(
                showingFavoritesOnly = !it.showingFavoritesOnly,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Lifecycle
    // ──────────────────────────────────────────────

    override fun onCleared() {
        loadJob?.cancel()

        super.onCleared()
    }
}