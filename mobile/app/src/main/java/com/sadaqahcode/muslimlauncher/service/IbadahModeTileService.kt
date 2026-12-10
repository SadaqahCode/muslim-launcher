package com.sadaqahcode.muslimlauncher.service

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import com.sadaqahcode.muslimlauncher.MainActivity
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.ui.ibadah.IbadahModeController
import dagger.hilt.android.AndroidEntryPoint
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class IbadahModeTileService : TileService() {
    @Inject
    internal lateinit var controller: IbadahModeController

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var listeningJob: Job? = null
    private var clickJob: Job? = null

    override fun onStartListening() {
        super.onStartListening()
        listeningJob?.cancel()
        listeningJob = serviceScope.launch {
            controller.settings
                .map { if (it.active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE }
                .distinctUntilChanged()
                .catch { error ->
                    if (error !is IOException) throw error
                    emit(Tile.STATE_UNAVAILABLE)
                }
                .collect(::updateTile)
        }
    }

    override fun onStopListening() {
        listeningJob?.cancel()
        listeningJob = null
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        if (isSecure && isLocked) {
            unlockAndRun(::toggleMode)
        } else {
            toggleMode()
        }
    }

    private fun toggleMode() {
        if (clickJob?.isActive == true) return
        clickJob = serviceScope.launch {
            try {
                val change = controller.toggle()
                updateTile(if (change.active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE)
                if (!change.dndUpdated) {
                    val message = if (change.active) R.string.ibadah_dnd_update_failed
                    else R.string.ibadah_dnd_cleanup_failed
                    Toast.makeText(this@IbadahModeTileService, message, Toast.LENGTH_LONG).show()
                }
                if (change.active && change.modeChanged) openHome()
            } catch (_: IOException) {
                Toast.makeText(this@IbadahModeTileService, R.string.ibadah_mode_update_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateTile(newState: Int) {
        val tile = qsTile ?: return
        if (tile.state == newState) return
        tile.state = newState
        tile.updateTile()
    }

    private fun openHome() {
        val intent = Intent(Intent.ACTION_MAIN)
            .setClass(this, MainActivity::class.java)
            .addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        TileServiceCompat.startActivityAndCollapse(
            this,
            PendingIntentActivityWrapper(this, 0, intent, 0, false),
        )
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
