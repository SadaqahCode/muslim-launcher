package com.sadaqahcode.muslimlauncher.ui.ibadah

import android.app.AutomaticZenRule
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import android.service.notification.Condition
import androidx.core.content.ContextCompat
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.service.IbadahDndConditionProvider
import com.sadaqahcode.muslimlauncher.service.ibadahDndConditionId
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

internal data class IbadahSystemStatus(
    val dndAccessGranted: Boolean = false,
    val dndActive: Boolean = false,
    val batterySaverActive: Boolean = false,
)

internal class IbadahSystemControls @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val power = context.getSystemService(PowerManager::class.java)
    private val owner = ComponentName(context, IbadahDndConditionProvider::class.java)
    private val conditionId = ibadahDndConditionId(context.packageName)

    val changes = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(NotificationManager.ACTION_NOTIFICATION_POLICY_ACCESS_GRANTED_CHANGED)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                addAction(NotificationManager.ACTION_AUTOMATIC_ZEN_RULE_STATUS_CHANGED)
            }
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        trySend(Unit)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    fun readStatus(): IbadahSystemStatus {
        val batterySaver = power?.isPowerSaveMode == true
        val manager = notifications?.takeIf { it.isNotificationPolicyAccessGranted }
            ?: return IbadahSystemStatus(batterySaverActive = batterySaver)

        return try {
            IbadahSystemStatus(
                dndAccessGranted = true,
                dndActive = manager.ibadahRules().any { (id, rule) -> manager.isActive(id, rule) },
                batterySaverActive = batterySaver,
            )
        } catch (_: SecurityException) {
            IbadahSystemStatus(batterySaverActive = batterySaver)
        }
    }

    fun toggleDnd(): Boolean {
        val manager = notifications?.takeIf { it.isNotificationPolicyAccessGranted } ?: return false
        val rules = manager.ibadahRules()
        return if (rules.any { (id, rule) -> manager.isActive(id, rule) }) {
            manager.removeIbadahRules(rules)
        } else {
            manager.enableDnd(rules)
        }
    }

    fun startDndIfAllowed(): Boolean {
        val manager = notifications?.takeIf { it.isNotificationPolicyAccessGranted } ?: return true
        val rules = manager.ibadahRules()
        return rules.any { (id, rule) -> manager.isActive(id, rule) } || manager.enableDnd(rules)
    }

    private fun NotificationManager.enableDnd(rules: Map<String, AutomaticZenRule>): Boolean {
        if (!removeIbadahRules(rules)) return false
        val name = context.getString(R.string.ibadah_mode_title)
        val id = addAutomaticZenRule(createRule(name)) ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            setAutomaticZenRuleState(id, Condition(conditionId, name, Condition.STATE_TRUE))
        }
        return true
    }

    fun stopDnd(): Boolean {
        val manager = notifications?.takeIf { it.isNotificationPolicyAccessGranted } ?: return true
        return manager.removeIbadahRules(manager.ibadahRules())
    }

    @Suppress("DEPRECATION")
    private fun createRule(name: String): AutomaticZenRule =
        AutomaticZenRule(name, owner, conditionId, NotificationManager.INTERRUPTION_FILTER_PRIORITY, true)

    private fun NotificationManager.ibadahRules(): Map<String, AutomaticZenRule> =
        automaticZenRules.filterValues { it.owner == owner && it.conditionId == conditionId }

    private fun NotificationManager.removeIbadahRules(rules: Map<String, AutomaticZenRule>): Boolean =
        rules.keys.all { removeAutomaticZenRule(it) || getAutomaticZenRule(it) == null }

    private fun NotificationManager.isActive(id: String, rule: AutomaticZenRule): Boolean {
        if (!rule.isEnabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            getAutomaticZenRuleState(id) == Condition.STATE_TRUE
        } else {
            currentInterruptionFilter in NotificationManager.INTERRUPTION_FILTER_PRIORITY..
                NotificationManager.INTERRUPTION_FILTER_ALARMS
        }
    }
}
