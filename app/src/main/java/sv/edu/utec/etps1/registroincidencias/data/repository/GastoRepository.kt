package sv.edu.utec.etps1.registroincidencias.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import sv.edu.utec.etps1.registroincidencias.data.local.CategoriaTotal
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.local.IncidenciaDao
import sv.edu.utec.etps1.registroincidencias.data.local.montoFormateado
import java.util.Locale

class GastoRepository(
    private val dao: IncidenciaDao? = null
) {
    fun observarGastos(): Flow<List<Incidencia>> = dao?.listar() ?: emptyFlow()

    fun observarTotal(): Flow<Double> = dao?.observarTotal() ?: flowOf(0.0)

    fun observarTotalesPorCategoria(): Flow<List<CategoriaTotal>> =
        dao?.observarTotalesPorCategoria() ?: emptyFlow()

    suspend fun insertar(incidencia: Incidencia): Long {
        return dao?.insertar(incidencia) ?: 0L
    }

    suspend fun actualizar(incidencia: Incidencia) {
        dao?.actualizar(incidencia)
    }

    suspend fun eliminar(incidencia: Incidencia) {
        dao?.eliminar(incidencia)
    }

    suspend fun eliminarPorId(id: Int) {
        dao?.eliminarPorId(id)
    }

    suspend fun eliminarTodos() {
        dao?.eliminarTodos()
    }

    suspend fun obtenerPorId(id: Int): Incidencia? {
        return dao?.obtenerPorId(id)
    }

    fun generarResumenTexto(gastos: List<Incidencia>, presupuesto: Double): String {
        if (gastos.isEmpty()) return "No hay gastos registrados para compartir."

        val total = gastos.sumOf { it.monto }
        val porCategoria = gastos.groupBy { it.categoria }
            .mapValues { (_, items) -> items.sumOf { it.monto } }

        return buildString {
            appendLine("=== RESUMEN DE CONTROL DE GASTOS ===")
            appendLine("Total acumulado: $${String.format(Locale.US, "%.2f", total)}")
            appendLine("Cantidad de registros: ${gastos.size}")
            if (presupuesto > 0.0) {
                val restante = presupuesto - total
                appendLine("Presupuesto definido: $${String.format(Locale.US, "%.2f", presupuesto)}")
                appendLine(
                    if (restante >= 0.0) "Disponible: $${String.format(Locale.US, "%.2f", restante)}"
                    else "Excedido por: $${String.format(Locale.US, "%.2f", -restante)}"
                )
            }
            appendLine()
            appendLine("--- Por categoría ---")
            porCategoria.forEach { (cat, subtotal) ->
                appendLine("• $cat: $${String.format(Locale.US, "%.2f", subtotal)}")
            }
            appendLine()
            appendLine("--- Últimos movimientos ---")
            gastos.take(15).forEach { g ->
                appendLine("#${g.id} ${g.concepto} | $${g.montoFormateado} | ${g.categoria} (${g.metodoPago}) | ${g.diagnostico}")
            }
        }.trim()
    }

    fun generarCsv(gastos: List<Incidencia>): String {
        val header = "ID,Concepto,Monto,Categoria,MetodoPago,Fecha,Nota"
        val rows = gastos.joinToString("\n") { g ->
            listOf(
                g.id.toString(),
                escaparCsv(g.concepto),
                g.montoFormateado,
                escaparCsv(g.categoria),
                escaparCsv(g.metodoPago),
                escaparCsv(g.diagnostico),
                escaparCsv(g.nota)
            ).joinToString(",")
        }
        return if (rows.isEmpty()) header else "$header\n$rows"
    }

    private fun escaparCsv(valor: String): String {
        val limpio = valor.replace("\"", "\"\"")
        return "\"$limpio\""
    }
}
