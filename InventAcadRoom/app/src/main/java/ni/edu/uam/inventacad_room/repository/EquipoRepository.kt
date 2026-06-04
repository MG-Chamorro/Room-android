package ni.edu.uam.inventacad_room.repository

import ni.edu.uam.inventacad_room.data.dao.EquipoDao
import ni.edu.uam.inventacad_room.data.model.Equipo
import kotlinx.coroutines.flow.Flow

class EquipoRepository(private val dao: EquipoDao) {

    val todos: Flow<List<Equipo>> = dao.getAll()
    val disponibles: Flow<List<Equipo>> = dao.getDisponibles()

    fun buscar(query: String): Flow<List<Equipo>> = dao.buscar(query)

    suspend fun insertar(equipo: Equipo) = dao.insert(equipo)
    suspend fun actualizar(equipo: Equipo) = dao.update(equipo)
    suspend fun eliminar(equipo: Equipo) = dao.delete(equipo)
    suspend fun obtenerPorId(id: Int): Equipo? = dao.getById(id)
}