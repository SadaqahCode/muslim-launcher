package com.sadaqahcode.muslimlauncher.ui.update

import androidx.lifecycle.viewModelScope
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateCheck
import com.sadaqahcode.muslimlauncher.data.repository.AppUpdateRefreshStatus
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppUpdateViewModelTest {
    @Test
    fun checksAtCacheDeadlineOnlyWhileForeground() = runTest {
        withViewModel { viewModel, _, calls ->
            runCurrent()
            assertEquals(0, calls.size)

            viewModel.setForeground(true)
            runCurrent()
            assertEquals(listOf(AppLanguage.English to false), calls)

            advanceTimeBy(3_599_999)
            runCurrent()
            assertEquals(1, calls.size)

            advanceTimeBy(1)
            runCurrent()
            assertEquals(2, calls.size)

            viewModel.setForeground(false)
            runCurrent()
            advanceTimeBy(3_600_000)
            runCurrent()
            assertEquals(2, calls.size)

            viewModel.setForeground(true)
            runCurrent()
            assertEquals(3, calls.size)
        }
    }

    @Test
    fun languageChangeChecksImmediatelyAndManualRequestsAreConflated() = runTest {
        withViewModel { viewModel, languages, calls ->
            viewModel.setForeground(true)
            runCurrent()

            languages.value = AppLanguage.Indonesian
            runCurrent()
            viewModel.refresh()
            viewModel.refresh()
            runCurrent()

            assertEquals(
                listOf(
                    AppLanguage.English to false,
                    AppLanguage.Indonesian to false,
                    AppLanguage.Indonesian to true,
                ),
                calls,
            )
        }
    }

    @Test
    fun briefForegroundChangesDoNotBypassRetryDeadline() = runTest {
        withViewModel(status = AppUpdateRefreshStatus.Failed) { viewModel, _, calls ->
            viewModel.setForeground(true)
            runCurrent()
            advanceTimeBy(120_000)

            viewModel.setForeground(false)
            runCurrent()
            viewModel.setForeground(true)
            runCurrent()
            assertEquals(1, calls.size)

            advanceTimeBy(480_000)
            runCurrent()
            assertEquals(2, calls.size)

            viewModel.refresh()
            runCurrent()
            assertEquals(
                listOf(AppLanguage.English to false, AppLanguage.English to false, AppLanguage.English to true),
                calls,
            )
        }
    }

    private fun TestScope.withViewModel(
        status: AppUpdateRefreshStatus = AppUpdateRefreshStatus.Ready,
        test: (AppUpdateViewModel, MutableStateFlow<AppLanguage>, List<Pair<AppLanguage, Boolean>>) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val languages = MutableStateFlow(AppLanguage.English)
        val calls = mutableListOf<Pair<AppLanguage, Boolean>>()
        val viewModel = AppUpdateViewModel(
            languages = languages,
            checkUpdate = { language, forced ->
                flow {
                    calls += language to forced
                    val delay = if (status == AppUpdateRefreshStatus.Failed) 600_000 else 3_600_000
                    emit(AppUpdateCheck(null, status, null, nextCheckAtMillis = currentTime + delay))
                }
            },
            nowMillis = { currentTime },
        )
        try {
            test(viewModel, languages, calls)
        } finally {
            viewModel.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }
}
