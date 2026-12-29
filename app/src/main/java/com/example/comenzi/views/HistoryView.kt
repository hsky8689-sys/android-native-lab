package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.OrdersRepository
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.service.NotificationIcon
import com.example.comenzi.service.Notifier
import com.example.comenzi.service.OrderHistoryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

sealed interface OrderHistoryState{
    data object Idle: OrderHistoryState
    data object Loading : OrderHistoryState
    data object Refreshed : OrderHistoryState
    data class Error(val message:String): OrderHistoryState
}
data class OrderHistoryUIState(
    val content: OrderHistoryResponse,
    val status : OrderHistoryState = OrderHistoryState.Idle
)
class OrderHistoryView(
    private val ordersRepo: OrdersRepository
): ViewModel(), KoinComponent{
    private val notifier: Notifier by inject()
    private var pageSize:Int = 10
    private var currentPage:Int = 0
    init{
        runBlocking {
            try {
                content = ordersRepo.history(pageSize, currentPage)
            }catch (e: Exception){
                notifier.show(9,"Error","Refresh history page to fetch data", NotificationIcon.ERROR)
                content = OrderHistoryResponse(emptyList(),0,0,true)
            }
        }
    }
    private var content: OrderHistoryResponse
    private val _state = MutableStateFlow(OrderHistoryUIState(content))
    fun setPageSize(newSize:Int){
        pageSize = newSize
        currentPage--
        onRefresh()
    }
    val status = _state.asStateFlow()
    fun onRefresh(){
        _state.update { it.copy(status = OrderHistoryState.Loading) }
        viewModelScope.launch {
            val result = try {
                currentPage = 0
                val res = ordersRepo.history(page=currentPage,size=pageSize)
                _state.update { it.copy(content = res) }
                OrderHistoryState.Refreshed
            }catch (e: Exception){
                OrderHistoryState.Error("Could not refresh page")
            }
            _state.update { it.copy(status = result) }
        }
    }
    fun onNextPage(){
        val stats = status.value.content
        if(!stats.last){
            _state.update { it.copy(status = OrderHistoryState.Loading) }
            viewModelScope.launch {
                val result = try{
                    currentPage++
                    val res = ordersRepo.history(page = currentPage, size = pageSize)
                    _state.update { it.copy(content = res) }
                    OrderHistoryState.Refreshed
                }catch (e: Exception){
                    OrderHistoryState.Error("Could not reach backend")
                }
                _state.update { it.copy(status = result) }
            }
        }
    }
}