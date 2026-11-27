package com.example.myapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapp.data.entity.SolicitudTraslado

// Ventana para editar una solicitud.
// soloHorario = true -> el pasajero solo puede cambiar la fecha y la hora.
// soloHorario = false -> el administrador puede cambiar todos los datos.
@Composable
fun DialogEditarSolicitud(
    solicitud: SolicitudTraslado,
    soloHorario: Boolean,
    onGuardar: (SolicitudTraslado) -> Unit,
    onCancelar: () -> Unit
) {
    var origen by remember { mutableStateOf(solicitud.origen) }
    var destino by remember { mutableStateOf(solicitud.destino) }
    var fecha by remember { mutableStateOf(solicitud.fecha) }
    var hora by remember { mutableStateOf(solicitud.hora) }
    var vuelo by remember { mutableStateOf(solicitud.numeroVuelo) }
    var mensajeError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = {
            Text(
                if (soloHorario) "Modificar fecha y hora"
                else "Editar solicitud #${solicitud.id}"
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!soloHorario) {
                    OutlinedTextField(
                        value = origen,
                        onValueChange = { origen = it },
                        label = { Text("Origen") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = destino,
                        onValueChange = { destino = it },
                        label = { Text("Destino") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = vuelo,
                        onValueChange = { vuelo = it },
                        label = { Text("Número de vuelo (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it; mensajeError = "" },
                    label = { Text("Fecha (DD/MM/AAAA)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hora,
                    onValueChange = { hora = it; mensajeError = "" },
                    label = { Text("Hora (HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (mensajeError.isNotEmpty()) {
                    Text(
                        text = mensajeError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Se usan las mismas validaciones de la pantalla "Solicitar traslado".
                    mensajeError = when {
                        !soloHorario && (origen.isBlank() || destino.isBlank()) ->
                            "El origen y el destino son obligatorios."
                        !fechaValida(fecha.trim()) ->
                            "La fecha no es válida. Usa DD/MM/AAAA."
                        fecha.trim() != solicitud.fecha && fechaEsAnteriorAHoy(fecha.trim()) ->
                            "La fecha no puede ser anterior a hoy."
                        !horaValida(hora.trim()) ->
                            "La hora no es válida. Usa HH:MM (00:00 a 23:59)."
                        else -> ""
                    }

                    if (mensajeError.isEmpty()) {
                        onGuardar(
                            solicitud.copy(
                                origen = origen.trim(),
                                destino = destino.trim(),
                                fecha = fecha.trim(),
                                hora = hora.trim(),
                                numeroVuelo = vuelo.trim()
                            )
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}

// Ventana de confirmación para eliminar.
@Composable
fun DialogConfirmar(
    titulo: String,
    texto: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            Button(onClick = onConfirmar) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
