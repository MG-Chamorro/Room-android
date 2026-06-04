package ni.edu.uam.inventacad_room.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ni.edu.uam.inventacad_room.data.InventarioDatabase
import ni.edu.uam.inventacad_room.repository.EquipoRepository
import ni.edu.uam.inventacad_room.repository.PrestamoRepository
import kotlinx.coroutines.flow.*

data class DashboardUiState(
    val totalEquipos: Int = 0,
    val disponibles: Int = 0,
    val prestados: Int = 0,
    val categoriaTop: String = "—"
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    val uiState: StateFlow<DashboardUiState>

    init {
        val db = InventarioDatabase.getDatabase(application)
        val equipoRepo = EquipoRepository(db.equipoDao())
        val prestamoRepo = PrestamoRepository(db.prestamoDao())

        uiState = combine(
            equipoRepo.todos,
            prestamoRepo.activos
        ) { equipos, prestamosActivos ->
            val categoriaTop = equipos
                .groupingBy { it.categoria }
                .eachCount()
                .maxByOrNull { it.value }?.key ?: "—"

            DashboardUiState(
                totalEquipos = equipos.size,
                disponibles = equipos.count { it.disponible },
                prestados = prestamosActivos.size,
                categoriaTop = categoriaTop
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())
    }
}