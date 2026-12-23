package com.example.comenzi.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.repository.roomdatabase.DatabaseClient
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.Session
import com.example.comenzi.service.networkStatus
import com.example.comenzi.views.LoginViewModel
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
    // apasari pe itemii din bara de jos
    data object GoToSearch: NavEvent
    data object GoToHistory: NavEvent
}
class AppViewModel: ViewModel(){
    private val _screen = MutableStateFlow<Screen>(Screen.Login);
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    fun send(event: NavEvent){
        // logout doar local: uitam token-ul, fara apel in backend
        if(event == NavEvent.Logout) {
            Session.token = null
            Session.username = null
        }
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
// evenimentele din bara de jos merg la fel de pe ORICE ecran de logat,
// asa ca le tratam o singura data aici, nu in fiecare ramura de mai jos
fun Screen.nextFromNavBar(event: NavEvent): Screen? = when(event){
    NavEvent.GoToSearch -> Screen.SearchPage
    NavEvent.GoToHistory -> Screen.OrderHistory
    NavEvent.Logout -> Screen.Login
    else -> null        // nu e eveniment de bara -> decide ecranul curent
}
fun Screen.next(event: NavEvent): Screen =
    if(this !is Screen.Login) nextFromNavBar(event) ?: nextOnScreen(event)
    else nextOnScreen(event)

fun Screen.nextOnScreen(event: NavEvent): Screen = when(this){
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
    val context = LocalContext.current
    val online by remember{ networkStatus(context) }
        .collectAsState(initial = true)

    val screen by app.screen.collectAsState()
    BackHandler(enabled = screen is Screen.EditRestaurant) {
        app.send(event = NavEvent.Back)
    }
    // ecranul sus (ia tot spatiul ramas), bara jos
    Column(modifier.fillMaxSize()) {
    Box(Modifier.weight(1f)){
        when(val s = screen){
            Screen.Login -> {
                LoginScreen(
                    onLoggedIn = { app.send(NavEvent.LoggedIn) },
                    vm = viewModel{ LoginViewModel(AppContainer.authRepository,DatabaseClient) }
                )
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
        val textModifier = remember {
            Modifier
                .zIndex(3f)
        }
        if(online)
            Text("online",modifier=textModifier
                            .background(color = Color.Green, shape = CircleShape))
        else
            Text("offline",modifier=textModifier
                    .background(color = Color.Red, shape = CircleShape))
    }
    // bara apare doar daca esti logat (orice ecran in afara de Login)
    if(screen !is Screen.Login)
        AppNavBar(screen = screen, onEvent = app::send)
    }
}

@Composable
fun AppNavBar(screen: Screen, onEvent: (NavEvent) -> Unit){
    NavigationBar {
        NavigationBarItem(
            // edit-ul se deschide din search, deci tot "Search" ramane selectat
            selected = screen is Screen.SearchPage || screen is Screen.EditRestaurant,
            onClick = { onEvent(NavEvent.GoToSearch) },
            icon = { Icon(Icons.Filled.Search, contentDescription = null) },
            label = { Text("Search") }
        )
        NavigationBarItem(
            selected = screen is Screen.OrderHistory,
            onClick = { onEvent(NavEvent.GoToHistory) },
            icon = { Icon(Icons.Filled.History, contentDescription = null) },
            label = { Text("History") }
        )
        // bara se vede doar cand esti logat, deci "Login" de aici inseamna logout
        NavigationBarItem(
            selected = false,
            onClick = { onEvent(NavEvent.Logout) },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
            label = { Text("Logout") }
        )
    }
}
