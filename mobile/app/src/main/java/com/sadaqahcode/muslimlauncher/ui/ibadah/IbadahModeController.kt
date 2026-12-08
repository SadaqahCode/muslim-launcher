package com.sadaqahcode.muslimlauncher.ui.ibadah

import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
internal class IbadahModeController @Inject constructor(
    private val store: SettingsDataStore,
    private val systemControls: IbadahSystemControls,
) {
    data class Change(val active: Boolean, val dndUpdated: Boolean, val modeChanged: Boolean)

    val settings = store.ibadahModeSettings
    private val modeChanges = Mutex()

    suspend fun setActive(active: Boolean): Change = modeChanges.withLock {
        val current = settings.first().active
        if (current == active) return@withLock Change(current, dndUpdated = true, modeChanged = false)
        changeMode(active)
    }

    suspend fun toggle(): Change = modeChanges.withLock {
        changeMode(!settings.first().active)
    }

    suspend fun toggleDnd(): Boolean = modeChanges.withLock {
        if (!settings.first().active) return@withLock true
        updateDnd(systemControls::toggleDnd)
    }

    private suspend fun changeMode(active: Boolean): Change = withContext(NonCancellable) {
        if (active) {
            store.setIbadahModeActive(true)
            Change(active = true, dndUpdated = updateDnd(systemControls::startDndIfAllowed), modeChanged = true)
        } else if (updateDnd(systemControls::stopDnd)) {
            store.setIbadahModeActive(false)
            Change(active = false, dndUpdated = true, modeChanged = true)
        } else {
            Change(active = true, dndUpdated = false, modeChanged = false)
        }
    }

    private suspend fun updateDnd(action: () -> Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            action()
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: IllegalStateException) {
            false
        }
    }
}
