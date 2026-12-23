package com.example.comenzi.screens
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.repository.roomdatabase.DatabaseClient
import com.example.comenzi.repository.roomdatabase.User
import com.example.comenzi.views.LoginStatus
import com.example.comenzi.views.LoginViewModel
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList

@SuppressLint("FlowOperatorInvokedInComposition")
@Composable
fun LoginScreen(
    onLoggedIn:()-> Unit,
    vm: LoginViewModel
){
    val state by vm.state.collectAsState()
    val status = state.status

    LaunchedEffect(status) {
        if(status == LoginStatus.LoggedIn){
            vm.onLoginHandled()
            onLoggedIn()
        }
    }

    val context = LocalContext.current
    val db = remember {
        DatabaseClient.getInstance(context)
    }
    vm.setDao(db.userDao())
    val accounts by remember {
        vm.getRememberedAccounts()
    }.collectAsState(initial = emptyList())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(red = 0, green = 60, blue = 100)),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 150.dp, bottom = 100.dp)
                .zIndex(10f)
                .background(color = Color(red = 0, green = 0, blue = 100)),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .height(200.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                var passwordVisible by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = state.username,
                    singleLine = true,
                    onValueChange = vm::onUsernameChange,
                    label = { Text("Username") },
                    textStyle = TextStyle(
                        color = Color.White
                    )
                )
                OutlinedTextField(
                    value = state.password,
                    onValueChange = vm::onPasswordChange,
                    singleLine = true,
                    label = { Text("Password") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility
                        else Icons.Filled.VisibilityOff
                        val description = if (passwordVisible) "Hide password" else "Show password"
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, description)
                        }
                    },
                    textStyle = TextStyle(
                            color = Color.White
                    )
                )
            }
            Text(
                "Welcome to wolt de buget",
                modifier = Modifier.padding(start=15.dp),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Start,
                    fontSize = TextUnit(value = 5f, type = TextUnitType.Em),
                    color = Color.White
                )
            )
            Row(
                modifier = Modifier
                    .height(100.dp)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = vm::submit, enabled = state.canSubmit) {
                    if (status == LoginStatus.Loading)
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Login")
                }
                Button(onClick = {}, enabled = status != LoginStatus.Loading) {
                    Text("Sign up")
                }
            }
            Text("Remember me")
            Checkbox(checked = state.remember, onCheckedChange = vm::onRememberMeStateChanged)
            if (status is LoginStatus.Error)
                Text(status.message, color = MaterialTheme.colorScheme.error)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(10f)
                    .background(color = Color(red = 0, green = 0, blue = 100)),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                accounts.forEach { u->
                    Button(
                        enabled=status!= LoginStatus.Loading,
                        onClick = { vm.selectRememberedUid(u.uid) }
                    ) {
                        Text(u.username, color = Color.Green)
                    }
                }
            }
        }
    }
}