package com.example.comenzi.screens

import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.comenzi.views.SearchPageView

@Composable
fun SearchPageScreen(
    vm: SearchPageView
){
    //un scrollable page care de fiecare data cand ajunge la fund
    //sa verifice in view daca e ultima ? da -> incarca urmatoarea pagina din backend
    // nu? atunci lasa asa UI-ul si nu fa niciun apel
    // ca structura lista de rows care sa contina: imaginea restaurantului,numele (daca apasa pe el utilizatorul deschide edit page)
    Column(
        modifier = Modifier
                    .size(100.dp)
                    .verticalScroll(rememberScrollState())
    ) {
        repeat(10){
            Text("restaurant $it",modifier= Modifier.padding(3.dp))
        }
    }
}
