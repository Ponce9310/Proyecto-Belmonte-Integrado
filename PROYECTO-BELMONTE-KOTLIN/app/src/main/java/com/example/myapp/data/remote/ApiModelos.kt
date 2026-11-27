package com.example.myapp.data.remote

data class LoginRequest(
    val correo: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class AsignarConductorRequest(val conductor: String)

data class CambiarEstadoRequest(val estado: String)

data class ConductorApi(
    val id: Long,
    val nombre: String,
    val apellido: String?,
    val correo: String?
)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val password: String
)

data class UsuarioApi(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class CrearUsuarioRequest(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val password: String,
    val rol: String
)

data class ActualizarUsuarioRequest(
    val nombre: String,
    val correo: String
)

data class CambiarHorarioRequest(
    val fecha: String,
    val hora: String
)


// Respuestas de los módulos de historial y reportes del backend.
data class HistorialApi(
    val id: Long,
    val origen: String,
    val destino: String,
    val fecha: String,
    val hora: String,
    val numeroVuelo: String?,
    val estado: String,
    val conductorAsignado: String?
)

data class ReporteResumenApi(
    val totalTraslados: Long,
    val pendientes: Long,
    val enCurso: Long,
    val finalizados: Long,
    val sinConductorAsignado: Long
)


// Modelo de ubicaciones registradas en el backend.
data class UbicacionApi(
    val id: Long,
    val direccion: String,
    val latitud: Double?,
    val longitud: Double?,
    val referencia: String?
)

data class UbicacionRequest(
    val direccion: String,
    val latitud: Double?,
    val longitud: Double?,
    val referencia: String?
)
