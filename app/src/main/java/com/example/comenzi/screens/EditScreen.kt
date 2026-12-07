package com.example.comenzi.screens

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.views.EditRestauranViewModel
import com.example.comenzi.views.EditStatus
import com.example.comenzi.views.canSubmit
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

const val BASE_URL = "http://10.0.2.2:8080/"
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
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ){
        OutlinedTextField(
            value = restaurant.name,
            singleLine = true,
            onValueChange = vm::onNameChange,
            label = { Text("Name:") }
        )
        OutlinedTextField(
            value = restaurant.adress,
            singleLine = true,
            onValueChange = vm::onAdressChange,
            label = { Text("Adress:") }
        )
        AsyncImage(
            model = imageUrl(restaurant.image),
            contentDescription = restaurant.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
        )
        LocationPicker(
            initial = restaurant.location,
            onPick = vm::onLocationChange,
            modifier = Modifier.focusGroup()
        )
        /*
        restaurant.products.map { p->
            EditProductScreen(p)
        }*/
        Button(onClick=vm::submit,
               enabled=true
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
    product: ProductDTO
){
    //TODO
    Text(product.name)
}