package com.example.comenzi.service
data class LoginRequest(val username: String,val password:String)
data class SignupRequest(val username:String,val password: String,val email:String)
data class LoginResponse(val message:String,val jwt:String? ,val id:Long?)
data class SignupResponse(val message: String,val id:Long?)
data class ProductDTO(
    val id:Long,
    val name:String,
    val price:Long,
    val image:String?,
    val quantity:Int?,
    val restaurant:Long
)
data class OrderDTO(
    val id:Long,
    val orderTime:String,
    val products:List<ProductDTO>,
    val totalPrice:Long?
)
data class OrderHistoryResponse(
    val orders:List<OrderDTO>,
    val page:Int,
    val totalPages:Int,
    val last: Boolean
)