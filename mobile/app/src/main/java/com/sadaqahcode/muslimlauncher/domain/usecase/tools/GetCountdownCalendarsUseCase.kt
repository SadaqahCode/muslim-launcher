package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.repository.CountdownRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCountdownCalendarsUseCase @Inject constructor(
    private val repository: CountdownRepository,
) {

    operator fun invoke(
        forceRefresh: Boolean = false,
        cacheValiditySeconds: Long =
            CountdownRepository.CALENDARS_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<CountdownCalendar>>> =
        repository.getCalendars(
            forceRefresh = forceRefresh,
            cacheValiditySeconds = cacheValiditySeconds,
        )
}