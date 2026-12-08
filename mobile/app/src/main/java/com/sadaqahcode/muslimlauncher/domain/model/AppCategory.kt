package com.sadaqahcode.muslimlauncher.domain.model

enum class AppCategory {
    DEEN,
    DUNYA_NECESSARY,
    DUNYA_OPTIONAL,
    FITNAH_RISK,
    ;

    val isLowFriction: Boolean
        get() = this == DEEN || this == DUNYA_NECESSARY
}