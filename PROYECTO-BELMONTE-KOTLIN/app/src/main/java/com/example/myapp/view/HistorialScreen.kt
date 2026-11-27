package com.example.myapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.viewmodel.HistorialViewModel

// Traslados finalizados (los trae el backend).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    onVolverClick: () -> Unit,
    viewModel: HistorialViewModel = viewModel()
) {
    // Pide el historial al abrir la pantalla.
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Historial de traslados") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (viewModel.cargando) {
                CircularProgressIndicator()
            }

            viewModel.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            if (!viewModel.cargando && viewModel.error == null && viewModel.registros.isEmpty()) {
                Text("Todavía no hay traslados finalizados.")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = viewModel.registros, key = { it.id }) { traslado ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("Traslado #${traslado.id}", style = MaterialTheme.typography.titleMedium)
                            Text("Origen: ${traslado.origen}")
                            Text("Destino: ${traslado.destino}")
                            Text("Fecha: ${traslado.fecha} · Hora: ${traslado.hora}")
                            traslado.numeroVuelo?.takeIf { it.isNotBlank() }?.let { Text("Vuelo: $it") }
                            traslado.conductorAsignado?.takeIf { it.isNotBlank() }?.let { Text("Conductor: $it") }
                            Text("Estado: ${traslado.estado}", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.cargar() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.cargando
            ) {
                Text("Actualizar historial")
            }

            Button(onClick = onVolverClick, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}
