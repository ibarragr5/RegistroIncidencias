package sv.edu.utec.etps1.registroincidencias

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import java.util.Locale
import kotlin.math.sqrt

// ============================================================================
// Persistencia local con Room (Entity, DAO y Database)
// ============================================================================
@Entity
data class Incidencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val concepto: String,
    val monto: String,
    val categoria: String,
    val metodoPago: String,
    val diagnostico: String
)

@Dao
interface IncidenciaDao {
    @Insert
    suspend fun insertar(incidencia: Incidencia)

    @Query("SELECT * FROM Incidencia ORDER BY id DESC")
    fun listar(): Flow<List<Incidencia>>
}

@Database(entities = [Incidencia::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidenciaDao(): IncidenciaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "registro_incidencias_db"
                )
                    .setJournalMode(JournalMode.TRUNCATE)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ============================================================================
// Contenedor de estado (ViewModel) conectado al DAO de Room
// ============================================================================
class RegistroIncidenciasViewModel(
    private val dao: IncidenciaDao? = null
) : ViewModel() {

    val incidencias: StateFlow<List<Incidencia>> = (dao?.listar() ?: emptyFlow())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    var concepto by mutableStateOf("")
        private set

    var monto by mutableStateOf("")
        private set

    var categoria by mutableStateOf("Comida")
        private set

    var metodoPago by mutableStateOf("Efectivo")
        private set

    var mensaje by mutableStateOf("Aún no hay gastos registrados")
        private set

    var esError by mutableStateOf(false)
        private set

    var totalRegistros by mutableStateOf(0)
        private set

    fun actualizarConcepto(valor: String) {
        concepto = valor
        if (esError) esError = false
    }

    fun actualizarMonto(valor: String) {
        monto = valor
        if (esError) esError = false
    }

    fun seleccionarCategoria(nuevaCategoria: String) {
        categoria = nuevaCategoria
    }

    fun seleccionarMetodoPago(nuevoMetodo: String) {
        metodoPago = nuevoMetodo
    }

    fun registrarGasto(estadoMovimiento: String) {
        if (concepto.isBlank() || monto.isBlank()) {
            mensaje = "Ingresa tanto el concepto como el monto gastado."
            esError = true
            return
        }

        val montoNumerico = monto.trim().toDoubleOrNull()
        if (montoNumerico == null || montoNumerico <= 0.0) {
            mensaje = "Ingresa un monto numérico válido mayor a 0."
            esError = true
            return
        }

        val conceptoLimpio = concepto.trim()
        val montoFormateado = String.format(Locale.US, "%.2f", montoNumerico)
        val categoriaActual = categoria
        val metodoActual = metodoPago

        viewModelScope.launch {
            try {
                dao?.insertar(
                    Incidencia(
                        concepto = conceptoLimpio,
                        monto = montoFormateado,
                        categoria = categoriaActual,
                        metodoPago = metodoActual,
                        diagnostico = estadoMovimiento
                    )
                )
                Log.d("TPIS1_ROOM", "Registro guardado en SQLite: $conceptoLimpio")
                totalRegistros++
                mensaje = "Gasto registrado correctamente:\n" +
                        "• Concepto: $conceptoLimpio\n" +
                        "• Monto: $$montoFormateado\n" +
                        "• Categoría: $categoriaActual\n" +
                        "• Pago: $metodoActual\n" +
                        "• Diagnóstico: $estadoMovimiento"
                esError = false
            } catch (e: Exception) {
                Log.e("TPIS1_ROOM", "Error al guardar en Room", e)
                mensaje = "Error al guardar en base de datos: ${e.message}"
                esError = true
            }
        }
    }

    fun limpiarFormulario() {
        concepto = ""
        monto = ""
        categoria = "Comida"
        metodoPago = "Efectivo"
        mensaje = "Aún no hay gastos registrados"
        esError = false
    }
}

// ============================================================================
// Activity principal e inyección única de AppDatabase
// ============================================================================
class MainActivity : ComponentActivity() {
    private val tag = "TPIS1_LIFECYCLE"

    private val vm: RegistroIncidenciasViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val dao = AppDatabase.getInstance(applicationContext).incidenciaDao()
                return RegistroIncidenciasViewModel(dao) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate")
        setContent {
            RegistroIncidenciasTheme {
                RegistroIncidenciasApp(vm = vm)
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

@Preview(showBackground = true)
@Composable
fun RegistroIncidenciasPreview() {
    RegistroIncidenciasTheme {
        RegistroIncidenciasApp(vm = RegistroIncidenciasViewModel())
    }
}

// ============================================================================
// Interfaz de usuario (Jetpack Compose)
// ============================================================================
@Composable
fun RegistroIncidenciasApp(vm: RegistroIncidenciasViewModel) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val registrosGuardados by vm.incidencias.collectAsState()

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    var sensorDisponible by remember { mutableStateOf(accelerometer != null) }
    var ejeX by remember { mutableStateOf(0f) }
    var ejeY by remember { mutableStateOf(0f) }
    var ejeZ by remember { mutableStateOf(0f) }
    var estadoMovimiento by remember { mutableStateOf("Dispositivo en reposo") }

    DisposableEffect(accelerometer) {
        if (accelerometer == null) {
            sensorDisponible = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                private var ultimaActualizacionMs = 0L

                override fun onSensorChanged(event: SensorEvent) {
                    val ahora = System.currentTimeMillis()
                    if (ahora - ultimaActualizacionMs < 350L) return
                    ultimaActualizacionMs = ahora

                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    ejeX = x
                    ejeY = y
                    ejeZ = z

                    val magnitud = sqrt((x * x + y * y + z * z).toDouble())
                    estadoMovimiento = when {
                        magnitud > 13.5 -> "Movimiento brusco o sacudida"
                        magnitud > 10.5 -> "En movimiento moderado"
                        else -> "Dispositivo en reposo estable"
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

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Control de Gastos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        AssistChip(
            onClick = { },
            label = {
                Text("Gastos registrados: ${registrosGuardados.size}")
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Diagnóstico del dispositivo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sensor: Acelerómetro",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (sensorDisponible) {
                    Text(
                        text = "Valores: X: ${"%.2f".format(ejeX)} | Y: ${"%.2f".format(ejeY)} | Z: ${"%.2f".format(ejeZ)} m/s²",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Estado: $estadoMovimiento",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "Acelerómetro físico no disponible en este entorno.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.concepto,
            onValueChange = vm::actualizarConcepto,
            label = { Text("Concepto del gasto (ej. Almuerzo)") },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        keyboardController?.show()
                    }
                },
            isError = vm.esError && vm.concepto.isBlank(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = vm.monto,
            onValueChange = vm::actualizarMonto,
            label = { Text("Monto gastado ($)") },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        keyboardController?.show()
                    }
                },
            isError = vm.esError && vm.monto.isBlank(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Categoría:",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.Start)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Comida", "Transporte", "Servicios", "Ocio").forEach { item ->
                FilterChip(
                    selected = vm.categoria == item,
                    onClick = { vm.seleccionarCategoria(item) },
                    label = { Text(item) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Método de pago (toca para seleccionar):",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Efectivo", "Tarjeta").forEach { metodo ->
                val seleccionado = vm.metodoPago == metodo
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vm.seleccionarMetodoPago(metodo) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionado) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    border = if (seleccionado) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = metodo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (seleccionado) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    vm.registrarGasto(estadoMovimiento)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Registrar Gasto")
            }

            OutlinedButton(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    vm.limpiarFormulario()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Limpiar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (vm.esError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Text(
                text = vm.mensaje,
                modifier = Modifier.padding(14.dp),
                color = if (vm.esError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Historial de gastos (${registrosGuardados.size})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (registrosGuardados.isEmpty()) {
            Text(
                text = "Aún no hay gastos registrados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )
        } else {
            registrosGuardados.forEach { registro ->
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${registro.id} • ${registro.concepto}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$${registro.monto}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Categoría: ${registro.categoria} | Pago: ${registro.metodoPago}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Diagnóstico: ${registro.diagnostico}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
