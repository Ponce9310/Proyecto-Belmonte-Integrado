package com.example.myapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.viewmodel.UbicacionViewModel
import kotlinx.coroutines.launch

// Administrador: registrar, editar y eliminar ubicaciones frecuentes.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UbicacionesScreen(
    onVolverClick: () -> Unit,
    viewModel: UbicacionViewModel = viewModel()
) {
    val ubicaciones by viewModel.ubicaciones.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var direccion by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }
    var referencia by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var ubicacionEditandoId by remember { mutableStateOf<Long?>(null) }

    fun limpiarFormulario() {
        direccion = ""
        latitud = ""
        longitud = ""
        referencia = ""
        ubicacionEditandoId = null
    }

    // Trae las ubicaciones del backend. Si falla, muestra el motivo.
    fun cargar() {
        scope.launch {
            cargando = true
            mensaje = viewModel.actualizar()
            cargando = false
        }
    }

    // Registra una ubicación nueva o guarda los cambios de la que se está editando.
    fun guardar() {
        val lat = latitud.toDoubleOrNull()
        val lon = longitud.toDoubleOrNull()

        if ((latitud.isNotBlank() && lat == null) || (longitud.isNotBlank() && lon == null)) {
            mensaje = "Latitud y longitud deben ser números válidos."
            return
        }

        scope.launch {
            cargando = true
            val idEdicion = ubicacionEditandoId
            val ref = referencia.ifBlank { null }

            val error = if (idEdicion == null) {
                viewModel.crear(direccion.trim(), lat, lon, ref)
            } else {
                viewModel.editar(idEdicion, direccion.trim(), lat, lon, ref)
            }

            if (error == null) {
                mensaje = if (idEdicion == null) {
                    "Ubicación registrada correctamente."
                } else {
                    "Ubicación actualizada correctamente."
                }
                limpiarFormulario()
            } else {
                mensaje = error
            }
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargar()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestionar ubicaciones") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Registra lugares frecuentes para que los pasajeros puedan seleccionarlos al solicitar un traslado.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                label = { Text("Dirección o nombre del lugar") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latitud,
                    onValueChange = { latitud = it },
                    label = { Text("Latitud (opcional)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = longitud,
                    onValueChange = { longitud = it },
                    label = { Text("Longitud (opcional)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = referencia,
                onValueChange = { referencia = it },
                label = { Text("Referencia (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { guardar() },
                enabled = direccion.isNotBlank() && !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (cargando) "Procesando..."
                    else if (ubicacionEditandoId == null) "Registrar ubicación"
                    else "Guardar cambios"
                )
            }

            if (ubicacionEditandoId != null) {
                TextButton(onClick = { limpiarFormulario() }) {
                    Text("Cancelar edición")
                }
            }

            mensaje?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Ubicaciones registradas (${ubicaciones.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = { cargar() }) {
                    Text("Actualizar")
                }
            }

            if (ubicaciones.isEmpty() && !cargando) {
                Text("Todavía no hay ubicaciones registradas.")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = ubicaciones, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(item.direccion, style = MaterialTheme.typography.titleSmall)

                            item.referencia?.takeIf { it.isNotBlank() }?.let {
                                Text("Referencia: $it")
                            }

                            if (item.latitud != null || item.longitud != null) {
                                Text("Coordenadas: ${item.latitud ?: "—"}, ${item.longitud ?: "—"}")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        ubicacionEditandoId = item.id
                                        direccion = item.direccion
                                        latitud = item.latitud?.toString() ?: ""
                                        longitud = item.longitud?.toString() ?: ""
                                        referencia = item.referencia ?: ""
                                    }
                                ) {
                                    Text("Editar")
                                }

                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            val error = viewModel.eliminar(item.id)
                                            mensaje = error ?: "Ubicación eliminada."
                                        }
                                    }
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(onClick = onVolverClick, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}
