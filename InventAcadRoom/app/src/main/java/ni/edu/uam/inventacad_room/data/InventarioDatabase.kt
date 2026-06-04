package ni.edu.uam.inventacad_room.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ni.edu.uam.inventacad_room.data.dao.EquipoDao
import ni.edu.uam.inventacad_room.data.dao.PrestamoDao
import ni.edu.uam.inventacad_room.data.model.Equipo
import ni.edu.uam.inventacad_room.data.model.Prestamo

@Database(
    entities = [Equipo::class, Prestamo::class],
    version = 1,
    exportSchema = false
)
abstract class InventarioDatabase : RoomDatabase() {

    abstract fun equipoDao(): EquipoDao
    abstract fun prestamoDao(): PrestamoDao

    companion object {
        @Volatile
        private var INSTANCE: InventarioDatabase? = null

        fun getDatabase(context: Context): InventarioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InventarioDatabase::class.java,
                    "inventario_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}