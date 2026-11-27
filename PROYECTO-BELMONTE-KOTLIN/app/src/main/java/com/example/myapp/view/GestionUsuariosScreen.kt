package com.example.myapp.view

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.data.remote.UsuarioApi
import com.example.myapp.viewmodel.UsuarioViewModel
import kotlinx.coroutines.launch

// Administrador: ver, crear, editar y eliminar usuarios (pasajeros, conductores y administradores).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUsuariosScreen(
    usuarioActual: String,
    onVolverClick: () -> Unit,
    viewModel: UsuarioViewModel = viewModel()
) {
    val usuarios by viewModel.usuarios.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var creando by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<UsuarioApi?>(null) }
    var eliminando by remember { mutableStateOf<UsuarioApi?>(null) }

    // Trae los usuarios del backend al abrir la pantalla.
    LaunchedEffect(Unit) {
        viewModel.actualizar()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de usuarios") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { creando = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear usuario")
            }

            Text(
                text = "Usuarios registrados (${usuarios.size})",
                style = MaterialTheme.typography.titleLarge
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = usuarios, key = { it.id }) { usuario ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("Correo: ${usuario.correo}")
                            Text("Rol: ${usuario.rol.lowercase().replaceFirstChar { it.uppercase() }}")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { editando = usuario },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Editar")
                                }

                                // El administrador no puede eliminar su propia cuenta.
                                if (!usuario.correo.equals(usuarioActual, ignoreCase = true)) {
                                    OutlinedButton(
                                        onClick = { eliminando = usuario },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }

    if (creando) {
        DialogCrearUsuario(
            onCrear = { nombre, apellido, correo, password, rol ->
                val error = viewModel.crear(nombre, apellido, correo, password, rol)
                if (error == null) {
                    Toast.makeText(context, "Usuario creado", Toast.LENGTH_LONG).show()
                }
                error
            },
            onCerrar = { creando = false }
        )
    }

    editando?.let { usuario ->
        DialogEditarUsuario(
            usuario = usuario,
            onGuardar = { nombre ->
                val error = viewModel.editar(usuario.id, nombre, usuario.correo)
                if (error == null) {
                    Toast.makeText(context, "Usuario actualizado", Toast.LENGTH_LONG).show()
                }
                error
            },
            onCerrar = { editando = null }
        )
    }

    eliminando?.let { usuario ->
        DialogConfirmar(
            titulo = "Eliminar usuario",
            texto = "¿Seguro que quieres eliminar a ${usuario.nombre} (${usuario.correo})? No se puede deshacer.",
            onConfirmar = {
                scope.launch {
                    val error = viewModel.eliminar(usuario.id)
                    Toast.makeText(context, error ?: "Usuario eliminado", Toast.LENGTH_LONG).show()
                }
                eliminando = null
            },
            onCancelar = { eliminando = null }
        )
    }
}

// Ventana para crear un usuario. onCrear devuelve null si salió bien o el texto del error.
@Composable
private fun DialogCrearUsuario(
    onCrear: suspend (String, String, String, String, String) -> String?,
    onCerrar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("PASAJERO") }
    var mensajeError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Crear usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; mensajeError = "" },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apellido,
                    onValueChange = { apellido = it; mensajeError = "" },
                    label = { Text("Apellido (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it.trim(); mensajeError = "" },
                    label = { Text("Correo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; mensajeError = "" },
                    label = { Text("Contraseña (mínimo 8)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Rol", style = MaterialTheme.typography.titleSmall)
                listOf("PASAJERO", "CONDUCTOR", "ADMINISTRADOR").forEach { opcion ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = rol == opcion,
                            onClick = { rol = opcion }
                        )
                        Text(opcion.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }

                if (mensajeError.isNotEmpty()) {
                    Text(mensajeError, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isBlank() || correo.isBlank() || password.isBlank()) {
                        mensajeError = "Completa nombre, correo y contraseña."
                    } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                        mensajeError = "El correo no es válido."
                    } else if (password.length < 8) {
                        mensajeError = "La contraseña debe tener al menos 8 caracteres."
                    } else {
                        scope.launch {
                            val error = onCrear(
                                nombre.trim(), apellido.trim(), correo.lowercase(), password, rol
                            )
                            if (error == null) onCerrar() else mensajeError = error
                        }
                    }
                }
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}

// Ventana para cambiar el nombre. El correo no se cambia porque identifica al usuario en los traslados.
@Composable
private fun DialogEditarUsuario(
    usuario: UsuarioApi,
    onGuardar: suspend (String) -> String?,
    onCerrar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf(usuario.nombre) }
    var mensajeError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Editar usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; mensajeError = "" },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Correo: ${usuario.correo}")

                if (mensajeError.isNotEmpty()) {
                    Text(mensajeError, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isBlank()) {
                        mensajeError = "El nombre es obligatorio."
                    } else {
                        scope.launch {
                            val error = onGuardar(nombre.trim())
                            if (error == null) onCerrar() else mensajeError = error
                        }
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}
