package com.sadaqahcode.muslimlauncher.data.remote.api

import com.sadaqahcode.muslimlauncher.data.remote.dto.AdhkarResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AsmaulHusnaDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.ChallengeResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownCalendarsResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DhikrResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaItemsResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalawatResponseDto
import com.sadaqahcode.muslimlauncher.data.utils.AuthType
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Tag

interface ApiService {

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/challenge/get")
    suspend fun getChallenge(
        @Tag authType: AuthType = AuthType.HMAC,
    ): ChallengeResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/dhikr/get")
    suspend fun getDhikrItems(
        @Tag authType: AuthType = AuthType.SESSION,
    ): DhikrResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/salawat/get")
    suspend fun getSalawat(
        @Tag authType: AuthType = AuthType.SESSION,
    ): SalawatResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/adhkar/get")
    suspend fun getAdhkar(
        @Tag authType: AuthType = AuthType.SESSION,
    ): AdhkarResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/duas/get")
    suspend fun getDuaItems(
        @Tag authType: AuthType = AuthType.SESSION,
    ): DuaItemsResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/duas/detail")
    suspend fun getDuaDetail(
        @Query("slug") slug: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): DuaDetailResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/countdown/get")
    suspend fun getCountdownCalendars(
        @Tag authType: AuthType = AuthType.SESSION,
    ): CountdownCalendarsResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/countdown/detail")
    suspend fun getCountdownDetail(
        @Query("calendar") calendar: String,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): CountdownDetailResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/asmaulhusna/detail")
    suspend fun getAsmaulHusnaDetail(
        @Query("id") id: Int,
        @Query("lang") language: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): AsmaulHusnaDetailResponseDto
}