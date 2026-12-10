package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih

import androidx.annotation.StringRes
import com.sadaqahcode.muslimlauncher.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.fallback.DefaultDhikrItems
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.local.store.TasbihDataStore
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.Dhikr
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrEntry
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.DhikrItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.HapticMode
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.name
import com.sadaqahcode.muslimlauncher.domain.repository.DhikrRepository
import com.sadaqahcode.muslimlauncher.domain.usecase.tools.GetDhikrItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

sealed interface TasbihHaptic {
    data object Tap : TasbihHaptic
    data object TargetReached : TasbihHaptic
    data object ResetConfirmNeeded : TasbihHaptic
    data object ResetConfirmed : TasbihHaptic
    data object StepDone : TasbihHaptic
    data object RoutineFinished : TasbihHaptic
}

enum class TasbihMode {
    Free,
    Guided,
}

/**
 * Keep existing preference keys compatible with TasbihDataStore.
 */
fun Dhikr.freeKey(): String = arabic

fun DhikrItem.guidedKey(): String = name("en")

data class TasbihUiState(
    val isRefreshing: Boolean = false,
    @StringRes val error: Int? = null,
    val items: List<DhikrItem> = DefaultDhikrItems.ALL,

    // General
    val mode: TasbihMode = TasbihMode.Free,
    val confirmingReset: Boolean = false,
    val hapticMode: HapticMode = HapticMode.Haptic,

    // Free mode
    val selectedFreeKey: String? = null,
    val freeTarget: Int = 33,
    val freeCounts: Map<String, Int> = emptyMap(),
    val favoriteFree: Set<String> = emptySet(),

    // Guided mode
    val selectedItemIndex: Int = 0,
    val entryIndex: Int = 0,
    val guidedCount: Int = 0,
    val finished: Boolean = false,
    val favoriteGuided: Set<String> = emptySet(),

    // Preferences
    val onboardingDone: Boolean = false,
    val prefsLoaded: Boolean = false,
) {

    val autoRun: Boolean
        get() = mode == TasbihMode.Guided

    // ──────────────────────────────────────────────
    // Catalogue
    // ──────────────────────────────────────────────

    val freeList: List<Dhikr>
        get() = items
            .flatMap { it.entries }
            .map { it.dhikr }
            .distinctBy { it.freeKey() }

    val freeDisplay: List<Dhikr>
        get() = freeList.sortedByDescending {
            it.freeKey() in favoriteFree
        }

    val guidedDisplay: List<DhikrItem>
        get() = items.sortedByDescending {
            it.guidedKey() in favoriteGuided
        }

    // ──────────────────────────────────────────────
    // Active content
    // ──────────────────────────────────────────────

    val currentFree: Dhikr?
        get() = freeList.firstOrNull {
            it.freeKey() == selectedFreeKey
        } ?: freeDisplay.firstOrNull()

    val currentItem: DhikrItem?
        get() = items.getOrNull(selectedItemIndex)

    val currentEntry: DhikrEntry?
        get() = currentItem?.entries?.getOrNull(entryIndex)

    val guidedDhikr: Dhikr?
        get() = currentEntry?.dhikr

    val activeDhikr: Dhikr?
        get() = if (autoRun) guidedDhikr else currentFree

    val isLastEntry: Boolean
        get() = currentItem?.entries?.let {
            it.isNotEmpty() && entryIndex >= it.lastIndex
        } ?: false

    // ──────────────────────────────────────────────
    // Counter
    // ──────────────────────────────────────────────

    val count: Int
        get() = if (autoRun) {
            guidedCount
        } else {
            currentFree?.let {
                freeCounts[it.freeKey()]
            } ?: 0
        }

    val target: Int
        get() = if (autoRun) {
            currentEntry?.repetitions ?: 0
        } else {
            freeTarget
        }

    val isFavoriteCurrent: Boolean
        get() = if (autoRun) {
            currentItem?.guidedKey()?.let {
                it in favoriteGuided
            } ?: false
        } else {
            currentFree?.freeKey()?.let {
                it in favoriteFree
            } ?: false
        }

    // ──────────────────────────────────────────────
    // Guided progress
    // ──────────────────────────────────────────────

    val totalRepetitions: Int
        get() = currentItem?.entries?.sumOf {
            it.repetitions
        } ?: 0

    val doneRepetitions: Int
        get() {
            if (finished) return totalRepetitions

            val completed = currentItem
                ?.entries
                ?.take(entryIndex.coerceAtLeast(0))
                ?.sumOf { it.repetitions }
                ?: 0

            return (completed + guidedCount)
                .coerceIn(0, totalRepetitions)
        }

    val progress: Float
        get() = if (totalRepetitions <= 0) {
            0f
        } else {
            (doneRepetitions / totalRepetitions.toFloat())
                .coerceIn(0f, 1f)
        }
}

