package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.repository.DuaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDuaItemsUseCase @Inject constructor(
    private val repository: DuaRepository,
) {

    operator fun invoke(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            DuaRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<DuaItem>>> =
        repository.getDuaItems(
            tryOnlineFirst = tryOnlineFirst,
            cacheValiditySeconds = cacheValiditySeconds,
        )
}