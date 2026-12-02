package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import com.sadaqahcode.muslimlauncher.domain.repository.AsmaulHusnaDetailRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAsmaulHusnaDetailUseCase @Inject constructor(
    private val repository: AsmaulHusnaDetailRepository,
) {

    operator fun invoke(
        id: Int,
        language: String,
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            AsmaulHusnaDetailRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<AsmaulHusnaDetail>> =
        repository.getDetail(
            id = id,
            language = language,
            tryOnlineFirst = tryOnlineFirst,
            cacheValiditySeconds = cacheValiditySeconds,
        )
}