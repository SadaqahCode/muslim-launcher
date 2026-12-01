package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.fallback.DefaultDuaDetail
import com.sadaqahcode.muslimlauncher.data.local.fallback.DefaultDuaItems
import com.sadaqahcode.muslimlauncher.data.local.store.DuaPrefsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.Dua
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.description
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.displayTitle
import com.sadaqahcode.muslimlauncher.domain.repository.DuaRepository
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetDuaDetailUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetDuaItemsUseCase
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

data class DuaUiState(

    // Dependency loading
    val isSettingsLoading: Boolean = true,
    val isPrefsLoading: Boolean = true,

    // Catalogue
    val items: List<DuaItem> = DefaultDuaItems.ALL,
    val isCatalogueRefreshing: Boolean = false,
    val hasCatalogueLoaded: Boolean = false,
    val catalogueError: String? = null,
    val isCatalogueFallback: Boolean = true,

    // Selection
    val selectedSlug: String? =
        DefaultDuaItems.ALL.firstOrNull()?.slug,

    // Detail
    val detail: DuaDetail? =
        DefaultDuaItems.ALL.firstOrNull()?.slug
            ?.let(DefaultDuaDetail::get),

    val isDetailRefreshing: Boolean = false,
    val hasDetailLoaded: Boolean = false,
    val detailError: String? = null,
    val isDetailFallback: Boolean = true,

    // Favorites
    val favorites: Set<Int> = emptySet(),
    val showingFavoritesOnly: Boolean = false,

    // Search
    val searchQuery: String = "",

    // Preferences operation
    val preferencesError: String? = null,

    ) {

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    val selectedItem: DuaItem?
        get() = items.firstOrNull {
            it.slug == selectedSlug
        }

    val totalItems: Int
        get() = items.size

    val favoriteCount: Int
        get() = items.count {
            it.id in favorites
        }

    val isSearching: Boolean
        get() = searchQuery.isNotBlank()

    /**
     * Returns catalogue items filtered by search and favorites.
     *
     * Search operates on locally available metadata only.
     * Favorites are placed first without changing the original
     * position order within each group.
     */
    fun displayList(language: String): List<DuaItem> {
        val query = searchQuery.trim()

        return items
            .asSequence()
            .filter { item ->
                !showingFavoritesOnly ||
                        item.id in favorites
            }
            .filter { item ->
                if (query.isBlank()) {
                    true
                } else {
                    item.displayTitle(language)
                        .contains(query, ignoreCase = true) ||

                            item.description(language)
                                .orEmpty()
                                .contains(query, ignoreCase = true) ||

                            item.slug
                                .replace('-', ' ')
                                .contains(query, ignoreCase = true) ||

                            item.translations.values.any { translation ->
                                translation.title.contains(
                                    query,
                                    ignoreCase = true,
                                ) ||
                                        translation.description
                                            .orEmpty()
                                            .contains(
                                                query,
                                                ignoreCase = true,
                                            )
                            }
                }
            }
            .sortedWith(
                compareByDescending<DuaItem> {
                    it.id in favorites
                }.thenBy {
                    it.position
                }
            )
            .toList()
    }

    // ──────────────────────────────────────────────
    // Detail
    // ──────────────────────────────────────────────

    /**
     * Prevents content from another group from being rendered
     * while the selected detail is being replaced.
     */
    val selectedDetail: DuaDetail?
        get() = detail?.takeIf {
            it.slug == selectedSlug
        }

    val duas: List<Dua>
        get() = selectedDetail?.duas.orEmpty()

    val duaCount: Int
        get() = selectedDetail?.count
            ?: selectedItem?.count
            ?: 0

    val hasSelection: Boolean
        get() = selectedSlug != null

    val hasDetail: Boolean
        get() = selectedDetail != null

    val isFavoriteCurrent: Boolean
        get() = selectedItem?.id?.let {
            it in favorites
        } ?: false

    // ──────────────────────────────────────────────
    // Loading
    // ──────────────────────────────────────────────

    val isDependenciesLoading: Boolean
        get() = isSettingsLoading || isPrefsLoading

    val isCatalogueInitialLoading: Boolean
        get() = !hasCatalogueLoaded &&
                items.isEmpty() &&
                catalogueError == null

    val isDetailInitialLoading: Boolean
        get() = hasSelection &&
                !hasDetailLoaded &&
                selectedDetail == null &&
                detailError == null

    val isInitialLoading: Boolean
        get() = isDependenciesLoading ||
                isCatalogueInitialLoading

    val isRefreshing: Boolean
        get() = isCatalogueRefreshing ||
                isDetailRefreshing

    val isLoading: Boolean
        get() = isInitialLoading ||
                isRefreshing ||
                isDetailInitialLoading

    // ──────────────────────────────────────────────
    // Errors
    // ──────────────────────────────────────────────

    val hasCatalogueError: Boolean
        get() = catalogueError != null &&
                items.isEmpty()

    val hasDetailError: Boolean
        get() = detailError != null &&
                selectedDetail == null
}

