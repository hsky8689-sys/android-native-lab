package com.example.comenzi

import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import com.example.comenzi.screens.App
import com.example.comenzi.service.createChannel
import com.example.comenzi.service.notificationRequest
import com.example.comenzi.service.removeExpired
import com.example.comenzi.ui.theme.ComenziTheme
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin
import android.Manifest


class GlobalBadClass : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@GlobalBadClass)
            modules(appModule)
        }
        createChannel(this)
        val wm = WorkManager.getInstance(this)
        wm.enqueueUniquePeriodicWork(
                "remove-expired",
                ExistingPeriodicWorkPolicy.KEEP, removeExpired
            )
    }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1
            )
        setContent {
            ComenziTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    App(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}