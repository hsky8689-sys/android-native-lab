package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.FtsOptions
import com.example.comenzi.repository.OrdersRepository
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.repository.roomdatabase.OrdersDao
import com.example.comenzi.service.OrderDTO
import com.example.comenzi.service.ProductDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PlaceOrderState
{
    data object Idle: PlaceOrderState
    data object Loading: PlaceOrderState
    data object Placed: PlaceOrderState
    data class Error(val message:String)
}
data class PlaceOrderUIState(
    val dto: OrderDTO,
    val status: PlaceOrderState = PlaceOrderState.Idle
)
class PlaceOrdersViewModel(
    private val sessionRepo: SessionRepository,
    private val dao: OrdersDao,
    private val repo: OrdersRepository
): ViewModel(){
    private val defaultOrder = OrderDTO(0,"",emptyList(),0)
    private var username:String = ""
    private val _order = MutableStateFlow(defaultOrder)
    val order: StateFlow<OrderDTO> = _order.asStateFlow()
    private val dto: OrderDTO get() = _order.value      // mereu comanda curenta
    private val _state = MutableStateFlow(PlaceOrderUIState(dto=defaultOrder))
    val state = _state.asStateFlow()
    // init sta dupa proprietati: in Kotlin se executa in ordinea in care sunt scrise
    init {
        viewModelScope.launch {
            username = sessionRepo.getCurrentUsername().first()
            val savedOrder = dao.getOwnerPendingOrder(owner = username).first()
            setOrder(savedOrder ?: defaultOrder)
        }
    }
    // singurul loc in care se schimba comanda, ca ecranul sa vada mereu ultima varianta
    private fun setOrder(newOrder: OrderDTO){
        _order.value = newOrder
        _state.update { it.copy(dto = newOrder) }
    }
    fun canSubmit(): Boolean{
        return dto.products.isNotEmpty()
    }
    fun getProductsSize():Int{
        return dto.products.sumOf { it->it.quantity?:1 }
    }
    fun getOrderPrice():Long{
        return dto.products.sumOf { it -> it.price }
    }
    fun addProduct(product: ProductDTO){
        if(dto.products.find { it.id==product.id }==null) {
            product.quantity = 1
            dto.products.plus(product)
        }else{
            dto.products.filter { it.id==product.id }
                .forEach { it-> it.quantity = it.quantity?.plus(1) }
        }
    }
    fun removeProduct(product: ProductDTO){
        val found = dto.products.find { it->it.id==product.id  }
        if(found==null)return
        if(found.quantity==null || found.quantity==1){
            dto.products.minus(product)
        }
        else dto.products.filter { it->it.id==product.id }
            .forEach { it-> it.quantity = it.quantity?.minus(1) }
    }
    fun clearOrder(){
        for(i in 0..dto.products.size)
            dto.products.minus(dto.products[i])
    }
    fun onSubmit(){
        if(!canSubmit())return
        _state.update { it.copy(status = PlaceOrderState.Loading) }
        viewModelScope.launch {
        val result =
            try {
                val response = repo.placeOrder(dto)
                if(response.id==null)
                    throw Exception("Could not place the order")
                PlaceOrderState.Placed
            }catch (e: Exception){
                PlaceOrderState.Error("Could not reach the servers")
            }
            _state.update { it.copy(status=result as PlaceOrderState) }
        }
    }
}