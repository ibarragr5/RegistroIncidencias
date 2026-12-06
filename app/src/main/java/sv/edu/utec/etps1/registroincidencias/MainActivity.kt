package sv.edu.utec.etps1.registroincidencias

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.ui.components.BudgetConfigDialog
import sv.edu.utec.etps1.registroincidencias.ui.components.CheckVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.CloseVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.DashboardNavIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ExpenseDetailSheet
import sv.edu.utec.etps1.registroincidencias.ui.components.ExpenseFormSheet
import sv.edu.utec.etps1.registroincidencias.ui.components.HistoryNavIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ManageCustomOptionsDialog
import sv.edu.utec.etps1.registroincidencias.ui.components.PlusVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ProfileNavIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.QuickExpenseDialog
import sv.edu.utec.etps1.registroincidencias.ui.components.SplashScreenOverlay
import sv.edu.utec.etps1.registroincidencias.ui.components.TrashVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.screens.DashboardScreen
import sv.edu.utec.etps1.registroincidencias.ui.screens.HistoryScreen
import sv.edu.utec.etps1.registroincidencias.ui.screens.ProfileScreen
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberSuccess
import sv.edu.utec.etps1.registroincidencias.ui.theme.DarkVoid
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan
import sv.edu.utec.etps1.registroincidencias.ui.theme.ObsidianBlack
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import sv.edu.utec.etps1.registroincidencias.ui.theme.SoftAlabaster
import sv.edu.utec.etps1.registroincidencias.ui.theme.THEME_TRANSITION_DURATION_MS
import sv.edu.utec.etps1.registroincidencias.viewmodel.RegistroIncidenciasViewModel
import sv.edu.utec.etps1.registroincidencias.viewmodel.RegistroIncidenciasViewModelFactory
import kotlin.math.sqrt

private enum class AppTab {
    RESUMEN,
    MOVIMIENTOS,
    PERFIL
}

class MainActivity : ComponentActivity() {
    private val tag = "TPIS1_LIFECYCLE"

    private val vm: RegistroIncidenciasViewModel by viewModels {
        RegistroIncidenciasViewModelFactory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate")
        enableEdgeToEdge()

        // Entrega instantánea y sin saltos al SplashScreenOverlay de Compose
        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            splashViewProvider.view.animate()
                .alpha(0f)
                .setDuration(140L)
                .withEndAction { splashViewProvider.remove() }
                .start()
        }

