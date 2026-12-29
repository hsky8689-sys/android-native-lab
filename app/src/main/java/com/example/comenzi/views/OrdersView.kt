package com.example.comenzi.views

import android.net.http.NetworkException
import android.os.Build
import androidx.annotation.RequiresExtension
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.InvalidCredentialsException
import com.example.comenzi.repository.OrdersRepository
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.repository.roomdatabase.OrdersDao
import com.example.comenzi.repository.roomdatabase.UnsentOrder
import com.example.comenzi.repository.roomdatabase.User
import com.example.comenzi.repository.roomdatabase.UserDao
import com.example.comenzi.service.NotificationIcon
import com.example.comenzi.service.Notifier
import com.example.comenzi.service.OrderDTO
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.newIdempotencyKey
import com.example.comenzi.service.newLocal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okio.IOException
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

sealed interface PlaceOrderState
{
    data object Idle: PlaceOrderState
    data object Loading: PlaceOrderState
    data object Placed: PlaceOrderState
    data class Error(val message:String) : PlaceOrderState
}
data class PlaceOrderUIState(
    val dto: OrderDTO,
    val status: PlaceOrderState = PlaceOrderState.Idle
)
class PlaceOrdersViewModel(
    private val sessionRepo: SessionRepository,
    private val dao: OrdersDao,
    private val userDao: UserDao,
    private val repo: OrdersRepository
): ViewModel(), KoinComponent{
    private val notifier: Notifier by inject()
    private val defaultOrder = OrderDTO(null,"",emptyList(),0)
    private var username:String = ""
    private val _order = MutableStateFlow(defaultOrder)
    val order: StateFlow<OrderDTO> = _order.asStateFlow()
    private val dto: OrderDTO get() = _order.value      // mereu comanda curenta
    private val _state = MutableStateFlow(PlaceOrderUIState(dto=defaultOrder))
    val state = _state.asStateFlow()
    // init sta dupa proprietati: in Kotlin se executa in ordinea in care sunt scrise
    init {
        viewModelScope.launch {
            // la fiecare schimbare de cont: golim cosul vechi, apoi il incarcam pe al contului nou
            // distinctUntilChanged: DataStore emite si cand se schimba o setare, nu doar userul
            sessionRepo.getCurrentUsername().distinctUntilChanged().collectLatest { newUsername ->
                username = newUsername
                _state.update { it.copy(status = PlaceOrderState.Idle) }
                setOrder(defaultOrder)
                val savedOrder = dao.getOwnerPendingOrder(owner = newUsername).first()
                setOrder(savedOrder ?: defaultOrder)
            }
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
        return dto.products.sumOf { it -> it.price * (it.quantity?:1) }
    }
    fun addProduct(product: ProductDTO){
        val found = dto.products.find { it->it.id==product.id }
        val q = if(found==null) 0
                else found.quantity ?: 0
        if(dto.products.isEmpty()){
            setOrder(dto.copy(products = listOf(product.copy(quantity = 1))))
            return
        }
        val newList:List<ProductDTO> =
                if (q == 0)
                    dto.products + product.copy(quantity = 1)
                else
                    dto.products.map {
                        if (it.id == product.id)
                            it.copy(quantity = q + 1)
                        else it
                    }
        setOrder(dto.copy(products = newList))
    }
    fun removeProduct(product: ProductDTO){
        val found = dto.products.find { it->it.id==product.id  }
            ?: return
        val q = found.quantity ?: 1
        val newList =
            if (q <= 1) dto.products.filter { it.id != product.id }
            else dto.products.map {
                if(it.id==product.id)
                    it.copy(quantity = q-1) else it
            }
        setOrder(dto.copy(products = newList))
    }
    fun clearOrder(){
        runBlocking { dao.deleteOrder(username) }
        setOrder(dto.copy(products = emptyList()))
    }
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    fun onSubmit(){
        if(!canSubmit())return
        _state.update { it.copy(status = PlaceOrderState.Loading) }
        val owner = username    // contul care trimite comanda
        viewModelScope.launch {
        val result: PlaceOrderState =
        try {
                val sentOrder = dto.copy(
                    id = null,
                    orderTime = newLocal(),
                    idempotencyKey = dto.idempotencyKey ?: newIdempotencyKey())
                setOrder(sentOrder)
                val response = repo.placeOrder(sentOrder)
                if(response.id==null) {
                    notifier.show(6,"Warning","Could not place the order", NotificationIcon.ERROR)
                    PlaceOrderState.Error("Could not place the order")
                }
                else {
                    notifier.show(7,"Success","Your order has been succesfully placed")
                    dao.deleteOrder(owner)      // altfel ar reaparea la urmatorul login
                    if(owner == username) setOrder(defaultOrder)
                    PlaceOrderState.Placed
                }
            } catch (e: InvalidCredentialsException){
                    notifier.show(6,"Warning","Could not reach the servers", NotificationIcon.ERROR)
                    PlaceOrderState.Error("Could not reach backend")
            } catch (e: IOException){
                    notifier.show(6,"Warning","Could not place the order", NotificationIcon.ERROR)
                    PlaceOrderState.Error("Could not reach backend due to error "+e.message.toString())
            } catch (e: NetworkException){
                    notifier.show(6,"Warning","Could not reach the servers", NotificationIcon.ERROR)
                    PlaceOrderState.Error("Could not reach backend due to error "+e.message.toString())
            }
            // s-a schimbat contul intre timp: nu atingem cosul celui nou
            if(owner != username) return@launch
            _state.update { it.copy(status=result) }
            if(result!= PlaceOrderState.Placed) {
                if(userDao.getByUsername(username)==null)
                    userDao.insertAll(User(
                        0,
                        username,
                        sessionRepo.getCurrentToken().first(),
                        0,
                        sessionRepo.getCurrentUserId().first())
                    )
                dao.save(UnsentOrder(0, dto, username))
            }
        }
    }
}