package com.example.comenzi.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.comenzi.repository.AppContainer
import com.example.comenzi.views.LoginStatus
import com.example.comenzi.views.LoginViewModel

@Composable
fun LoginScreen(
    onLoggedIn:()-> Unit,
    vm: LoginViewModel = viewModel { LoginViewModel(AppContainer.authRepository) }
){
    val state by vm.state.collectAsState()
    val status = state.status
    LaunchedEffect(status) {
        if(status == LoginStatus.LoggedIn){
            vm.onLoginHandled()
            onLoggedIn()
        }
    }
    Column(
        modifier = Modifier.fillMaxSize()
                           .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        var passwordVisible by remember { mutableStateOf(false) }
        OutlinedTextField(
            value=state.username,
            singleLine = true,
            onValueChange = vm::onUsernameChange,
            label = { Text("Username") }
        )
        OutlinedTextField(
            value=state.password,
            onValueChange = vm::onPasswordChange,
            singleLine = true,
            label = { Text("Password") },
            visualTransformation = if(passwordVisible)VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                val image = if(passwordVisible) Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Hide password" else "Show password"
                IconButton(onClick = {passwordVisible = !passwordVisible}){
                    Icon(imageVector  = image, description)
                }
            }
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick=vm::submit,enabled=state.canSubmit) {
                if(status == LoginStatus.Loading)
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Login")
            }
            Button(onClick = {}, enabled = status != LoginStatus.Loading) {
                Text("Sign up")
            }
        }
        if(status is LoginStatus.Error)
            Text(status.message,color=MaterialTheme.colorScheme.error)
    }
}