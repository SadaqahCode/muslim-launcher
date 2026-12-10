package com.sadaqahcode.muslimlauncher.domain.model

data class IbadahModeSettings(
    val active: Boolean,
    val appKeys: Set<String>,
    val appSelectionInitialized: Boolean,
    val onboardingDone: Boolean = false,
)
