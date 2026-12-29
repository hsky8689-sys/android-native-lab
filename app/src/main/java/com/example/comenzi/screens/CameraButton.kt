package com.example.comenzi.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.example.comenzi.service.ShakeDetector
import java.io.File

fun newPhotoUri(context: Context): Uri{
    val dir = File(context.cacheDir,"photos").apply{ mkdirs() }
    val file = File.createTempFile("photo_",".jpg",dir)
    return FileProvider.getUriForFile(context,"${context.packageName}.fileprovider",file)
}
@Composable
fun CameraButton(onPhoto:(Uri)->Unit){
    val context = LocalContext.current
    var pending by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok -> if(ok) pending?.let(onPhoto) }
    Button(onClick = {
        val uri = newPhotoUri(context)
        pending = uri
        camera.launch(uri)
    }
    ) { Text("Upload new photo") }
}