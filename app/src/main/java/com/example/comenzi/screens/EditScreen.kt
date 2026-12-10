package com.example.comenzi.screens

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.views.EditProductViewModel
import com.example.comenzi.views.EditRestauranViewModel
import com.example.comenzi.views.EditStatus
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

const val BASE_URL = "http://192.168.100.4:8080/"
//TODO IMAGE
fun imageUrl(path: String?): String? = when {
    path.isNullOrBlank() -> null
    path.startsWith("http") -> path
    else -> BASE_URL + path.removePrefix("/")
}
@Composable
fun LocationPicker(
    initial: LocationDTO?,
    onPick: (LocationDTO) -> Unit,
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    val currentOnPick by rememberUpdatedState(onPick)

    val start = GeoPoint(initial?.latitude ?: 6.7,initial?.longitude ?:7.6)

    val mapView = remember {
        Configuration.getInstance().userAgentValue = "ComenziLab/1.0"
        MapView(context).apply{
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.0)
            controller.setCenter(start)
        }
    }
    val marker = remember {
        Marker(mapView).apply {
            position = start
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
    }

    DisposableEffect(Unit) {
        mapView.overlays.add(marker)
        mapView.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                marker.position = p
                mapView.invalidate()
                currentOnPick(LocationDTO(p.latitude, p.longitude))
                return true
            }

            override fun longPressHelper(p: GeoPoint) = false
        }))
        mapView.onResume()
        onDispose { mapView.onPause(); mapView.onDetach() }
    }
    AndroidView(factory = { mapView }, modifier = modifier.fillMaxWidth().height(300.dp))
}
@Composable
fun RestaurantEditScreen(
    restaurant: RestaurantDTO,
    vm: EditRestauranViewModel = viewModel { EditRestauranViewModel(restaurant, AppContainer.restaurantsRepository) }
){
    val state by vm.state.collectAsState()
    val restaurant = vm.convertToRestaurant()
    val status = state.status
    Column(
        modifier = Modifier.fillMaxSize()
                           .verticalScroll(rememberScrollState())
                           .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ){
        OutlinedTextField(
            value = restaurant.name,
            singleLine = true,
            onValueChange = vm::onNameChange,
            label = { Text("Name:") }
        )
        OutlinedTextField(
            value = state.adress,
            singleLine = true,
            onValueChange = vm::onAdressChange,
            label = { Text("Adress:") }
        )
        AsyncImage(
            model = imageUrl(state.image),
            contentDescription = state.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
        )
        LocationPicker(
            initial = state.location,
            onPick = vm::onLocationChange,
            modifier = Modifier.focusGroup()
        )
        state.products.forEach {
            p -> key(p.id)
            {
                EditProductScreen(p)
            }
        }

        Button(onClick=vm::submit,
               enabled=vm.canSubmit()
            ){
            if(status == EditStatus.Loading)
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Text("Edit restaurant")
        }
    }
    if(status is EditStatus.Error)
        Text(status.message,color= MaterialTheme.colorScheme.error)
    if(status is EditStatus.Edited)
        Text("Restaurant succesfully edited",color= MaterialTheme.colorScheme.error)
}

@Composable
fun EditProductScreen(
    product: ProductDTO,
    vm: EditProductViewModel = viewModel(key = "product-${product.id}")
    {
        EditProductViewModel(product=product)
    }
){
    val state by vm.state.collectAsState()
    val status = state.status
    Row(
        modifier = Modifier
                        .height(35.dp)
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model=imageUrl(state.image),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                        .height(15.dp)
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .clip(CircleShape)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                singleLine = true,
                onValueChange = vm::onNameChanged,
                label = { Text("Name:") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.priceText,
                singleLine = true,
                onValueChange = vm::onPriceChanged,
                label = { Text("Price:") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = vm::submit, enabled = vm.canSubmit())
            {
                if(status == EditStatus.Loading)
                    CircularProgressIndicator(
                        Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                else Text("Edit")
            }
            // sub buton, nu in el
            when (status) {
                is EditStatus.Error -> Text(status.message, color = MaterialTheme.colorScheme.error)
                EditStatus.Edited -> Text("Salvat", color = MaterialTheme.colorScheme.primary)
                else -> {}
            }
        }
    }
}