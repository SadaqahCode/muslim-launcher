package com.sadaqahcode.muslimlauncher.data.local.mapper

import com.sadaqahcode.muslimlauncher.data.local.entity.AsmaulHusnaDetailCacheEntity
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import javax.inject.Inject

class AsmaulHusnaDetailCacheMapper @Inject constructor() {

    // ──────────────────────────────────────────────
    // Domain -> Cache
    // ──────────────────────────────────────────────

    fun toEntity(
        detail: AsmaulHusnaDetail,
        lastUpdated: Long = System.currentTimeMillis(),
    ): AsmaulHusnaDetailCacheEntity =
        AsmaulHusnaDetailCacheEntity(
            asmaulHusnaId = detail.asmaulHusnaId,
            language = detail.language,
            description = detail.description,
            references = detail.references,
            lastUpdated = lastUpdated,
            schemaVersion =
                AsmaulHusnaDetailCacheEntity.CURRENT_SCHEMA_VERSION,
        )

    // ──────────────────────────────────────────────
    // Cache -> Domain
    // ──────────────────────────────────────────────

    fun toDomain(
        entity: AsmaulHusnaDetailCacheEntity,
    ): AsmaulHusnaDetail =
        AsmaulHusnaDetail(
            asmaulHusnaId = entity.asmaulHusnaId,
            language = entity.language,
            description = entity.description,
            references = entity.references,
        )
}