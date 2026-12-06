package sv.edu.utec.etps1.registroincidencias.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.data.local.AppDatabase
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.local.montoFormateado
import sv.edu.utec.etps1.registroincidencias.data.preferences.GastoRapidoPreset
import sv.edu.utec.etps1.registroincidencias.data.preferences.PerfilUsuario
import sv.edu.utec.etps1.registroincidencias.data.preferences.PreferenciasManager
import sv.edu.utec.etps1.registroincidencias.data.repository.GastoRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class OrdenGasto {
    MAS_RECIENTE,
    MAYOR_MONTO,
    MENOR_MONTO
}

enum class RangoFecha {
    TODOS,
    HOY,
    ULTIMOS_7_DIAS
}

data class FiltroGastos(
    val busqueda: String = "",
    val categoria: String? = null,
    val metodoPago: String? = null,
    val rangoFecha: RangoFecha = RangoFecha.TODOS,
    val orden: OrdenGasto = OrdenGasto.MAS_RECIENTE
)

data class EstadoPresupuesto(
    val limite: Double = 0.0,
    val gastado: Double = 0.0,
    val porcentaje: Float = 0f,
    val excedido: Boolean = false
)

sealed interface ResultadoValidacionMonto {
    data class Valido(val valor: Double) : ResultadoValidacionMonto
    data class Error(val mensaje: String) : ResultadoValidacionMonto
}

