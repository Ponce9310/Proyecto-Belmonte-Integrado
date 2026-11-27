package com.example.myapp.data.remote

import com.example.myapp.data.entity.SolicitudTraslado
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // ---------- Login y registro ----------
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioApi

    // ---------- Traslados ----------
    @GET("api/traslados")
    suspend fun listarTraslados(): List<SolicitudTraslado>

    @POST("api/traslados")
    suspend fun crearTraslado(@Body solicitud: SolicitudTraslado): SolicitudTraslado

    @PUT("api/traslados/{id}")
    suspend fun editarTraslado(
        @Path("id") id: Int,
        @Body solicitud: SolicitudTraslado
    ): SolicitudTraslado

    @DELETE("api/traslados/{id}")
    suspend fun eliminarTraslado(@Path("id") id: Int)

    @PATCH("api/traslados/{id}/horario")
    suspend fun cambiarHorario(
        @Path("id") id: Int,
        @Body datos: CambiarHorarioRequest
    ): SolicitudTraslado

    @PATCH("api/traslados/{id}/asignar")
    suspend fun asignarConductor(
        @Path("id") id: Int,
        @Body datos: AsignarConductorRequest
    ): SolicitudTraslado

    @PATCH("api/traslados/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Int,
        @Body datos: CambiarEstadoRequest
    ): SolicitudTraslado

    // ---------- Historial y reportes ----------
    @GET("api/historial")
    suspend fun listarHistorial(): List<HistorialApi>

    @GET("api/reportes/resumen")
    suspend fun obtenerResumenReportes(): ReporteResumenApi

    // ---------- Ubicaciones ----------
    @GET("api/ubicaciones")
    suspend fun listarUbicaciones(): List<UbicacionApi>

    @POST("api/ubicaciones")
    suspend fun crearUbicacion(@Body datos: UbicacionRequest): UbicacionApi

    @PUT("api/ubicaciones/{id}")
    suspend fun actualizarUbicacion(
        @Path("id") id: Long,
        @Body datos: UbicacionRequest
    ): UbicacionApi

    @DELETE("api/ubicaciones/{id}")
    suspend fun eliminarUbicacion(@Path("id") id: Long)

    // ---------- Conductores y usuarios (administrador) ----------
    @GET("api/conductores")
    suspend fun listarConductores(): List<ConductorApi>

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioApi>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body datos: CrearUsuarioRequest): UsuarioApi

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body datos: ActualizarUsuarioRequest
    ): UsuarioApi

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long)
}
