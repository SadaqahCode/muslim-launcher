package com.sadaqahcode.muslimlauncher.data.repository

import com.sadaqahcode.muslimlauncher.data.remote.dto.AnnualDataResponseDto
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SalatApiExceptionTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val unresolvedLocation = """
        {"success":false,"error":"Unable to resolve Diyanet location","code":"LOCATION_NOT_RESOLVED"}
    """.trimIndent()

    @Test
    fun `location error code is preserved for an HTTP error response`() {
        val error = json.salatApiFailure(httpError(unresolvedLocation))

        assertEquals(SalatApiException.LOCATION_NOT_RESOLVED, error?.code)
    }

    @Test
    fun `location error code is preserved for a successful HTTP response with a failure envelope`() {
        val response = json.decodeFromString<AnnualDataResponseDto<String>>(unresolvedLocation)

        val error = assertThrows(SalatApiException::class.java) { response.requireSalatSuccess() }
        assertEquals(SalatApiException.LOCATION_NOT_RESOLVED, error.code)
    }

    @Test
    fun `an HTTP error with an undecodable body has no structured failure`() {
        assertNull(json.salatApiFailure(httpError("Bad Gateway")))
    }

    private fun httpError(body: String): HttpException =
        HttpException(Response.error<Unit>(422, body.toResponseBody()))
}
