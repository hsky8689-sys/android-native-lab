package com.example.comenzi.service

import android.location.Location
import com.example.comenzi.service.ProductResponse.ProductImageResponse
import com.example.comenzi.views.RestaurantEditUIState

data class LoginRequest(val username: String,val password:String)
data class SignupRequest(val username:String,val password: String,val email:String)
data class LoginResponse(val message:String,val jwt:String? ,val id:Long?)
data class SignupResponse(val message: String,val id:Long?)
data class ProductDTO(
    val id:Long,
    val name:String,
    val price:Long,
    val image:String?,
    var quantity:Int?,
    val restaurant:Long
)
fun Location.toDTO() = LocationDTO(latitude = latitude, longitude = longitude)
data class LocationDTO(
    val latitude: Double= 0.0,
    val longitude:Double= 0.0
)
data class RestaurantDTO(
    val id:Long,
    val name:String,
    val adress:String,
    val location: LocationDTO,
    val image:String?,
    val products:List<ProductDTO>,
    val ownerId:Long
)
open class RestaurantResponse(
    open val message:String
)
data class GoodRestaurantResponse(
    val data: RestaurantDTO?,
    override val message: String
): RestaurantResponse(message);
data class BadRestaurantResponse(
    val restaurantId:Long,
    override val message: String
): RestaurantResponse(message);
sealed interface RestaurantEditResponse{
    data class GoodResponse(
        val message:String,
        val data: RestaurantDTO?
    ): RestaurantEditResponse
    data class BadResponse(
        val restaurantId:Long,
        val message:String
    ): RestaurantEditResponse
}
data class SingleRestaurantResponse(
    val message:String,
    val data: RestaurantDTO?
)
data class RestaurantPageResponse(
    var restaurants:List<RestaurantDTO>,
    val page:Int,
    val totalPages: Int,
    val last: Boolean
)
data class OrderDTO(
    val id:Long?,
    val orderTime:String,
    val products:List<ProductDTO>,
    val totalPrice:Long,
    val idempotencyKey:String?=null
)
data class OrderHistoryResponse(
    val orders:List<OrderDTO>,
    val page:Int,
    val totalPages:Int,
    val last: Boolean
)
sealed class QueryResponse
{
    abstract val message:String
    abstract val page:Int
    abstract val size:Int
    abstract val totalPages:Int
    abstract val totalElements:Int
    abstract val last: Boolean
}
data class OrderStatsResponse(
    val message: String,
    val order: OrderDTO?
)
data class OrderPlacementResponse(
    val message: String,
    val id:Long?
)
data class RestaurantsQueryResponse(
    override val message: String,
    val restaurants:List<RestaurantDTO>,
    override val page: Int,
    override val size: Int,
    override val totalPages: Int,
    override val totalElements: Int,
    override val last: Boolean
): QueryResponse()
fun makeDefaultRestaurantResponse(): RestaurantsQueryResponse =
    RestaurantsQueryResponse(message = "could not retrieve data",
                             restaurants = emptyList(),
                             page = -1,
                             size = 10,
                             totalPages = 0,
                             totalElements = 0,
                             last = false)
fun makeDefaultOrderHistoryResponse(): OrderHistoryResponse =
    OrderHistoryResponse(orders = emptyList(),
                         page = 0,
                         totalPages = 0,
                        last = false)
data class OrdersQueryResponse(
    override val message: String,
    val orders:List<RestaurantDTO>,
    override val page: Int,
    override val size: Int,
    override val totalPages: Int,
    override val totalElements: Int,
    override val last: Boolean
): QueryResponse()
fun RestaurantDTO.toRestaurantEditState() = RestaurantEditUIState(
    name = name,
    adress = adress,
    location = location,
    image = image,
    products = products ?: emptyList()
)
sealed interface ProductResponse {
    data class ProductStandardResponse(
        //aceeasi structura la add , delete
        // si put
        //daca da 200 backendu
        val productId: Long,
        val message: String
    ): ProductResponse
    data class ProductImageResponse(
        val message:String,
        val data: ProductDTO?
    )
}
fun makeDefaultProductImageResponse(errorMsg:String?): ProductImageResponse = ProductImageResponse(message=errorMsg?:"",data=null)
fun makeDefaultProductStandardResponse(errorMsg:String?): ProductResponse.ProductStandardResponse = ProductResponse.ProductStandardResponse(productId=-1, message = errorMsg?:"")