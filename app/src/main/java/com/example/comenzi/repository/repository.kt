package com.example.comenzi.repository

import androidx.room.Index
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.AuthApi
import com.example.comenzi.service.LoginRequest
import com.example.comenzi.service.OrderDTO
import com.example.comenzi.service.OrderHistoryResponse
import com.example.comenzi.service.OrderPlacementResponse
import com.example.comenzi.service.OrderStatsResponse
import com.example.comenzi.service.OrdersApi
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.ProductResponse
import com.example.comenzi.service.ProductsApi
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.RestaurantResponse
import com.example.comenzi.service.RestaurantsApi
import com.example.comenzi.service.RestaurantsQueryResponse
import com.example.comenzi.service.SignupRequest
import com.example.comenzi.service.SingleRestaurantResponse
import com.example.comenzi.service.makeDefaultProductImageResponse
import com.example.comenzi.service.makeDefaultProductStandardResponse
import okhttp3.MultipartBody
import retrofit2.HttpException
import retrofit2.http.Multipart

class InvalidCredentialsException: Exception("Wrong credentials")
data class LoggedUser(val jwt:String,val id:Long?)
interface AuthRepository{
    suspend fun login(username:String,password: String): LoggedUser
    suspend fun signup(username: String,password: String,email: String)
}
interface ProductsRepository{
    suspend fun update(id:Long,dto: ProductDTO): ProductResponse.ProductStandardResponse
    suspend fun delete(id:Long): ProductResponse.ProductStandardResponse
    suspend fun add(dto: ProductDTO): ProductResponse.ProductStandardResponse
    suspend fun changeImage(id:Long,file: MultipartBody.Part): ProductResponse.ProductImageResponse
}
interface RestaurantsRepository {
    suspend fun getById(id: Long): SingleRestaurantResponse
    suspend fun editRestaurant(dto: RestaurantDTO): RestaurantResponse
    suspend fun firstOwned(): RestaurantDTO?
    suspend fun userRestaurants(page:Int?,size:Int?): RestaurantsQueryResponse;
    suspend fun search(by:String,value:String,page:Int,size:Int): RestaurantsQueryResponse
    suspend fun nearby(point: LocationDTO,radiusKm:Double,page:Int,size:Int): RestaurantsQueryResponse
}
interface OrdersRepository{
    suspend fun history(page:Int=0,size:Int=10): OrderHistoryResponse
    suspend fun placeOrder(dto: OrderDTO): OrderPlacementResponse
    suspend fun getOrderDetaios(id:Long): OrderStatsResponse
}
class HttpProductsRepository(private val api: ProductsApi) : ProductsRepository{
    override suspend fun update(id: Long, dto: ProductDTO): ProductResponse.ProductStandardResponse {
        try{
            return api.update(id,dto)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            return makeDefaultProductStandardResponse(e.message())
        }
    }
    override suspend fun delete(id: Long): ProductResponse.ProductStandardResponse {
        try{
            return api.delete(id)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            return makeDefaultProductStandardResponse(e.message())
        }
    }
    override suspend fun add(dto: ProductDTO) : ProductResponse.ProductStandardResponse{
        try{
            return api.add(dto)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            return makeDefaultProductStandardResponse(e.message())
        }
    }
    override suspend fun changeImage(
        id: Long,
        file: MultipartBody.Part
    ) : ProductResponse.ProductImageResponse{
        try{
            return api.changeImage(id,file)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            return makeDefaultProductImageResponse(e.message())
        }
    }

}
class HttpRestaurantsRepository(private val api: RestaurantsApi): RestaurantsRepository{
    override suspend fun getById(id: Long): SingleRestaurantResponse {
        try{
            return api.getById(id)
        }catch (e: HttpException){
            if(e.code()==404)throw InvalidCredentialsException()
            throw e
        }
    }
    override suspend fun editRestaurant(dto: RestaurantDTO): RestaurantResponse {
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
            throw e
        }
    }
    // erorile merg mai departe, le trateaza ViewModel-ul
    override suspend fun search(by:String,value:String,page:Int,size:Int): RestaurantsQueryResponse =
        api.search(by = by,value = value,page = page,size = size)

    override suspend fun nearby(point: LocationDTO,radiusKm:Double,page:Int,size:Int): RestaurantsQueryResponse =
        api.nearby(
            latitude = point.latitude,
            longitude = point.longitude,
            radiusKm = radiusKm,
            page = page,
            size = size
        )
}
class HttpAuthRepository(private val api: AuthApi):
    AuthRepository{
    override suspend fun login(username: String, password: String): LoggedUser {
        try{
            val res = api.login(LoginRequest(username, password))
            return LoggedUser(jwt = res.jwt?:error("Bad credentials"), id = res.id)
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
class HttpOrdersRepository(private val api: OrdersApi): OrdersRepository{
    override suspend fun history(
        page: Int,
        size: Int
    ): OrderHistoryResponse {
        var res: OrderHistoryResponse
        try{
            res = api.history(page=page,size=size)
        }catch (e: Exception) {
            return OrderHistoryResponse(
                orders = emptyList(),
                page = -1,
                totalPages = -1,
                last = false
            )
        }
        return res
    }

    override suspend fun placeOrder(dto: OrderDTO): OrderPlacementResponse {
        var res: OrderPlacementResponse
        try{
            res = api.placeOrder(dto)
        }catch (e: Exception){
            return OrderPlacementResponse(message = e.message ?: "Could not reach backend",id=null)
        }
        return res
    }

    override suspend fun getOrderDetaios(id: Long): OrderStatsResponse {
        var res: OrderStatsResponse
        try{
            res = api.getOrderDetails(id)
        }catch (e: Exception){
            return OrderStatsResponse(message = e.message ?: "Could not reach backend",order=null)
        }
        return res
    }
}