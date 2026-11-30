package com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar

enum class AdhkarTimeSlot(val code: String) {
    Morning("morning"),
    Evening("evening"),
    Both("both");

    fun matches(slot: AdhkarTimeSlot): Boolean =
        slot == Both || this == Both || this == slot

    companion object {
        fun fromCode(code: String): AdhkarTimeSlot =
            entries.firstOrNull { it.code == code }
                ?: throw IllegalArgumentException(
                    "Unsupported adhkar time slot: $code"
                )
    }
}