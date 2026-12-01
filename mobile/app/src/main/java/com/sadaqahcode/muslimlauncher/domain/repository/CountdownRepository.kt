package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownCalendar
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDateRange
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownDetail
import kotlinx.coroutines.flow.Flow

interface CountdownRepository {

    companion object {

        const val CALENDARS_CACHE_VALIDITY_SECONDS =
            7L * 24 * 60 * 60

        const val DETAIL_CACHE_VALIDITY_SECONDS =
            6L * 60 * 60
    }

    fun getCalendars(
        forceRefresh: Boolean = false,
        cacheValiditySeconds: Long =
            CALENDARS_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<List<CountdownCalendar>>>

    fun getDetail(
        calendarId: String,
        range: CountdownDateRange,
        forceRefresh: Boolean = false,
        cacheValiditySeconds: Long =
            DETAIL_CACHE_VALIDITY_SECONDS,
    ): Flow<Result<CountdownDetail>>

    suspend fun clearCache()
}