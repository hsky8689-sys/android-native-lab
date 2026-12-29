package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.InvalidCredentialsException
import com.example.comenzi.repository.RestaurantsRepository
import com.example.comenzi.service.RestaurantsQueryResponse
import com.example.comenzi.service.makeDefaultRestaurantResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException

sealed interface SearchStatus{
    data object Idle: SearchStatus
    data object Loading : SearchStatus
    data object Finished : SearchStatus
    data class Error(val message:String): SearchStatus
}
//aici state machine-ul este
// in mare parte dat de raspunsul
//primit din backend(avem acolo toate detaliile,
//nr de pagini,pagina curenta,daca e ultima etc..)
enum class SearchMode(val label: String, val by: String?) {
    NAME("Name", "name"),
    ID("Id", "id"),
    LOCATION("Locațion", null),
    USER_RESTAURANTS("My restaurants","name")
}
data class SearchUIState (
    val response: RestaurantsQueryResponse,
    val textQuery : String = "",
    val queryType: SearchMode = SearchMode.USER_RESTAURANTS,
    val status: SearchStatus = SearchStatus.Idle
);
class SearchPageView(
    private val repo: RestaurantsRepository
): ViewModel(){
    private val _state = MutableStateFlow(
        SearchUIState(
            makeDefaultRestaurantResponse()
        )
    )
    val state = _state.asStateFlow()
    fun changeQueryText(query: String){
        _state.update { it.copy(textQuery = query) }
    }
    fun changeMode(mode: SearchMode){
        _state.update { it.copy(queryType = mode) }
    }
    fun triggerQuery(){
        if(_state.value.status != SearchStatus.Loading && !_state.value.response.last){
            _state.update { it.copy(status= SearchStatus.Loading) }
            viewModelScope.launch {
                val result = try{
                    val found = repo.userRestaurants(
                        page=_state.value.response.page+1,
                        size = _state.value.response.size
                    )
                    _state.update {
                        it.copy(response = found.copy(restaurants = it.response.restaurants + found.restaurants))
                    }
                    SearchStatus.Finished
                }catch (e: CancellationException){
                    throw e
                }
                catch (e: InvalidCredentialsException){
                    SearchStatus.Error(e.message.toString())
                }
                catch (e: IOException){
                    SearchStatus.Error("Could not reach backend due to error "+e.message.toString())
                }
                catch (e: Exception){
                    SearchStatus.Error("Exception:${e.message}")
                }
                _state.update { it.copy(status = result) }
            }
        }
    }
}