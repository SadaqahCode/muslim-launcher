package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.meaning
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.transliteration
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetAsmaulHusnaDetailUseCase
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetAsmaulHusnaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

data class AsmaulHusnaUiState(
    val isSettingsLoading: Boolean = true,
    val items: List<AsmaulHusna> = emptyList(),
    val selectedId: Int? = null,
    val searchQuery: String = "",
    val detailResult: Result<AsmaulHusnaDetail>? = null,
) {
    val totalCount: Int
        get() = items.size

    val isEmpty: Boolean
        get() = items.isEmpty()

    val isSearching: Boolean
        get() = searchQuery.isNotBlank()

    val hasSelection: Boolean
        get() = selectedItem != null

    val selectedItem: AsmaulHusna?
        get() = items.firstOrNull {
            it.id == selectedId
        }

    val selectedIndex: Int
        get() = items.indexOfFirst {
            it.id == selectedId
        }

    val selectedPosition: Int
        get() = selectedIndex + 1

    val hasPrevious: Boolean
        get() = selectedIndex > 0

    val hasNext: Boolean
        get() = selectedIndex >= 0 &&
                selectedIndex < items.lastIndex

    fun displayList(
        language: String,
    ): List<AsmaulHusna> {
        val query = searchQuery
            .trim()
            .normalizeSearch()

        if (query.isBlank()) {
            return items
        }

        val tokens = query
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        return items.filter { item ->

            val searchableContent = buildString {
                append(item.id)
                append(' ')

                append(item.position)
                append(' ')

                append(item.position.toString().padStart(2, '0'))
                append(' ')

                append(item.arabic)
                append(' ')

                append(item.transliteration)
                append(' ')

                append(item.transliteration(language))
                append(' ')

                append(item.meaning(language))
                append(' ')

                // Search across available transliteration locales.
                item.localizedTransliterations.values.forEach {
                    append(it)
                    append(' ')
                }

                // Search across all six supported languages.
                item.translations.values.forEach { translation ->
                    append(translation.meaning)
                    append(' ')

                    translation.description?.let {
                        append(it)
                        append(' ')
                    }
                }
            }.normalizeSearch()

            tokens.all { token ->
                searchableContent.contains(token)
            }
        }
    }

    fun displayCount(language: String): Int =
        displayList(language).size
}

