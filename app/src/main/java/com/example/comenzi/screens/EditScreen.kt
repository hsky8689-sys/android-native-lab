package com.example.comenzi.screens

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.net.Uri
import coil3.compose.AsyncImage
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.NotificationIcon
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.RestaurantDTO
import com.example.comenzi.service.SERVER_URL
import com.example.comenzi.service.showNotification
import com.example.comenzi.views.EditProductViewModel
import com.example.comenzi.views.EditRestaurantViewModel
import com.example.comenzi.views.EditStatus
import kotlinx.coroutines.flow.SharedFlow
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

fun imageUrl(path: String?): String? = when {
    path.isNullOrBlank() -> null
    path.startsWith("http") -> path
    else -> SERVER_URL + path.removePrefix("/")
}
@Composable
fun LocationPicker(
    modifier: Modifier = Modifier,
    vm: EditRestaurantViewModel
){
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val currentOnPick by rememberUpdatedState(vm::onLocationChange)

    val start = GeoPoint(state.location.latitude,
                        state.location.longitude)

    val mapView = remember {
        Configuration.getInstance().userAgentValue = "ComenziLab/1.0"
        MapView(context).apply{
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setHorizontalMapRepetitionEnabled(false)
            setVerticalMapRepetitionEnabled(false)
            setScrollableAreaLimitLatitude(MapView.getTileSystem().maxLatitude, MapView.getTileSystem().minLatitude, 0)
            setMinZoomLevel(4.0)
            controller.setZoom(14.0)
            controller.setCenter(start)
            setOnTouchListener { v, _ ->
                v.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
        }
    }
    val marker = remember {
        Marker(mapView).apply {
            position = start
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
    }

    LaunchedEffect(state.location) {
        marker.position = start
        mapView.controller.animateTo(start)
        mapView.invalidate()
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
    AndroidView(
        factory = { mapView },
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clipToBounds()
    )
}
@SuppressLint("ContextCastToActivity")
@Composable
fun RestaurantEditScreen(
    restaurant: RestaurantDTO,
    vm: EditRestaurantViewModel = koinViewModel(key = "restaurant-${restaurant.id}") {
        parametersOf(restaurant)
    }
){
    var photo: Uri? by rememberSaveable { mutableStateOf<Uri?>(null) }
    val activity = LocalContext.current as? Activity
    val state by vm.state.collectAsState()
    val status = state.status
    DisposableEffect(vm) {
        onDispose {
            if(activity?.isChangingConfigurations!=true) {
                vm.onClosed()
            }
        }
    }
    Column(
        modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(1.dp)
                    .background(color = Color(red=0,green=100, blue = 0))
    ){
        Row(
            Modifier.fillMaxWidth()
                    .padding(2.dp)
                    .background(
                        color=Color(
                                red=0F,
                                blue= 100F,
                                green=0F,
                                alpha = 0.5f,
                                colorSpace = ColorSpaces.Srgb
                        ),
                        shape = RectangleShape
                    )
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Top
            ) {
                OutlinedTextField(
                    value = state.name,
                    singleLine = true,
                    onValueChange = vm::onNameChange,
                    label = { Text("Name:") },
                    modifier = Modifier.padding(3.dp).fillMaxWidth(),
                    textStyle = TextStyle(
                        color = Color.White
                    )
                )
                OutlinedTextField(
                    value = state.adress,
                    singleLine = true,
                    onValueChange = vm::onAdressChange,
                    label = { Text("Adress:") },
                    modifier = Modifier.padding(3.dp).fillMaxWidth(),
                    textStyle = TextStyle(
                        color = Color.White
                    )
                )
                AsyncImage(
                    model = photo ?: imageUrl(state.image),
                    contentDescription = state.name,
                    modifier = Modifier.wrapContentSize(Alignment.TopCenter)
                        .size(200.dp)
                        .fillMaxHeight(),
                    alignment = Alignment.TopCenter,
                    contentScale = ContentScale.Crop,
                )
                CameraButton(onPhoto = {photo=it})
                if(status is EditStatus.Error)
                    Text(status.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(3.dp))
                if(status is EditStatus.Edited) {
                    Text(
                        "Restaurant succesfully edited",
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(3.dp)
                    )
                }
            }
            Button(
                onClick = vm::submit,
                shape = ButtonDefaults.shape,
                enabled = vm.canSubmit(),
                contentPadding = PaddingValues(2.dp),
                modifier = Modifier.wrapContentSize(Alignment.BottomEnd),
                colors = ButtonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White,
                    disabledContainerColor = Color.DarkGray,
                    disabledContentColor = Color.White
                )
            ) {
                if(status == EditStatus.Loading)
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else
                    Text("Edit restaurant", Modifier.padding(24.dp))
            }
        }
        LocationPicker(
            modifier = Modifier.padding(2.dp).focusGroup(),
            vm = vm
        )
        Column(

        ) {
            Button(
                onClick = vm::clearChanges,
                shape = ButtonDefaults.shape,
                enabled = true,//enabled = TODO
                modifier = Modifier.wrapContentSize(Alignment.BottomEnd),
                colors = ButtonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White,
                    disabledContainerColor = Color.DarkGray,
                    disabledContentColor = Color.White
                )
            ) {
                if(status == EditStatus.Loading)
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else
                    Text("Clear changes", Modifier.padding(24.dp))
            }
            state.products.forEach {
                p -> key(p.id)
                {
                    EditProductScreen(p, vm.cleared)
                }
            }
        }
    }
}

