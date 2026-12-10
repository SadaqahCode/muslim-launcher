package com.sadaqahcode.muslimlauncher.service

import android.net.Uri
import android.service.notification.Condition
import android.service.notification.ConditionProviderService
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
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
internal class IbadahDndConditionProvider : ConditionProviderService() {
    @Inject lateinit var settings: SettingsDataStore

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var subscription: Job? = null

    override fun onConnected() = Unit

    override fun onSubscribe(conditionId: Uri) {
        if (conditionId != ibadahDndConditionId(packageName)) return
        subscription?.cancel()
        subscription = serviceScope.launch {
            settings.ibadahModeSettings
                .map { it.active }
                .catch { error ->
                    if (error !is IOException) throw error
                    emit(false)
                }
                .distinctUntilChanged()
                .collect { active ->
                    val state = if (active) Condition.STATE_TRUE else Condition.STATE_FALSE
                    try {
                        notifyCondition(Condition(conditionId, getString(R.string.ibadah_mode_title), state))
                    } catch (_: SecurityException) {
                        // Access can be revoked while the rule is being updated.
                    }
                }
        }
    }

    override fun onUnsubscribe(conditionId: Uri) {
        if (conditionId == ibadahDndConditionId(packageName)) {
            subscription?.cancel()
            subscription = null
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}

internal fun ibadahDndConditionId(packageName: String): Uri =
    Uri.Builder().scheme("condition").authority(packageName).appendPath("ibadah").build()
