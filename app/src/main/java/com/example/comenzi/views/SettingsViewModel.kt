package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.datastore.UserPreferencesRepository
import com.example.comenzi.repository.datastore.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException

sealed interface SettingsPageStatus{
    data object Idle: SettingsPageStatus
    data object Loading: SettingsPageStatus
    data class Error(val message:String): SettingsPageStatus
    data object CommittedChange : SettingsPageStatus
}
data class SettingsPageState(
    val settings: UserSettings = UserSettings(),
    val status: SettingsPageStatus = SettingsPageStatus.Idle
)
class UserSettingsViewModel(
    private val repo: UserPreferencesRepository
) : ViewModel(){
    private val _state = MutableStateFlow(SettingsPageState())
    val state: StateFlow<SettingsPageState> = _state.asStateFlow()
    init{
    viewModelScope.launch {
            val saved = repo.getSettings().first()
            _state.update { it.copy(settings = saved) }
        }
    }
    fun onAlwaysRemember(on: Boolean) = _state.update {
        it.copy(settings = it.settings.copy(alwaysRemember = on), status = SettingsPageStatus.Idle)
    }
    fun onNotifications(on: Boolean) = _state.update {
        it.copy(settings = it.settings.copy(notifications = on), status = SettingsPageStatus.Idle)
    }
    fun onDeleteExpired(on: Boolean) = _state.update {
        it.copy(settings = it.settings.copy(deleteExpired = on), status = SettingsPageStatus.Idle)
    }
    fun onKeepEditedChanges(on: Boolean) = _state.update {
        it.copy(settings = it.settings.copy(keepEditedChanges = on), status = SettingsPageStatus.Idle)
    }
    fun onShowConnection(on: Boolean) = _state.update {
        it.copy(settings = it.settings.copy(showConnection = on), status = SettingsPageStatus.Idle)
    }
    fun commitChanges(){
        if(state.value.status == SettingsPageStatus.Loading)
            return
        _state.update {
            it.copy(status= SettingsPageStatus.Loading)
        }
        viewModelScope.launch {
            val result = try{
                repo.save(state.value.settings)
                SettingsPageStatus.CommittedChange
            }catch (e: IOException){
                SettingsPageStatus.Error("Nu am putut salva: ${e.message}")
            }
            _state.update { it.copy(status=result) }
        }
    }
}