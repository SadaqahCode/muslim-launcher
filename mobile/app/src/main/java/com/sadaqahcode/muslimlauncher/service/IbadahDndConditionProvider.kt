package com.sadaqahcode.muslimlauncher.service

import android.net.Uri
import android.service.notification.Condition
import android.service.notification.ConditionProviderService
import com.sadaqahcode.muslimlauncher.R

internal class IbadahDndConditionProvider : ConditionProviderService() {
    override fun onConnected() = Unit

    override fun onSubscribe(conditionId: Uri) {
        if (conditionId == ibadahDndConditionId(packageName)) {
            notifyCondition(Condition(conditionId, getString(R.string.ibadah_mode_title), Condition.STATE_TRUE))
        }
    }

    override fun onUnsubscribe(conditionId: Uri) = Unit
}

internal fun ibadahDndConditionId(packageName: String): Uri =
    Uri.Builder().scheme("condition").authority(packageName).appendPath("ibadah").build()
