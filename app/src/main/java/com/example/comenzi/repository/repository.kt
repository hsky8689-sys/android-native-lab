package com.example.comenzi.repository

import com.example.comenzi.service.AuthApi
import com.example.comenzi.service.LoginRequest
import com.example.comenzi.service.Network
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.RestaurantEditResponse
import com.example.comenzi.service.RestaurantsApi
import com.example.comenzi.service.RestaurantsQueryResponse
import com.example.comenzi.service.Session
import com.example.comenzi.service.SignupRequest
import com.example.comenzi.service.SingleRestaurantResponse
import com.example.comenzi.service.makeDefaultRestaurantResponse
import retrofit2.HttpException

class InvalidCredentialsException: Exception("Wrong credentials")
interface AuthRepository{
    suspend fun login(username:String,password: String)
    suspend fun signup(username: String,password: String,email: String)
}
interface RestaurantRepository {
    suspend fun getById(id: Long): SingleRestaurantResponse
    suspend fun editRestaurant(dto: RestaurantDTO): RestaurantEditResponse
    suspend fun firstOwned(): RestaurantDTO?
    suspend fun userRestaurants(page:Int?,size:Int?): RestaurantsQueryResponse;
    /*RESTU TODO
    suspend fun searchRestaurants()
    suspend fun editRestaurantImage()
    suspend fun addRestaurant(dto: RestaurantDTO)*/
}
class HttpRestaurantsRepository(private val api: RestaurantsApi): RestaurantRepository{
    override suspend fun getById(id: Long): SingleRestaurantResponse {
        try{
            return api.getById(id)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            throw e
        }
    }
    override suspend fun editRestaurant(dto: RestaurantDTO): RestaurantEditResponse {
        try{
            return api.update(dto.id,dto)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            throw e
        }
    }
    override suspend fun firstOwned(): RestaurantDTO? =
        api.ownedByMe(size = 1).restaurants.firstOrNull()

    override suspend fun userRestaurants(page:Int?,size:Int?): RestaurantsQueryResponse {
        try {
            if(page==null && size==null)
                return api.ownedByMe()
            return api.ownedByMe(page = page!!,size = size!!)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
        }
        return makeDefaultRestaurantResponse();
    }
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
    val restaurantsRepository: RestaurantRepository = HttpRestaurantsRepository(Network.restaurantsApi)
}