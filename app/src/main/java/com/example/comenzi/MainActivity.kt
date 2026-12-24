package com.example.comenzi

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.comenzi.screens.App
import com.example.comenzi.ui.theme.ComenziTheme
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin


class GlobalBadClass : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@GlobalBadClass)
            modules(appModule)
        }
    }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComenziTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    App(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}