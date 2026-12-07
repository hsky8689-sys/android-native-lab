package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.repository.HttpRestaurantsRepository
import com.example.comenzi.repository.RestaurantRepository
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.toEditState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException

sealed interface EditStatus{
    data object Idle: EditStatus
    data object Loading : EditStatus
    data object Edited : EditStatus
    data class Error(val message:String): EditStatus
}
data class EditUIState(
    val name:String="",
    val adress:String="",
    val image:String?="",
    val location: LocationDTO= LocationDTO(0.0,0.0),
    val products:List<ProductDTO> = emptyList(),
    val status:EditStatus = EditStatus.Idle
)
fun EditUIState.toRestaurantDTO(id:Long,ownerId:Long) = RestaurantDTO(
    id = id,
    name = name,
    adress = adress,
    location = location,
    image = image,
    products = products,
    ownerId = ownerId
);
/* poate da submit daca 1) nu sunt toate field-urile egale cu ce avea restaurantul by default
                        2) nu avem vreun field null
* */
fun EditUIState.nonBlankFields() = name.isNotBlank() && adress.isNotBlank()
fun EditUIState.notEqualToTheOriginal(original: RestaurantDTO) =  original.name!=name ||
                                                                  original.location!=location ||
                                                                  original.adress != adress ||
                                                                  original.image != image ||
                                                                  original.products != products
fun EditUIState.canSubmit(comparer: RestaurantDTO) = nonBlankFields()  && notEqualToTheOriginal(comparer)
class EditRestauranViewModel(
    private var restaurant: RestaurantDTO,
    private val repo: RestaurantRepository = AppContainer.restaurantsRepository
): ViewModel(){

    private val _state = MutableStateFlow(restaurant.toEditState())
    val state: StateFlow<EditUIState> = _state.asStateFlow()
    fun convertToRestaurant() = _state.value.toRestaurantDTO(restaurant.id,restaurant.ownerId)
    fun canSubmit() = _state.value.canSubmit(convertToRestaurant())
    fun onNameChange(v:String){
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")

        _state.update { it.copy(name=v, status = EditStatus.Idle) }

        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
    }
    fun onAdressChange(v:String){
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
        _state.update { it.copy(adress=v, status = EditStatus.Idle) }
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
    }
    fun onLocationChange(v: LocationDTO){
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
        _state.update { it.copy(location =v, status = EditStatus.Idle) }
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
    }
    fun onImageChange(v:String) {
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
        _state.update { it.copy(image = v, status = EditStatus.Idle) }
        if(canSubmit())print("Poate da edit")
        else print("Nu poate da edit")
    }
    fun submit() {
        if(!canSubmit()) return
        _state.update { it.copy(status= EditStatus.Loading) }
        viewModelScope.launch {
            try {
                val newRestaurant: RestaurantDTO = convertToRestaurant()
                repo.editRestaurant(newRestaurant)
                restaurant=newRestaurant
            } catch (e: CancellationException) {
                LoginStatus.Error("Could not reach backend due to error "+e.message.toString())
            }
            catch (e: IOException){
                LoginStatus.Error("Could not reach backend due to error "+e.message.toString())
            }
            catch (e: Exception){
                EditStatus.Error("Exception:${e.message}")
            }
            _state.update { it.copy(status=EditStatus.Edited) }
        }
    }
}