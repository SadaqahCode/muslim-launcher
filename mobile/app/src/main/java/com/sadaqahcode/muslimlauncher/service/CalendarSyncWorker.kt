package com.sadaqahcode.muslimlauncher.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sadaqahcode.muslimlauncher.data.repository.CalendarRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CalendarWorkerDependencies {
    fun calendarRepository(): CalendarRepository
}

class CalendarSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun enqueueNow() {
        val request = OneTimeWorkRequestBuilder<CalendarSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "calendar_sync_now",
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}

class CalendarSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = EntryPointAccessors.fromApplication(
            applicationContext,
            CalendarWorkerDependencies::class.java,
        ).calendarRepository()
        return if (repository.sync()) Result.success() else Result.retry()
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<CalendarSyncWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "annual_calendar_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
