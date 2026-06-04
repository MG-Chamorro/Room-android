package ni.edu.uam.inventacad_room.ui.equipos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ni.edu.uam.inventacad_room.data.InventarioDatabase
import ni.edu.uam.inventacad_room.data.model.Equipo
import ni.edu.uam.inventacad_room.repository.EquipoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EquipoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EquipoRepository

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    val equipos: StateFlow<List<Equipo>>
    val disponibles: StateFlow<List<Equipo>>

    init {
        val dao = InventarioDatabase.getDatabase(application).equipoDao()
        repository = EquipoRepository(dao)

        equipos = _busqueda
            .debounce(300)
            .flatMapLatest { query ->
                if (query.isBlank()) repository.todos
                else repository.buscar(query)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        disponibles = repository.disponibles
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun setBusqueda(query: String) {
        _busqueda.value = query
    }

    fun agregar(equipo: Equipo) = viewModelScope.launch {
        repository.insertar(equipo)
    }

    fun actualizar(equipo: Equipo) = viewModelScope.launch {
        repository.actualizar(equipo)
    }

    fun eliminar(equipo: Equipo) = viewModelScope.launch {
        repository.eliminar(equipo)
    }

    fun marcarDisponibilidad(equipo: Equipo, disponible: Boolean) = viewModelScope.launch {
        repository.actualizar(equipo.copy(disponible = disponible))
    }
}