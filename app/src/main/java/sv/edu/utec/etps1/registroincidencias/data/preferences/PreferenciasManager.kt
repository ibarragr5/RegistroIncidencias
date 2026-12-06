package sv.edu.utec.etps1.registroincidencias.data.preferences

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class GastoRapidoPreset(
    val id: Int,
    val concepto: String,
    val monto: Double,
    val categoria: String,
    val metodoPago: String
)

data class PerfilUsuario(
    val nombre: String = "",
    val alias: String = "",
    val ocupacion: String = "",
    val objetivoFinanciero: String = "",
    val avatarColorIndex: Int = 0
) {
    val estaConfigurado: Boolean
        get() = nombre.isNotBlank()

    val primerNombre: String
        get() = nombre.trim().substringBefore(" ").ifBlank { "" }

    val iniciales: String
        get() {
            val partes = nombre.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                partes.isEmpty() -> "?"
                partes.size == 1 -> partes[0].take(2).uppercase()
                else -> "${partes[0].first()}${partes[1].first()}".uppercase()
            }
        }
}

class PreferenciasManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _esModoOscuro = MutableStateFlow(
        prefs.getBoolean(KEY_MODO_OSCURO, true)
    )
    val esModoOscuro: StateFlow<Boolean> = _esModoOscuro.asStateFlow()

    private val _presupuestoMensual = MutableStateFlow(
        java.lang.Double.longBitsToDouble(
            prefs.getLong(KEY_PRESUPUESTO_MENSUAL, java.lang.Double.doubleToRawLongBits(0.0))
        )
    )
    val presupuestoMensual: StateFlow<Double> = _presupuestoMensual.asStateFlow()

    private val _categorias = MutableStateFlow(cargarListaStrings(KEY_CATEGORIAS, DEFAULT_CATEGORIAS))
    val categorias: StateFlow<List<String>> = _categorias.asStateFlow()

    private val _metodosPago = MutableStateFlow(cargarListaStrings(KEY_METODOS_PAGO, DEFAULT_METODOS_PAGO))
    val metodosPago: StateFlow<List<String>> = _metodosPago.asStateFlow()

    private val _gastosRapidos = MutableStateFlow(cargarGastosRapidos())
    val gastosRapidos: StateFlow<List<GastoRapidoPreset>> = _gastosRapidos.asStateFlow()

    private val _perfilUsuario = MutableStateFlow(cargarPerfilUsuario())
    val perfilUsuario: StateFlow<PerfilUsuario> = _perfilUsuario.asStateFlow()

    fun guardarModoOscuro(esOscuro: Boolean) {
        prefs.edit { putBoolean(KEY_MODO_OSCURO, esOscuro) }
        _esModoOscuro.value = esOscuro
    }

    fun guardarPresupuestoMensual(monto: Double) {
        val montoSeguro = monto.coerceAtLeast(0.0)
        prefs.edit {
            putLong(KEY_PRESUPUESTO_MENSUAL, java.lang.Double.doubleToRawLongBits(montoSeguro))
        }
        _presupuestoMensual.value = montoSeguro
    }

    fun guardarCategorias(lista: List<String>) {
        val limpia = lista.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
        if (limpia.isEmpty()) return
        guardarListaStrings(KEY_CATEGORIAS, limpia)
        _categorias.value = limpia
    }

    fun guardarMetodosPago(lista: List<String>) {
        val limpia = lista.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
        if (limpia.isEmpty()) return
        guardarListaStrings(KEY_METODOS_PAGO, limpia)
        _metodosPago.value = limpia
    }

    fun guardarGastosRapidos(lista: List<GastoRapidoPreset>) {
        if (lista.isEmpty()) return
        val array = JSONArray()
        lista.forEach { preset ->
            val obj = JSONObject().apply {
                put("id", preset.id)
                put("concepto", preset.concepto)
                put("monto", preset.monto)
                put("categoria", preset.categoria)
                put("metodoPago", preset.metodoPago)
            }
            array.put(obj)
        }
        prefs.edit { putString(KEY_GASTOS_RAPIDOS, array.toString()) }
        _gastosRapidos.value = lista
    }

    fun guardarPerfilUsuario(perfil: PerfilUsuario) {
        val obj = JSONObject().apply {
            put("nombre", perfil.nombre.trim())
            put("alias", perfil.alias.trim())
            put("ocupacion", perfil.ocupacion.trim())
            put("objetivoFinanciero", perfil.objetivoFinanciero.trim())
            put("avatarColorIndex", perfil.avatarColorIndex.coerceIn(0, 4))
        }
        prefs.edit { putString(KEY_PERFIL_USUARIO, obj.toString()) }
        _perfilUsuario.value = perfil.copy(
            nombre = perfil.nombre.trim(),
            alias = perfil.alias.trim(),
            ocupacion = perfil.ocupacion.trim(),
            objetivoFinanciero = perfil.objetivoFinanciero.trim(),
            avatarColorIndex = perfil.avatarColorIndex.coerceIn(0, 4)
        )
    }

    /**
     * Borra toda la personalización del usuario (perfil, meta mensual, categorías,
     * métodos de pago y gastos rápidos) y restablece valores por defecto.
     */
    fun restablecerTodo() {
        val modoActual = _esModoOscuro.value
        prefs.edit {
            clear()
            putBoolean(KEY_MODO_OSCURO, modoActual)
        }
        _perfilUsuario.value = PerfilUsuario()
        _presupuestoMensual.value = 0.0
        _categorias.value = DEFAULT_CATEGORIAS
        _metodosPago.value = DEFAULT_METODOS_PAGO
        _gastosRapidos.value = DEFAULT_GASTOS_RAPIDOS
    }

    private fun cargarPerfilUsuario(): PerfilUsuario {
        val raw = prefs.getString(KEY_PERFIL_USUARIO, null) ?: return PerfilUsuario()
        return try {
            val obj = JSONObject(raw)
            PerfilUsuario(
                nombre = obj.optString("nombre", "").trim(),
                alias = obj.optString("alias", "").trim(),
                ocupacion = obj.optString("ocupacion", "").trim(),
                objetivoFinanciero = obj.optString("objetivoFinanciero", "").trim(),
                avatarColorIndex = obj.optInt("avatarColorIndex", 0).coerceIn(0, 4)
            )
        } catch (_: Exception) {
            PerfilUsuario()
        }
    }

    private fun cargarListaStrings(key: String, defaults: List<String>): List<String> {
        val raw = prefs.getString(key, null) ?: return defaults
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<String>()
            for (i in 0 until array.length()) {
                val item = array.optString(i).trim()
                if (item.isNotEmpty()) result.add(item)
            }
            if (result.isEmpty()) defaults else result
        } catch (_: Exception) {
            defaults
        }
    }

    private fun guardarListaStrings(key: String, lista: List<String>) {
        val array = JSONArray()
        lista.forEach { array.put(it) }
        prefs.edit { putString(key, array.toString()) }
    }

    private fun cargarGastosRapidos(): List<GastoRapidoPreset> {
        val raw = prefs.getString(KEY_GASTOS_RAPIDOS, null) ?: return DEFAULT_GASTOS_RAPIDOS
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<GastoRapidoPreset>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val monto = obj.optDouble("monto", 0.0)
                val concepto = obj.optString("concepto", "").trim()
                val categoria = obj.optString("categoria", "Comida").trim()
                val metodoPago = obj.optString("metodoPago", "Efectivo").trim()
                if (concepto.isNotEmpty() && monto > 0.0) {
                    result.add(
                        GastoRapidoPreset(
                            id = obj.optInt("id", i + 1),
                            concepto = concepto,
                            monto = monto,
                            categoria = categoria.ifEmpty { "Comida" },
                            metodoPago = metodoPago.ifEmpty { "Efectivo" }
                        )
                    )
                }
            }
            if (result.isEmpty()) DEFAULT_GASTOS_RAPIDOS else result
        } catch (_: Exception) {
            DEFAULT_GASTOS_RAPIDOS
        }
    }

    companion object {
        private const val PREFS_NAME = "registro_incidencias_prefs"
        private const val KEY_MODO_OSCURO = "es_modo_oscuro"
        private const val KEY_PRESUPUESTO_MENSUAL = "presupuesto_mensual"
        private const val KEY_CATEGORIAS = "categorias_personalizadas"
        private const val KEY_METODOS_PAGO = "metodos_pago_personalizados"
        private const val KEY_GASTOS_RAPIDOS = "gastos_rapidos_personalizados"
        private const val KEY_PERFIL_USUARIO = "perfil_usuario"

        val DEFAULT_CATEGORIAS = listOf("Comida", "Transporte", "Servicios", "Ocio")
        val DEFAULT_METODOS_PAGO = listOf("Efectivo", "Tarjeta", "Transferencia")
        val DEFAULT_GASTOS_RAPIDOS = listOf(
            GastoRapidoPreset(1, "Pasaje", 1.00, "Transporte", "Efectivo"),
            GastoRapidoPreset(2, "Café", 3.50, "Comida", "Efectivo"),
            GastoRapidoPreset(3, "Almuerzo", 6.00, "Comida", "Tarjeta"),
            GastoRapidoPreset(4, "Recarga", 10.00, "Servicios", "Transferencia")
        )
    }
}
