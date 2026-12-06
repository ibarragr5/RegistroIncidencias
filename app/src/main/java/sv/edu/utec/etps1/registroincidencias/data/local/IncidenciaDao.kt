package sv.edu.utec.etps1.registroincidencias.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class CategoriaTotal(
    val categoria: String,
    val total: Double
)

@Dao
interface IncidenciaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(incidencia: Incidencia): Long

    @Update
    suspend fun actualizar(incidencia: Incidencia)

    @Delete
    suspend fun eliminar(incidencia: Incidencia)

    @Query("DELETE FROM Incidencia WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    @Query("DELETE FROM Incidencia")
    suspend fun eliminarTodos()

    @Query("SELECT * FROM Incidencia ORDER BY id DESC")
    fun listar(): Flow<List<Incidencia>>

    @Query("SELECT * FROM Incidencia WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): Incidencia?

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM Incidencia")
    fun observarTotal(): Flow<Double>

    @Query("SELECT categoria, COALESCE(SUM(monto), 0.0) AS total FROM Incidencia GROUP BY categoria")
    fun observarTotalesPorCategoria(): Flow<List<CategoriaTotal>>
}
