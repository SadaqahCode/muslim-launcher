package com.sadaqahcode.muslimlauncher.domain.model.location

data class ReverseLocation(
    val name: String?,
    val city: String?,
    val locality: String?,
    val district: String?,
    val county: String?,
    val state: String?,
    val country: String?,
    val countryCode: String?,
    val point: GeoPoint?,
    val timezone: String?,
    val administrativeAreas: List<AdministrativeArea>,
    val resolution: String?,
    val source: Source?,
) {
    data class AdministrativeArea(
        val name: String?,
        val level: Int?,
        val code: String?,
        val id: String?,
        val geonameId: Long?,
        val wikidataId: String?,
    )

    data class Source(
        val provider: String?,
        val method: String?,
        val id: String?,
        val attribution: Attribution?,
    )

    sealed interface Attribution {
        data class Text(val value: String) : Attribution

        data class Details(
            val provider: String?,
            val data: String?,
            val license: String?,
            val url: String?,
        ) : Attribution
    }
}
