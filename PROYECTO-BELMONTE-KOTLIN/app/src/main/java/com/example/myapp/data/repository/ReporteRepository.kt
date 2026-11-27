package com.example.myapp.data.repository

import com.example.myapp.data.remote.ApiService
import com.example.myapp.data.remote.HistorialApi
import com.example.myapp.data.remote.ReporteResumenApi
import com.example.myapp.data.remote.RetrofitClient

// Consultas de solo lectura: historial de traslados finalizados y resumen de reportes.
class ReporteRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun listarHistorial(): List<HistorialApi> {
        return api.listarHistorial()
    }

    suspend fun obtenerResumen(): ReporteResumenApi {
        return api.obtenerResumenReportes()
    }
}
