package com.sadaqahcode.muslimlauncher.ui.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateCheck
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateRefreshStatus
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateRepository
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateRelease
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@HiltViewModel
internal class AppUpdateViewModel(
    languages: Flow<AppLanguage>,
    private val checkUpdate: (AppLanguage, Boolean) -> Flow<AppUpdateCheck>,
    private val nowMillis: () -> Long,
) : ViewModel() {
    @Inject constructor(settings: SettingsDataStore, repository: AppUpdateRepository) : this(
        languages = settings.settings.map { it.language }.distinctUntilChanged(),
        checkUpdate = repository::check,
        nowMillis = System::currentTimeMillis,
    )

    private val foreground = MutableStateFlow(false)
    private val manualRefreshPending = MutableStateFlow(false)
    private val _state = MutableStateFlow<AppUpdateCheck?>(null)
    val state = _state.asStateFlow()
    private val _deferredRequiredRelease = MutableStateFlow<AppUpdateRelease?>(null)
    val deferredRequiredRelease = _deferredRequiredRelease.asStateFlow()

    init {
        viewModelScope.launch {
            var lastFailure: Pair<AppLanguage, AppUpdateCheck>? = null
            combine(foreground, languages) { active, language -> language.takeIf { active } }
                .distinctUntilChanged()
                .collectLatest { language ->
                    if (language == null) return@collectLatest

                    var forceRefresh = manualRefreshPending.compareAndSet(true, false)
                    val previousFailure = lastFailure?.takeIf { it.first == language }?.second
                    val retryAt = previousFailure?.nextCheckAtMillis
                    if (!forceRefresh && retryAt != null && retryAt > nowMillis()) {
                        _state.value = previousFailure
                        forceRefresh = awaitNextCheck(retryAt)
                    }

                    while (currentCoroutineContext().isActive) {
                        val completed = checkUpdate(language, forceRefresh)
                            .onEach { _state.value = it }
                            .last()
                        lastFailure = if (completed.refreshStatus == AppUpdateRefreshStatus.Failed) {
                            language to completed
                        } else {
                            null
                        }
                        val nextCheckAt = requireNotNull(completed.nextCheckAtMillis)
                        forceRefresh = awaitNextCheck(nextCheckAt)
                    }
                }
        }
    }

    fun deferRequiredUpdate(release: AppUpdateRelease) {
        _deferredRequiredRelease.value = release
    }

    fun setForeground(active: Boolean) {
        foreground.value = active
    }

    fun refresh() {
        manualRefreshPending.value = true
    }

    private suspend fun awaitNextCheck(nextCheckAtMillis: Long): Boolean {
        val waitMillis = (nextCheckAtMillis - nowMillis()).coerceAtLeast(1)
        return withTimeoutOrNull(waitMillis) {
            manualRefreshPending.first { it }
            manualRefreshPending.compareAndSet(true, false)
        } ?: false
    }
}
