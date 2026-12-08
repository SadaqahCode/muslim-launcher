package com.sadaqahcode.muslimlauncher.domain.model

internal enum class AppOpeningPolicy { Direct, Confirm }

internal data class AppOpeningPolicies(
    val deen: AppOpeningPolicy = AppOpeningPolicy.Direct,
    val necessary: AppOpeningPolicy = AppOpeningPolicy.Confirm,
) {
    fun resolve(category: AppCategory, isDefaultPhoneOrSms: Boolean = false): AppOpeningPolicy {
        if (isDefaultPhoneOrSms) return AppOpeningPolicy.Direct

        return when (category) {
            AppCategory.DEEN -> deen
            AppCategory.DUNYA_NECESSARY -> necessary
            AppCategory.DUNYA_OPTIONAL, AppCategory.FITNAH_RISK -> AppOpeningPolicy.Confirm
        }
    }
}
