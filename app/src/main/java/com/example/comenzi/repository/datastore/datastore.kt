package com.example.comenzi.repository.datastore

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.comenzi.BuildConfig
import com.example.comenzi.screens.App
import kotlinx.atomicfu.TraceBase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/*
val example = intPreferencesKey("plm")
fun counterFlow(): Flow<Int> = context.dataStore.data.map {
    preferences -> preferences[example] ?: 0
}
suspend fun incrementCounter(){
    context.dataStore.updateData {
        it.toMutablePreferences().also {
            preferences ->
            preferences[example] = (preferences[example]?:0)+1
        }
    }
}*/
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user-data")
class SessionRepository(context: Context){
    val LOGGED_IN_KEY = stringPreferencesKey(BuildConfig.LOGGED_IN_USER_KEY)
    val TOKEN_KEY = stringPreferencesKey(BuildConfig.TOKEN_KEY)
    val context: Context = context.applicationContext
    suspend fun setUserToken(token:String, username:String){
        context.dataStore.updateData {
            it.toMutablePreferences().also {
                preferences -> preferences[LOGGED_IN_KEY] = username
                preferences[TOKEN_KEY] = token
            }
        }
    }
    fun getCurrentToken():Flow<String>{
        return getCurrentValue(TOKEN_KEY)
    }
    fun getCurrentUsername(): Flow<String>{
        return getCurrentValue(LOGGED_IN_KEY)
    }
    private fun getCurrentValue(key:Preferences.Key<String>):Flow<String>{
        return context.dataStore.data.map { preferences -> preferences[key] ?: ""}
    }
}
class UserPreferencesRepository(context: Context){
    suspend fun getUserSettings(){

    }
    private fun isPreferenceKey(input:String): Boolean{
        return true
    }

}