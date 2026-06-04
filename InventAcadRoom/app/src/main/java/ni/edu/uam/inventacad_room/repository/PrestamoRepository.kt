package ni.edu.uam.inventacad_room.repository

import ni.edu.uam.inventacad_room.data.dao.PrestamoDao
import ni.edu.uam.inventacad_room.data.model.Prestamo
import kotlinx.coroutines.flow.Flow

class PrestamoRepository(private val dao: PrestamoDao) {

    val todos: Flow<List<Prestamo>> = dao.getAll()
    val activos: Flow<List<Prestamo>> = dao.getActivos()

    suspend fun insertar(prestamo: Prestamo) = dao.insert(prestamo)
    suspend fun actualizar(prestamo: Prestamo) = dao.update(prestamo)
    suspend fun eliminar(prestamo: Prestamo) = dao.delete(prestamo)
}