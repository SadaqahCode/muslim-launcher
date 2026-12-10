package com.sadaqahcode.muslimlauncher.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.sadaqahcode.muslimlauncher.data.local.store.AppUpdateCacheStore
import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateDistributionDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.AppUpdateResponseDto
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdatePolicy
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AppUpdateRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun freshCacheSkipsNetworkButManualRefreshCanClearRequiredUpdate() = runTest {
        var calls = 0
        val repository = repository(cache()) {
            calls++
            if (calls == 1) response("required") else response("latest")
        }

        val initial = repository.check(AppLanguage.English).toList()
        assertEquals(AppUpdateRefreshStatus.Checking, initial.first().refreshStatus)
        assertEquals(AppUpdatePolicy.Required, initial.last().promptPolicy)
        assertEquals(AppUpdatePolicy.Required, repository.check(AppLanguage.English).toList().single().promptPolicy)
        assertEquals(1, calls)

        val refreshed = repository.check(AppLanguage.English, forceRefresh = true).toList().last()
        assertEquals(AppUpdatePolicy.Latest, refreshed.update?.decision?.policy)
        assertNull(refreshed.promptPolicy)
        assertEquals(
            AppUpdatePolicy.Latest,
            repository.check(AppLanguage.English).toList().single().update?.decision?.policy,
        )
        assertEquals(2, calls)
    }

    @Test
    fun expiredRequiredSurvivesOfflineForSameInstallButNotAfterUpgrade() = runTest {
        val cache = cache()
        repository(cache) { response("required") }.check(AppLanguage.English).toList()

        val offline = repository(cache, nowMillis = 3_600_001) { throw IOException("offline") }
        val results = offline.check(AppLanguage.English).toList()
        assertEquals(
            listOf(AppUpdatePolicy.Required, AppUpdatePolicy.Required),
            results.map { it.promptPolicy },
        )
        assertEquals(AppUpdateRefreshStatus.Failed, results.last().refreshStatus)

        val upgraded = repository(cache, versionCode = 261208) { throw IOException("offline") }
        val upgradedResults = upgraded.check(AppLanguage.English).toList()
        assertEquals(listOf(null, null), upgradedResults.map { it.update })
        assertEquals(AppUpdateRefreshStatus.Failed, upgradedResults.last().refreshStatus)
    }

    @Test
    fun expiredOptionalIsStillAvailableAsInfoWithoutAnAutomaticPrompt() = runTest {
        val cache = cache()
        repository(cache) { response("optional") }.check(AppLanguage.English).toList()

        val offline = repository(cache, nowMillis = 3_600_001) { throw IOException("offline") }
        val result = offline.check(AppLanguage.English).toList().last()

        assertEquals(AppUpdatePolicy.Optional, result.update?.decision?.policy)
        assertNull(result.promptPolicy)
        assertEquals(AppUpdateRefreshStatus.Failed, result.refreshStatus)
    }

    @Test
    fun changingLanguageKeepsRequiredAndFetchesOnlyMatchingReleaseNotes() = runTest {
        val cache = cache()
        val calls = mutableListOf<String>()
        val repository = repository(cache) { language ->
            calls.add(language)
            response("required", notes = listOf(language))
        }

        repository.check(AppLanguage.English).toList()
        val translated = repository.check(AppLanguage.Indonesian).toList()
        assertEquals(AppUpdatePolicy.Required, translated.first().promptPolicy)
        assertEquals(emptyList<String>(), translated.first().update?.whatsNew)
        assertEquals(listOf("id"), translated.last().update?.whatsNew)
        assertEquals(listOf("en"), repository.check(AppLanguage.English).toList().single().update?.whatsNew)
        assertEquals(listOf("en", "id"), calls)

        val newRelease = repository(cache) { response("required", ptVersion = 33, notes = listOf("new")) }
        newRelease.check(AppLanguage.Indonesian, forceRefresh = true).toList()
        val offline = repository(cache) { throw IOException("offline") }
        val offlineEnglish = offline.check(AppLanguage.English).toList().last()
        assertEquals(AppUpdatePolicy.Required, offlineEnglish.promptPolicy)
        assertEquals(33, offlineEnglish.update?.decision?.release?.ptVersion)
        assertEquals(emptyList<String>(), offlineEnglish.update?.whatsNew)
    }

    @Test
    fun invalidRefreshKeepsLastValidDecision() = runTest {
        val cache = cache()
        repository(cache) { response("required") }.check(AppLanguage.English).toList()

        val unexpected = repository(cache) { response("unknown_policy") }
        val result = unexpected.check(AppLanguage.English, forceRefresh = true).toList().last()
        assertEquals(AppUpdateRefreshStatus.Failed, result.refreshStatus)
        assertEquals(AppUpdatePolicy.Required, result.promptPolicy)
    }

    private fun TestScope.cache(): AppUpdateCacheStore = AppUpdateCacheStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(temporaryFolder.root, "updates.preferences_pb")
        },
        Json { ignoreUnknownKeys = true },
    )

    private fun TestScope.repository(
        cache: AppUpdateCacheStore,
        versionCode: Long = 261207,
        nowMillis: Long = 0L,
        fetch: suspend (String) -> AppUpdateResponseDto,
    ) = AppUpdateRepository(
        fetchUpdate = fetch,
        cache = cache,
        installedVersionCode = versionCode,
        nowMillis = { nowMillis },
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )

    private fun response(
        policy: String,
        ptVersion: Int = 32,
        notes: List<String> = emptyList(),
    ) = AppUpdateResponseDto(
        updateAvailable = policy != "latest",
        policy = policy,
        currentVersion = "0.26.27",
        ptVersion = ptVersion,
        distribution = mapOf(
            "github" to AppUpdateDistributionDto(
                enabled = true,
                url = "https://github.com/SadaqahCode/muslim-launcher/releases/latest",
            ),
        ),
        whatsNew = notes,
    )
}
