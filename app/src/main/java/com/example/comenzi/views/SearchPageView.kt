package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.InvalidCredentialsException
import com.example.comenzi.repository.RestaurantsRepository
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.RestaurantsQueryResponse
import com.example.comenzi.service.makeDefaultRestaurantResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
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
    LOCATION("Location", null),
    USER_RESTAURANTS("My restaurants",null)
}
// Piata Unirii, Cluj-Napoca
val DEFAULT_SEARCH_LOCATION = LocationDTO(latitude = 46.7693, longitude = 23.5899)
data class SubmittedSearch(
    val mode: SearchMode = SearchMode.USER_RESTAURANTS,
    val text: String = "",
    val location: LocationDTO = DEFAULT_SEARCH_LOCATION
)
data class SearchUIState (
    val response: RestaurantsQueryResponse,
    val textQuery : String = "",
    val queryType: SearchMode = SearchMode.USER_RESTAURANTS,
    val status: SearchStatus = SearchStatus.Idle,
    val submitted: SubmittedSearch = SubmittedSearch()
);
class SearchPageView(
    private val repo: RestaurantsRepository,
    private val sessionRepo: SessionRepository
): ViewModel(){
    private var job: Job? = null
    private val _state = MutableStateFlow(
        SearchUIState(
            makeDefaultRestaurantResponse()
        )
    )
    val state = _state.asStateFlow()
    init {
        // username gol = logout: uitam cautarea, ca urmatorul cont sa nu vada lista celui vechi
        viewModelScope.launch {
            sessionRepo.getCurrentUsername()
                .distinctUntilChanged()
                .filter { it.isEmpty() }
                .collect {
                    job?.cancel()
                    _state.value = SearchUIState(makeDefaultRestaurantResponse())
                }
        }
    }
    fun changeQueryText(query: String){
        _state.update { it.copy(textQuery = query) }
    }
    fun changeMode(mode: SearchMode){
        _state.update { it.copy(queryType = mode) }
    }
    fun setLocation(dto: LocationDTO){
        val newSubmittedSearch = _state.value.submitted.copy(location = dto)
        _state.update { it.copy(submitted = newSubmittedSearch) }
    }
    fun search(){
        val s = _state.value
        job?.cancel()
        _state.update { it.copy(
            response = makeDefaultRestaurantResponse(),
            submitted = s.submitted.copy(mode = it.queryType, text = it.textQuery),
            status = SearchStatus.Idle
        ) }
        triggerQuery()
    }
    fun refresh(){
        job?.cancel()
        _state.update {
            it.copy(response = makeDefaultRestaurantResponse(), status = SearchStatus.Idle)
        }
        triggerQuery()
    }
    fun triggerQuery(){
        if(_state.value.status != SearchStatus.Loading && !_state.value.response.last){
            _state.update { it.copy(status= SearchStatus.Loading) }
            job = viewModelScope.launch {
                val result = try{
                    val submitted = _state.value.submitted
                    val found = when(submitted.mode) {
                        SearchMode.USER_RESTAURANTS ->
                            repo.userRestaurants(
                                page = _state.value.response.page + 1,
                                size = _state.value.response.size
                            )
                        SearchMode.ID -> repo.search(
                            "id",
                            submitted.text,
                            _state.value.response.page+1,
                            _state.value.response.size)
                        SearchMode.LOCATION -> repo.nearby(point=_state.value.submitted.location,
                                                    radiusKm = 100.0,
                                                    page = _state.value.response.page+1,
                                                    size = _state.value.response.size)
                        SearchMode.NAME -> repo.search(
                            "name",
                            submitted.text,
                            _state.value.response.page+1,
                            _state.value.response.size)
                    }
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