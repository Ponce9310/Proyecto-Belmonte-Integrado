package com.example.myapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapp.data.remote.UbicacionApi
import com.example.myapp.data.repository.UbicacionRepository
import kotlinx.coroutines.flow.Flow

class UbicacionViewModel(
    private val repository: UbicacionRepository = UbicacionRepository()
) : ViewModel() {

    val ubicaciones: Flow<List<UbicacionApi>> =
        repository.obtenerTodas()

    suspend fun actualizar(): String? {
        return repository.actualizar()
    }

    suspend fun crear(
        direccion: String,
        latitud: Double?,
        longitud: Double?,
        referencia: String?
    ): String? {
        return repository.crear(direccion, latitud, longitud, referencia)
    }

    suspend fun editar(
        id: Long,
        direccion: String,
        latitud: Double?,
        longitud: Double?,
        referencia: String?
    ): String? {
        return repository.editar(id, direccion, latitud, longitud, referencia)
    }

    suspend fun eliminar(id: Long): String? {
        return repository.eliminar(id)
    }
}
