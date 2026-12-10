package com.example.comenzi.service

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApi{
    @POST("users/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse
    @POST("users/signup")
    suspend fun signup(@Body body:SignupRequest): SignupResponse
}
interface RestaurantsApi{
    @GET("restaurants/{id}")
    suspend fun getById(@Path("id") id: Long): SingleRestaurantResponse
    @PUT("restaurants/{id}")
    suspend fun update(
        @Path("id") id:Long,
        @Body dto: RestaurantDTO
    ): RestaurantEditResponse
    // restaurantele userului logat (backend-ul il ia din JWT)
    @GET("restaurants/user-collection")
    suspend fun ownedByMe(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): RestaurantsQueryResponse
}
interface OrdersApi{
    @GET("orders/history")
    suspend fun history(@Query("page")page:Int=0,
                        @Query("size")size:Int=10
    ): OrderHistoryResponse
}
object Session{
    var token:String? = null
    var username:String? = null
}
object Network{
    private val client = OkHttpClient
        .Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
            Session.token?.let {
                request.header("Authorization", "Bearer $it")
            }
            chain.proceed(request.build())
        }.build()
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://192.168.100.4:8080/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val ordersApi: OrdersApi = retrofit.create(OrdersApi::class.java)
    val restaurantsApi:RestaurantsApi = retrofit.create(RestaurantsApi::class.java)
}