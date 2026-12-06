package sv.edu.utec.etps1.registroincidencias.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

@Entity
data class Incidencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val concepto: String,
    val monto: Double,
    val categoria: String,
    val metodoPago: String,
    val diagnostico: String,
    val nota: String = "",
    val fechaMillis: Long = System.currentTimeMillis()
)

val Incidencia.montoFormateado: String
    get() = String.format(Locale.US, "%.2f", monto)
