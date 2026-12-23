package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.AuthRepository
import com.example.comenzi.repository.InvalidCredentialsException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException

sealed interface LoginStatus{
    data object Idle: LoginStatus
    data object Loading: LoginStatus
    data object LoggedIn: LoginStatus
    data class Error(val message:String): LoginStatus
}
data class LoginUiState(
    val username:String="",
    val password:String="",
    val status: LoginStatus= LoginStatus.Idle,
    val remember: Boolean = false
    /*
      remember me care adauga un user nou in room database daca nu exista deja (bineinteles)
      creca la background tasks fac eu sa expire fiecare user al carui jwt nu mai e valid
    */
){
    val canSubmit: Boolean
        get() = username.isNotBlank() && status != LoginStatus.Loading
}
class LoginViewModel(private val auth: AuthRepository): ViewModel(){
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()
    fun onRememberMeStateChanged(checked: Boolean){
        _state.update { it.copy(remember = checked) }
    }
    fun onUsernameChange(v:String){
        _state.update { it.copy(username = v, status = LoginStatus.Idle) }
    }
    fun onPasswordChange(v:String){
        _state.update { it.copy(password = v, status = LoginStatus.Idle) }
    }
    fun submit(){
        val s = _state.value
        if(!s.canSubmit)return;
        _state.update { it.copy(status = LoginStatus.Loading) }
        viewModelScope.launch {
            val result = try{
                auth.login(s.username,s.password)
                LoginStatus.LoggedIn
            }catch (e: CancellationException){
                throw e
            }
            catch (e: InvalidCredentialsException){
                LoginStatus.Error(e.message.toString())
            }
            catch (e: IOException){
                LoginStatus.Error("Could not reach backend due to error "+e.message.toString())
            }
            catch (e: Exception){
                LoginStatus.Error("Exception:${e.message}")
            }
            _state.update { it.copy(status=result) }
        }
    }
    fun onLoginHandled() {
        _state.value = LoginUiState()
    }
}