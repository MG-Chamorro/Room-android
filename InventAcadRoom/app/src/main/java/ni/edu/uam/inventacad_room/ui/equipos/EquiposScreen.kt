package ni.edu.uam.inventacad_room.ui.equipos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ni.edu.uam.inventacad_room.data.model.Equipo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreen(vm: EquipoViewModel = viewModel()) {
    val equipos by vm.equipos.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    var mostrarDialog by remember { mutableStateOf(false) }
    var equipoEditar by remember { mutableStateOf<Equipo?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                equipoEditar = null
                mostrarDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar equipo")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Equipos",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = busqueda,
                onValueChange = { vm.setBusqueda(it) },
                label = { Text("Buscar por nombre o serie") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(equipos, key = { it.id }) { equipo ->
                    EquipoCard(
                        equipo = equipo,
                        onEditar = {
                            equipoEditar = equipo
                            mostrarDialog = true
                        },
                        onEliminar = { vm.eliminar(equipo) }
                    )
                }
            }
        }
    }

    if (mostrarDialog) {
        EquipoFormDialog(
            equipoInicial = equipoEditar,
            onGuardar = { equipo ->
                if (equipoEditar == null) vm.agregar(equipo)
                else vm.actualizar(equipo)
                mostrarDialog = false
            },
            onCancelar = { mostrarDialog = false }
        )
    }
}

@Composable
fun EquipoCard(equipo: Equipo, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = equipo.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${equipo.marca} · ${equipo.categoria}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Serie: ${equipo.numeroSerie}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Badge(
                    containerColor = if (equipo.disponible)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(if (equipo.disponible) "Disponible" else "Prestado")
                }
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar")
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun EquipoFormDialog(
    equipoInicial: Equipo?,
    onGuardar: (Equipo) -> Unit,
    onCancelar: () -> Unit
) {
    var nombre by remember { mutableStateOf(equipoInicial?.nombre ?: "") }
    var categoria by remember { mutableStateOf(equipoInicial?.categoria ?: "") }
    var marca by remember { mutableStateOf(equipoInicial?.marca ?: "") }
    var numeroSerie by remember { mutableStateOf(equipoInicial?.numeroSerie ?: "") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (equipoInicial == null) "Agregar Equipo" else "Editar Equipo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = { Text("Categoría") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it },
                    label = { Text("Marca") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = numeroSerie,
                    onValueChange = { numeroSerie = it },
                    label = { Text("Número de Serie") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && categoria.isNotBlank() &&
                        marca.isNotBlank() && numeroSerie.isNotBlank()
                    ) {
                        onGuardar(
                            Equipo(
                                id = equipoInicial?.id ?: 0,
                                nombre = nombre.trim(),
                                categoria = categoria.trim(),
                                marca = marca.trim(),
                                numeroSerie = numeroSerie.trim(),
                                disponible = equipoInicial?.disponible ?: true
                            )
                        )
                    }
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}