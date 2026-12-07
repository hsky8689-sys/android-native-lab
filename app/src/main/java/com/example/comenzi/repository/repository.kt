package com.example.comenzi.repository

import com.example.comenzi.service.AuthApi
import com.example.comenzi.service.LoginRequest
import com.example.comenzi.service.Network
import com.example.comenzi.service.Session
import com.example.comenzi.service.SignupRequest
import retrofit2.HttpException

class InvalidCredentialsException: Exception("Wrong credentials")
interface AuthRepository{
    suspend fun login(username:String,password: String)
    suspend fun signup(username: String,password: String,email: String)
}
class HttpAuthRepository(private val api: AuthApi):
    AuthRepository{
    override suspend fun login(username: String, password: String) {
        try{
            val res = api.login(LoginRequest(username, password))
            Session.token = res.jwt?:error("Jwt could not be received")
            Session.username = username;
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            throw e
        }
    }
    override suspend fun signup(username: String, password: String, email: String) {
        try{
            api.signup(SignupRequest(username, password,email))
        }catch (e: HttpException){
            throw e
        }
    }
}
object AppContainer{
    val authRepository: AuthRepository = HttpAuthRepository(Network.authApi)
}