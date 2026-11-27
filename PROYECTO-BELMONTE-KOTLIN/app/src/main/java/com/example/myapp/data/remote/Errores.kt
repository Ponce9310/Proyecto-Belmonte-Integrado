package com.example.myapp.data.remote

import com.google.gson.JsonParser
import retrofit2.HttpException

// Devuelve el mensaje que manda el backend ({"error": "..."}).
// Si el backend no manda mensaje usa el texto de respaldo; si no hay conexión avisa de eso.
fun textoDeError(e: Exception, respaldo: String): String {
    if (e is HttpException) {
        return try {
            val cuerpo = e.response()?.errorBody()?.string().orEmpty()
            JsonParser.parseString(cuerpo).asJsonObject.get("error").asString
        } catch (_: Exception) {
            respaldo
        }
    }
    return "No se pudo conectar con el servidor"
}
