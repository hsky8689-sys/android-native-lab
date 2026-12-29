package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.AuthRepository
import com.example.comenzi.repository.InvalidCredentialsException
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.repository.roomdatabase.User
import com.example.comenzi.repository.roomdatabase.UserDao
import com.example.comenzi.service.isExpired
import com.example.comenzi.service.showNotification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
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
    val selectedUid:Int? = null,
    val remember: Boolean = false
    /*
      remember me care adauga un user nou in room database daca nu exista deja (bineinteles)
      creca la background tasks fac eu sa expire fiecare user al carui jwt nu mai e valid
    */
){
    val canSubmit: Boolean
        get() = (username.isNotBlank() || selectedUid != null) && status != LoginStatus.Loading
}
class LoginViewModel(
    private val auth: AuthRepository,
    private val dao: UserDao,
    private val sessionRepo: SessionRepository,
    val alwaysRemember: StateFlow<Boolean>
): ViewModel(){
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()
    fun getRememberedAccounts(): Flow<List<User>> = dao.getAll()
    fun onRememberMeStateChanged(checked: Boolean){
        _state.update { it.copy(remember = !_state.value.remember) }
    }
    fun onUsernameChange(v:String){
        _state.update { it.copy(username = v, status = LoginStatus.Idle) }
    }
    fun onPasswordChange(v:String){
        _state.update { it.copy(password = v, status = LoginStatus.Idle) }
    }
    fun selectRememberedUid(uid:Int){
        _state.update { it.copy( selectedUid = uid,status= LoginStatus.Idle) }
    }
    suspend fun loginAsRememberedAccount(){
        val uid = _state.value.selectedUid?:error("Requested uid is unknown")
        val res = dao.getByUid(uid) ?: return
        if(isExpired(res.jwt)){
            //showNotification()
            dao.delete(res)
            throw CancellationException("Expired token")
        }
        sessionRepo.setUserToken(res.jwt,res.username,res.userId)
    }
    suspend fun rememberAccount(token:String,userId:Long?){
        val s = _state.value
        val user = User(0,s.username, token,1,userId)
        dao.insertAll(user)
    }
    fun submit(){
        val s = _state.value
        if(!s.canSubmit)return;
        _state.update { it.copy(status = LoginStatus.Loading) }
        viewModelScope.launch {
            val result = try{
                if(s.selectedUid==null) {
                    val logged = auth.login(s.username, s.password)
                    val token = logged.jwt
                    if(token=="")
                        LoginStatus.Error("Bad credentials")
                    if(s.remember)
                        rememberAccount(token,logged.id)
                    sessionRepo.setUserToken(token, s.username, logged.id)
                    LoginStatus.LoggedIn
                } else {
                    loginAsRememberedAccount()
                    LoginStatus.LoggedIn
                }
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