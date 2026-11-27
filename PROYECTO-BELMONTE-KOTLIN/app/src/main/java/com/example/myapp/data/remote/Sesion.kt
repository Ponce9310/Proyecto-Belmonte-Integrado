package com.example.myapp.data.remote

import android.content.Context

// Guarda el token de la sesión (también en el celular, para no perderlo si Android cierra la app).
object Sesion {
    private var preferencias: android.content.SharedPreferences? = null

    var token: String? = null
        private set

    fun iniciar(context: Context) {
        preferencias = context.applicationContext
            .getSharedPreferences("sesion_belmonte", Context.MODE_PRIVATE)
        token = preferencias?.getString("token", null)
    }

    fun guardar(nuevoToken: String) {
        token = nuevoToken
        preferencias?.edit()?.putString("token", nuevoToken)?.apply()
    }

    fun cerrar() {
        token = null
        preferencias?.edit()?.remove("token")?.apply()
    }
}