        setContent {
            val esModoOscuro by vm.esModoOscuro.collectAsState()
            var mostrarSplash by rememberSaveable { mutableStateOf(true) }

            LaunchedEffect(esModoOscuro, mostrarSplash) {
                val usarBarraOscura = mostrarSplash || esModoOscuro
                val barStyle = if (usarBarraOscura) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            RegistroIncidenciasTheme(darkTheme = esModoOscuro) {
                Box(modifier = Modifier.fillMaxSize()) {
                    RegistroIncidenciasApp(
                        vm = vm,
                        esModoOscuro = esModoOscuro,
                        onAlternarTema = vm::alternarModoOscuro
                    )

                    SplashScreenOverlay(
                        visible = mostrarSplash,
                        onFinished = { mostrarSplash = false }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "onDestroy")
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistroIncidenciasPreview() {
    var dark by remember { mutableStateOf(true) }
    RegistroIncidenciasTheme(darkTheme = dark) {
        RegistroIncidenciasApp(
            vm = RegistroIncidenciasViewModel(),
            esModoOscuro = dark,
            onAlternarTema = { dark = !dark }
        )
    }
}

@Composable
fun RegistroIncidenciasApp(
    vm: RegistroIncidenciasViewModel,
    esModoOscuro: Boolean = true,
    onAlternarTema: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val registrosGuardados by vm.incidencias.collectAsState()
    val registrosFiltrados by vm.incidenciasFiltradas.collectAsState()
    val categoriasDisponibles by vm.categoriasDisponibles.collectAsState()
    val metodosPagoDisponibles by vm.metodosPagoDisponibles.collectAsState()
    val gastosRapidos by vm.gastosRapidos.collectAsState()
    val perfilUsuario by vm.perfilUsuario.collectAsState()
    val totalGastado by vm.totalGastado.collectAsState()
    val totalesPorCategoria by vm.totalesPorCategoria.collectAsState()
    val filtroActual by vm.filtro.collectAsState()
    val estadoPresupuesto by vm.estadoPresupuesto.collectAsState()
    val ultimoEliminado by vm.ultimoEliminado.collectAsState()

    var tabActual by remember { mutableStateOf(AppTab.RESUMEN) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var registroDetalle by remember { mutableStateOf<Incidencia?>(null) }
    var mostrarDialogoPresupuesto by remember { mutableStateOf(false) }
    var mostrarGastoRapido by remember { mutableStateOf(false) }
    var gestionarCategoriasDesdePerfil by remember { mutableStateOf(false) }
    var gestionarMetodosDesdePerfil by remember { mutableStateOf(false) }

    // Snackbar con Deshacer al eliminar
    LaunchedEffect(ultimoEliminado) {
        val eliminado = ultimoEliminado ?: return@LaunchedEffect
        val resultado = snackbarHostState.showSnackbar(
            message = "Eliminado: ${eliminado.concepto}",
            actionLabel = "Deshacer",
            duration = SnackbarDuration.Short
        )
        if (resultado == SnackbarResult.ActionPerformed) {
            vm.deshacerEliminacion()
        } else {
            vm.descartarUltimoEliminado()
        }
    }

    val fondoBase by animateColorAsState(
        targetValue = if (esModoOscuro) ObsidianBlack else SoftAlabaster,
        animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing),
        label = "fondoBase"
    )
    val topGlowAlpha by animateFloatAsState(
        targetValue = if (esModoOscuro) 0.11f else 0.08f,
        animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing),
        label = "topGlowAlpha"
    )
    val bottomGlowAlpha by animateFloatAsState(
        targetValue = if (esModoOscuro) 0.14f else 0.06f,
        animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing),
        label = "bottomGlowAlpha"
    )

    // Onda radial luminosa que recorre la pantalla al cambiar entre modo oscuro y claro
    var temaPrevio by remember { mutableStateOf(esModoOscuro) }
    val themeWaveProgress = remember { Animatable(1f) }
    LaunchedEffect(esModoOscuro) {
        if (temaPrevio != esModoOscuro) {
            temaPrevio = esModoOscuro
            themeWaveProgress.snapTo(0f)
            themeWaveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
    }

    // Acelerómetro null-safe (Preview & dispositivo real)
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val accelerometer = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    var sensorDisponible by remember(accelerometer) { mutableStateOf(accelerometer != null) }
    var estadoMovimiento by remember { mutableStateOf("Sensor activo") }

    DisposableEffect(sensorManager, accelerometer) {
        if (sensorManager == null || accelerometer == null) {
            sensorDisponible = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                private var ultimaActualizacionMs = 0L
                private var ultimaSacudidaMs = 0L

                override fun onSensorChanged(event: SensorEvent) {
                    val ahora = System.currentTimeMillis()
                    if (ahora - ultimaActualizacionMs < 250L) return
                    ultimaActualizacionMs = ahora

                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val magnitud = sqrt((x * x + y * y + z * z).toDouble())
                    estadoMovimiento = when {
                        magnitud > 13.5 -> "Sacudida detectada"
                        magnitud > 10.5 -> "En movimiento"
                        else -> "Sensor activo"
                    }

                    if (magnitud > 16.5 && ahora - ultimaSacudidaMs > 2500L && !mostrarGastoRapido && !mostrarFormulario) {
                        ultimaSacudidaMs = ahora
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        mostrarGastoRapido = true
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    // Fondo ambiental radial sutil
    val infiniteTransition = rememberInfiniteTransition(label = "ambientGlow")
    val glowShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowShift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoBase)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topGlowCenter = Offset(
                x = size.width * (0.82f - 0.10f * glowShift),
                y = size.height * (0.08f + 0.04f * glowShift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = topGlowAlpha),
                        Color.Transparent
                    ),
                    center = topGlowCenter,
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = topGlowCenter
            )

            val bottomGlowCenter = Offset(
                x = size.width * (0.15f + 0.08f * glowShift),
                y = size.height * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DeepDiagonalBlue.copy(alpha = bottomGlowAlpha),
                        Color.Transparent
                    ),
                    center = bottomGlowCenter,
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = bottomGlowCenter
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    FintechGlassNotification(
                        snackbarData = data,
                        esModoOscuro = esModoOscuro
                    )
                }
            },
            bottomBar = {
                FloatingBottomBar(
                    tabActual = tabActual,
                    esModoOscuro = esModoOscuro,
                    onSelectTab = { tabActual = it },
                    onNuevoGasto = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (vm.idEnEdicion != null) vm.cancelarEdicion()
                        mostrarFormulario = true
                    }
                )
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = tabActual,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enterSlide = slideInHorizontally(
                        animationSpec = tween(320, easing = FastOutSlowInEasing),
                        initialOffsetX = { width -> if (forward) width / 5 else -width / 5 }
                    )
                    val exitSlide = slideOutHorizontally(
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        targetOffsetX = { width -> if (forward) -width / 6 else width / 6 }
                    )
                    (enterSlide + fadeIn(tween(300, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.97f, animationSpec = tween(300))) togetherWith
                        (exitSlide + fadeOut(tween(200, easing = FastOutSlowInEasing)))
                },
                label = "siliconValleyTabTransition"
            ) { tab ->
                when (tab) {
                    AppTab.RESUMEN -> DashboardScreen(
                        perfilUsuario = perfilUsuario,
                        registros = registrosGuardados,
                        totalGastado = totalGastado,
                        totalesPorCategoria = totalesPorCategoria,
                        estadoPresupuesto = estadoPresupuesto,
                        esModoOscuro = esModoOscuro,
                        sensorDisponible = sensorDisponible,
                        estadoMovimiento = estadoMovimiento,
                        contentPadding = innerPadding,
                        onAbrirPerfil = { tabActual = AppTab.PERFIL },
                        onAlternarTema = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAlternarTema()
                        },
                        onAbrirGastoRapido = { mostrarGastoRapido = true },
                        onConfigurarPresupuesto = { mostrarDialogoPresupuesto = true },
                        onVerTodoHistorial = { tabActual = AppTab.MOVIMIENTOS },
                        onSeleccionarRegistro = { registroDetalle = it },
                        onAbrirNuevoGasto = {
                            if (vm.idEnEdicion != null) vm.cancelarEdicion()
                            mostrarFormulario = true
                        }
                    )

                    AppTab.MOVIMIENTOS -> HistoryScreen(
                        registrosFiltrados = registrosFiltrados,
                        categoriasDisponibles = categoriasDisponibles,
                        metodosPagoDisponibles = metodosPagoDisponibles,
                        filtro = filtroActual,
                        esModoOscuro = esModoOscuro,
                        contentPadding = innerPadding,
                        onSeleccionarRegistro = { registroDetalle = it },
                        onEliminarRegistro = vm::eliminarRegistro,
                        onActualizarBusqueda = vm::actualizarBusqueda,
                        onFiltrarCategoria = vm::filtrarPorCategoria,
                        onFiltrarMetodo = vm::filtrarPorMetodoPago,
                        onFiltrarRango = vm::filtrarPorRango,
                        onCambiarOrden = vm::cambiarOrden,
                        onLimpiarFiltros = vm::limpiarFiltros,
                        onCompartirResumen = {
                            if (registrosFiltrados.isEmpty()) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "No hay movimientos con los filtros actuales para compartir",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            } else {
                                val resumen = vm.obtenerResumenParaCompartir(registrosFiltrados)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Resumen de Control de Gastos")
                                    putExtra(Intent.EXTRA_TEXT, resumen)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Compartir resumen"))
                            }
                        }
                    )

                    AppTab.PERFIL -> ProfileScreen(
                        perfil = perfilUsuario,
                        totalGastado = totalGastado,
                        cantidadRegistros = registrosGuardados.size,
                        presupuestoMensual = estadoPresupuesto.limite,
                        cantidadCategorias = categoriasDisponibles.size,
                        cantidadMetodos = metodosPagoDisponibles.size,
                        cantidadGastosRapidos = gastosRapidos.size,
                        esModoOscuro = esModoOscuro,
                        contentPadding = innerPadding,
                        onGuardarPerfil = vm::guardarPerfilUsuario,
                        onPerfilGuardado = { feedback ->
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = feedback,
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        onAlternarTema = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAlternarTema()
                        },
                        onConfigurarPresupuesto = { mostrarDialogoPresupuesto = true },
                        onAbrirGastosRapidos = { mostrarGastoRapido = true },
                        onGestionarCategorias = { gestionarCategoriasDesdePerfil = true },
                        onGestionarMetodosPago = { gestionarMetodosDesdePerfil = true },
                        onBorrarTodosLosGastos = {
                            vm.borrarTodosLosGastos {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Todos los gastos han sido eliminados",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        },
                        onBorrarUsuarioYDatos = {
                            vm.borrarUsuarioYDatos {
                                tabActual = AppTab.RESUMEN
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Usuario y todos los datos borrados",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }

        // Hoja modal enfocada: Nuevo / Editar gasto
        if (mostrarFormulario) {
            ExpenseFormSheet(
                vm = vm,
                esModoOscuro = esModoOscuro,
                onDismiss = {
                    mostrarFormulario = false
                    if (vm.idEnEdicion != null) vm.cancelarEdicion()
                },
                onSaved = { feedback ->
                    mostrarFormulario = false
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = feedback,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            )
        }

        // Hoja modal de detalle del movimiento
        val detalle = registroDetalle
        if (detalle != null) {
            ExpenseDetailSheet(
                registro = detalle,
                esModoOscuro = esModoOscuro,
                onDismiss = { registroDetalle = null },
                onEditar = {
                    vm.cargarRegistroEnFormulario(detalle, comoEdicion = true)
                    registroDetalle = null
                    mostrarFormulario = true
                },
                onDuplicar = {
                    vm.cargarRegistroEnFormulario(detalle, comoEdicion = false)
                    registroDetalle = null
                    mostrarFormulario = true
                },
                onEliminar = {
                    vm.eliminarRegistro(detalle)
                    registroDetalle = null
                }
            )
        }

        // Diálogo de presupuesto mensual con validación estricta (no desactiva por error)
        if (mostrarDialogoPresupuesto) {
            BudgetConfigDialog(
                presupuestoActual = estadoPresupuesto.limite,
                esModoOscuro = esModoOscuro,
                onDismiss = { mostrarDialogoPresupuesto = false },
                onValidarYGuardar = { texto ->
                    val error = vm.guardarPresupuestoDesdeTexto(texto)
                    if (error == null) {
                        mostrarDialogoPresupuesto = false
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Presupuesto mensual actualizado",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                    error
                },
                onDesactivarMeta = {
                    vm.desactivarPresupuesto()
                    mostrarDialogoPresupuesto = false
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Presupuesto mensual desactivado",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            )
        }

        // Diálogo de gastos rápidos personalizables
        if (mostrarGastoRapido) {
            QuickExpenseDialog(
                presets = gastosRapidos,
                categoriasDisponibles = categoriasDisponibles,
                metodosPagoDisponibles = metodosPagoDisponibles,
                esModoOscuro = esModoOscuro,
                onDismiss = { mostrarGastoRapido = false },
                onRegistrarPreset = { preset ->
                    mostrarGastoRapido = false
                    vm.registrarGastoRapidoPreset(preset) { feedback ->
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = feedback,
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                },
                onActualizarPreset = vm::actualizarGastoRapido,
                onRestablecerPresets = vm::restablecerGastosRapidos
            )
        }

        // Diálogo de gestión de categorías desde la pantalla de Personalización
        if (gestionarCategoriasDesdePerfil) {
            ManageCustomOptionsDialog(
                titulo = "Personalizar categorías",
                subtitulo = "Agrega o elimina categorías para organizar tus gastos.",
                placeholder = "Ej. Salud, Educación, Mascotas",
                opciones = categoriasDisponibles,
                esModoOscuro = esModoOscuro,
                onDismiss = { gestionarCategoriasDesdePerfil = false },
                onAgregar = vm::agregarCategoria,
                onEliminar = vm::eliminarCategoria
            )
        }

        // Diálogo de gestión de métodos de pago desde la pantalla de Personalización
        if (gestionarMetodosDesdePerfil) {
            ManageCustomOptionsDialog(
                titulo = "Personalizar métodos de pago",
                subtitulo = "Agrega billeteras, cuentas bancarias o tarjetas propias.",
                placeholder = "Ej. Chivo, PayPal, Débito",
                opciones = metodosPagoDisponibles,
                esModoOscuro = esModoOscuro,
                onDismiss = { gestionarMetodosDesdePerfil = false },
                onAgregar = vm::agregarMetodoPago,
                onEliminar = vm::eliminarMetodoPago
            )
        }

        // Onda radial sutil en primer plano durante la transición de tema oscuro <-> claro
        if (themeWaveProgress.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = themeWaveProgress.value
                val maxRadius = sqrt(size.width * size.width + size.height * size.height) * 1.15f
                val origin = Offset(x = size.width - 42.dp.toPx(), y = 56.dp.toPx())
                val currentRadius = (maxRadius * p).coerceAtLeast(1f)
                val waveAlpha = (1f - p) * if (esModoOscuro) 0.34f else 0.42f
                val waveColor = if (esModoOscuro) ElectricCyan else Color.White

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            waveColor.copy(alpha = waveAlpha * 0.35f),
                            waveColor.copy(alpha = waveAlpha),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = currentRadius
                    ),
                    radius = currentRadius,
                    center = origin
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    tabActual: AppTab,
    esModoOscuro: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onNuevoGasto: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val ctaEndColor by animateColorAsState(
        targetValue = if (esModoOscuro) ElectricCyan else Color(0xFF0284C7),
        animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing),
        label = "ctaEndColor"
    )
    val ctaContentColor by animateColorAsState(
        targetValue = if (esModoOscuro) DarkVoid else Color.White,
        animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing),
        label = "ctaContentColor"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surface.copy(alpha = if (esModoOscuro) 0.96f else 0.98f),
            border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = if (esModoOscuro) 0.7f else 0.95f)),
            shadowElevation = if (esModoOscuro) 8.dp else 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NavTabItem(
                    label = "Resumen",
                    selected = tabActual == AppTab.RESUMEN,
                    onClick = { onSelectTab(AppTab.RESUMEN) },
                    modifier = Modifier.weight(1f)
                ) { tint ->
                    DashboardNavIcon(tint = tint, sizeDp = 18.dp)
                }

                NavTabItem(
                    label = "Historial",
                    selected = tabActual == AppTab.MOVIMIENTOS,
                    onClick = { onSelectTab(AppTab.MOVIMIENTOS) },
                    modifier = Modifier.weight(1f)
                ) { tint ->
                    HistoryNavIcon(tint = tint, sizeDp = 18.dp)
                }

                NavTabItem(
                    label = "Perfil",
                    selected = tabActual == AppTab.PERFIL,
                    onClick = { onSelectTab(AppTab.PERFIL) },
                    modifier = Modifier.weight(1f)
                ) { tint ->
                    ProfileNavIcon(tint = tint, sizeDp = 18.dp)
                }

                Box(
                    modifier = Modifier
                        .size(width = 52.dp, height = 48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(DeepDiagonalBlue, ctaEndColor)
                            )
                        )
                        .clickable { onNuevoGasto() },
                    contentAlignment = Alignment.Center
                ) {
                    PlusVectorIcon(tint = ctaContentColor, sizeDp = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val tint by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "navTint"
    )
    val pillBg by animateColorAsState(
        targetValue = if (selected) colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "navPillBg"
    )

    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(pillBg)
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon(tint)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1
        )
    }
}

/**
 * Notificación flotante estilo Fintech Glass congruente con la barra flotante
 * y la estética de la app (reemplaza el pop-up genérico de Material).
 */
@Composable
private fun FintechGlassNotification(
    snackbarData: SnackbarData,
    esModoOscuro: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val msg = snackbarData.visuals.message
    val lower = msg.lowercase()
    val esDestructivo = lower.contains("eliminad") ||
        lower.contains("borrad") ||
        lower.contains("desactivad")

    val accentColor = if (esDestructivo) colorScheme.error else CyberSuccess
    val actionLabel = snackbarData.visuals.actionLabel

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surface.copy(alpha = if (esModoOscuro) 0.96f else 0.98f),
        border = BorderStroke(
            width = 1.dp,
            color = accentColor.copy(alpha = if (esModoOscuro) 0.45f else 0.35f)
        ),
        shadowElevation = if (esModoOscuro) 12.dp else 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (esModoOscuro) 0.16f else 0.09f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Badge circular con ícono vectorial semántico
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (esModoOscuro) 0.20f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (esDestructivo) {
                        TrashVectorIcon(tint = accentColor, sizeDp = 16.dp)
                    } else {
                        CheckVectorIcon(tint = accentColor, sizeDp = 17.dp)
                    }
                }

                // Mensaje principal
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Botón de acción pill (ej. "Deshacer") o cerrar sutil
                if (actionLabel != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorScheme.primary.copy(alpha = 0.16f))
                            .clickable { snackbarData.performAction() }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { snackbarData.dismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseVectorIcon(
                            tint = colorScheme.onSurfaceVariant,
                            sizeDp = 13.dp
                        )
                    }
                }
            }
        }
    }
}
