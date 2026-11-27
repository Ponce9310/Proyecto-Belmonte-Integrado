package com.example.myapp.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.remote.RegistroRequest
import com.example.myapp.data.remote.RetrofitClient
import com.example.myapp.data.remote.textoDeError
import kotlinx.coroutines.launch

class RegistroViewModel : ViewModel() {
    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var pass by mutableStateOf("")
    var mensajeError by mutableStateOf("")
    var cargando by mutableStateOf(false)

    fun cambiarNombre(valor: String) { nombre = valor; mensajeError = "" }
    fun cambiarCorreo(valor: String) { correo = valor.trim(); mensajeError = "" }
    fun cambiarPass(valor: String) { pass = valor; mensajeError = "" }

    // Crea la cuenta de pasajero en el backend. Si sale bien llama a onExito.
    fun registrar(onExito: () -> Unit) {
        if (nombre.isBlank() || correo.isBlank() || pass.isBlank()) {
            mensajeError = "Completa todos los campos"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            mensajeError = "El correo no es válido"
            return
        }
        if (pass.length < 8) {
            mensajeError = "La contraseña debe tener al menos 8 caracteres"
            return
        }

        viewModelScope.launch {
            cargando = true
            try {
                RetrofitClient.api.registrar(
                    RegistroRequest(nombre.trim(), correo.lowercase(), pass)
                )
                onExito()
            } catch (e: Exception) {
                mensajeError = textoDeError(e, "No se pudo crear la cuenta")
            }
            cargando = false
        }
    }
}