@HiltViewModel
class TasbihViewModel @Inject constructor(
    private val getDhikrItems: GetDhikrItemsUseCase,
    private val prefs: TasbihDataStore,
    settingsDs: SettingsDataStore,
) : ViewModel() {

    companion object {
        private const val RESET_CONFIRM_TIMEOUT_MS = 3_000L

    }

    private val _state = MutableStateFlow(TasbihUiState())
    val state: StateFlow<TasbihUiState> = _state.asStateFlow()

    private val _haptics =
        MutableSharedFlow<TasbihHaptic>(extraBufferCapacity = 8)

    val haptics: SharedFlow<TasbihHaptic> =
        _haptics.asSharedFlow()

    private var loadJob: Job? = null
    private var resetConfirmJob: Job? = null

    private var loadGeneration: Long = 0L

    /**
     * Keep preferred selections independently from the temporary
     * fallback catalogue.
     */
    private var preferredFreeKey: String? = null
    private var preferredGuidedKey: String? = null

    val settings: StateFlow<UserSettings> = settingsDs.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings(),
        )

    init {
        initialize()
        observePreferences()
    }

    // ──────────────────────────────────────────────
    // Initialization
    // ──────────────────────────────────────────────

    private fun initialize() {
        viewModelScope.launch {
            try {
                val initial = combine(
                    prefs.favoriteFree,
                    prefs.favoriteGuided,
                    prefs.hapticMode,
                    prefs.onboardingDone,
                ) { favFree, favGuided, haptic, onboarding ->
                    InitialPrefs(
                        favoriteFree = favFree,
                        favoriteGuided = favGuided,
                        hapticMode = haptic,
                        onboardingDone = onboarding,
                    )
                }.first()

                val saved = prefs.readSaved()

                val savedMode = runCatching {
                    TasbihMode.valueOf(
                        saved.lastMode ?: TasbihMode.Free.name
                    )
                }.getOrDefault(TasbihMode.Free)

                preferredFreeKey = saved.freeKey
                preferredGuidedKey = saved.lastGuidedKey

                _state.update { current ->

                    val savedGuidedIndex = current.items
                        .indexOfFirst {
                            it.guidedKey() == preferredGuidedKey
                        }
                        .takeIf { it >= 0 }
                        ?: 0

                    current.copy(
                        mode = savedMode,
                        selectedFreeKey = preferredFreeKey,
                        freeTarget = saved.freeTarget
                            ?.takeIf { it >= 0 }
                            ?: current.freeTarget,
                        selectedItemIndex = savedGuidedIndex,
                        favoriteFree = initial.favoriteFree,
                        favoriteGuided = initial.favoriteGuided,
                        hapticMode = initial.hapticMode,
                        onboardingDone = initial.onboardingDone,
                        prefsLoaded = true,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Preferences failure must not prevent catalogue loading.
                _state.update {
                    it.copy(prefsLoaded = true)
                }
            }

            load()
        }
    }

    private fun observePreferences() {
        prefs.favoriteFree
            .onEach { favorites ->
                _state.update {
                    it.copy(favoriteFree = favorites)
                }
            }
            .launchIn(viewModelScope)

        prefs.favoriteGuided
            .onEach { favorites ->
                _state.update {
                    it.copy(favoriteGuided = favorites)
                }
            }
            .launchIn(viewModelScope)

        prefs.hapticMode
            .onEach { mode ->
                _state.update {
                    it.copy(hapticMode = mode)
                }
            }
            .launchIn(viewModelScope)

        prefs.onboardingDone
            .onEach { done ->
                _state.update {
                    it.copy(onboardingDone = done)
                }
            }
            .launchIn(viewModelScope)
    }

    // ──────────────────────────────────────────────
    // Catalogue loading
    // ──────────────────────────────────────────────

    fun retry() = load(tryOnlineFirst = true)

    fun load(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DhikrRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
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
                getDhikrItems(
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
                                R.string.tool_tasbih_load_failed
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == loadGeneration) {
                    handleLoadError(
                        R.string.tool_tasbih_load_failed
                    )
                }
            } finally {
                if (generation == loadGeneration) {
                    _state.update {
                        it.copy(isRefreshing = false)
                    }
                }
            }
        }
    }

    private fun handleLoadError(@StringRes message: Int) {
        _state.update { current ->
            current.copy(
                error = if (current.items.isEmpty()) {
                    message
                } else {
                    null
                },
            )
        }
    }

    /**
     * Replace the catalogue while preserving selections and counters
     * whenever the underlying content remains compatible.
     */
    private fun applyCatalogue(items: List<DhikrItem>) {
        val fresh = items
            .filter { it.entries.isNotEmpty() }
            .sortedBy { it.position }

        if (fresh.isEmpty()) return

        cancelResetConfirm()

        _state.update { current ->

            val oldItem = current.currentItem

            val newItemIndex = resolveGuidedIndex(
                items = fresh,
                current = current,
            )

            val newItem = fresh[newItemIndex]

            val preserveGuidedProgress =
                oldItem != null &&
                        oldItem.guidedKey() == newItem.guidedKey() &&
                        hasSameRoutine(oldItem, newItem)

            val newEntryIndex = if (preserveGuidedProgress) {
                current.entryIndex.coerceIn(
                    0,
                    newItem.entries.lastIndex,
                )
            } else {
                0
            }

            val newGuidedCount = if (preserveGuidedProgress) {
                current.guidedCount.coerceIn(
                    0,
                    newItem.entries[newEntryIndex].repetitions,
                )
            } else {
                0
            }

            val next = current.copy(
                items = fresh,
                selectedItemIndex = newItemIndex,
                entryIndex = newEntryIndex,
                guidedCount = newGuidedCount,
                finished = preserveGuidedProgress &&
                        current.finished,
                confirmingReset = false,
                error = null,
            )

            next.copy(
                selectedFreeKey = resolveFreeKey(next),
            )
        }
    }

    private fun resolveGuidedIndex(
        items: List<DhikrItem>,
        current: TasbihUiState,
    ): Int {
        val preferredIndex = items.indexOfFirst {
            it.guidedKey() == preferredGuidedKey
        }

        if (preferredIndex >= 0) return preferredIndex

        val currentKey = current.currentItem?.guidedKey()

        val currentIndex = items.indexOfFirst {
            it.guidedKey() == currentKey
        }

        if (currentIndex >= 0) return currentIndex

        val favoriteIndex = items.indexOfFirst {
            it.guidedKey() in current.favoriteGuided
        }

        return favoriteIndex.takeIf { it >= 0 } ?: 0
    }

    private fun resolveFreeKey(
        state: TasbihUiState,
    ): String? {
        val list = state.freeList

        return preferredFreeKey
            ?.takeIf { key ->
                list.any { it.freeKey() == key }
            }
            ?: state.selectedFreeKey
                ?.takeIf { key ->
                    list.any { it.freeKey() == key }
                }
            ?: list.firstOrNull {
                it.freeKey() in state.favoriteFree
            }?.freeKey()
            ?: list.firstOrNull()?.freeKey()
    }

    /**
     * Translation changes do not reset guided progress.
     *
     * Changes to phrase IDs, Arabic content, order or repetition
     * counts are treated as a different routine.
     */
    private fun hasSameRoutine(
        previous: DhikrItem,
        current: DhikrItem,
    ): Boolean {
        if (previous.entries.size != current.entries.size) {
            return false
        }

        return previous.entries
            .zip(current.entries)
            .all { (old, new) ->
                old.dhikr.id == new.dhikr.id &&
                        old.dhikr.arabic == new.dhikr.arabic &&
                        old.repetitions == new.repetitions
            }
    }

    // ──────────────────────────────────────────────
    // Settings
    // ──────────────────────────────────────────────

    fun setHapticMode(mode: HapticMode) {
        _state.update {
            it.copy(hapticMode = mode)
        }

        viewModelScope.launch {
            prefs.saveHapticMode(mode)
        }
    }

    // ──────────────────────────────────────────────
    // Free mode
    // ──────────────────────────────────────────────

    fun selectFree(key: String) {
        val current = _state.value

        if (current.freeList.none { it.freeKey() == key }) {
            return
        }

        preferredFreeKey = key

        cancelResetConfirm()

        _state.update {
            it.copy(
                mode = TasbihMode.Free,
                selectedFreeKey = key,
                entryIndex = 0,
                guidedCount = 0,
                finished = false,
                confirmingReset = false,
            )
        }

        viewModelScope.launch {
            prefs.saveLastFree(key)
            prefs.saveLastMode(TasbihMode.Free.name)
        }
    }

    fun moveFree(delta: Int) {
        val current = _state.value

        if (current.autoRun) return

        val list = current.freeDisplay

        if (list.isEmpty()) return

        val currentKey = current.currentFree?.freeKey()

        val index = list.indexOfFirst {
            it.freeKey() == currentKey
        }

        if (index < 0) return

        val targetIndex = (index + delta)
            .coerceIn(0, list.lastIndex)

        if (targetIndex != index) {
            selectFree(list[targetIndex].freeKey())
        }
    }

    fun selectTarget(target: Int) {
        if (target < 0) return

        cancelResetConfirm()

        _state.update {
            it.copy(
                freeTarget = target,
                confirmingReset = false,
            )
        }

        viewModelScope.launch {
            prefs.saveFreeTarget(target)
        }
    }

    // ──────────────────────────────────────────────
    // Favorites
    // ──────────────────────────────────────────────

    fun toggleFavoriteFree(key: String) {
        if (_state.value.freeList.none { it.freeKey() == key }) {
            return
        }

        viewModelScope.launch {
            prefs.toggleFavoriteFree(key)
        }
    }

    fun toggleFavoriteGuided(key: String) {
        if (_state.value.items.none { it.guidedKey() == key }) {
            return
        }

        viewModelScope.launch {
            prefs.toggleFavoriteGuided(key)
        }
    }

    // ──────────────────────────────────────────────
    // Guided mode
    // ──────────────────────────────────────────────

    fun startGuided(itemIndex: Int) {
        val item = _state.value.items.getOrNull(itemIndex)
            ?: return

        if (item.entries.isEmpty()) return

        val key = item.guidedKey()

        preferredGuidedKey = key

        cancelResetConfirm()

        _state.update {
            it.copy(
                mode = TasbihMode.Guided,
                selectedItemIndex = itemIndex,
                entryIndex = 0,
                guidedCount = 0,
                finished = false,
                confirmingReset = false,
            )
        }

        viewModelScope.launch {
            prefs.saveLastGuided(key)
            prefs.saveLastMode(TasbihMode.Guided.name)
        }
    }

    fun restartGuided() {
        startGuided(_state.value.selectedItemIndex)
    }

    fun exitGuided() {
        cancelResetConfirm()

        _state.update {
            it.copy(
                mode = TasbihMode.Free,
                entryIndex = 0,
                guidedCount = 0,
                finished = false,
                confirmingReset = false,
            )
        }

        viewModelScope.launch {
            prefs.saveLastMode(TasbihMode.Free.name)
        }
    }

    fun nextEntry() {
        val current = _state.value

        if (!current.autoRun || current.finished) return
        if (current.currentEntry == null) return

        cancelResetConfirm()

        if (current.isLastEntry) {
            finishRoutine()
        } else {
            goToEntry(current.entryIndex + 1)
        }
    }

    fun previousEntry() {
        val current = _state.value

        if (!current.autoRun || current.finished) return
        if (current.entryIndex <= 0) return

        cancelResetConfirm()

        goToEntry(current.entryIndex - 1)
    }

    private fun goToEntry(index: Int) {
        _state.update { current ->
            val entries = current.currentItem?.entries
                ?: return@update current

            if (index !in entries.indices) {
                return@update current
            }

            current.copy(
                entryIndex = index,
                guidedCount = 0,
                confirmingReset = false,
                finished = false,
            )
        }
    }

    private fun finishRoutine() {
        _state.update {
            it.copy(
                finished = true,
                confirmingReset = false,
            )
        }

        _haptics.tryEmit(TasbihHaptic.RoutineFinished)
    }

    // ──────────────────────────────────────────────
    // Counter
    // ──────────────────────────────────────────────

    fun tap() {
        val current = _state.value

        if (current.activeDhikr == null || current.finished) {
            return
        }

        cancelResetConfirm()

        if (current.autoRun) {
            handleGuidedTap(current)
        } else {
            handleFreeTap(current)
        }
    }

    private fun handleGuidedTap(current: TasbihUiState) {
        val entry = current.currentEntry ?: return
        val target = entry.repetitions

        if (target <= 0) return

        val next = (current.guidedCount + 1)
            .coerceAtMost(target)

        if (next >= target) {
            if (current.isLastEntry) {
                _state.update {
                    it.copy(
                        guidedCount = target,
                        finished = true,
                        confirmingReset = false,
                    )
                }

                _haptics.tryEmit(
                    TasbihHaptic.RoutineFinished
                )
            } else {
                goToEntry(current.entryIndex + 1)

                _haptics.tryEmit(TasbihHaptic.StepDone)
            }

            return
        }

        _state.update {
            it.withCount(next)
        }

        _haptics.tryEmit(TasbihHaptic.Tap)
    }

    private fun handleFreeTap(current: TasbihUiState) {
        val target = current.freeTarget
        val count = current.count

        if (target > 0 && count >= target) {
            _state.update {
                it.withCount(0)
            }

            _haptics.tryEmit(
                TasbihHaptic.ResetConfirmed
            )

            return
        }

        if (count == Int.MAX_VALUE) return

        val next = count + 1

        _state.update {
            it.withCount(next)
        }

        val haptic = if (target > 0 && next == target) {
            TasbihHaptic.TargetReached
        } else {
            TasbihHaptic.Tap
        }

        _haptics.tryEmit(haptic)
    }

    private fun TasbihUiState.withCount(
        count: Int,
    ): TasbihUiState {
        val safeCount = count.coerceAtLeast(0)

        if (autoRun) {
            return copy(
                guidedCount = safeCount,
                confirmingReset = false,
                finished = false,
            )
        }

        val key = currentFree?.freeKey() ?: return this

        return copy(
            freeCounts = freeCounts + (key to safeCount),
            confirmingReset = false,
        )
    }

    // ──────────────────────────────────────────────
    // Reset confirmation
    // ──────────────────────────────────────────────

    fun requestReset() {
        val current = _state.value

        if (current.activeDhikr == null) return
        if (current.count == 0) return

        if (current.confirmingReset) {
            cancelResetConfirm()

            _state.update {
                it.withCount(0)
            }

            _haptics.tryEmit(
                TasbihHaptic.ResetConfirmed
            )

            return
        }

        _state.update {
            it.copy(confirmingReset = true)
        }

        _haptics.tryEmit(
            TasbihHaptic.ResetConfirmNeeded
        )

        resetConfirmJob?.cancel()

        resetConfirmJob = viewModelScope.launch {
            delay(RESET_CONFIRM_TIMEOUT_MS.milliseconds)

            _state.update {
                it.copy(confirmingReset = false)
            }
        }
    }

    private fun cancelResetConfirm() {
        resetConfirmJob?.cancel()
        resetConfirmJob = null
    }

    // ──────────────────────────────────────────────
    // Onboarding
    // ──────────────────────────────────────────────

    fun completeOnboarding() {
        _state.update {
            it.copy(onboardingDone = true)
        }

        viewModelScope.launch {
            prefs.markOnboardingDone()
        }
    }

    fun resetOnboarding() {
        _state.update {
            it.copy(onboardingDone = false)
        }

        viewModelScope.launch {
            prefs.resetOnboarding()
        }
    }

    // ──────────────────────────────────────────────
    // Lifecycle
    // ──────────────────────────────────────────────

    override fun onCleared() {
        loadJob?.cancel()
        cancelResetConfirm()

        super.onCleared()
    }

    private data class InitialPrefs(
        val favoriteFree: Set<String>,
        val favoriteGuided: Set<String>,
        val hapticMode: HapticMode,
        val onboardingDone: Boolean,
    )
}