package com.sadaqahcode.muslimlauncher.ui.ibadah

import android.content.Context
import android.os.Process
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.IbadahModeSettings
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.util.getDefaultApps
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class DndFailure { Update, Cleanup }

@HiltViewModel
internal class IbadahModeViewModel @Inject constructor(
    private val store: SettingsDataStore,
    @ApplicationContext private val context: Context,
    private val systemControls: IbadahSystemControls,
    private val modeController: IbadahModeController,
) : ViewModel() {
    private val persistenceFailures = Channel<Unit>(Channel.CONFLATED)
    val failures = persistenceFailures.receiveAsFlow()
    val settings = modeController.settings
        .catch { error ->
            if (error !is IOException) throw error
            persistenceFailures.trySend(Unit)
            emit(IbadahModeSettings(active = false, appKeys = emptySet(), appSelectionInitialized = false))
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    private val dndErrors = Channel<DndFailure>(Channel.CONFLATED)
    val dndFailures = dndErrors.receiveAsFlow()
    private val systemRefreshes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val systemStatus = merge(systemControls.changes, systemRefreshes)
        .map { withContext(Dispatchers.IO) { systemControls.readStatus() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IbadahSystemStatus())

    fun refreshSystemStatus() {
        systemRefreshes.tryEmit(Unit)
    }

    fun setActive(active: Boolean) = update {
        val change = modeController.setActive(active)
        reportDndChange(change.dndUpdated, if (change.active) DndFailure.Update else DndFailure.Cleanup)
    }

    fun completeOnboarding() = update { store.completeIbadahModeOnboarding() }

    fun toggleDnd() = update {
        reportDndChange(modeController.toggleDnd())
    }

    private fun reportDndChange(updated: Boolean, failure: DndFailure = DndFailure.Update) {
        refreshSystemStatus()
        if (!updated) dndErrors.trySend(failure)
    }

    suspend fun seedDefaultApps(apps: List<LauncherApp>, limit: Int) {
        try {
            val appKeys = withContext(Dispatchers.IO) {
                val defaults = getDefaultApps(context)
                val userId = Process.myUserHandle().hashCode()
                val personalApps = apps.filter { it.userId == userId }
                defaults.packageNames
                    .mapNotNull { packageName ->
                        personalApps.firstOrNull { it.packageName == packageName }?.key
                    }
                    .take(limit)
                    .toSet()
            }
            store.seedIbadahModeApps(appKeys)
        } catch (_: IOException) {
            persistenceFailures.trySend(Unit)
        }
    }

    fun toggleApp(key: String, availableKeys: Set<String>, limit: Int) = update {
        store.toggleIbadahModeApp(key, availableKeys, limit)
    }

    private fun update(write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
            } catch (_: IOException) {
                persistenceFailures.trySend(Unit)
            }
        }
    }
}
