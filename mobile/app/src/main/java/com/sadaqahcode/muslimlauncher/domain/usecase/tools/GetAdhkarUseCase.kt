package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.Adhkar
import com.sadaqahcode.muslimlauncher.domain.repository.AdhkarRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAdhkarUseCase @Inject constructor(
    private val repository: AdhkarRepository,
) {

    operator fun invoke(
        tryOnlineFirst: Boolean = false,
        cacheValiditySeconds: Long =
            AdhkarRepository.DEFAULT_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<Adhkar>>> =
        repository.getAdhkar(
            tryOnlineFirst,
            cacheValiditySeconds,
        )
}