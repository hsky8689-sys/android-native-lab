package com.example.comenzi.screens

import android.hardware.camera2.params.ColorSpaceProfiles
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.ShakeDetector
import com.example.comenzi.views.PlaceOrdersViewModel
import com.example.comenzi.views.SearchMode
import com.example.comenzi.views.SearchPageView

@Composable
fun SearchPageScreen(
    userId: Long?,
    onEditPageAccessed: (Long?)->Unit,
    onToggleLocation: () -> Unit,
    vm: SearchPageView,
    orderVm: PlaceOrdersViewModel
){
    LaunchedEffect(Unit) {
        vm.triggerQuery()
    }
    val searchState by vm.state.collectAsState()
    val scroll = rememberScrollState()
    ShakeDetector { vm.refresh() }
    val nearEnd by remember {
        derivedStateOf {
            scroll.value >= scroll.maxValue - 400
        }
    }
    LaunchedEffect(nearEnd) {
        if(nearEnd) vm.triggerQuery()
    }
    val items = searchState.response
    Column(Modifier.fillMaxSize()) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchModeMenu(searchState.queryType,vm::changeMode,onToggleLocation)
        OutlinedTextField(
            value = searchState.textQuery,
            singleLine = true,
            enabled = searchState.queryType != SearchMode.LOCATION &&
                      searchState.queryType != SearchMode.USER_RESTAURANTS,
            onValueChange = vm::changeQueryText,
            label = { Text("Search:") },
            modifier = Modifier.weight(1f)
        )
        Button(
            enabled = true,
            onClick = vm::search,
            shape = CircleShape
        ) {
            Text("Search")
        }
    }
    AnimatedVisibility(
        visible = items.restaurants.isNotEmpty(),
        enter = slideInVertically(tween(450))
        { minOf(it,400) }+ fadeIn(tween(300)),
        exit = ExitTransition.None
    ){
    Column(
        modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .wrapContentSize(Alignment.TopCenter)
                    .verticalScroll(scroll)
                    .padding(1.dp)
                    .background(color = Color.White)
    ) {
        for (it in items.restaurants) {
            Row(
                Modifier.fillMaxWidth()
                    .padding(2.dp)
                    .background(
                        color = Color(
                            red = 0F,
                            blue = 100F,
                            green = 0F,
                            alpha = 0.5f,
                            colorSpace = ColorSpaces.Srgb
                        ),
                        shape = RectangleShape
                    )
            ) {
                Column(
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        it.name, modifier = Modifier
                            .padding(3.dp)
                            .height(100.dp)
                            .fillMaxHeight(1f),
                        style = itemTextStyle
                    )
                    AsyncImage(
                        model = imageUrl(it.image),
                        contentDescription = it.name,
                        modifier = Modifier.wrapContentSize(Alignment.TopCenter)
                            .size(200.dp)
                            .fillMaxHeight(),
                        alignment = Alignment.TopCenter,
                        contentScale = ContentScale.Crop,
                    )
                }
                if (it.ownerId == userId) {
                    Button(
                        onClick = { onEditPageAccessed(it.id) },
                        shape = ButtonDefaults.shape,
                        enabled = true,
                        contentPadding = PaddingValues(2.dp),
                        modifier = Modifier.wrapContentSize(Alignment.BottomEnd)
                    ) {
                        Text(
                            "Modify restaurant", Modifier.padding(24.dp)
                        )
                    }
                }
            }
            Column(

            ) {
                for (product in it.products)
                    ProductDisplayWindow(product, orderVm,true)
                }
            }
          }
        }
    }
}
// acelasi font pentru numele restaurantului si pentru produse
private val itemTextStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontFamily = FontFamily.Monospace,
    fontSize = TextUnit(value = 3.5f, type = TextUnitType.Em)
)
@Composable
fun ProductDisplayWindow(
    product: ProductDTO,
    orderVm: PlaceOrdersViewModel?=null,
    add: Boolean = false
){
    Row(
        modifier = Modifier.padding(10.dp)
            .fillMaxWidth(1f)
            .background(
                color = Color.Yellow,
                shape = CircleShape
            )
            .clip(RoundedCornerShape(25.dp))
    ) {
        AsyncImage(
            model = imageUrl(product.image),
            contentDescription = product.name,
            modifier = Modifier.wrapContentSize(Alignment.CenterStart)
                .size(100.dp)
                .fillMaxHeight(),
            alignment = Alignment.CenterStart,
            contentScale = ContentScale.FillBounds,
        )
        Row(
            modifier = Modifier.wrapContentSize(Alignment.Center),
            horizontalArrangement = Arrangement.Center
            //horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val mod = Modifier
                .wrapContentSize(Alignment.TopCenter)
                .padding(3.dp)
                .height(30.dp)
                .fillMaxWidth()
                .fillMaxHeight(1f)
            Column (
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    product.name,
                    modifier = mod.padding(end=50.dp),
                    style = itemTextStyle.copy(textAlign = TextAlign.End)
                )
                Text(
                    "${product.price} RON",
                    modifier = mod.padding(end=50.dp),
                    style = itemTextStyle.copy(textAlign = TextAlign.End)
                )
                if(add) {
                    IconButton(
                        onClick = { orderVm?.addProduct(product) },
                        enabled = true,
                    ) {
                        Text("+")
                    }
                }
            }
        }
    }
}
@Composable
fun SearchModeMenu(selected: SearchMode,
                   onSelect:(SearchMode)->Unit,
                   onToggleLocation: () -> Unit){
    var open by remember { mutableStateOf(false) }
    Box{
        OutlinedButton(onClick = { open = true}) {
            Text("${selected.label} ▾")
            DropdownMenu(expanded = open, onDismissRequest = {open = false}){
                SearchMode.entries.forEach {
                    mode ->
                    DropdownMenuItem(
                        text = { Text(mode.label) },
                        onClick = {
                            if(mode == SearchMode.LOCATION)
                                onToggleLocation()
                            onSelect(mode);
                            open=false
                        }
                    )
                }
            }
        }
    }
}