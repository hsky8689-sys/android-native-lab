package com.example.comenzi.repository.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.comenzi.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/*
val example = intPreferencesKey("aaa")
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
    val USER_ID_KEY = longPreferencesKey("logged_in_user_id")
    val context: Context = context.applicationContext
    suspend fun setUserToken(token:String, username:String, userId:Long?){
        context.dataStore.updateData {
            it.toMutablePreferences().also {
                preferences -> preferences[LOGGED_IN_KEY] = username
                preferences[TOKEN_KEY] = token
                // la logout nu mai ramane id-ul userului vechi
                if(userId==null) preferences.remove(USER_ID_KEY)
                else preferences[USER_ID_KEY] = userId
            }
        }
    }
    fun getCurrentToken():Flow<String>{
        return getCurrentValue(TOKEN_KEY)
    }
    // null = nu e nimeni logat
    fun getCurrentUserId(): Flow<Long?> =
        context.dataStore.data.map { preferences -> preferences[USER_ID_KEY] }
    fun getCurrentUsername(): Flow<String>{
        return getCurrentValue(LOGGED_IN_KEY)
    }
    private fun getCurrentValue(key:Preferences.Key<String>):Flow<String>{
        return context.dataStore.data.map { preferences -> preferences[key] ?: ""}
    }
}
data class UserSettings(
    val alwaysRemember: Boolean = false,
    val notifications: Boolean = false,
    val deleteExpired: Boolean = false,
    val keepEditedChanges: Boolean = false,
    val showConnection: Boolean = false
)
class UserPreferencesRepository(context: Context){
    val ALWAYS_REMEMBER_KEY = stringPreferencesKey("ALWAYS_REMEMBER")
    val NOTIFICATIONS = stringPreferencesKey("NOTIFICATIONS_ENABLED")
    val DELETE_EXPIRED_SESSIONS = stringPreferencesKey("EXPIRED_SESSIONS")
    val KEEP_EDITED_CHANGES = stringPreferencesKey("KEEP_EDITED_CHANGES")

    val SHOW_INTERNET_CONNECTION = stringPreferencesKey("DISPLAY_CONNECTIVITY")
    val context: Context = context.applicationContext
    private fun getAllKeys():List<Preferences.Key<String>>{
        //si ce as mai pune
        return listOf(ALWAYS_REMEMBER_KEY,
                      NOTIFICATIONS,
                      DELETE_EXPIRED_SESSIONS,
                      KEEP_EDITED_CHANGES,
                      SHOW_INTERNET_CONNECTION)
    }
    fun getShowConnecton(): Flow<Boolean> {
        return getCurrentValue(SHOW_INTERNET_CONNECTION)
    }
    fun getDeleteExpiredSessions(): Flow<Boolean> {
        return getCurrentValue(DELETE_EXPIRED_SESSIONS)
    }
    fun getKeepEditedChanges(): Flow<Boolean>{
        return getCurrentValue(KEEP_EDITED_CHANGES)
    }
    fun getAlwaysRemember():Flow<Boolean>{
        return getCurrentValue(ALWAYS_REMEMBER_KEY)
    }
    fun getNotifications():Flow<Boolean>{
        return getCurrentValue(NOTIFICATIONS)
    }
    fun getSettings(): Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            alwaysRemember = p[ALWAYS_REMEMBER_KEY].toBoolean(),
            notifications = p[NOTIFICATIONS].toBoolean(),
            deleteExpired = p[DELETE_EXPIRED_SESSIONS].toBoolean(),
            keepEditedChanges = p[KEEP_EDITED_CHANGES].toBoolean(),
            showConnection = p[SHOW_INTERNET_CONNECTION].toBoolean()
        )
    }
    suspend fun save(s: UserSettings) {
        context.dataStore.edit { p ->
            p[ALWAYS_REMEMBER_KEY] = s.alwaysRemember.toString()
            p[NOTIFICATIONS] = s.notifications.toString()
            p[DELETE_EXPIRED_SESSIONS] = s.deleteExpired.toString()
            p[KEEP_EDITED_CHANGES] = s.keepEditedChanges.toString()
            p[SHOW_INTERNET_CONNECTION] = s.showConnection.toString()
        }
    }
    private fun getCurrentValue(key:Preferences.Key<String>):Flow<Boolean>{
        return context.dataStore.data.map { preferences -> preferences[key].toBoolean() ?: false}
    }
}