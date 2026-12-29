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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.comenzi.views.DropDownViewModel
import com.example.comenzi.views.OrderHistoryView

@Composable
fun HistoryScreen(
    vm: OrderHistoryView,
    dropDownVm: DropDownViewModel
){
    val scroll = rememberScrollState()
    val state by vm.status.collectAsState()
    LaunchedEffect(vm) {
        vm.onRefresh()
        dropDownVm.onSetItems(state.content)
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
        DropDownList(dropDownVm)
    }
}
@Composable
fun DropDownList(
    vm: DropDownViewModel
){
    val status by vm.status.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize()
            .wrapContentSize(Alignment.TopCenter)
            .padding(1.dp)
            .background(color = Color(red=0,green=100, blue = 0)),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        status.content.forEach { it ->
            androidx.compose.material3.Button(
                    onClick = { vm.onSelectId(it.id!!) },
                    enabled = true
            ) {
                Text("Order data" + it.orderTime)
            }
            if (it.id == status.selectedId) {
                it.products.forEach {
                    p->ProductDisplayWindow(p)
                }
                Text("TotalPrice:${it.totalPrice}")
            }
        }
    }
}