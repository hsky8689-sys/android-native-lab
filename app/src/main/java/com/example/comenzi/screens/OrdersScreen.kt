package com.example.comenzi.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.comenzi.views.PlaceOrdersViewModel


@Composable
fun PlaceOrderScreen(
    vm: PlaceOrdersViewModel
){
    val state by vm.state.collectAsState()
    val order = state.dto
    val mod = remember {
        Modifier
            .wrapContentSize(Alignment.TopCenter)
            .padding(3.dp)
            .height(30.dp)
            .fillMaxWidth()
            .fillMaxHeight(1f)
    }
    Column(
        modifier = Modifier.wrapContentSize()
                           .fillMaxWidth()
                           .background(color=Color.Blue)
                           .padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ){
        order.products.forEach {
            Row(

            ) {
                AsyncImage(
                    model = imageUrl(it.image),
                    contentDescription = it.name,
                    modifier = Modifier.wrapContentSize(Alignment.TopCenter)
                        .size(200.dp)
                        .fillMaxHeight(),
                    alignment = Alignment.TopCenter,
                    contentScale = ContentScale.Crop,
                )
                androidx.compose.material3.Button(
                    enabled = true,
                    onClick = { vm.addProduct(it) }
                ){
                    Text("+")
                }
                androidx.compose.material3.Button(
                    enabled = true,
                    onClick = { vm.removeProduct(it) }
                ){
                    Text("-")
                }
            }
        }
        Row(

        ) {
            androidx.compose.material3.Button(
                enabled = true,
                onClick = vm::onSubmit
            ) {

                Text("Place order")
            }
            androidx.compose.material3.Button(
                enabled = true,
                onClick = vm::clearOrder
            ) {
                Text("Clear order")
            }
            Text(text="Total price:${vm.getOrderPrice()} RON",
                 modifier = mod)
        }
    }
}