package com.example.myapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.remote.ReporteResumenApi
import com.example.myapp.data.remote.textoDeError
import com.example.myapp.data.repository.ReporteRepository
import kotlinx.coroutines.launch

class ReportesViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    var resumen by mutableStateOf<ReporteResumenApi?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    // Pide el resumen de reportes al backend.
    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                resumen = repository.obtenerResumen()
            } catch (e: Exception) {
                error = textoDeError(e, "No se pudieron cargar los reportes")
            }
            cargando = false
        }
    }
}
