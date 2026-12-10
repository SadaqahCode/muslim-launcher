package com.sadaqahcode.muslimlauncher.data.remote.mapper

import com.sadaqahcode.muslimlauncher.data.local.store.CachedAppUpdateDecision
import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateDistributionDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateChannel
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdateRelease
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateDtoMapperTest {
    private val github = "https://github.com/SadaqahCode/muslim-launcher/releases/latest"

    @Test
    fun latestResponseMayOmitDistributionAndNotes() {
        val dto = Json.decodeFromString<AppUpdateResponseDto>(
            """{"update_available":false,"policy":"latest","current_version":"0.26.27","pt_version":32}""",
        )
        val update = requireNotNull(dto.toDomain())

        assertEquals(AppUpdatePolicy.Latest, update.decision.policy)
        assertEquals(AppUpdateRelease("0.26.27", 32), update.decision.release)
        assertFalse(update.decision.updateAvailable)
        assertTrue(update.decision.downloadUrls.isEmpty())
        assertTrue(update.whatsNew.isEmpty())
    }

    @Test
    fun optionalUpdateKeepsLocalizedNotesAndOnlyActiveKnownHttpsChannels() {
        val dto = Json.decodeFromString<AppUpdateResponseDto>(
            """
            {
              "update_available":true,"policy":"optional","current_version":"0.26.27","pt_version":32,
              "distribution":{
                "github":{"enabled":true,"url":"$github"},
                "fdroid":{"enabled":false,"url":null},
                "google_play":{"enabled":true,"url":"market://details?id=com.example"},
                "new_channel":{"enabled":true,"url":"https://example.org/releases"}
              },
              "whats_new":["Next prayer countdown."]
            }
            """.trimIndent(),
        )
        val update = requireNotNull(dto.toDomain())

        assertEquals(AppUpdatePolicy.Optional, update.decision.policy)
        assertEquals(mapOf(AppUpdateChannel.GitHub to github), update.decision.downloadUrls)
        assertEquals(listOf("Next prayer countdown."), update.whatsNew)
    }

    @Test
    fun unknownAndConflictingPoliciesAreRejectedAndRequiredNeedsAChannelToBlock() {
        val required = AppUpdateResponseDto(true, "required", "0.26.27", 32)

        assertNull(required.copy(policy = "future_policy").toDomain())
        assertNull(required.copy(updateAvailable = false).toDomain())
        assertFalse(requireNotNull(required.toDomain()).decision.canRequireUpdate)

        val withChannel = required.copy(
            distribution = mapOf("github" to AppUpdateDistributionDto(true, github)),
        )
        assertTrue(requireNotNull(withChannel.toDomain()).decision.canRequireUpdate)
    }

    @Test
    fun onlyRequiredRemainsUsableOfflineAfterExpiryAndOnlyForTheSameInstall() {
        val response = AppUpdateResponseDto(true, "required", "0.26.27", 32)
        val required = requireNotNull(response.toDomain()).decision
        val cached = CachedAppUpdateDecision(261207, 0L, required)
        val optional = cached.copy(decision = required.copy(policy = AppUpdatePolicy.Optional))

        assertTrue(optional.isFresh(261207, 3_599_999))
        assertFalse(optional.isUsableOffline(261207, 3_600_000))
        assertTrue(cached.isUsableOffline(261207, 3_600_000))
        assertFalse(cached.isUsableOffline(261208, 3_600_000))
    }
}
