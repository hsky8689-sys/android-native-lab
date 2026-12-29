package com.example.comenzi.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresExtension
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comenzi.repository.OrdersRepository
import com.example.comenzi.repository.RestaurantsRepository
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.repository.datastore.UserPreferencesRepository
import com.example.comenzi.repository.roomdatabase.RestaurantDao
import com.example.comenzi.service.OrderDTO
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.networkStatus
import com.example.comenzi.views.PlaceOrdersViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

sealed interface AppDialog{
    data object None:AppDialog
    data object Logout: AppDialog
    data object ClearOrder: AppDialog
    data object SearchLocationPicker : AppDialog
    data class OrderDetails(val order: OrderDTO): AppDialog
}
sealed interface Screen{
    data object Login: Screen
    data object OrderHistory: Screen
    data object SearchPage : Screen
    data class EditRestaurant(val restaurant: RestaurantDTO): Screen
    data object SettingsPage : Screen
    data object PlaceOrder: Screen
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
    data object GoToOrder : NavEvent

    data object GoToSettings: NavEvent
}
class AppViewModel(
    private val sessionRepo: SessionRepository,
    private val restaurantsRepo: RestaurantsRepository,
    val restaurantDao: RestaurantDao,
    val preferencesRepo: UserPreferencesRepository,
    private val ordersRepo: OrdersRepository
): ViewModel(){
    private val _screen = MutableStateFlow<Screen>(Screen.Login);
    val screen: StateFlow<Screen> = _screen.asStateFlow()
    val username: StateFlow<String> = sessionRepo.getCurrentUsername()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),"")
    val userId: StateFlow<Long?> = sessionRepo.getCurrentUserId()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),null)
    val showConnection: StateFlow<Boolean> = preferencesRepo.getShowConnecton()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),false)
    val alwaysRemember: StateFlow<Boolean> = preferencesRepo.getAlwaysRemember()
        .stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),false)
    val saveEditingChanges: StateFlow<Boolean> = preferencesRepo.getKeepEditedChanges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),true)
    val displayNotifications: StateFlow<Boolean> = preferencesRepo.getNotifications()
        .stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),false)
    private val _dialog = MutableStateFlow<AppDialog>(AppDialog.None)
    val dialog = _dialog.asStateFlow()
    fun showDialog(d: AppDialog) { _dialog.value = d }
    fun closeDialog() { showDialog(AppDialog.None) }
    fun showOrder(order: OrderDTO){
        if(screen.value != Screen.OrderHistory)return
        showDialog(AppDialog.OrderDetails(order))
        val id = order.id ?: return
        viewModelScope.launch {
            val details = ordersRepo.getOrderDetaios(id).order ?: return@launch
            _dialog.update {
                if (it is AppDialog.OrderDetails && it.order.id == id) AppDialog.OrderDetails(details)
                else it
            }
        }
    }
    fun send(event: NavEvent){
        // logout doar local: uitam token-ul, fara apel in backend
        if(event == NavEvent.Logout) {
            viewModelScope.launch{
                sessionRepo.setUserToken("","",null)
            }
        }
        _screen.update { it.next(event) }
    }

    fun openRestaurant(alwaysRemember:Boolean=false,
                       id:Long?=null){
        viewModelScope.launch {
            val restaurant = try {
                if(id==null) {
                    restaurantsRepo.firstOwned()
                }
                else {
                    if(alwaysRemember) {
                        restaurantsRepo.getById(id).data//getByIdFromRoom(id)
                    }
                    else {
                        restaurantsRepo.getById(id).data   // .data = restaurantul din raspuns
                    }
                }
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
    NavEvent.GoToSettings -> Screen.SettingsPage
    NavEvent.GoToOrder -> Screen.PlaceOrder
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
    Screen.SettingsPage -> when(event){
        NavEvent.Saved, NavEvent.Back -> Screen.SearchPage
        else -> this
    }
    Screen.PlaceOrder -> when(event){
        NavEvent.Saved, NavEvent.Back -> Screen.SearchPage
        else -> this
    }
}
//sa stim in ce ordine punem paginile la sliding-ul
//de la schimbari de ecrane
private fun Screen.order() = when (this) {
    Screen.Login -> 0
    Screen.SearchPage -> 1
    is Screen.EditRestaurant -> 2
    Screen.OrderHistory -> 3
    Screen.PlaceOrder -> 4
    Screen.SettingsPage -> 5
}
@SuppressLint("ViewModelConstructorInComposable")
@RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
@Composable
fun App(modifier: Modifier= Modifier){
    val context = LocalContext.current
    val online by remember{ networkStatus(context) }
        .collectAsState(initial = true)
    val app: AppViewModel = koinViewModel()
    val username by app.username.collectAsState()
    val userId by app.userId.collectAsState()
    val showConnection by app.showConnection.collectAsState()
    val alwaysRemember by app.alwaysRemember.collectAsState()
    val screen by app.screen.collectAsState()
    BackHandler(enabled = screen is Screen.EditRestaurant) {
        app.send(event = NavEvent.Back)
    }
    // ecranul sus (ia tot spatiul ramas), bara jos
    Column(modifier.fillMaxSize()) {
    Box(Modifier.weight(1f)){
        if(screen!= Screen.Login) {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(80.dp))
            }
            val orderVm: PlaceOrdersViewModel = koinViewModel()
            val order by orderVm.order.collectAsState()
            MyOrderButton(
                expanded = screen == Screen.PlaceOrder,
                // remember(order): totalul se recalculeaza doar cand se schimba comanda
                totalPrice = remember(order) { orderVm.getOrderPrice() },
                onClick = { app.send(NavEvent.GoToOrder) },
                modifier = Modifier.align(Alignment.BottomEnd)
                                   .padding(16.dp)
                                   .zIndex(10f)
            )
        }
        AnimatedContent(targetState=screen,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if(targetState== Screen.PlaceOrder){
                    slideInVertically(tween(350)) { it } togetherWith
                        ExitTransition.KeepUntilTransitionsFinished
                }
                else{
                    val dir = if (targetState.order() > initialState.order()) AnimatedContentTransitionScope.SlideDirection.Left
                    else AnimatedContentTransitionScope.SlideDirection.Right
                    slideIntoContainer(dir, tween(350)) togetherWith slideOutOfContainer(dir, tween(350))
                }
            },
            label="screen") { s ->
            Surface(Modifier.fillMaxSize()) {
                when (s) {
                    Screen.Login -> {
                        LoginScreen(
                            onLoggedIn = { app.send(NavEvent.LoggedIn) },
                            vm = koinViewModel()
                        )
                    }

                    is Screen.EditRestaurant -> {
                        RestaurantEditScreen(
                            restaurant = s.restaurant
                        )
                    }

                    Screen.OrderHistory -> {
                        HistoryScreen(
                            vm = koinViewModel(),
                            onOrderClick = app::showOrder
                        )
                    }

                    Screen.SearchPage -> {
                        SearchPageScreen(
                            userId = userId,
                            onEditPageAccessed = { id -> app.openRestaurant(alwaysRemember, id) },
                            onToggleLocation = { app.showDialog(AppDialog.SearchLocationPicker) },
                            vm = koinViewModel(),
                            orderVm = koinViewModel()
                        )
                    }

                    Screen.SettingsPage -> {
                        SettingsScreen(
                            vm = koinViewModel()
                        )
                    }

                    Screen.PlaceOrder -> {
                        PlaceOrderScreen(
                            vm = koinViewModel(),
                            onClear = { app.showDialog(AppDialog.ClearOrder) }
                        )
                    }
                }
            }
        }
        val textModifier = remember {
            Modifier
                .zIndex(3f)
        }
        if(showConnection){
            if(online)
                Text("online",modifier=textModifier
                    .background(color = Color.Green, shape = CircleShape))
            else
                Text("offline",modifier=textModifier
                    .background(color = Color.Red, shape = CircleShape))
        }
    }
    // bara apare doar daca esti logat (orice ecran in afara de Login)
    if(screen !is Screen.Login)
        AppNavBar(screen = screen, onEvent = {
            // logout-ul cere intai confirmare
            if (it == NavEvent.Logout) app.showDialog(AppDialog.Logout)
            else app.send(it)
        })
    }
    val dialog by app.dialog.collectAsState()
    when(val d = dialog){
        AppDialog.None -> {}
        AppDialog.Logout -> CustomAlertDialog(
            onDismissRequest = app::closeDialog,
            onConfirmation = { app.closeDialog();app.send(NavEvent.Logout) },
            dialogTitle = "Logout",
            dialogText = "Are you sure you want to log out?",
            icon = Icons.AutoMirrored.Filled.Logout
        )
        AppDialog.ClearOrder -> {
            val orderVm: PlaceOrdersViewModel = koinViewModel()
            CustomAlertDialog(
                onDismissRequest = app::closeDialog,
                onConfirmation = { orderVm.clearOrder();app.closeDialog() },
                dialogTitle = "Clear order",
                dialogText = "Are you sure you want to clear the order?",
                icon = Icons.Filled.ShoppingBag
            )
        }
        is AppDialog.OrderDetails -> OrderDataDialog(
            price = d.order.totalPrice,
            products = d.order.products,
            onDismissRequest = app::closeDialog
        )
        AppDialog.SearchLocationPicker -> LocationPickerDialog(
            onDismissRequest = app::closeDialog,
            vm = koinViewModel()
        )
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
        NavigationBarItem(
            selected = screen is Screen.SettingsPage,
            onClick = { onEvent(NavEvent.GoToSettings) },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Settings") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onEvent(NavEvent.Logout) },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
            label = { Text("Logout") }
        )
    }
}