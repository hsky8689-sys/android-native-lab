package com.example.comenzi.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.comenzi.service.OrderDTO
import com.example.comenzi.service.ShakeDetector
import com.example.comenzi.views.OrderHistoryView

@Composable
fun HistoryScreen(
    vm: OrderHistoryView,
    onOrderClick: (OrderDTO) -> Unit
){
    val scroll = rememberScrollState()
    val state by vm.status.collectAsState()
    ShakeDetector { vm.onRefresh() }
    LaunchedEffect(vm) {
        vm.onRefresh()
    }
    Column(
        modifier = Modifier.fillMaxSize()
            .wrapContentSize(Alignment.TopCenter)
            .fillMaxHeight()
            .verticalScroll(scroll)
            .padding(1.dp)
            .background(color = Color(red=0,green=100, blue = 0)),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        state.content.orders.forEach { order ->
            Button(onClick = { onOrderClick(order) }) {
                Text("Order from ${order.orderTime}")
            }
        }
    }
}
