package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.remote.dto.AsmaulHusnaDetailResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import javax.inject.Inject

class AsmaulHusnaDetailDtoMapper @Inject constructor() {

    fun toDomain(
        response: AsmaulHusnaDetailResponseDto,
    ): AsmaulHusnaDetail {

        require(response.asmaulHusnaId in 1..99) {
            "Invalid Asmaul Husna ID: ${response.asmaulHusnaId}"
        }

        require(response.language.isNotBlank()) {
            "Missing Asmaul Husna detail language"
        }

        require(response.description.isNotBlank()) {
            "Empty Asmaul Husna detail description"
        }

        return AsmaulHusnaDetail(
            asmaulHusnaId = response.asmaulHusnaId,
            language = response.language,
            description = response.description,
            references = response.references,
        )
    }
}