package com.chambita.android.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chambita.shared.data.model.Categoria
import com.chambita.shared.data.model.Chamba
import com.chambita.shared.data.model.Rol
import com.chambita.shared.data.model.Usuario
import com.chambita.shared.presentation.ChambasViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuario: Usuario?,
    onChambaClick: (String) -> Unit,
    onPublicarClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ChambasViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chambita") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            if (usuario?.rol == Rol.EMPLEADOR) {
                FloatingActionButton(onClick = onPublicarClick) {
                    Icon(Icons.Default.Add, contentDescription = "Publicar chamba")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Saludo
            usuario?.let {
                Text(
                    "Hola, ${it.nombre.split(" ").first()} 👋",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Filtros de categoría
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.categoriaSeleccionada == null,
                        onClick = { viewModel.cargarChambas(null) },
                        label = { Text("Todas") }
                    )
                }
                items(Categoria.entries) { cat ->
                    FilterChip(
                        selected = state.categoriaSeleccionada == cat,
                        onClick = { viewModel.cargarChambas(cat) },
                        label = { Text(cat.label) }
                    )
                }
            }

            // Lista de chambas
            when {
                state.cargando -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.chambas.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay chambas disponibles", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.chambas, key = { it.id }) { chamba ->
                            ChambaCard(chamba = chamba, onClick = { onChambaClick(chamba.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChambaCard(chamba: Chamba, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(chamba.titulo, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    Text(chamba.descripcion, style = MaterialTheme.typography.bodySmall,
                        maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "S/ ${String.format("%.2f", chamba.precio)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text(chamba.categoria.label, style = MaterialTheme.typography.labelSmall) }
                )
                Text(
                    "por ${chamba.empleadorNombre}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}