@HiltViewModel
class DuaViewModel @Inject constructor(
    private val getDuaItems: GetDuaItemsUseCase,
    private val getDuaDetail: GetDuaDetailUseCase,
    private val prefs: DuaPrefsDataStore,
    private val settingsDs: SettingsDataStore,
) : ViewModel() {

    private companion object {

        const val ERROR_CATALOGUE_LOAD_FAILED =
            "Failed to load dua catalogue."

        const val ERROR_DETAIL_LOAD_FAILED =
            "Failed to load dua content."

        const val ERROR_PREFERENCES_READ_FAILED =
            "Failed to read dua preferences."

        const val ERROR_PREFERENCES_WRITE_FAILED =
            "Failed to save dua preferences."
    }

    // ──────────────────────────────────────────────
    // UI state
    // ──────────────────────────────────────────────

    private val _state = MutableStateFlow(DuaUiState())

    val state: StateFlow<DuaUiState> =
        _state.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())

    val settings: StateFlow<UserSettings> =
        _settings.asStateFlow()

    // ──────────────────────────────────────────────
    // Request management
    // ──────────────────────────────────────────────

    private var catalogueJob: Job? = null
    private var detailJob: Job? = null
    private var selectionSaveJob: Job? = null

    private var catalogueGeneration: Long = 0L
    private var detailGeneration: Long = 0L

    /**
     * Keeps the user's preferred selection independently
     * of the temporary built-in fallback catalogue.
     */
    private var preferredSelectedSlug: String? = null

    /**
     * The slug for which detail loading has already started.
     *
     * Prevents catalogue updates from unnecessarily loading
     * the same detail again.
     */
    private var requestedDetailSlug: String? = null

    init {
        observeSettings()
        observePreferences()
        loadCatalogue()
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
                        it.copy(
                            isSettingsLoading = false,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSettingsLoading = false,
                    )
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
                    prefs.lastSelectedSlug,
                ) { favorites, selectedSlug ->

                    SavedPreferences(
                        favorites = favorites,
                        selectedSlug = selectedSlug,
                    )

                }.collect { saved ->

                    val firstLoad =
                        _state.value.isPrefsLoading

                    if (firstLoad) {
                        preferredSelectedSlug =
                            preferredSelectedSlug
                                ?: saved.selectedSlug
                    }

                    _state.update {
                        it.copy(
                            favorites = saved.favorites,
                            isPrefsLoading = false,
                        )
                    }

                    if (firstLoad) {
                        reconcileSelection()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isPrefsLoading = false,
                        preferencesError =
                            ERROR_PREFERENCES_READ_FAILED,
                    )
                }

                reconcileSelection()
            }
        }
    }

    // ──────────────────────────────────────────────
    // Catalogue loading
    // ──────────────────────────────────────────────

    fun loadCatalogue(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DuaRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ) {
        val generation = ++catalogueGeneration

        catalogueJob?.cancel()

        _state.update {
            it.copy(
                isCatalogueRefreshing = true,
                catalogueError = null,
            )
        }

        catalogueJob = viewModelScope.launch {
            try {
                getDuaItems(
                    tryOnlineFirst = tryOnlineFirst,
                    cacheValiditySeconds = cacheValiditySeconds,
                ).collect { result ->

                    if (generation != catalogueGeneration) {
                        return@collect
                    }

                    when (result) {

                        Result.Loading -> Unit

                        is Result.Success -> {
                            applyCatalogue(result.data)
                        }

                        is Result.Error -> {
                            handleCatalogueError(
                                result.message
                                    ?: ERROR_CATALOGUE_LOAD_FAILED
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == catalogueGeneration) {
                    handleCatalogueError(
                        e.message
                            ?: ERROR_CATALOGUE_LOAD_FAILED
                    )
                }
            } finally {
                if (generation == catalogueGeneration) {

                    _state.update {
                        it.copy(
                            isCatalogueRefreshing = false,
                            hasCatalogueLoaded = true,
                        )
                    }

                    reconcileSelection()
                }
            }
        }
    }

    private fun applyCatalogue(
        items: List<DuaItem>,
    ) {
        if (items.isEmpty()) {
            handleCatalogueError(
                ERROR_CATALOGUE_LOAD_FAILED
            )
            return
        }

        _state.update {
            it.copy(
                items = items.sortedBy { item ->
                    item.position
                },
                hasCatalogueLoaded = true,
                isCatalogueFallback = false,
                catalogueError = null,
            )
        }

        reconcileSelection()
    }

    private fun handleCatalogueError(
        message: String,
    ) {
        _state.update {
            it.copy(
                hasCatalogueLoaded = true,
                catalogueError = message,
            )
        }

        reconcileSelection()
    }

    fun retryCatalogue() {
        loadCatalogue(
            tryOnlineFirst = true,
        )
    }

    // ──────────────────────────────────────────────
    // Selection restoration
    // ──────────────────────────────────────────────

    /**
     * Resolves selection whenever catalogue or initial
     * preferences become available.
     *
     * A saved slug must not be overwritten just because
     * the temporary fallback catalogue does not contain it.
     */
    private fun reconcileSelection() {
        val current = _state.value

        if (current.isPrefsLoading) return

        // Wait for the first catalogue result before
        // automatically selecting a temporary fallback.
        if (!current.hasCatalogueLoaded) return

        val items = current.items

        val preferredSlug = preferredSelectedSlug

        val resolvedSlug =
            preferredSlug?.takeIf { slug ->
                items.any { it.slug == slug }
            }
                ?: current.selectedSlug?.takeIf { slug ->
                    items.any { it.slug == slug }
                }
                ?: items.firstOrNull()?.slug

        if (resolvedSlug == null) {
            clearDetailSelection()
            return
        }

        // If we are displaying the built-in catalogue only,
        // still allow a previously selected group to recover
        // directly from its independent detail cache.
        val targetSlug =
            if (
                current.isCatalogueFallback &&
                !preferredSlug.isNullOrBlank()
            ) {
                preferredSlug
            } else {
                resolvedSlug
            }

        openDetail(
            slug = targetSlug,
            persistSelection = false,
        )
    }

    // ──────────────────────────────────────────────
    // User selection
    // ──────────────────────────────────────────────

    fun select(
        slug: String,
    ) {
        if (
            _state.value.items.none {
                it.slug == slug
            }
        ) {
            return
        }

        preferredSelectedSlug = slug

        openDetail(
            slug = slug,
            persistSelection = true,
        )
    }

    fun select(
        id: Int,
    ) {
        val item = _state.value.items
            .firstOrNull { it.id == id }
            ?: return

        select(item.slug)
    }

    private fun openDetail(
        slug: String,
        persistSelection: Boolean,
    ) {
        if (slug.isBlank()) return

        val current = _state.value

        val selectionChanged =
            current.selectedSlug != slug

        if (selectionChanged) {
            val fallback = DefaultDuaDetail.get(slug)

            _state.update {
                it.copy(
                    selectedSlug = slug,
                    detail = fallback,
                    hasDetailLoaded = false,
                    detailError = null,
                    isDetailFallback = fallback != null,
                    isDetailRefreshing = true,
                )
            }
        }

        if (persistSelection) {
            saveSelection(slug)
        }

        val shouldLoad =
            selectionChanged ||
                    requestedDetailSlug != slug

        if (shouldLoad) {
            loadDetail(slug = slug)
        }
    }

    private fun saveSelection(
        slug: String,
    ) {
        selectionSaveJob?.cancel()

        selectionSaveJob = viewModelScope.launch {
            writePreferences {
                prefs.saveLastSelected(slug)
            }
        }
    }

    private fun clearDetailSelection() {
        ++detailGeneration

        detailJob?.cancel()

        requestedDetailSlug = null

        _state.update {
            it.copy(
                selectedSlug = null,
                detail = null,
                hasDetailLoaded = false,
                isDetailRefreshing = false,
                isDetailFallback = false,
                detailError = null,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Detail loading
    // ──────────────────────────────────────────────

    fun loadDetail(
        slug: String? = _state.value.selectedSlug,
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DuaRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ) {
        if (slug.isNullOrBlank()) return

        if (_state.value.selectedSlug != slug) return

        val generation = ++detailGeneration

        detailJob?.cancel()

        requestedDetailSlug = slug

        _state.update {
            val existingDetail =
                it.detail?.takeIf { detail ->
                    detail.slug == slug
                }

            val fallback =
                if (existingDetail == null) {
                    DefaultDuaDetail.get(slug)
                } else {
                    null
                }

            it.copy(
                detail = existingDetail ?: fallback,
                isDetailRefreshing = true,
                detailError = null,
                isDetailFallback = if (
                    existingDetail != null
                ) {
                    it.isDetailFallback
                } else {
                    fallback != null
                },
            )
        }

        detailJob = viewModelScope.launch {
            try {
                getDuaDetail(
                    slug = slug,
                    tryOnlineFirst = tryOnlineFirst,
                    cacheValiditySeconds = cacheValiditySeconds,
                ).collect { result ->

                    if (!isCurrentDetailRequest(
                            slug = slug,
                            generation = generation,
                        )
                    ) {
                        return@collect
                    }

                    when (result) {

                        Result.Loading -> Unit

                        is Result.Success -> {
                            applyDetail(
                                requestedSlug = slug,
                                detail = result.data,
                            )
                        }

                        is Result.Error -> {
                            handleDetailError(
                                slug = slug,
                                message = result.message
                                    ?: ERROR_DETAIL_LOAD_FAILED,
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (
                    isCurrentDetailRequest(
                        slug = slug,
                        generation = generation,
                    )
                ) {
                    handleDetailError(
                        slug = slug,
                        message = e.message
                            ?: ERROR_DETAIL_LOAD_FAILED,
                    )
                }
            } finally {
                if (
                    isCurrentDetailRequest(
                        slug = slug,
                        generation = generation,
                    )
                ) {
                    _state.update {
                        it.copy(
                            isDetailRefreshing = false,
                            hasDetailLoaded = true,
                        )
                    }
                }
            }
        }
    }

    private fun isCurrentDetailRequest(
        slug: String,
        generation: Long,
    ): Boolean =
        generation == detailGeneration &&
                _state.value.selectedSlug == slug

    private fun applyDetail(
        requestedSlug: String,
        detail: DuaDetail,
    ) {
        if (detail.slug != requestedSlug) {
            handleDetailError(
                slug = requestedSlug,
                message = ERROR_DETAIL_LOAD_FAILED,
            )
            return
        }

        if (detail.duas.isEmpty()) {
            handleDetailError(
                slug = requestedSlug,
                message = ERROR_DETAIL_LOAD_FAILED,
            )
            return
        }

        _state.update { current ->
            if (current.selectedSlug != requestedSlug) {
                current
            } else {
                current.copy(
                    detail = detail.copy(
                        duas = detail.duas.sortedBy {
                            it.position
                        },
                    ),
                    hasDetailLoaded = true,
                    isDetailFallback = false,
                    detailError = null,
                )
            }
        }
    }

    private fun handleDetailError(
        slug: String,
        message: String,
    ) {
        _state.update { current ->

            if (current.selectedSlug != slug) {
                return@update current
            }

            val existingDetail =
                current.detail?.takeIf {
                    it.slug == slug
                }

            val fallback =
                if (existingDetail == null) {
                    DefaultDuaDetail.get(slug)
                } else {
                    null
                }

            current.copy(
                detail = existingDetail ?: fallback,
                hasDetailLoaded = true,
                detailError = message,
                isDetailFallback = if (
                    existingDetail != null
                ) {
                    current.isDetailFallback
                } else {
                    fallback != null
                },
            )
        }
    }

    fun retryDetail() {
        val slug = _state.value.selectedSlug ?: return

        loadDetail(
            slug = slug,
            tryOnlineFirst = true,
        )
    }

    /**
     * Refreshes catalogue and the currently opened detail.
     *
     * Useful for an explicit refresh-all action.
     */
    fun refreshAll() {
        retryCatalogue()
        retryDetail()
    }

    // ──────────────────────────────────────────────
    // Search
    // ──────────────────────────────────────────────

    fun setSearchQuery(
        query: String,
    ) {
        _state.update {
            it.copy(
                searchQuery = query,
            )
        }
    }

    fun clearSearch() {
        setSearchQuery("")
    }

    // ──────────────────────────────────────────────
    // Favorites
    // ──────────────────────────────────────────────

    fun toggleFavorite(
        id: Int,
    ) {
        val current = _state.value

        val existsInCatalogue =
            current.items.any { it.id == id }

        val existsInDetail =
            current.selectedDetail?.id == id

        if (!existsInCatalogue && !existsInDetail) {
            return
        }

        viewModelScope.launch {
            writePreferences {
                prefs.toggleFavorite(id)
            }
        }
    }

    fun toggleCurrentFavorite() {
        val current = _state.value

        val id = current.selectedDetail?.id
            ?: current.selectedItem?.id
            ?: return

        toggleFavorite(id)
    }

    fun toggleFavoritesOnly() {
        _state.update {
            it.copy(
                showingFavoritesOnly =
                    !it.showingFavoritesOnly,
            )
        }
    }

    fun setFavoritesOnly(
        enabled: Boolean,
    ) {
        _state.update {
            it.copy(
                showingFavoritesOnly = enabled,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Preferences error handling
    // ──────────────────────────────────────────────

    private suspend fun writePreferences(
        block: suspend () -> Unit,
    ) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    preferencesError =
                        ERROR_PREFERENCES_WRITE_FAILED,
                )
            }
        }
    }

    fun clearPreferencesError() {
        _state.update {
            it.copy(
                preferencesError = null,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Lifecycle
    // ──────────────────────────────────────────────

    override fun onCleared() {
        catalogueJob?.cancel()
        detailJob?.cancel()
        selectionSaveJob?.cancel()

        super.onCleared()
    }

    private data class SavedPreferences(
        val favorites: Set<Int>,
        val selectedSlug: String?,
    )
}