package com.sadaqahcode.muslimlauncher.domain.model.tools.countdown

enum class CountdownEventType(
    val key: String,
) {

    EidAlFitr("eid-al-fitr"),

    EidAlAdha("eid-al-adha"),

    HijriNewYear("hijri-new-year"),

    RamadanStart("ramadan-start"),

    DayOfArafah("day-of-arafah"),

    Ashura("ashura"),

    Unknown("unknown");

    companion object {

        fun fromKey(key: String): CountdownEventType =
            entries.firstOrNull {
                it.key == key
            } ?: Unknown
    }
}