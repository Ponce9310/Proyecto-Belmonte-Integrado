package com.example.myapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapp.data.entity.SolicitudTraslado
import com.example.myapp.data.repository.SolicitudTrasladoRepository
import kotlinx.coroutines.flow.Flow

class SolicitudTrasladoViewModel(
    private val repository: SolicitudTrasladoRepository
) : ViewModel() {

    val solicitudes: Flow<List<SolicitudTraslado>> =
        repository.obtenerTodas()

    val conductores: Flow<List<String>> =
        repository.obtenerConductores()

    val mensaje: Flow<String?> =
        repository.obtenerMensaje()

    fun mensajeMostrado() {
        repository.mensajeMostrado()
    }

    // Vuelve a pedir los traslados al backend.
    suspend fun actualizar() {
        repository.actualizar()
    }

    suspend fun cargarConductores() {
        repository.cargarConductores()
    }

    // Se usa al cerrar sesión para no mostrar datos del usuario anterior.
    fun limpiar() {
        repository.limpiar()
    }

    suspend fun guardarSolicitud(solicitud: SolicitudTraslado) {
        repository.insertar(solicitud)
    }

    suspend fun asignarConductor(
        solicitudId: Int,
        conductor: String
    ) {
        repository.asignarConductor(
            solicitudId,
            conductor
        )
    }

    suspend fun actualizarEstado(
        solicitudId: Int,
        nuevoEstado: String
    ) {
        repository.actualizarEstado(
            solicitudId,
            nuevoEstado
        )
    }

    // Pasajero o administrador: cambia la fecha y la hora.
    suspend fun cambiarHorario(
        solicitudId: Int,
        fecha: String,
        hora: String
    ) {
        repository.cambiarHorario(
            solicitudId,
            fecha,
            hora
        )
    }

    // Administrador: edita o elimina una solicitud.
    suspend fun editarSolicitud(solicitud: SolicitudTraslado) {
        repository.editar(solicitud)
    }

    suspend fun eliminarSolicitud(solicitudId: Int) {
        repository.eliminar(solicitudId)
    }
}
