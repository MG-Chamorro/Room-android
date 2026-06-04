package ni.edu.uam.inventacad_room.ui.prestamos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ni.edu.uam.inventacad_room.data.model.Equipo
import ni.edu.uam.inventacad_room.data.model.Prestamo
import ni.edu.uam.inventacad_room.ui.equipos.EquipoViewModel

@Composable
fun PrestamosScreen(
    prestamoVm: PrestamoViewModel = viewModel(),
    equipoVm: EquipoViewModel = viewModel()
) {
    val activos by prestamoVm.prestamosActivos.collectAsState()
    val historial by prestamoVm.historial.collectAsState()
    val disponibles by equipoVm.disponibles.collectAsState()
    val todosEquipos by equipoVm.equipos.collectAsState()

    var mostrarDialog by remember { mutableStateOf(false) }
    var tabSeleccionado by remember { mutableStateOf(0) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Registrar préstamo")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Préstamos", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(12.dp))

            TabRow(selectedTabIndex = tabSeleccionado) {
                Tab(selected = tabSeleccionado == 0, onClick = { tabSeleccionado = 0 },
                    text = { Text("Activos (${activos.size})") })
                Tab(selected = tabSeleccionado == 1, onClick = { tabSeleccionado = 1 },
                    text = { Text("Historial") })
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val lista = if (tabSeleccionado == 0) activos else historial
                items(lista, key = { it.id }) { prestamo ->
                    val equipo = todosEquipos.find { it.id == prestamo.equipoId }
                    PrestamoCard(
                        prestamo = prestamo,
                        equipo = equipo,
                        esActivo = tabSeleccionado == 0,
                        onDevolver = {
                            if (equipo != null) {
                                prestamoVm.registrarDevolucion(prestamo, equipo)
                            }
                        }
                    )
                }
            }
        }
    }

    if (mostrarDialog) {
        PrestamoFormDialog(
            equiposDisponibles = disponibles,
            onRegistrar = { equipo, solicitante ->
                prestamoVm.registrarPrestamo(equipo, solicitante)
                mostrarDialog = false
            },
            onCancelar = { mostrarDialog = false }
        )
    }
}

@Composable
fun PrestamoCard(
    prestamo: Prestamo,
    equipo: Equipo?,
    esActivo: Boolean,
    onDevolver: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = equipo?.nombre ?: "Equipo #${prestamo.equipoId}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Solicitante: ${prestamo.solicitante}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Préstamo: ${prestamo.fechaPrestamo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    prestamo.fechaDevolucion?.let {
                        Text(
                            text = "Devolución: $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (esActivo) {
                    Button(onClick = onDevolver) {
                        Text("Devolver")
                    }
                }
            }
        }
    }
}

@Composable
fun PrestamoFormDialog(
    equiposDisponibles: List<Equipo>,
    onRegistrar: (Equipo, String) -> Unit,
    onCancelar: () -> Unit
) {
    var solicitante by remember { mutableStateOf("") }
    var equipoSeleccionado by remember { mutableStateOf<Equipo?>(null) }
    var expandido by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Registrar Préstamo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = solicitante,
                    onValueChange = { solicitante = it },
                    label = { Text("Solicitante") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                ExposedDropdownMenuBox(
                    expanded = expandido,
                    onExpandedChange = { expandido = !expandido }
                ) {
                    OutlinedTextField(
                        value = equipoSeleccionado?.nombre ?: "Seleccionar equipo",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Equipo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandido,
                        onDismissRequest = { expandido = false }
                    ) {
                        equiposDisponibles.forEach { equipo ->
                            DropdownMenuItem(
                                text = { Text("${equipo.nombre} (${equipo.marca})") },
                                onClick = {
                                    equipoSeleccionado = equipo
                                    expandido = false
                                }
                            )
                        }
                    }
                }

                if (equiposDisponibles.isEmpty()) {
                    Text(
                        text = "No hay equipos disponibles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val equipo = equipoSeleccionado
                    if (equipo != null && solicitante.isNotBlank()) {
                        onRegistrar(equipo, solicitante.trim())
                    }
                },
                enabled = equipoSeleccionado != null && solicitante.isNotBlank()
            ) { Text("Registrar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}