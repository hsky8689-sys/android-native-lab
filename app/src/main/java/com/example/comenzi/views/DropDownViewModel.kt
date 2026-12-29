package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import com.example.comenzi.service.OrderDTO
import com.example.comenzi.service.OrderHistoryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface DropDownState{
    data object Idle: DropDownState
    data object Loading: DropDownState
    data object Final: DropDownState
}
data class DropDownUIState(
    val content: List<OrderDTO>,
    val selectedId:Long? = null,
    val state: DropDownState = DropDownState.Idle
)
class DropDownViewModel(
    content:List<OrderDTO>
): ViewModel(){
    private val _state = MutableStateFlow(DropDownUIState(content))
    val status = _state.asStateFlow()
    fun onSetItems(response: OrderHistoryResponse){
        _state.update { it.copy(content = response.orders) }
    }
    fun onSelectId(value:Long){
        _state.update { it.copy(selectedId = if(value==status.value.selectedId) value else null) }
    }
}