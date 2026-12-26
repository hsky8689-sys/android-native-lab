package com.example.comenzi.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.comenzi.MainActivity
import com.example.comenzi.repository.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.first

const val CHANNEL_ID = "comenzi"

fun createChannel(context: Context) {
    val channel = NotificationChannelCompat
        .Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
        .setName("Comenzi").build()
    NotificationManagerCompat.from(context)
        .createNotificationChannel(channel)
}
enum class NotificationIcon(val id:Int){
    INFO(android.R.drawable.ic_dialog_info),
    SUCCESS(android.R.drawable.stat_sys_upload),
    ERROR(android.R.drawable.stat_notify_error)
}
@SuppressLint("MissingPermission")
fun showNotification(context: Context,
                     id:Int,
                     title:String,
                     text:String,
                     icon: NotificationIcon= NotificationIcon.INFO){
    val manager = NotificationManagerCompat.from(context)
    if(!manager.areNotificationsEnabled())return
    val openApp = PendingIntent.getActivity(
        context,0, Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE
    )
    manager.notify(id,
        NotificationCompat.Builder(context,CHANNEL_ID)
        .setSmallIcon(icon.id)
        .setContentText(text)
        .setContentTitle(title)
        .setContentIntent(openApp)
        .setAutoCancel(true)
        .build()
    )
}

class Notifier(private val context: Context, private val prefs: UserPreferencesRepository) {
    suspend fun show(id: Int, title: String, text: String,icon: NotificationIcon= NotificationIcon.INFO) {
        if (prefs.getNotifications().first())
            showNotification(context, id, title, text,icon)
    }
}