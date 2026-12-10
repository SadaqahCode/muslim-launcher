package com.sadaqahcode.muslimlauncher.data.remote.api

import com.sadaqahcode.muslimlauncher.data.remote.dto.AdhkarResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AnnualDataResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AsmaulHusnaDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.ChallengeResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownCalendarsResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.CountdownDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DhikrResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaDetailResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.DuaItemsResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarRequestDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriPatchResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriProvidersResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.LocationDirectoryResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.ReverseLocationResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatProvidersResponseDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatRequestDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalatScheduleDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.SalawatResponseDto
import com.sadaqahcode.muslimlauncher.data.utils.AuthType
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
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

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/app-update/get")
    suspend fun getAppUpdate(
        @Query("lang") language: String,
        @Tag authType: AuthType = AuthType.NONE,
    ): AppUpdateResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/location/reverse")
    suspend fun getReverseLocation(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("lang") language: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): ReverseLocationResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/location/directory")
    suspend fun getLocationDirectory(
        @Query("country") country: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): LocationDirectoryResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/salat/provider")
    suspend fun getSalatProviders(
        @Query("country") country: String,
        @Query("lang") language: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): SalatProvidersResponseDto

    @POST(ApiConfig.API_VERSION + "/muslim-launcher/salat/get")
    suspend fun getSalatSchedule(
        @Body request: SalatRequestDto,
        @Tag authType: AuthType = AuthType.SESSION,
    ): AnnualDataResponseDto<SalatScheduleDto>

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/hijri/provider")
    suspend fun getHijriProviders(
        @Query("country") country: String,
        @Query("lang") language: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): HijriProvidersResponseDto

    @POST(ApiConfig.API_VERSION + "/muslim-launcher/hijri/get")
    suspend fun getHijriCalendar(
        @Body request: HijriCalendarRequestDto,
        @Tag authType: AuthType = AuthType.SESSION,
    ): AnnualDataResponseDto<HijriCalendarDto>

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/hijri/patch")
    suspend fun getHijriPatches(
        @Query("country") country: String,
        @Query("provider") provider: String,
        @Query("method") method: String,
        @Query("year") year: Int,
        @Tag authType: AuthType = AuthType.SESSION,
    ): HijriPatchResponseDto

    @GET(ApiConfig.API_VERSION + "/muslim-launcher/asmaulhusna/detail")
    suspend fun getAsmaulHusnaDetail(
        @Query("id") id: Int,
        @Query("lang") language: String,
        @Tag authType: AuthType = AuthType.SESSION,
    ): AsmaulHusnaDetailResponseDto
}