@HiltViewModel
class AsmaulHusnaViewModel @Inject constructor(
    getAsmaulHusna: GetAsmaulHusnaUseCase,
    private val getAsmaulHusnaDetail: GetAsmaulHusnaDetailUseCase,
    private val settingsDs: SettingsDataStore,
) : ViewModel() {

    // ──────────────────────────────────────────────
    // Settings
    // ──────────────────────────────────────────────

    private val _settings = MutableStateFlow(
        UserSettings()
    )

    val settings: StateFlow<UserSettings> =
        _settings.asStateFlow()

    // ──────────────────────────────────────────────
    // Local catalogue
    // ──────────────────────────────────────────────

    private val catalogue = getAsmaulHusna()
        .sortedBy { it.position }

    // ──────────────────────────────────────────────
    // UI state
    // ──────────────────────────────────────────────

    private val _state = MutableStateFlow(
        AsmaulHusnaUiState(
            items = catalogue,
            selectedId = catalogue.firstOrNull()?.id,
        )
    )

    val state: StateFlow<AsmaulHusnaUiState> =
        _state.asStateFlow()

    // ──────────────────────────────────────────────
    // Remote detail
    // ──────────────────────────────────────────────

    private data class DetailRequest(
        val id: Int,
        val language: String,
    )

    private var detailJob: Job? = null

    private var activeDetailRequest: DetailRequest? = null

    init {
        observeSettings()
    }

    // ──────────────────────────────────────────────
    // Settings observation
    // ──────────────────────────────────────────────

    private fun observeSettings() {
        viewModelScope.launch {
            settingsDs.settings.collect { settings ->

                _settings.value = settings

                _state.update {
                    it.copy(
                        isSettingsLoading = false,
                    )
                }
            }
        }
    }

    // ──────────────────────────────────────────────
    // Remote detail request
    // ──────────────────────────────────────────────

    fun onDetailRequestChanged(
        id: Int?,
        language: String,
    ) {
        if (id == null) {
            cancelDetailRequest()

            _state.update {
                it.copy(
                    detailResult = null,
                )
            }

            return
        }

        val current = _state.value

        if (current.isSettingsLoading) return
        if (current.selectedId != id) return

        val request = DetailRequest(
            id = id,
            language = language,
        )

        // Do not restart the same active request.
        if (activeDetailRequest == request) return

        cancelDetailRequest()

        activeDetailRequest = request

        _state.update {
            it.copy(
                detailResult = Result.Loading,
            )
        }

        detailJob = viewModelScope.launch {

            getAsmaulHusnaDetail(
                id = request.id,
                language = request.language,
            ).collect { result ->

                // Ignore results from an obsolete request.
                if (activeDetailRequest != request) {
                    return@collect
                }

                _state.update { currentState ->

                    if (currentState.selectedId != request.id) {
                        currentState
                    } else {
                        currentState.copy(
                            detailResult = result,
                        )
                    }
                }
            }
        }
    }

    private fun cancelDetailRequest() {
        activeDetailRequest = null

        detailJob?.cancel()
        detailJob = null
    }

    // ──────────────────────────────────────────────
    // Selection
    // ──────────────────────────────────────────────

    fun select(id: Int) {
        val current = _state.value

        if (current.selectedId == id) return
        if (current.items.none { it.id == id }) return

        updateSelection(id)
    }

    fun selectPrevious() {
        val current = _state.value
        val index = current.selectedIndex

        if (index <= 0) return

        updateSelection(
            current.items[index - 1].id,
        )
    }

    fun selectNext() {
        val current = _state.value
        val index = current.selectedIndex

        if (index < 0 || index >= current.items.lastIndex) {
            return
        }

        updateSelection(
            current.items[index + 1].id,
        )
    }

    fun selectFirst() {
        updateSelection(
            _state.value.items.firstOrNull()?.id,
        )
    }

    fun selectLast() {
        updateSelection(
            _state.value.items.lastOrNull()?.id,
        )
    }

    fun clearSelection() {
        updateSelection(null)
    }

    private fun updateSelection(id: Int?) {
        if (_state.value.selectedId == id) return

        cancelDetailRequest()

        _state.update {
            it.copy(
                selectedId = id,
                detailResult = null,
            )
        }
    }

    // ──────────────────────────────────────────────
    // Search
    // ──────────────────────────────────────────────

    fun setSearchQuery(query: String) {
        _state.update {
            it.copy(
                searchQuery = query,
            )
        }
    }

    fun clearSearch() {
        _state.update {
            it.copy(
                searchQuery = "",
            )
        }
    }

    // ──────────────────────────────────────────────
    // Reset
    // ──────────────────────────────────────────────

    fun reset() {
        updateSelection(
            _state.value.items.firstOrNull()?.id,
        )

        clearSearch()
    }
}

// ──────────────────────────────────────────────────
// Search normalization
// ──────────────────────────────────────────────────

private val arabicDiacritics = Regex(
    "[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"
)

private val latinDiacritics = Regex(
    "(?<=\\p{IsLatin})\\p{M}+"
)

private val searchSeparators = Regex(
    "[-‐‑–—'’‘ʿʾ()]"
)

private val repeatedWhitespace = Regex(
    "\\s+"
)

/**
 * Search-only normalization.
 *
 * Does not modify the original Arabic,
 * transliteration, or translated content.
 */
private fun String.normalizeSearch(): String {
    var value = lowercase(Locale.ROOT)

    // Remove Arabic vowel marks and tatweel.
    value = value
        .replace(arabicDiacritics, "")
        .replace("\u0640", "")

    // Normalize common Arabic alif variants.
    value = value
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')

    // Remove Latin diacritics without stripping
    // meaningful Urdu or Devanagari combining marks.
    value = Normalizer.normalize(
        value,
        Normalizer.Form.NFD,
    ).replace(latinDiacritics, "")

    value = Normalizer.normalize(
        value,
        Normalizer.Form.NFC,
    )

    return value
        .replace(searchSeparators, "")
        .replace(repeatedWhitespace, " ")
        .trim()
}