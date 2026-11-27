package com.example.myapp.data.repository

import com.example.myapp.data.remote.ActualizarUsuarioRequest
import com.example.myapp.data.remote.ApiService
import com.example.myapp.data.remote.CrearUsuarioRequest
import com.example.myapp.data.remote.RetrofitClient
import com.example.myapp.data.remote.UsuarioApi
import com.example.myapp.data.remote.textoDeError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Usuarios (solo administrador). Crear, editar y eliminar devuelven null si salió bien
// o el texto del error si falló.
class UsuarioRepository(
    private val api: ApiService = RetrofitClient.api
) {

    private val usuarios = MutableStateFlow<List<UsuarioApi>>(emptyList())

    fun obtenerTodos(): Flow<List<UsuarioApi>> = usuarios

    suspend fun actualizar() {
        try {
            usuarios.value = api.listarUsuarios()
        } catch (_: Exception) {
            // se mantiene la lista anterior
        }
    }

    suspend fun crear(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        rol: String
    ): String? {
        return try {
            api.crearUsuario(CrearUsuarioRequest(nombre, apellido, correo, password, rol))
            actualizar()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudo crear el usuario")
        }
    }

    suspend fun editar(id: Long, nombre: String, correo: String): String? {
        return try {
            api.actualizarUsuario(id, ActualizarUsuarioRequest(nombre, correo))
            actualizar()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudo actualizar el usuario")
        }
    }

    suspend fun eliminar(id: Long): String? {
        return try {
            api.eliminarUsuario(id)
            actualizar()
            null
        } catch (e: Exception) {
            textoDeError(e, "No se pudo eliminar el usuario")
        }
    }
}
