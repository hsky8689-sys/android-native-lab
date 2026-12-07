package com.example.comenzi.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.comenzi.service.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface Screen{
    data object Login: Screen
    data object OrderHistory: Screen
    data class Edit(val id:Long): Screen
}
sealed interface NavEvent{
    data object LoggedIn: NavEvent
    data class Open(val id:Long): NavEvent
    data object Saved: NavEvent
    data object Back: NavEvent
    data object Logout: NavEvent
}
fun Screen.next(event: NavEvent): Screen = when(this){
    Screen.Login -> when(event){
        NavEvent.LoggedIn->Screen.OrderHistory
        else -> this
    }
    Screen.OrderHistory -> when(event){
        is NavEvent.Open -> Screen.Edit(event.id)
        NavEvent.Logout -> Screen.Login
        else -> this
    }
    is Screen.Edit -> when (event){
        NavEvent.Saved, NavEvent.Back -> Screen.OrderHistory
        else -> this
    }
}
class AppViewModel: ViewModel(){
    private val _screen = MutableStateFlow<Screen>(Screen.Login);
    val screen: StateFlow<Screen> = _screen.asStateFlow()
    fun send(event: NavEvent){
        if(event == NavEvent.Logout) Session.token=null;
        _screen.update { it.next(event) }
    }
}
@Composable
fun App(modifier: Modifier= Modifier,app:AppViewModel = viewModel()){
    val screen by app.screen.collectAsState()
    BackHandler(enabled = screen is Screen.Edit) {
        app.send(event = NavEvent.Back)
    }
    Box(modifier){
        when(val s = screen){
            Screen.Login -> LoginScreen(onLoggedIn = {
                app.send(NavEvent.LoggedIn)
            })
            Screen.OrderHistory -> HistoryScreen()
            is Screen.Edit -> EditScreen()
        }
    }
}