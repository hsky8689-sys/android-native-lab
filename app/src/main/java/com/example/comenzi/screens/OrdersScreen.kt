package com.example.comenzi.screens

import android.os.Build
import androidx.annotation.RequiresExtension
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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


@RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
@Composable
fun PlaceOrderScreen(
    vm: PlaceOrdersViewModel,
    onClear: () -> Unit
) {
    val state by vm.state.collectAsState()
    val order = state.dto
    val scroll = rememberScrollState()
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
            .fillMaxHeight()
            .background(color = Color.Blue)
            .verticalScroll(scroll)
            .padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        order.products.forEach {
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = imageUrl(it.image),
                    contentDescription = it.name,
                    modifier = Modifier.wrapContentSize(Alignment.CenterStart)
                        .size(150.dp)
                        .fillMaxWidth(),
                    alignment = Alignment.TopCenter,
                    contentScale = ContentScale.Crop,
                )
                Column() {
                    androidx.compose.material3.Button(
                        enabled = true,
                        onClick = { vm.addProduct(it) }
                    ) {
                        Text("+")
                    }
                    androidx.compose.material3.Button(
                        enabled = true,
                        onClick = { vm.removeProduct(it) }
                    ) {
                        Text("-")
                    }
                    Text(it.name)
                    Text("Price:${it.price}")
                    Text("Quantity:${it.quantity ?: 1}")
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
                onClick = { if(vm.canSubmit()) onClear()}
            ) {
                Text("Clear order")
            }
            Text(
                text = "Total price:${vm.getOrderPrice()} RON",
                modifier = mod
            )
        }
    }
}