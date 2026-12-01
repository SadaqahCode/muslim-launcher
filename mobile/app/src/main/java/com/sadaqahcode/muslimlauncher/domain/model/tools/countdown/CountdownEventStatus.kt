package com.sadaqahcode.muslimlauncher.domain.model.tools.countdown

enum class CountdownEventStatus(
    val key: String,
) {

    Confirmed("confirmed"),

    Scheduled("scheduled"),

    Estimated("estimated"),

    Unknown("unknown");

    companion object {

        fun fromKey(key: String): CountdownEventStatus =
            entries.firstOrNull {
                it.key == key
            } ?: Unknown
    }
}