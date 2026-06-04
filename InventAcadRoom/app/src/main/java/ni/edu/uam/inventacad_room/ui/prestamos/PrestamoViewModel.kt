package ni.edu.uam.inventacad_room.ui.prestamos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ni.edu.uam.inventacad_room.data.InventarioDatabase
import ni.edu.uam.inventacad_room.data.model.Equipo
import ni.edu.uam.inventacad_room.data.model.Prestamo
import ni.edu.uam.inventacad_room.repository.EquipoRepository
import ni.edu.uam.inventacad_room.repository.PrestamoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class PrestamoViewModel(application: Application) : AndroidViewModel(application) {

    private val prestamoRepo: PrestamoRepository
    private val equipoRepo: EquipoRepository

    val prestamosActivos: StateFlow<List<Prestamo>>
    val historial: StateFlow<List<Prestamo>>

    init {
        val db = InventarioDatabase.getDatabase(application)
        prestamoRepo = PrestamoRepository(db.prestamoDao())
        equipoRepo = EquipoRepository(db.equipoDao())

        prestamosActivos = prestamoRepo.activos
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        historial = prestamoRepo.todos
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun registrarPrestamo(equipo: Equipo, solicitante: String) = viewModelScope.launch {
        val prestamo = Prestamo(
            equipoId = equipo.id,
            solicitante = solicitante,
            fechaPrestamo = LocalDate.now().toString()
        )
        prestamoRepo.insertar(prestamo)
        equipoRepo.actualizar(equipo.copy(disponible = false))
    }

    fun registrarDevolucion(prestamo: Prestamo, equipo: Equipo) = viewModelScope.launch {
        prestamoRepo.actualizar(prestamo.copy(fechaDevolucion = LocalDate.now().toString()))
        equipoRepo.actualizar(equipo.copy(disponible = true))
    }
}