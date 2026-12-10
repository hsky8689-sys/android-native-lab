package com.example.comenzi.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.repository.InvalidCredentialsException
import com.example.comenzi.repository.ProductsRepository
import com.example.comenzi.repository.RestaurantsRepository
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.toRestaurantEditState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException
import org.osmdroid.util.GeoPoint

sealed interface EditStatus{
    data object Idle: EditStatus
    data object Loading : EditStatus
    data object Edited : EditStatus
    data class Error(val message:String): EditStatus
}
data class RestaurantEditUIState(
    val name:String="",
    val adress:String="",
    val image:String?="",
    val location: LocationDTO= LocationDTO(0.0,0.0),
    val products:List<ProductDTO> = emptyList(),
    val status:EditStatus = EditStatus.Idle
)
fun RestaurantEditUIState.toRestaurantDTO(id:Long,ownerId:Long) = RestaurantDTO(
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
fun RestaurantEditUIState.nonBlankFields() = name.isNotBlank() && adress.isNotBlank()
fun RestaurantEditUIState.notEqualToTheOriginal(original: RestaurantDTO) =  original.name!=name ||
                                                                  original.location!=location ||
                                                                  original.adress != adress ||
                                                                  original.image != image ||
                                                                  original.products != products
fun RestaurantEditUIState.canSubmit(comparer: RestaurantDTO) = nonBlankFields()  && notEqualToTheOriginal(comparer)
class EditRestauranViewModel(
    private var restaurant: RestaurantDTO,
    private val repo: RestaurantsRepository = AppContainer.restaurantsRepository
): ViewModel(){

    private val _state = MutableStateFlow(restaurant.toRestaurantEditState())
    val state: StateFlow<RestaurantEditUIState> = _state.asStateFlow()
    fun convertToRestaurant() = _state.value.toRestaurantDTO(restaurant.id,restaurant.ownerId)
    // comparam starea cu restaurantul ORIGINAL (nu cu ea insasi, ca ar iesi mereu egale)
    fun canSubmit() = _state.value.status != EditStatus.Loading && _state.value.canSubmit(restaurant)
    fun onNameChange(v:String){
        _state.update { it.copy(name=v, status = EditStatus.Idle) }
    }
    fun onAdressChange(v:String){
        _state.update { it.copy(adress=v, status = EditStatus.Idle) }
    }
    fun onLocationChange(v: LocationDTO){
        _state.update { it.copy(location =v, status = EditStatus.Idle) }
    }
    fun onImageChange(v:String) {
        _state.update { it.copy(image = v, status = EditStatus.Idle) }
    }
    fun submit() {
        if(!canSubmit()) return
        _state.update { it.copy(status= EditStatus.Loading) }
        val newRestaurant: RestaurantDTO = convertToRestaurant()
        viewModelScope.launch {
            // try e expresie: rezultatul lui ajunge in `result`, iar `result` ajunge in stare
            val result = try {
                repo.editRestaurant(newRestaurant)
                restaurant = newRestaurant          // de acum asta e "originalul"
                EditStatus.Edited
            } catch (e: CancellationException) {
                throw e
            } catch (e: InvalidCredentialsException) {
                EditStatus.Error("Restaurantul nu exista sau nu e al tau")
            } catch (e: IOException) {
                EditStatus.Error("Could not reach backend due to error " + e.message.toString())
            } catch (e: Exception) {
                EditStatus.Error("Exception:${e.message}")
            }
            _state.update { it.copy(status = result) }
        }
    }
}
data class ProductEditUIState(
    val name:String="",
    val image:String?="",
    val priceText:String="",
    val status: EditStatus = EditStatus.Idle
){
    val price:Long? get() = priceText.toLongOrNull()
}
fun ProductEditUIState.canSubmit(original: ProductDTO): Boolean {
    val p = price ?: return false                        // preț invalid → nu
    if (name.isBlank() || p <= 0) return false           // backend-ul ignoră prețul 0
    if (status == EditStatus.Loading) return false
    return name != original.name || p != original.price  // ajunge să se fi schimbat un câmp
}
fun ProductDTO.toProductEditUIState(): ProductEditUIState = ProductEditUIState(
    name = name,
    image = image,
    priceText = price.toString(),
    status = EditStatus.Idle
)
// pornim de la produsul original si schimbam doar ce se poate edita aici
fun ProductEditUIState.toProductDTO(original: ProductDTO) =
    original.copy(name = name, price = price ?: original.price)
class EditProductViewModel(
    private var product: ProductDTO,
    private val repo: ProductsRepository = AppContainer.productsRepository
): ViewModel(){
    private val _state = MutableStateFlow(product.toProductEditUIState())
    val state: StateFlow<ProductEditUIState> = _state.asStateFlow()
    fun onNameChanged(v:String){
        _state.update { it.copy(name=v,status= EditStatus.Idle) }
    }
    fun onImageChanged(v:String){
        _state.update { it.copy(image=v, status = EditStatus.Idle) }
    }
    fun canSubmit(): Boolean = _state.value.canSubmit(product)
    fun onPriceChanged(v:String){
        // doar cifre; "" e voie, ca sa poti sterge tot campul
        if (v.all { it.isDigit() })
            _state.update { it.copy(priceText = v, status = EditStatus.Idle) }
    }
    fun submit(){
        if(canSubmit()){
            val edited = _state.value.toProductDTO(product)
            _state.update { it.copy(status = EditStatus.Loading) }
            viewModelScope.launch {
                val result = try{
                    repo.update(edited.id, edited)
                    product = edited
                    EditStatus.Edited
                }catch (e: CancellationException){
                    throw e
                }
                catch (e: InvalidCredentialsException){
                    EditStatus.Error(e.message.toString())
                }
                catch (e: IOException){
                    EditStatus.Error("Could not reach backend due to error "+e.message.toString())
                }
                catch (e: Exception){
                    EditStatus.Error("Exception:${e.message}")
                }
                _state.update { it.copy(status=result) }
            }
        }
    }
}