@SuppressLint("ContextCastToActivity")
@Composable
fun EditProductScreen(
    product: ProductDTO,
    cleared: SharedFlow<List<ProductDTO>>,
    vm: EditProductViewModel = koinViewModel(key = "product-${product.id}")
    {
        parametersOf(product)
    }
){
    val activity = LocalContext.current as? Activity
    DisposableEffect(vm) {
        onDispose {
            if(activity?.isChangingConfigurations!=true)
                vm.onClosed()
        }
    }
    val state by vm.state.collectAsState()
    val status = state.status

    val productTextStyle = TextStyle(
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        textAlign = TextAlign.End
    )

    // restaurantul anunta "clear" -> fiecare produs isi cauta varianta originala si se reseteaza
    LaunchedEffect(vm) {
        cleared.collect { products ->
            val original = products.find { it.id == product.id }
            if (original != null)
                vm.clearChanges(original)
        }
    }

    Row(
        modifier = Modifier.padding(10.dp)
                           .fillMaxWidth(1f)
            .background(
                color = Color.Yellow,
                shape = CircleShape
            )
            .clip(RoundedCornerShape(25.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = state.photo ?: imageUrl(state.image),
            contentDescription = state.name,
            modifier = Modifier.wrapContentSize(Alignment.CenterStart)
                               .size(100.dp)
                               .fillMaxHeight()
                               .clipToBounds(),
            alignment = Alignment.CenterStart,
            contentScale = ContentScale.FillBounds,
        )
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CameraButton(onPhoto = vm::onPhotoTaken)
            OutlinedTextField(
                value = state.name,
                singleLine = true,
                onValueChange = vm::onNameChanged,
                label = { Text("Name:") },
                textStyle = productTextStyle,
                modifier = Modifier.padding(3.dp).fillMaxWidth()
            )
            OutlinedTextField(
                value = state.priceText,
                singleLine = true,
                onValueChange = vm::onPriceChanged,
                label = { Text("Price (RON):") },
                textStyle = productTextStyle,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.padding(3.dp).fillMaxWidth()
            )
            when (status) {
                is EditStatus.Error -> Text(status.message, color = MaterialTheme.colorScheme.error)
                EditStatus.Edited -> Text("Saved", color = Color(0xFF2E7D32))
                else -> {}
            }
            if(status== EditStatus.Edited)
                showNotification(LocalContext.current,3,"Operation succeeded","Product was successfully modified",
                    NotificationIcon.SUCCESS)
        }
        IconButton(
            onClick = vm::submit,
            enabled = vm.canSubmit(),
            modifier = Modifier.wrapContentWidth(Alignment.End)
        ) {
            if(status == EditStatus.Loading)
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else
                Text("Edit")
        }
    }
}