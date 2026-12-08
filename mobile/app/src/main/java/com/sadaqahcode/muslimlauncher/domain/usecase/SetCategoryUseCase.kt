package com.sadaqahcode.muslimlauncher.domain.usecase

import com.sadaqahcode.muslimlauncher.data.local.AppPreferenceEntity
import com.sadaqahcode.muslimlauncher.data.repository.AppPreferencesRepository
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp

class SetCategoryUseCase(private val repo: AppPreferencesRepository) {

    suspend operator fun invoke(app: LauncherApp, category: AppCategory) =
        invoke(listOf(app), category)

    suspend operator fun invoke(apps: List<LauncherApp>, category: AppCategory) {
        repo.setCategories(
            apps.distinctBy { it.packageName to it.userId }.map { app ->
                AppPreferenceEntity(
                    packageName = app.packageName,
                    userId = app.userId,
                    category = category.name,
                    isPinned = app.isPinned,
                    isDocked = app.isDocked,
                )
            },
        )
    }
}
