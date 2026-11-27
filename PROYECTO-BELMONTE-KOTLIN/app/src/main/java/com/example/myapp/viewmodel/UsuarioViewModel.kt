package com.example.myapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapp.data.remote.UsuarioApi
import com.example.myapp.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.Flow

class UsuarioViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    val usuarios: Flow<List<UsuarioApi>> =
        repository.obtenerTodos()

    suspend fun actualizar() {
        repository.actualizar()
    }

    suspend fun crear(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        rol: String
    ): String? {
        return repository.crear(nombre, apellido, correo, password, rol)
    }

    suspend fun editar(id: Long, nombre: String, correo: String): String? {
        return repository.editar(id, nombre, correo)
    }

    suspend fun eliminar(id: Long): String? {
        return repository.eliminar(id)
    }
}
