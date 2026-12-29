package com.example.comenzi.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

@Composable
fun ShakeDetector(onShake:()->Unit){
    val context = LocalContext.current
    val currentOnShake by rememberUpdatedState(onShake)
    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShake:Long = 0L
        val listener = object : SensorEventListener{
            override fun onSensorChanged(event: SensorEvent?){
                val (x,y,z) = event!!.values
                val g = sqrt(x*x+y*y+z*z)/ SensorManager.GRAVITY_EARTH
                val now = SystemClock.elapsedRealtime()
                if(g > 2.5f && now - lastShake > 1000){
                    lastShake = now
                    currentOnShake()
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            }
        }
        if(sensor!=null)
            manager.registerListener(listener,sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            manager.unregisterListener(listener)
        }
    }
}