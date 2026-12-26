package com.example.comenzi.service

import android.util.Base64
import org.json.JSONObject

// un JWT arata asa: header.payload.semnatura
// true doar daca stim sigur ca a expirat; daca nu putem citi exp, nu stergem contul
fun isExpired(jwt: String): Boolean {
    return try {
        val payload = jwt.split(".")[1]
        val json = String(Base64.decode(payload, Base64.URL_SAFE), Charsets.UTF_8)
        val exp = JSONObject(json).getLong("exp")       // in secunde
        exp <= System.currentTimeMillis() / 1000        // milisecunde -> secunde
    } catch (e: Exception) {
        false
    }
}
