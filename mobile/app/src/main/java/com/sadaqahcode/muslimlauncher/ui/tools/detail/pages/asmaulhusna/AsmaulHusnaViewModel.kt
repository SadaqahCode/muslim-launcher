package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.meaning
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.transliteration
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetAsmaulHusnaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
    // Selection
    // ──────────────────────────────────────────────

    fun select(id: Int) {
        _state.update { current ->

            if (current.selectedId == id) {
                return@update current
            }

            if (current.items.none { it.id == id }) {
                return@update current
            }

            current.copy(
                selectedId = id,
            )
        }
    }

    fun selectPrevious() {
        _state.update { current ->

            val index = current.selectedIndex

            if (index <= 0) {
                return@update current
            }

            current.copy(
                selectedId = current.items[index - 1].id,
            )
        }
    }

    fun selectNext() {
        _state.update { current ->

            val index = current.selectedIndex

            if (index < 0 || index >= current.items.lastIndex) {
                return@update current
            }

            current.copy(
                selectedId = current.items[index + 1].id,
            )
        }
    }

    fun selectFirst() {
        _state.update { current ->
            current.copy(
                selectedId = current.items.firstOrNull()?.id,
            )
        }
    }

    fun selectLast() {
        _state.update { current ->
            current.copy(
                selectedId = current.items.lastOrNull()?.id,
            )
        }
    }

    fun clearSelection() {
        _state.update {
            it.copy(
                selectedId = null,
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
        _state.update { current ->
            current.copy(
                selectedId = current.items.firstOrNull()?.id,
                searchQuery = "",
            )
        }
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