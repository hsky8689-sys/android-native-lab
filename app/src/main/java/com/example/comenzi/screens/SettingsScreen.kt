package com.example.comenzi.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.comenzi.views.SettingsPageStatus
import com.example.comenzi.views.UserSettingsViewModel

@Composable
fun SettingsScreen(
    vm:UserSettingsViewModel
){
    val state by vm.state.collectAsState()
    val status = state.status
    /*
    val askPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> /* true = a acceptat */ }

// când userul pornește switch-ul:
    if (Build.VERSION.SDK_INT >= 33)
        askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)*/
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 150.dp, bottom = 100.dp)
            .zIndex(10f)
            .background(color = Color(red = 0, green = 0, blue = 100)),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        val rowModifier = Modifier.fillMaxWidth()
                                  .background(color = Color.Blue)
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = state.settings.alwaysRemember,
                onCheckedChange = vm::onAlwaysRemember
            )
            Text("Always remember my login data")
        }
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = state.settings.notifications,
                onCheckedChange = vm::onNotifications
            )
            Text("Enable notifications within our app")
        }
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = state.settings.deleteExpired,
                onCheckedChange = vm::onDeleteExpired
            )
            Text("Delete saved accounts whose tokens are expired")
        }
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = state.settings.keepEditedChanges,
                onCheckedChange = vm::onKeepEditedChanges
            )
            Text("Keep field changes in edit pages")
        }
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = state.settings.showConnection,
                onCheckedChange = vm::onShowConnection
            )
            Text("Display connection status")
        }
        Button(
            enabled = true,
            onClick = vm::commitChanges
        ) {
            if(status == SettingsPageStatus.Loading)
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text("Commit changes")
        }
        if(status != SettingsPageStatus.Loading && status != SettingsPageStatus.Idle){
            if(status is SettingsPageStatus.Error)
                Text(status.message)
            if(status == SettingsPageStatus.CommittedChange)
                Text("Changes successfully saved")
        }
    }
}