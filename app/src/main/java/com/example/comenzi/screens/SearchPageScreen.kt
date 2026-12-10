package com.example.comenzi.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.views.SearchPageView

@Composable
fun SearchPageScreen(
    onEditPageAccessed: (Long?)->Unit,
    vm: SearchPageView = viewModel { SearchPageView(AppContainer.restaurantsRepository) }
){
    //un scrollable page care de fiecare data cand ajunge la fund
    //sa verifice in view daca e ultima ? da -> incarca urmatoarea pagina din backend
    // nu? atunci lasa asa UI-ul si nu fa niciun apel
    // ca structura lista de rows care sa contina: imaginea restaurantului,numele (daca apasa pe el utilizatorul deschide edit page)
    val state = rememberScrollState()
    val items = remember {
        vm.getRestaurants(true)
    }
    val loadRestaurantById:(Long) -> Unit = { id: Long -> onEditPageAccessed(id) }
    println(items)
    LaunchedEffect(Unit) { state.animateScrollTo(100) }
    Column(
        modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopCenter)
                    .verticalScroll(state)
    ) {
        for(it in items.restaurants){
            Row(
                Modifier.fillMaxSize()
                        .padding(24.dp)
            ) {
                Text(
                    "restaurant ${it.name}", modifier = Modifier
                        .padding(3.dp)
                        .height(100.dp)
                        .fillMaxHeight(1f)
                )
                Button(
                    onClick = { loadRestaurantById(it.id) },
                    shape = ButtonDefaults.shape,
                    enabled = true
                ) {
                    Text("Modify restaurant", Modifier.padding(24.dp))
                }
            }
            Column(

            ) {
                for(product in it.products){
                    Text(
                        "restaurant ${product.name}", modifier = Modifier
                            .padding(3.dp)
                            .height(75.dp)
                            .fillMaxHeight(1f)
                    )
                }
            }
        }
    }
}