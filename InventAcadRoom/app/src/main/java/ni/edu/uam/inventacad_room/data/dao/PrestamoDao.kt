package ni.edu.uam.inventacad_room.data.dao

import androidx.room.*
import ni.edu.uam.inventacad_room.data.model.Prestamo
import kotlinx.coroutines.flow.Flow

@Dao
interface PrestamoDao {

    @Query("SELECT * FROM prestamos ORDER BY fechaPrestamo DESC")
    fun getAll(): Flow<List<Prestamo>>

    @Query("SELECT * FROM prestamos WHERE fechaDevolucion IS NULL ORDER BY fechaPrestamo DESC")
    fun getActivos(): Flow<List<Prestamo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prestamo: Prestamo)

    @Update
    suspend fun update(prestamo: Prestamo)

    @Delete
    suspend fun delete(prestamo: Prestamo)
}