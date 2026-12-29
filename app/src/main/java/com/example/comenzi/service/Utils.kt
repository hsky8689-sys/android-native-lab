package com.example.comenzi.service

import android.content.Context
import android.net.Uri
import com.example.comenzi.BuildConfig
import com.example.comenzi.repository.datastore.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

const val SERVER_URL = "http://${BuildConfig.BASE_URL}:${BuildConfig.BASE_PORT}/"
class PhotoReader(private val context: Context) {
    suspend fun toPart(uri: Uri): MultipartBody.Part = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        val body = bytes.toRequestBody("image/jpeg".toMediaType())
        MultipartBody.Part.createFormData("file", "photo.jpg", body)
    }
}
interface AuthApi{
    @POST("users/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse
    @POST("users/signup")
    suspend fun signup(@Body body:SignupRequest): SignupResponse
}
interface RestaurantsApi{
    @GET("restaurants")
    suspend fun getById(@Query("id") id: Long): SingleRestaurantResponse
    @PUT("restaurants/{id}")
    suspend fun update(
        @Path("id") id:Long,
        @Body dto: RestaurantDTO
    ): RestaurantResponse
    @GET("restaurants/user-collection")
    suspend fun ownedByMe(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): RestaurantsQueryResponse
    // by = "name" sau "id"
    @GET("restaurants/search")
    suspend fun search(
        @Query("by") by: String,
        @Query("value") value: String,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): RestaurantsQueryResponse
    @GET("restaurants/nearby")
    suspend fun nearby(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radiusKm") radiusKm: Double,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): RestaurantsQueryResponse
}
interface OrdersApi{
    @GET("orders/history")
    suspend fun history(@Query("page")page:Int=0,
                        @Query("size")size:Int=10
    ): OrderHistoryResponse
    @POST("orders")
    suspend fun placeOrder(@Body dto: OrderDTO): OrderPlacementResponse
    @GET("orders/orderId")
    suspend fun getOrderDetails(@Query("orderId") id:Long): OrderStatsResponse
}
interface ProductsApi{
    @PUT("products/{id}")
    suspend fun update(
        @Path("id") id:Long,
        @Body dto: ProductDTO
    ): ProductResponse.ProductStandardResponse
    @DELETE("products/id")
    suspend fun delete(@Path("id") id:Long): ProductResponse.ProductStandardResponse
    @POST("products")
    suspend fun add(@Body dto: ProductDTO): ProductResponse.ProductStandardResponse
    @Multipart
    @POST("products/{id}/image")
    suspend fun changeImage(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part
    ): ProductResponse.ProductImageResponse//!!?? Query ala...
}
private val PUBLIC_PATHS = setOf("/users/login", "/users/signup")
class AuthInterceptor(private val session: SessionRepository) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { session.getCurrentToken().first() }
        val original = chain.request()
        if (original.url.encodedPath in PUBLIC_PATHS)
            return chain.proceed(original)
        val request = chain.request().newBuilder()
        if (token.isNotEmpty()) request.header("Authorization", "Bearer $token")
        return chain.proceed(request.build())
    }
}
class Network(session: SessionRepository){
    private val client = OkHttpClient
        .Builder()
        .addInterceptor(AuthInterceptor(session))
        .build()
    private val retrofit = Retrofit.Builder()
        .baseUrl(SERVER_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val ordersApi: OrdersApi = retrofit.create(OrdersApi::class.java)
    val productsApi: ProductsApi  = retrofit.create(ProductsApi::class.java)
    val restaurantsApi:RestaurantsApi = retrofit.create(RestaurantsApi::class.java)
}
fun newIdempotencyKey():String = UUID.randomUUID().toString()
fun newLocal():String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())