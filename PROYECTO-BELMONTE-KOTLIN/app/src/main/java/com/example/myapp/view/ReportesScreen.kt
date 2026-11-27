package com.example.myapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.myapp.viewmodel.ReportesViewModel

// Resumen de traslados (lo calcula el backend).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(
    onVolverClick: () -> Unit,
    viewModel: ReportesViewModel = viewModel()
) {
    // Pide el resumen al abrir la pantalla.
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Reportes generales") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Resumen de traslados", style = MaterialTheme.typography.titleLarge)
            Text(
                "Los datos se consultan directamente al backend.",
                style = MaterialTheme.typography.bodyMedium
            )

            if (viewModel.cargando) {
                CircularProgressIndicator()
            }

            viewModel.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            viewModel.resumen?.let { datos ->
                IndicadorReporte("Total de traslados", datos.totalTraslados)
                IndicadorReporte("Pendientes", datos.pendientes)
                IndicadorReporte("En curso", datos.enCurso)
                IndicadorReporte("Finalizados", datos.finalizados)
                IndicadorReporte("Sin conductor asignado", datos.sinConductorAsignado)
            }

            Button(
                onClick = { viewModel.cargar() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.cargando
            ) {
                Text("Actualizar reportes")
            }

            Button(onClick = onVolverClick, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}

// Tarjeta con el nombre del indicador y su valor.
@Composable
private fun IndicadorReporte(titulo: String, valor: Long) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Text(valor.toString(), style = MaterialTheme.typography.titleLarge)
        }
    }
}
