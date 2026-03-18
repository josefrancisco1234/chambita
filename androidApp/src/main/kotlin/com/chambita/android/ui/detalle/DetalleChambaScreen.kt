package com.chambita.android.ui.detalle

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chambita.shared.data.model.EstadoChamba
import com.chambita.shared.data.model.Rol
import com.chambita.shared.data.model.Usuario
import com.chambita.shared.presentation.ChambasViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleChambaScreen(
    chambaId: String,
    usuario: Usuario?,
    onBack: () -> Unit,
    viewModel: ChambasViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val chamba = state.chambas.find { it.id == chambaId }

    LaunchedEffect(state.accionExitosa) {
        if (state.accionExitosa) {
            viewModel.limpiarAccion()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de chamba") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (chamba == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Categoría chip
            AssistChip(onClick = {}, label = { Text(chamba.categoria.label) })

            Text(chamba.titulo, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)

            Text(
                "S/ ${String.format("%.2f", chamba.precio)}",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Divider()

            Text("Descripción", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(chamba.descripcion, style = MaterialTheme.typography.bodyMedium)

            Divider()

            Text("Publicado por: ${chamba.empleadorNombre}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.weight(1f))

            // Botón aceptar — solo para chamberos y chambas disponibles
            if (usuario?.rol == Rol.CHAMBERO && chamba.estado == EstadoChamba.DISPONIBLE) {
                Button(
                    onClick = { viewModel.aceptarChamba(chamba.id, usuario.id) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = !state.cargando
                ) {
                    if (state.cargando) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    else Text("¡Acepto esta chamba!")
                }
            }

            // Estado si ya fue tomada
            if (chamba.estado != EstadoChamba.DISPONIBLE) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (chamba.estado) {
                            EstadoChamba.TOMADA -> "Esta chamba ya fue tomada"
                            EstadoChamba.COMPLETADA -> "Chamba completada"
                            EstadoChamba.CANCELADA -> "Chamba cancelada"
                            else -> ""
                        },
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            state.error?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
