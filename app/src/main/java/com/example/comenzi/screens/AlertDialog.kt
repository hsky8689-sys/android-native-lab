package com.example.comenzi.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.example.comenzi.service.LocationDTO
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.views.SearchPageView
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun CustomAlertDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector,
) {
    AlertDialog(
        icon = {
            Icon(painter = rememberVectorPainter(icon),
                contentDescription = "Example Icon")
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Dismiss")
            }
        }
    )
}
@Composable
fun OrderDataDialog(
    price:Long,
    onDismissRequest: () -> Unit,
    products:List<ProductDTO>
){
    val scroll = rememberScrollState()
    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopCenter)
                    .verticalScroll(scroll)
                    .padding(1.dp)
                    .background(
                        color = Color(red = 0, green = 100, blue = 0)
                    ),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ){
                products.forEach {
                        it->ProductDisplayWindow(it,add=false)
                }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    Text("Total price ${price} RON")
                    TextButton(onClick = { onDismissRequest() }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
@Composable
fun LocationPickerDialog(
    onDismissRequest: () -> Unit,
    vm: SearchPageView
)
{
    Dialog(onDismissRequest = {onDismissRequest()}) {
        val state by vm.state.collectAsState()
        val initial = remember { state.submitted.location }
        val context = LocalContext.current
        val currentOnPick by rememberUpdatedState(vm::setLocation)

        val start = GeoPoint(
            state.submitted.location.latitude,
            state.submitted.location.longitude
        )
        Column(

        ) {
        val mapView = remember {
            Configuration.getInstance().userAgentValue = "ComenziLab/1.0"
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                setHorizontalMapRepetitionEnabled(false)
                setVerticalMapRepetitionEnabled(false)
                setScrollableAreaLimitLatitude(
                    MapView.getTileSystem().maxLatitude,
                    MapView.getTileSystem().minLatitude,
                    0
                )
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

        LaunchedEffect(state.submitted.location) {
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
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .clipToBounds()
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                               .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
            TextButton(onClick = { onDismissRequest() }) {
                Text("Cancel")
            }
            TextButton(onClick = { vm.setLocation(initial);onDismissRequest() }) {
                Text("Confirm")
            }
        }
    }
    }
}