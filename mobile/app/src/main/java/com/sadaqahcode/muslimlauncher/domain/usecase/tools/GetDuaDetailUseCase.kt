package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaDetail
import com.sadaqahcode.muslimlauncher.domain.repository.DuaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDuaDetailUseCase @Inject constructor(
    private val repository: DuaRepository,
) {

    operator fun invoke(
        slug: String,
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DuaRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<DuaDetail>> =
        repository.getDuaDetail(
            slug = slug,
            tryOnlineFirst = tryOnlineFirst,
            cacheValiditySeconds = cacheValiditySeconds,
        )
}