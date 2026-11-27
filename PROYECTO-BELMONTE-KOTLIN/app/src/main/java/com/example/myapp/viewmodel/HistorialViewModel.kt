package com.example.myapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.remote.HistorialApi
import com.example.myapp.data.remote.textoDeError
import com.example.myapp.data.repository.ReporteRepository
import kotlinx.coroutines.launch

class HistorialViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    var registros by mutableStateOf<List<HistorialApi>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    // Pide el historial al backend.
    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                registros = repository.listarHistorial()
            } catch (e: Exception) {
                error = textoDeError(e, "No se pudo cargar el historial")
            }
            cargando = false
        }
    }
}