class RegistroIncidenciasViewModel(
    private val repository: GastoRepository = GastoRepository(),
    private val preferencias: PreferenciasManager? = null,
    private val customScope: kotlinx.coroutines.CoroutineScope? = null
) : ViewModel() {

    private val vmScope: kotlinx.coroutines.CoroutineScope
        get() = customScope ?: viewModelScope

    val incidencias: StateFlow<List<Incidencia>> = repository.observarGastos()
        .stateIn(
            scope = vmScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _categoriasFallback = MutableStateFlow(PreferenciasManager.DEFAULT_CATEGORIAS)
    val categoriasDisponibles: StateFlow<List<String>> =
        preferencias?.categorias ?: _categoriasFallback.asStateFlow()

    private val _metodosFallback = MutableStateFlow(PreferenciasManager.DEFAULT_METODOS_PAGO)
    val metodosPagoDisponibles: StateFlow<List<String>> =
        preferencias?.metodosPago ?: _metodosFallback.asStateFlow()

    private val _gastosRapidosFallback = MutableStateFlow(PreferenciasManager.DEFAULT_GASTOS_RAPIDOS)
    val gastosRapidos: StateFlow<List<GastoRapidoPreset>> =
        preferencias?.gastosRapidos ?: _gastosRapidosFallback.asStateFlow()

    private val _perfilFallback = MutableStateFlow(PerfilUsuario())
    val perfilUsuario: StateFlow<PerfilUsuario> =
        preferencias?.perfilUsuario ?: _perfilFallback.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroGastos())
    val filtro: StateFlow<FiltroGastos> = _filtro.asStateFlow()

    val incidenciasFiltradas: StateFlow<List<Incidencia>> = combine(
        incidencias,
        _filtro
    ) { lista, filtroActual ->
        aplicarFiltrosYOrden(lista, filtroActual)
    }.stateIn(
        scope = vmScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val totalGastado: StateFlow<Double> = incidencias
        .map { lista -> lista.sumOf { it.monto } }
        .stateIn(
            scope = vmScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0.0
        )

    val totalesPorCategoria: StateFlow<Map<String, Double>> = combine(
        incidencias,
        categoriasDisponibles
    ) { lista, categorias ->
        val ordenCategorias = (categorias + lista.map { it.categoria }).distinct()
        ordenCategorias.associateWith { cat ->
            lista.asSequence().filter { it.categoria == cat }.sumOf { it.monto }
        }
    }.stateIn(
        scope = vmScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PreferenciasManager.DEFAULT_CATEGORIAS.associateWith { 0.0 }
    )

    private val _modoOscuroFallback = MutableStateFlow(true)
    val esModoOscuro: StateFlow<Boolean> = preferencias?.esModoOscuro ?: _modoOscuroFallback.asStateFlow()

    private val _presupuestoFallback = MutableStateFlow(0.0)
    val presupuestoMensual: StateFlow<Double> =
        preferencias?.presupuestoMensual ?: _presupuestoFallback.asStateFlow()

    val estadoPresupuesto: StateFlow<EstadoPresupuesto> = combine(
        presupuestoMensual,
        totalGastado
    ) { limite, gastado ->
        if (limite <= 0.0) {
            EstadoPresupuesto(limite = 0.0, gastado = gastado, porcentaje = 0f, excedido = false)
        } else {
            val ratio = (gastado / limite).toFloat()
            EstadoPresupuesto(
                limite = limite,
                gastado = gastado,
                porcentaje = ratio.coerceIn(0f, 1f),
                excedido = gastado > limite
            )
        }
    }.stateIn(
        scope = vmScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EstadoPresupuesto()
    )

    private val _ultimoEliminado = MutableStateFlow<Incidencia?>(null)
    val ultimoEliminado: StateFlow<Incidencia?> = _ultimoEliminado.asStateFlow()

    // --- Estado del formulario con errores individuales por campo ---
    var concepto by mutableStateOf("")
        private set

    var monto by mutableStateOf("")
        private set

    var nota by mutableStateOf("")
        private set

    var categoria by mutableStateOf(categoriasDisponibles.value.firstOrNull() ?: "Comida")
        private set

    var metodoPago by mutableStateOf(metodosPagoDisponibles.value.firstOrNull() ?: "Efectivo")
        private set

    var idEnEdicion by mutableStateOf<Int?>(null)
        private set

    var errorMonto by mutableStateOf<String?>(null)
        private set

    var errorConcepto by mutableStateOf<String?>(null)
        private set

    var errorNota by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf("Aún no hay gastos registrados")
        private set

    var esError by mutableStateOf(false)
        private set

    var totalRegistros by mutableIntStateOf(0)
        private set

    private var mensajeTocadoPorUsuario = false

    init {
        vmScope.launch {
            incidencias.collect { lista ->
                if (!mensajeTocadoPorUsuario) {
                    mensaje = if (lista.isEmpty()) {
                        "Aún no hay gastos registrados"
                    } else {
                        "Historial sincronizado: ${lista.size} gasto(s) guardado(s)."
                    }
                }
            }
        }
    }

    fun actualizarConcepto(valor: String) {
        if (valor.length <= MAX_CONCEPTO_CHARS) {
            concepto = valor
            errorConcepto = null
        } else {
            concepto = valor.take(MAX_CONCEPTO_CHARS)
            errorConcepto = "Máximo $MAX_CONCEPTO_CHARS caracteres permitidos."
        }
        actualizarBanderaErrorGeneral()
    }

    fun actualizarMonto(valor: String) {
        if (valor.length <= MAX_MONTO_CHARS) {
            monto = valor
            errorMonto = null
        }
        actualizarBanderaErrorGeneral()
    }

    fun actualizarNota(valor: String) {
        if (valor.length <= MAX_NOTA_CHARS) {
            nota = valor
            errorNota = null
        } else {
            nota = valor.take(MAX_NOTA_CHARS)
            errorNota = "Máximo $MAX_NOTA_CHARS caracteres permitidos."
        }
        actualizarBanderaErrorGeneral()
    }

    fun agregarMontoRapido(incremento: Double) {
        val base = when (val res = validarMontoEstricto(monto, permitirVacioComoCero = true)) {
            is ResultadoValidacionMonto.Valido -> res.valor
            is ResultadoValidacionMonto.Error -> {
                errorMonto = res.mensaje
                actualizarBanderaErrorGeneral()
                return
            }
        }
        val nuevo = (base + incremento).coerceAtMost(MAX_MONTO_VALOR)
        monto = String.format(Locale.US, "%.2f", nuevo)
        errorMonto = null
        actualizarBanderaErrorGeneral()
    }

    fun seleccionarCategoria(nuevaCategoria: String) {
        categoria = nuevaCategoria
    }

    fun seleccionarMetodoPago(nuevoMetodo: String) {
        metodoPago = nuevoMetodo
    }

    fun cargarRegistroEnFormulario(registro: Incidencia, comoEdicion: Boolean = false) {
        concepto = registro.concepto.take(MAX_CONCEPTO_CHARS)
        monto = registro.montoFormateado
        nota = registro.nota.take(MAX_NOTA_CHARS)
        categoria = registro.categoria
        metodoPago = registro.metodoPago
        idEnEdicion = if (comoEdicion) registro.id else null
        limpiarErroresCampos()
        mensajeTocadoPorUsuario = true
        mensaje = if (comoEdicion) {
            "Editando registro #${registro.id}."
        } else {
            "Datos cargados desde el registro #${registro.id}."
        }
    }

    fun cancelarEdicion() {
        idEnEdicion = null
        limpiarFormulario()
    }

    fun registrarGasto(onSuccess: (String) -> Unit = {}) {
        mensajeTocadoPorUsuario = true
        limpiarErroresCampos()

        var hayErrores = false
        val validacionMonto = validarMontoEstricto(monto)
        val montoNumerico = when (validacionMonto) {
            is ResultadoValidacionMonto.Valido -> validacionMonto.valor
            is ResultadoValidacionMonto.Error -> {
                errorMonto = validacionMonto.mensaje
                hayErrores = true
                0.0
            }
        }

        val conceptoLimpio = concepto.trim()
        if (conceptoLimpio.isEmpty()) {
            errorConcepto = "Ingresa un concepto para identificar este gasto."
            hayErrores = true
        } else if (conceptoLimpio.length > MAX_CONCEPTO_CHARS) {
            errorConcepto = "El concepto no puede exceder $MAX_CONCEPTO_CHARS caracteres."
            hayErrores = true
        }

        val notaLimpia = nota.trim()
        if (notaLimpia.length > MAX_NOTA_CHARS) {
            errorNota = "La nota no puede exceder $MAX_NOTA_CHARS caracteres."
            hayErrores = true
        }

        if (hayErrores) {
            esError = true
            mensaje = "Revisa los campos marcados."
            return
        }

        val montoFormateado = String.format(Locale.US, "%.2f", montoNumerico)
        val categoriaActual = categoria.ifBlank { categoriasDisponibles.value.firstOrNull() ?: "Comida" }
        val metodoActual = metodoPago.ifBlank { metodosPagoDisponibles.value.firstOrNull() ?: "Efectivo" }
        val ahoraMillis = System.currentTimeMillis()
        val fechaActual = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(ahoraMillis))
        val edicionId = idEnEdicion

        viewModelScope.launch {
            try {
                val feedback: String
                if (edicionId != null) {
                    val original = repository.obtenerPorId(edicionId)
                    val actualizado = Incidencia(
                        id = edicionId,
                        concepto = conceptoLimpio,
                        monto = montoNumerico,
                        categoria = categoriaActual,
                        metodoPago = metodoActual,
                        diagnostico = original?.diagnostico ?: fechaActual,
                        nota = notaLimpia,
                        fechaMillis = original?.fechaMillis?.takeIf { it > 0L } ?: ahoraMillis
                    )
                    repository.actualizar(actualizado)
                    Log.d("TPIS1_ROOM", "Registro #$edicionId actualizado en SQLite")
                    feedback = "Gasto actualizado: $conceptoLimpio ($$montoFormateado)"
                } else {
                    repository.insertar(
                        Incidencia(
                            concepto = conceptoLimpio,
                            monto = montoNumerico,
                            categoria = categoriaActual,
                            metodoPago = metodoActual,
                            diagnostico = fechaActual,
                            nota = notaLimpia,
                            fechaMillis = ahoraMillis
                        )
                    )
                    Log.d("TPIS1_ROOM", "Registro guardado en SQLite: $conceptoLimpio ($fechaActual)")
                    totalRegistros++
                    feedback = "Gasto guardado: $conceptoLimpio ($$montoFormateado)"
                }
                concepto = ""
                monto = ""
                nota = ""
                idEnEdicion = null
                limpiarErroresCampos()
                mensaje = feedback
                onSuccess(feedback)
            } catch (e: Exception) {
                Log.e("TPIS1_ROOM", "Error al guardar en Room", e)
                errorConcepto = "No se pudo guardar en la base de datos: ${e.message}"
                esError = true
            }
        }
    }

    fun registrarGastoRapidoPreset(
        preset: GastoRapidoPreset,
        onSuccess: (String) -> Unit = {}
    ) {
        if (preset.monto <= 0.0) return
        mensajeTocadoPorUsuario = true
        val limpio = preset.concepto.trim().take(MAX_CONCEPTO_CHARS).ifBlank { "Gasto rápido" }
        val ahoraMillis = System.currentTimeMillis()
        val fechaActual = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(ahoraMillis))
        val montoTexto = String.format(Locale.US, "%.2f", preset.monto)

        viewModelScope.launch {
            try {
                repository.insertar(
                    Incidencia(
                        concepto = limpio,
                        monto = preset.monto,
                        categoria = preset.categoria,
                        metodoPago = preset.metodoPago,
                        diagnostico = fechaActual,
                        nota = "Gasto rápido",
                        fechaMillis = ahoraMillis
                    )
                )
                totalRegistros++
                val feedback = "Gasto rápido guardado: $limpio ($$montoTexto)"
                mensaje = feedback
                esError = false
                onSuccess(feedback)
            } catch (e: Exception) {
                mensaje = "Error en registro rápido: ${e.message}"
                esError = true
            }
        }
    }

    fun actualizarGastoRapido(
        id: Int,
        nuevoConcepto: String,
        nuevoMontoTexto: String,
        nuevaCategoria: String,
        nuevoMetodoPago: String
    ): Pair<String?, String?> {
        val conceptoLimpio = nuevoConcepto.trim()
        val errConcepto = when {
            conceptoLimpio.isEmpty() -> "Ingresa un nombre para el gasto rápido."
            conceptoLimpio.length > MAX_CONCEPTO_CHARS -> "Máximo $MAX_CONCEPTO_CHARS caracteres."
            else -> null
        }

        val validacionMonto = validarMontoEstricto(nuevoMontoTexto)
        val errMonto = (validacionMonto as? ResultadoValidacionMonto.Error)?.mensaje

        if (errConcepto != null || errMonto != null) {
            return errConcepto to errMonto
        }

        val valorMonto = (validacionMonto as ResultadoValidacionMonto.Valido).valor
        val actual = gastosRapidos.value
        val nuevaLista = actual.map { preset ->
            if (preset.id == id) {
                preset.copy(
                    concepto = conceptoLimpio,
                    monto = valorMonto,
                    categoria = nuevaCategoria,
                    metodoPago = nuevoMetodoPago
                )
            } else {
                preset
            }
        }
        guardarListaGastosRapidos(nuevaLista)
        return null to null
    }

    fun restablecerGastosRapidos() {
        guardarListaGastosRapidos(PreferenciasManager.DEFAULT_GASTOS_RAPIDOS)
    }

    private fun guardarListaGastosRapidos(lista: List<GastoRapidoPreset>) {
        if (preferencias != null) {
            preferencias.guardarGastosRapidos(lista)
        } else {
            _gastosRapidosFallback.value = lista
        }
    }

    // --- Personalización de Categorías ---
    fun agregarCategoria(nombreRaw: String): String? {
        val nombre = nombreRaw.trim()
        if (nombre.isEmpty()) return "Escribe un nombre para la categoría."
        if (nombre.length > MAX_OPCION_CHARS) return "Máximo $MAX_OPCION_CHARS caracteres."
        val actual = categoriasDisponibles.value
        if (actual.any { it.equals(nombre, ignoreCase = true) }) {
            return "La categoría \"$nombre\" ya existe."
        }
        val nuevaLista = actual + nombre
        guardarListaCategorias(nuevaLista)
        categoria = nombre
        return null
    }

    fun eliminarCategoria(nombre: String): String? {
        val actual = categoriasDisponibles.value
        if (actual.size <= 1) return "Debes conservar al menos una categoría."
        val nuevaLista = actual.filterNot { it == nombre }
        guardarListaCategorias(nuevaLista)
        if (categoria == nombre) {
            categoria = nuevaLista.first()
        }
        if (_filtro.value.categoria == nombre) {
            _filtro.value = _filtro.value.copy(categoria = null)
        }
        return null
    }

    private fun guardarListaCategorias(lista: List<String>) {
        if (preferencias != null) {
            preferencias.guardarCategorias(lista)
        } else {
            _categoriasFallback.value = lista
        }
    }

    // --- Personalización de Métodos de Pago ---
    fun agregarMetodoPago(nombreRaw: String): String? {
        val nombre = nombreRaw.trim()
        if (nombre.isEmpty()) return "Escribe un nombre para el método de pago."
        if (nombre.length > MAX_OPCION_CHARS) return "Máximo $MAX_OPCION_CHARS caracteres."
        val actual = metodosPagoDisponibles.value
        if (actual.any { it.equals(nombre, ignoreCase = true) }) {
            return "El método \"$nombre\" ya existe."
        }
        val nuevaLista = actual + nombre
        guardarListaMetodosPago(nuevaLista)
        metodoPago = nombre
        return null
    }

    fun eliminarMetodoPago(nombre: String): String? {
        val actual = metodosPagoDisponibles.value
        if (actual.size <= 1) return "Debes conservar al menos un método de pago."
        val nuevaLista = actual.filterNot { it == nombre }
        guardarListaMetodosPago(nuevaLista)
        if (metodoPago == nombre) {
            metodoPago = nuevaLista.first()
        }
        if (_filtro.value.metodoPago == nombre) {
            _filtro.value = _filtro.value.copy(metodoPago = null)
        }
        return null
    }

    private fun guardarListaMetodosPago(lista: List<String>) {
        if (preferencias != null) {
            preferencias.guardarMetodosPago(lista)
        } else {
            _metodosFallback.value = lista
        }
    }

    // --- Presupuesto mensual con validación estricta (no desactiva por error de formato) ---
    fun guardarPresupuestoDesdeTexto(texto: String): String? {
        return when (val resultado = validarMontoEstricto(texto)) {
            is ResultadoValidacionMonto.Valido -> {
                actualizarPresupuestoMensual(resultado.valor)
                null
            }
            is ResultadoValidacionMonto.Error -> resultado.mensaje
        }
    }

    fun desactivarPresupuesto() {
        actualizarPresupuestoMensual(0.0)
    }

    fun actualizarPresupuestoMensual(montoLimite: Double) {
        val valorSeguro = montoLimite.coerceAtLeast(0.0)
        if (preferencias != null) {
            preferencias.guardarPresupuestoMensual(valorSeguro)
        } else {
            _presupuestoFallback.value = valorSeguro
        }
    }

    fun eliminarRegistro(registro: Incidencia) {
        mensajeTocadoPorUsuario = true
        viewModelScope.launch {
            try {
                repository.eliminar(registro)
                _ultimoEliminado.value = registro
                if (idEnEdicion == registro.id) {
                    idEnEdicion = null
                }
                mensaje = "Registro #${registro.id} (${registro.concepto}) eliminado."
                esError = false
            } catch (e: Exception) {
                Log.e("TPIS1_ROOM", "Error al eliminar en Room", e)
                mensaje = "Error al eliminar registro: ${e.message}"
                esError = true
            }
        }
    }

    fun deshacerEliminacion() {
        val eliminado = _ultimoEliminado.value ?: return
        _ultimoEliminado.value = null
        mensajeTocadoPorUsuario = true
        viewModelScope.launch {
            try {
                repository.insertar(eliminado)
                mensaje = "Registro #${eliminado.id} restaurado."
                esError = false
            } catch (e: Exception) {
                Log.e("TPIS1_ROOM", "Error al restaurar registro", e)
                mensaje = "No se pudo restaurar el registro: ${e.message}"
                esError = true
            }
        }
    }

    fun descartarUltimoEliminado() {
        _ultimoEliminado.value = null
    }

    fun limpiarFormulario() {
        mensajeTocadoPorUsuario = true
        concepto = ""
        monto = ""
        nota = ""
        categoria = categoriasDisponibles.value.firstOrNull() ?: "Comida"
        metodoPago = metodosPagoDisponibles.value.firstOrNull() ?: "Efectivo"
        idEnEdicion = null
        limpiarErroresCampos()
    }

    // --- Filtros y búsqueda ---
    fun actualizarBusqueda(texto: String) {
        _filtro.value = _filtro.value.copy(busqueda = texto)
    }

    fun filtrarPorCategoria(cat: String?) {
        _filtro.value = _filtro.value.copy(categoria = cat)
    }

    fun filtrarPorMetodoPago(metodo: String?) {
        _filtro.value = _filtro.value.copy(metodoPago = metodo)
    }

    fun filtrarPorRango(rango: RangoFecha) {
        _filtro.value = _filtro.value.copy(rangoFecha = rango)
    }

    fun cambiarOrden(orden: OrdenGasto) {
        _filtro.value = _filtro.value.copy(orden = orden)
    }

    fun limpiarFiltros() {
        _filtro.value = FiltroGastos()
    }

    // --- Perfil y Personalización de Usuario ---
    fun guardarPerfilUsuario(
        nombreRaw: String,
        aliasRaw: String,
        ocupacionRaw: String,
        objetivoRaw: String,
        avatarColorIndex: Int
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        val nombreLimpio = nombreRaw.trim()
        val aliasLimpio = aliasRaw.trim()
        val ocupacionLimpia = ocupacionRaw.trim()
        val objetivoLimpio = objetivoRaw.trim()

        if (nombreLimpio.isEmpty()) {
            errores["nombre"] = "Ingresa tu nombre para identificar el perfil."
        } else if (nombreLimpio.length > MAX_NOMBRE_CHARS) {
            errores["nombre"] = "El nombre no puede exceder $MAX_NOMBRE_CHARS caracteres."
        }

        if (aliasLimpio.length > MAX_ALIAS_CHARS) {
            errores["alias"] = "El alias no puede exceder $MAX_ALIAS_CHARS caracteres."
        }

        if (ocupacionLimpia.length > MAX_OCUPACION_CHARS) {
            errores["ocupacion"] = "La ocupación no puede exceder $MAX_OCUPACION_CHARS caracteres."
        }

        if (objetivoLimpio.length > MAX_OBJETIVO_CHARS) {
            errores["objetivo"] = "El objetivo no puede exceder $MAX_OBJETIVO_CHARS caracteres."
        }

        if (errores.isNotEmpty()) return errores

        val nuevoPerfil = PerfilUsuario(
            nombre = nombreLimpio,
            alias = aliasLimpio,
            ocupacion = ocupacionLimpia,
            objetivoFinanciero = objetivoLimpio,
            avatarColorIndex = avatarColorIndex.coerceIn(0, 4)
        )
        if (preferencias != null) {
            preferencias.guardarPerfilUsuario(nuevoPerfil)
        } else {
            _perfilFallback.value = nuevoPerfil
        }
        return emptyMap()
    }

    /**
     * Elimina todos los gastos registrados en Room pero conserva el perfil y preferencias.
     */
    fun borrarTodosLosGastos(onDone: () -> Unit = {}) {
        mensajeTocadoPorUsuario = true
        vmScope.launch {
            try {
                repository.eliminarTodos()
                _ultimoEliminado.value = null
                _filtro.value = FiltroGastos()
                limpiarFormulario()
                totalRegistros = 0
                mensaje = "Se eliminaron todos los gastos registrados."
                esError = false
                onDone()
            } catch (e: Exception) {
                Log.e("TPIS1_ROOM", "Error al borrar todos los gastos", e)
                mensaje = "No se pudieron borrar los gastos: ${e.message}"
                esError = true
            }
        }
    }

    /**
     * Borra completamente el usuario, todos los gastos y toda la personalización local.
     */
    fun borrarUsuarioYDatos(onDone: () -> Unit = {}) {
        mensajeTocadoPorUsuario = true
        vmScope.launch {
            try {
                repository.eliminarTodos()
                if (preferencias != null) {
                    preferencias.restablecerTodo()
                } else {
                    _perfilFallback.value = PerfilUsuario()
                    _presupuestoFallback.value = 0.0
                    _categoriasFallback.value = PreferenciasManager.DEFAULT_CATEGORIAS
                    _metodosFallback.value = PreferenciasManager.DEFAULT_METODOS_PAGO
                    _gastosRapidosFallback.value = PreferenciasManager.DEFAULT_GASTOS_RAPIDOS
                }
                _ultimoEliminado.value = null
                _filtro.value = FiltroGastos()
                limpiarFormulario()
                totalRegistros = 0
                mensaje = "Perfil y datos eliminados correctamente."
                esError = false
                onDone()
            } catch (e: Exception) {
                Log.e("TPIS1_ROOM", "Error al borrar usuario y datos", e)
                mensaje = "No se pudieron eliminar los datos: ${e.message}"
                esError = true
            }
        }
    }

    // --- Tema ---
    fun alternarModoOscuro() {
        val nuevoValor = !esModoOscuro.value
        if (preferencias != null) {
            preferencias.guardarModoOscuro(nuevoValor)
        } else {
            _modoOscuroFallback.value = nuevoValor
        }
    }

    // --- Exportación ---
    fun obtenerResumenParaCompartir(gastosVisibles: List<Incidencia>? = null): String {
        val filtroActual = _filtro.value
        val listaAExportar = gastosVisibles ?: aplicarFiltrosYOrden(incidencias.value, filtroActual)
        val filtrosActivos = buildList {
            if (filtroActual.busqueda.isNotBlank()) {
                add("Búsqueda: \"${filtroActual.busqueda.trim()}\"")
            }
            filtroActual.categoria?.let { add("Categoría: $it") }
            filtroActual.metodoPago?.let { add("Método de pago: $it") }
            when (filtroActual.rangoFecha) {
                RangoFecha.HOY -> add("Tiempo: Hoy")
                RangoFecha.ULTIMOS_7_DIAS -> add("Tiempo: Últimos 7 días")
                RangoFecha.TODOS -> Unit
            }
            when (filtroActual.orden) {
                OrdenGasto.MAYOR_MONTO -> add("Orden: Mayor monto")
                OrdenGasto.MENOR_MONTO -> add("Orden: Menor monto")
                OrdenGasto.MAS_RECIENTE -> Unit
            }
        }
        return repository.generarResumenTexto(
            gastos = listaAExportar,
            presupuesto = presupuestoMensual.value,
            filtrosActivos = filtrosActivos
        )
    }

    private fun limpiarErroresCampos() {
        errorMonto = null
        errorConcepto = null
        errorNota = null
        esError = false
    }

    private fun actualizarBanderaErrorGeneral() {
        esError = errorMonto != null || errorConcepto != null || errorNota != null
    }

    private fun aplicarFiltrosYOrden(lista: List<Incidencia>, f: FiltroGastos): List<Incidencia> {
        val query = f.busqueda.trim().lowercase(Locale.getDefault())
        val ahora = System.currentTimeMillis()
        val inicioHoy = inicioDelDiaMillis(ahora)
        val hace7Dias = inicioHoy - (6L * 24L * 60L * 60L * 1000L)

        val filtrada = lista.filter { item ->
            val coincideTexto = query.isEmpty() ||
                item.concepto.lowercase(Locale.getDefault()).contains(query) ||
                item.nota.lowercase(Locale.getDefault()).contains(query) ||
                item.categoria.lowercase(Locale.getDefault()).contains(query) ||
                item.metodoPago.lowercase(Locale.getDefault()).contains(query)

            val coincideCategoria = f.categoria == null || item.categoria == f.categoria
            val coincideMetodo = f.metodoPago == null || item.metodoPago == f.metodoPago

            val fechaItem = item.fechaMillis
            val coincideRango = when (f.rangoFecha) {
                RangoFecha.TODOS -> true
                RangoFecha.HOY -> fechaItem == 0L || fechaItem >= inicioHoy
                RangoFecha.ULTIMOS_7_DIAS -> fechaItem == 0L || fechaItem >= hace7Dias
            }

            coincideTexto && coincideCategoria && coincideMetodo && coincideRango
        }

        return when (f.orden) {
            OrdenGasto.MAS_RECIENTE -> filtrada.sortedByDescending { it.id }
            OrdenGasto.MAYOR_MONTO -> filtrada.sortedByDescending { it.monto }
            OrdenGasto.MENOR_MONTO -> filtrada.sortedBy { it.monto }
        }
    }

    private fun inicioDelDiaMillis(tiempoMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = tiempoMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    companion object {
        const val MAX_CONCEPTO_CHARS = 50
        const val MAX_NOTA_CHARS = 160
        const val MAX_OPCION_CHARS = 20
        const val MAX_MONTO_CHARS = 12
        const val MAX_MONTO_VALOR = 999_999_999.99
        const val MAX_NOMBRE_CHARS = 30
        const val MAX_ALIAS_CHARS = 24
        const val MAX_OCUPACION_CHARS = 35
        const val MAX_OBJETIVO_CHARS = 70

        private val MONTO_REGEX = Regex("^\\d+(\\.\\d{1,2})?$")

        /**
         * Valida estrictamente una cantidad numérica mediante try/catch y formato decimal.
         * Rechaza entradas corruptas como "100..1", "12.3.4", texto, negativos o más de 2 decimales.
         */
        fun validarMontoEstricto(
            raw: String,
            permitirVacioComoCero: Boolean = false
        ): ResultadoValidacionMonto {
            val limpio = raw.trim()
            if (limpio.isEmpty()) {
                return if (permitirVacioComoCero) {
                    ResultadoValidacionMonto.Valido(0.0)
                } else {
                    ResultadoValidacionMonto.Error("Ingresa una cantidad válida.")
                }
            }

            val normalizado = limpio.replace(",", ".")
            if (normalizado.count { it == '.' } > 1) {
                return ResultadoValidacionMonto.Error(
                    "Cantidad no reconocida (\"$limpio\"). Usa solo un punto decimal, ej. 100.50."
                )
            }

            if (normalizado.startsWith("-")) {
                return ResultadoValidacionMonto.Error("La cantidad debe ser mayor a 0.")
            }

            val partes = normalizado.split(".")
            if (partes.size == 2 && partes[1].length > 2) {
                return ResultadoValidacionMonto.Error("Usa máximo 2 decimales, ej. 100.50.")
            }

            if (!MONTO_REGEX.matches(normalizado)) {
                return ResultadoValidacionMonto.Error(
                    "Cantidad no reconocida (\"$limpio\"). Ingresa solo números, ej. 100.50."
                )
            }

            return try {
                val valor = normalizado.toDouble()
                when {
                    valor.isNaN() || valor.isInfinite() ->
                        ResultadoValidacionMonto.Error("Cantidad numérica no válida.")
                    valor <= 0.0 ->
                        ResultadoValidacionMonto.Error("La cantidad debe ser mayor a $0.00.")
                    valor > MAX_MONTO_VALOR ->
                        ResultadoValidacionMonto.Error("La cantidad excede el límite permitido.")
                    else ->
                        ResultadoValidacionMonto.Valido(valor)
                }
            } catch (_: NumberFormatException) {
                ResultadoValidacionMonto.Error(
                    "No se reconoce la cantidad \"$limpio\". Verifica el número ingresado."
                )
            }
        }
    }
}

class RegistroIncidenciasViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        val dao = AppDatabase.getInstance(appContext).incidenciaDao()
        val repository = GastoRepository(dao)
        val preferencias = PreferenciasManager(appContext)
        return RegistroIncidenciasViewModel(repository, preferencias) as T
    }
}
