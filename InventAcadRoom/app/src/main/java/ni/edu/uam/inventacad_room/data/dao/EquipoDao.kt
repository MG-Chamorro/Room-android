package ni.edu.uam.inventacad_room.data.dao


import androidx.room.*
import ni.edu.uam.inventacad_room.data.model.Equipo
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {

    @Query("SELECT * FROM equipos ORDER BY nombre ASC")
    fun getAll(): Flow<List<Equipo>>

    @Query("SELECT * FROM equipos WHERE disponible = 1 ORDER BY nombre ASC")
    fun getDisponibles(): Flow<List<Equipo>>

    @Query("SELECT * FROM equipos WHERE nombre LIKE '%' || :query || '%' OR numeroSerie LIKE '%' || :query || '%'")
    fun buscar(query: String): Flow<List<Equipo>>

    @Query("SELECT * FROM equipos WHERE id = :id")
    suspend fun getById(id: Int): Equipo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(equipo: Equipo)

    @Update
    suspend fun update(equipo: Equipo)

    @Delete
    suspend fun delete(equipo: Equipo)
}