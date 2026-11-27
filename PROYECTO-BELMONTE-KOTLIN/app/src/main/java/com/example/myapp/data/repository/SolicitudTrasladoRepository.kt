package com.example.myapp.data.repository

import com.example.myapp.data.entity.SolicitudTraslado
import com.example.myapp.data.remote.ApiService
import com.example.myapp.data.remote.AsignarConductorRequest
import com.example.myapp.data.remote.CambiarEstadoRequest
import com.example.myapp.data.remote.CambiarHorarioRequest
import com.example.myapp.data.remote.textoDeError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Los datos vienen del backend (MySQL). Las pantallas observan un Flow.
class SolicitudTrasladoRepository(
    private val api: ApiService
) {

    private val solicitudes = MutableStateFlow<List<SolicitudTraslado>>(emptyList())
    private val conductores = MutableStateFlow<List<String>>(emptyList())

    // Mensaje para mostrar al usuario (null = no hay nada que mostrar)
    private val mensaje = MutableStateFlow<String?>(null)

    fun obtenerTodas(): Flow<List<SolicitudTraslado>> = solicitudes

    fun obtenerConductores(): Flow<List<String>> = conductores

    fun obtenerMensaje(): Flow<String?> = mensaje

    fun mensajeMostrado() {
        mensaje.value = null
    }

    // Si falla la red se conserva la última lista que se tenía.
    suspend fun actualizar() {
        try {
            solicitudes.value = api.listarTraslados()
        } catch (e: Exception) {
            // sin conexión o sesión vencida: no se hace nada
        }
    }

    suspend fun cargarConductores() {
        try {
            conductores.value = api.listarConductores()
                .mapNotNull { it.correo }
                .filter { it.isNotBlank() }
        } catch (e: Exception) {
            // se mantiene la lista anterior
        }
    }

    // Si falla, la excepción llega a la pantalla (AppNavigation muestra el error).
    suspend fun insertar(solicitud: SolicitudTraslado) {
        api.crearTraslado(solicitud)
        actualizar()
    }

    suspend fun asignarConductor(
        solicitudId: Int,
        conductor: String
    ) {
        try {
            api.asignarConductor(solicitudId, AsignarConductorRequest(conductor))
        } catch (e: Exception) {
            mensaje.value = textoDeError(e, "No se pudo asignar el conductor")
        }
        actualizar()
    }

    suspend fun actualizarEstado(
        solicitudId: Int,
        nuevoEstado: String
    ) {
        try {
            api.cambiarEstado(solicitudId, CambiarEstadoRequest(nuevoEstado))
        } catch (e: Exception) {
            mensaje.value = textoDeError(e, "No se pudo cambiar el estado")
        }
        actualizar()
    }

    // Pasajero (o administrador): cambia la fecha y la hora.
    suspend fun cambiarHorario(
        solicitudId: Int,
        fecha: String,
        hora: String
    ) {
        try {
            api.cambiarHorario(solicitudId, CambiarHorarioRequest(fecha, hora))
            mensaje.value = "Fecha y hora actualizadas"
        } catch (e: Exception) {
            mensaje.value = textoDeError(e, "No se pudo cambiar la fecha y la hora")
        }
        actualizar()
    }

    // Administrador: edita los datos de una solicitud.
    suspend fun editar(solicitud: SolicitudTraslado) {
        try {
            api.editarTraslado(solicitud.id, solicitud)
            mensaje.value = "Solicitud actualizada"
        } catch (e: Exception) {
            mensaje.value = textoDeError(e, "No se pudo actualizar la solicitud")
        }
        actualizar()
    }

    // Administrador: elimina una solicitud.
    suspend fun eliminar(solicitudId: Int) {
        try {
            api.eliminarTraslado(solicitudId)
            mensaje.value = "Solicitud eliminada"
        } catch (e: Exception) {
            mensaje.value = textoDeError(e, "No se pudo eliminar la solicitud")
        }
        actualizar()
    }

    fun limpiar() {
        solicitudes.value = emptyList()
        conductores.value = emptyList()
        mensaje.value = null
    }
}
