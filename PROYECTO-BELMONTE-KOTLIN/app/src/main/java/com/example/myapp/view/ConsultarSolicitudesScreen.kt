
package com.example.myapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.myapp.data.entity.SolicitudTraslado
import com.example.myapp.viewmodel.SolicitudTrasladoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultarSolicitudesScreen(
    viewModel: SolicitudTrasladoViewModel,
    usuarioActual: String,
    onVolverClick: () -> Unit,
    onEscanearQrClick: () -> Unit
) {
    val todasLasSolicitudes by viewModel.solicitudes.collectAsState(
        initial = emptyList()
    )

    val scope = rememberCoroutineScope()
    var solicitudEditando by remember { mutableStateOf<SolicitudTraslado?>(null) }

    // Refresca los traslados desde el backend cada 5 segundos.
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.actualizar()
            delay(5000)
        }
    }

    val solicitudes = todasLasSolicitudes.filter {
        it.solicitanteUsuario == usuarioActual
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mis solicitudes")
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Button(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Estado de tus traslados",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (solicitudes.isEmpty()) {
                Text("Todavía no tienes solicitudes registradas.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = solicitudes,
                        key = { it.id }
                    ) { solicitud ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Solicitud #${solicitud.id}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text("Origen: ${solicitud.origen}")
                                Text("Destino: ${solicitud.destino}")
                                Text("Fecha: ${solicitud.fecha}")
                                Text("Hora: ${solicitud.hora}")

                                Text(
                                    text = if (solicitud.numeroVuelo.isBlank()) {
                                        "Número de vuelo: No informado"
                                    } else {
                                        "Número de vuelo: ${solicitud.numeroVuelo}"
                                    }
                                )

                                Text(
                                    text = "Estado: ${solicitud.estado}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = if (
                                        solicitud.conductorAsignado.isBlank()
                                    ) {
                                        "Conductor asignado: Pendiente de asignación"
                                    } else {
                                        "Conductor asignado: ${
                                            solicitud.conductorAsignado
                                                .replaceFirstChar { it.uppercase() }
                                        }"
                                    },
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                // Solo se puede cambiar el horario antes de que empiece el viaje.
                                if (solicitud.estado == "Pendiente" || solicitud.estado == "Asignado") {
                                    OutlinedButton(
                                        onClick = { solicitudEditando = solicitud },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Modificar fecha y hora")
                                    }
                                }

                                if (
                                    solicitud.conductorAsignado.isNotBlank() &&
                                    !solicitud.estado.equals("Finalizado", ignoreCase = true)
                                ) {
                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Button(
                                        onClick = onEscanearQrClick,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Escanear QR de Belmonte")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    solicitudEditando?.let { solicitud ->
        DialogEditarSolicitud(
            solicitud = solicitud,
            soloHorario = true,
            onGuardar = { editada ->
                scope.launch {
                    viewModel.cambiarHorario(editada.id, editada.fecha, editada.hora)
                }
                solicitudEditando = null
            },
            onCancelar = { solicitudEditando = null }
        )
    }
}
