package com.example.comenzi.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.Session
import com.example.comenzi.views.SearchPageView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Screen{
    data object Login: Screen
    data object OrderHistory: Screen
    data object SearchPage : Screen
    data class EditRestaurant(val restaurant: RestaurantDTO): Screen
}
fun Screen.EditRestaurant.getRestaurant(): RestaurantDTO = restaurant;
sealed interface NavEvent{
    data object LoggedIn: NavEvent
    data class Open(val id:Long): NavEvent
    data class OpenRestaurant(val restaurant: RestaurantDTO): NavEvent {
    }

    data object Saved: NavEvent
    data object Back: NavEvent
    data object Logout: NavEvent
}
class AppViewModel: ViewModel(){
    private val _screen = MutableStateFlow<Screen>(Screen.Login);
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    fun send(event: NavEvent){
        if(event == NavEvent.Logout) Session.token=null;
        //PROVIZORIU: dupa login sarim direct pe primul restaurant al userului logat
        /*if(event == NavEvent.LoggedIn) {
            openRestaurant()
            return
        }*/
        _screen.update { it.next(event) }
    }

    fun openRestaurant(id:Long?=null){
        viewModelScope.launch {
            val restaurant = try {
                if(id==null)
                    AppContainer.restaurantsRepository.firstOwned()
                else
                    AppContainer.restaurantsRepository.getById(id).data   // .data = restaurantul din raspuns
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null    // eroare de retea/server -> mergem pe fallback
            }
            val event = if (restaurant != null) {
                            NavEvent.OpenRestaurant(restaurant)
                        }
                        else
                            NavEvent.LoggedIn
            _screen.update { it.next(event) }
        }
    }
}
fun Screen.next(event: NavEvent): Screen = when(this){
    Screen.Login -> when(event){
        is NavEvent.OpenRestaurant -> Screen.EditRestaurant(event.restaurant)
        NavEvent.LoggedIn -> Screen.SearchPage      // userul n-are niciun restaurant
        else -> this
    }
    is Screen.OrderHistory -> when(event){
        is NavEvent.Open -> Screen.SearchPage
        NavEvent.Logout -> Screen.Login
        else -> this
    }
    is Screen.EditRestaurant -> when (event){
        NavEvent.Saved, NavEvent.Back -> Screen.OrderHistory
        else -> this
    }
    Screen.SearchPage -> when(event){
        NavEvent.Saved,
        NavEvent.Back -> Screen.OrderHistory
        is NavEvent.OpenRestaurant -> Screen.EditRestaurant(event.restaurant)
        else -> this
    }
}
@Composable
fun App(modifier: Modifier= Modifier,
        app: AppViewModel = viewModel()){
    val screen by app.screen.collectAsState()
    BackHandler(enabled = screen is Screen.EditRestaurant) {
        app.send(event = NavEvent.Back)
    }
    Box(modifier){
        when(val s = screen){
            Screen.Login -> {
                LoginScreen(onLoggedIn = {
                    app.send(NavEvent.LoggedIn)
                })
            }
            is Screen.EditRestaurant -> {
                RestaurantEditScreen(
                    restaurant = s.restaurant
                )
            }
            Screen.OrderHistory -> {
                HistoryScreen()
            }
            Screen.SearchPage -> {
                SearchPageScreen(
                    onEditPageAccessed = { id -> app.openRestaurant(id) }
                )
            }
        }
    }
}
