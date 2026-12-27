package com.example.comenzi.service

import android.annotation.SuppressLint
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.comenzi.repository.datastore.UserPreferencesRepository
import com.example.comenzi.repository.roomdatabase.UserDao
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class RemoveSavedAccountsWithExpiredTokensWorker(
    private val appContext: Context,workerParams: WorkerParameters
): CoroutineWorker(appContext,workerParams),
KoinComponent{
    private val userDao: UserDao by inject()
    private val prefs: UserPreferencesRepository by inject()
    @SuppressLint("SuspiciousIndentation")
    override suspend fun doWork(): Result{
        if(!prefs.getDeleteExpiredSessions().first())
            return Result.success()
        val initialLength = userDao.getAll().first().size
        userDao.getAll().first()
            .filter { isExpired(it.jwt) }
            .forEach { userDao.delete(it) }
        val lengthAfterDeletion = userDao.getAll().first().size
        if(prefs.getNotifications().first()) {
            if(lengthAfterDeletion-initialLength>0)
            showNotification(appContext,
                1,
                "Deleted ${lengthAfterDeletion-initialLength} accounts with expired tokens",
                "You can disable this option from settings")
        }
        return Result.success()
    }
}

val removeExpired = PeriodicWorkRequestBuilder<RemoveSavedAccountsWithExpiredTokensWorker>(
    1, TimeUnit.DAYS
).build()

class TestNotificationWorker(
    private val appContext: Context,workerParams: WorkerParameters
): Worker(appContext,workerParams){
    override fun doWork(): Result {
        showNotification(appContext,0,"Notificare","Merge")
        return Result.success();
    }
}

val notificationRequest =
    OneTimeWorkRequestBuilder<TestNotificationWorker>()
        .setInitialDelay(5, TimeUnit.SECONDS)
        .build()