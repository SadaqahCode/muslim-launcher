package com.sadaqahcode.muslimlauncher.domain.model

enum class DefaultLauncherStatus {

    /**
     * The current default launcher could not be
     * determined reliably.
     */
    Unknown,

    /**
     * Muslim Launcher holds the default home role.
     */
    Default,

    /**
     * Muslim Launcher does not hold the default home role.
     */
    NotDefault,
}