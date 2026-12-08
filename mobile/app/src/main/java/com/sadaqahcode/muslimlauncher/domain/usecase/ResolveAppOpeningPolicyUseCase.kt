package com.sadaqahcode.muslimlauncher.domain.usecase

import android.content.Context
import android.os.Process
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicies
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicy
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.util.getDefaultPhonePackage
import com.sadaqahcode.muslimlauncher.util.getDefaultSmsPackage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

internal class ResolveAppOpeningPolicyUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsDataStore,
) {
    suspend operator fun invoke(app: LauncherApp): AppOpeningPolicy = withContext(Dispatchers.IO) {
        val isDefaultPhoneOrSms = app.userId == Process.myUserHandle().hashCode() &&
            (app.packageName == getDefaultPhonePackage(context) ||
                app.packageName == getDefaultSmsPackage(context))

        val policies = if (app.category.isLowFriction && !isDefaultPhoneOrSms) {
            try {
                settings.appOpeningPolicies.first()
            } catch (_: IOException) {
                AppOpeningPolicies()
            }
        } else {
            AppOpeningPolicies()
        }

        policies.resolve(app.category, isDefaultPhoneOrSms)
    }
}
