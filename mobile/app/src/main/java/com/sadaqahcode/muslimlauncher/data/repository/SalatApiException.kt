package com.sadaqahcode.muslimlauncher.data.repository

import com.sadaqahcode.muslimlauncher.data.remote.dto.AnnualDataResponseDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import retrofit2.HttpException
import java.io.IOException

internal class SalatApiException(val code: String?, cause: Throwable? = null) :
    RuntimeException(code ?: "Salat API returned an error", cause) {
    companion object {
        const val LOCATION_NOT_RESOLVED = "LOCATION_NOT_RESOLVED"
    }
}

internal fun AnnualDataResponseDto<*>.requireSalatSuccess() {
    if (success == false) throw SalatApiException(code)
}

internal fun Json.salatApiFailure(error: HttpException): SalatApiException? {
    val response = try {
        error.response()?.errorBody()?.use { parseToJsonElement(it.string()) }
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }
    val code = ((response as? JsonObject)?.get("code") as? JsonPrimitive)
        ?.takeIf { it.isString }
        ?.contentOrNull
        ?.takeIf { it.isNotBlank() }
    return code?.let { SalatApiException(it, error) }
}
