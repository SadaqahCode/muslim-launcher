package com.sadaqahcode.muslimlauncher.domain.usecase

import android.content.Context
import android.os.Process
import com.sadaqahcode.muslimlauncher.data.local.AppPreferenceEntity
import com.sadaqahcode.muslimlauncher.data.local.store.SettingsDataStore
import com.sadaqahcode.muslimlauncher.data.repository.AppPreferencesRepository
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.util.getDefaultPhonePackage
import com.sadaqahcode.muslimlauncher.util.getDefaultSmsPackage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class SeedDefaultAppCategoriesUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: AppPreferencesRepository,
    private val settings: SettingsDataStore,
) {
    suspend operator fun invoke(apps: List<LauncherApp>): Boolean {
        if (settings.defaultAppCategoriesInitialized.first()) return true

        val personalUserId = Process.myUserHandle().hashCode()
        val personalPackages = apps.filter { it.userId == personalUserId }
            .mapTo(mutableSetOf()) { it.packageName }
        if (personalPackages.isEmpty()) return false

        val defaults = setOfNotNull(getDefaultPhonePackage(context), getDefaultSmsPackage(context))
        val entries = defaults.intersect(personalPackages).map { packageName ->
            AppPreferenceEntity(
                packageName = packageName,
                userId = personalUserId,
                category = AppCategory.DUNYA_NECESSARY.name,
            )
        }

        if (entries.isNotEmpty()) preferences.insertMissing(entries)
        settings.markDefaultAppCategoriesInitialized()
        return true
    }
}
