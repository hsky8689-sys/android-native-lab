package com.example.comenzi.repository.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.comenzi.BuildConfig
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
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "plm")
class SessionRepository{
    var token:String? = null
    var username:String? = null
    val LOGGED_IN_KEY = stringPreferencesKey(BuildConfig.)
    val TOKEN_KEY = stringPreferencesKey("current_token")
    lateinit var context: Context
    suspend fun setUserToken(token:String, username:String){
        context.dataStore.updateData {
            it.toMutablePreferences().also {
                preferences ->
                run {
                    preferences[LOGGED_IN_KEY] = username
                    preferences[TOKEN_KEY] = token
                }
            }
        }
    }
    fun getCurrentToken(): Flow<String>{
        return getCurrentValue(TOKEN_KEY)
    }
    fun getCurrentUsername(): Flow<String>{
        return getCurrentValue(LOGGED_IN_KEY)
    }
    fun getCurrentValue(key:Preferences.Key<String>):Flow<String>{
        return context.dataStore.data.map { preferences -> preferences[key] ?: ""}
    }
}