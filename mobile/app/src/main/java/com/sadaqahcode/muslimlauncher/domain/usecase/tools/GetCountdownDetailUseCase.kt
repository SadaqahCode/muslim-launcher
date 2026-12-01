package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDateRange
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDetail
import com.sadaqahcode.muslimlauncher.domain.repository.CountdownRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetCountdownDetailUseCase @Inject constructor(
    private val repository: CountdownRepository,
) {

    operator fun invoke(
        calendar: CountdownCalendar,
        forceRefresh: Boolean = false,
        cacheValiditySeconds: Long =
            CountdownRepository.DETAIL_CACHE_VALIDITY_SECONDS,
        range: CountdownDateRange = resolveRange(
            today = LocalDate.now(calendar.defaultTimezone),
        ),
    ): Flow<Result<CountdownDetail>> =
        repository.getDetail(
            calendarId = calendar.id,
            range = range,
            forceRefresh = forceRefresh,
            cacheValiditySeconds = cacheValiditySeconds,
        )

    fun resolveRange(
        today: LocalDate,
    ): CountdownDateRange =
        CountdownDateRange(
            startDate = LocalDate.of(
                today.year,
                1,
                1,
            ),
            endDate = LocalDate.of(
                today.year + 1,
                12,
                31,
            ),
        )
}