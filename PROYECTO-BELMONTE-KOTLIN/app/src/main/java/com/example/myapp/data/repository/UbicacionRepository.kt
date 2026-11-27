package com.example.myapp.data.repository

import com.example.myapp.data.remote.ApiService
import com.example.myapp.data.remote.RetrofitClient
import com.example.myapp.data.remote.UbicacionApi
import com.example.myapp.data.remote.UbicacionRequest
import com.example.myapp.data.remote.textoDeError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Ubicaciones frecuentes. Las funciones devuelven null si salió bien o el texto del error si falló.
class UbicacionRepository(
    private val api: ApiService = RetrofitClient.api
) {

    private val ubicaciones = MutableStateFlow<List<UbicacionApi>>(emptyList())

    fun obtenerTodas(): Flow<List<UbicacionApi>> = ubicaciones

    suspend fun actualizar(): String? {
        return try {
            ubicaciones.value = api.listarUbicaciones()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudieron cargar las ubicaciones")
        }
    }

    suspend fun crear(
        direccion: String,
        latitud: Double?,
        longitud: Double?,
        referencia: String?
    ): String? {
        return try {
            api.crearUbicacion(UbicacionRequest(direccion, latitud, longitud, referencia))
            actualizar()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudo registrar la ubicación")
        }
    }

    suspend fun editar(
        id: Long,
        direccion: String,
        latitud: Double?,
        longitud: Double?,
        referencia: String?
    ): String? {
        return try {
            api.actualizarUbicacion(id, UbicacionRequest(direccion, latitud, longitud, referencia))
            actualizar()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudo actualizar la ubicación")
        }
    }

    suspend fun eliminar(id: Long): String? {
        return try {
            api.eliminarUbicacion(id)
            actualizar()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudo eliminar la ubicación")
        }
    }
}
