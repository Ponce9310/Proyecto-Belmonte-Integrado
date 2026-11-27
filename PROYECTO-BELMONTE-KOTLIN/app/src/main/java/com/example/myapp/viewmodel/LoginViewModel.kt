package com.example.myapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.remote.LoginRequest
import com.example.myapp.data.remote.RetrofitClient
import com.example.myapp.data.remote.Sesion
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel : ViewModel() {
    var mail by mutableStateOf("")
    var pass by mutableStateOf("")
    var mensajeError by mutableStateOf("")
    var nombreUsuario by mutableStateOf("")
    var rolUsuario by mutableStateOf("")
    var cargando by mutableStateOf(false)

    fun cambiaMail(nuevoMail: String) { mail = nuevoMail.trim(); mensajeError = "" }
    fun cambiarPass(nuevaPass: String) { pass = nuevaPass; mensajeError = "" }

    // El login se valida en el backend. Si es correcto se guarda el token y se llama a onExito.
    fun iniciarSesion(onExito: () -> Unit) {
        if (mail.isBlank() || pass.isBlank()) {
            mensajeError = "Ingresa el correo y la contraseña"
            return
        }

        viewModelScope.launch {
            cargando = true
            try {
                val respuesta = RetrofitClient.api.login(
                    LoginRequest(mail.trim().lowercase(), pass)
                )
                Sesion.guardar(respuesta.token)
                nombreUsuario = respuesta.correo
                rolUsuario = when (respuesta.rol) {
                    "ADMINISTRADOR" -> "Administrador"
                    "CONDUCTOR" -> "Conductor"
                    else -> "Pasajero"
                }
                mensajeError = ""
                onExito()
            } catch (e: HttpException) {
                mensajeError = if (e.code() == 401) {
                    "Correo o contraseña incorrectos"
                } else {
                    "Error del servidor (${e.code()})"
                }
            } catch (e: Exception) {
                mensajeError = "No se pudo conectar con el servidor"
            }
            cargando = false
        }
    }
}
