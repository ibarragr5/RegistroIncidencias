package sv.edu.utec.etps1.registroincidencias.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.ui.components.CloseVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.EmptyWalletIllustration
import sv.edu.utec.etps1.registroincidencias.ui.components.FilterChipPill
import sv.edu.utec.etps1.registroincidencias.ui.components.SearchVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ShareVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.SwipeableExpenseRow
import sv.edu.utec.etps1.registroincidencias.ui.components.colorDeCategoria
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberErrorText
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import sv.edu.utec.etps1.registroincidencias.viewmodel.FiltroGastos
import sv.edu.utec.etps1.registroincidencias.viewmodel.OrdenGasto
import sv.edu.utec.etps1.registroincidencias.viewmodel.RangoFecha
import java.util.Locale

@Composable
fun HistoryScreen(
    registrosFiltrados: List<Incidencia>,
    categoriasDisponibles: List<String>,
    metodosPagoDisponibles: List<String>,
    filtro: FiltroGastos,
    esModoOscuro: Boolean,
    contentPadding: PaddingValues,
    onSeleccionarRegistro: (Incidencia) -> Unit,
    onEliminarRegistro: (Incidencia) -> Unit,
    onActualizarBusqueda: (String) -> Unit,
    onFiltrarCategoria: (String?) -> Unit,
    onFiltrarMetodo: (String?) -> Unit,
    onFiltrarRango: (RangoFecha) -> Unit,
    onCambiarOrden: (OrdenGasto) -> Unit,
    onLimpiarFiltros: () -> Unit,
    onCompartirResumen: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val hayFiltrosActivos = filtro.busqueda.isNotBlank() ||
        filtro.categoria != null ||
        filtro.metodoPago != null ||
        filtro.rangoFecha != RangoFecha.TODOS ||
        filtro.orden != OrdenGasto.MAS_RECIENTE

    val subtotalVisible = registrosFiltrados.sumOf { it.monto }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + botón Compartir
        item(key = "history_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Movimientos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorScheme.onBackground
                    )
                    Text(
                        text = "${registrosFiltrados.size} resultado(s) • $${String.format(Locale.US, "%,.2f", subtotalVisible)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onCompartirResumen() },
                    shape = RoundedCornerShape(14.dp),
                    color = colorScheme.primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShareVectorIcon(tint = colorScheme.primary, sizeDp = 15.dp)
                        Text(
                            text = "Compartir",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }
            }
        }

        // Buscador limpio tipo píldora
        item(key = "search_bar") {
            OutlinedTextField(
                value = filtro.busqueda,
                onValueChange = onActualizarBusqueda,
                placeholder = {
                    Text(
                        text = "Buscar gasto o nota...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    SearchVectorIcon(tint = colorScheme.onSurfaceVariant, sizeDp = 18.dp)
                },
                trailingIcon = {
                    if (filtro.busqueda.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onActualizarBusqueda("") }
                                .padding(8.dp)
                        ) {
                            CloseVectorIcon(tint = colorScheme.onSurfaceVariant, sizeDp = 15.dp)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.7f),
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Filtros dinámicos (incluyendo categorías y métodos personalizados)
        item(key = "cat_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipPill(
                        texto = "Todas",
                        activo = filtro.categoria == null,
                        colorActivo = colorScheme.primary,
                        onClick = { onFiltrarCategoria(null) }
                    )
                    categoriasDisponibles.forEach { cat ->
                        FilterChipPill(
                            texto = cat,
                            activo = filtro.categoria == cat,
                            colorActivo = colorDeCategoria(cat, esModoOscuro),
                            onClick = { onFiltrarCategoria(if (filtro.categoria == cat) null else cat) }
                        )
                    }
                }

                // Filtros secundarios: Método, Tiempo, Orden
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    metodosPagoDisponibles.forEach { metodo ->
                        FilterChipPill(
                            texto = metodo,
                            activo = filtro.metodoPago == metodo,
                            colorActivo = colorScheme.secondary,
                            onClick = { onFiltrarMetodo(if (filtro.metodoPago == metodo) null else metodo) }
                        )
                    }

                    FilterChipPill(
                        texto = "Hoy",
                        activo = filtro.rangoFecha == RangoFecha.HOY,
                        colorActivo = colorScheme.secondary,
                        onClick = {
                            onFiltrarRango(if (filtro.rangoFecha == RangoFecha.HOY) RangoFecha.TODOS else RangoFecha.HOY)
                        }
                    )

                    FilterChipPill(
                        texto = "7 días",
                        activo = filtro.rangoFecha == RangoFecha.ULTIMOS_7_DIAS,
                        colorActivo = colorScheme.secondary,
                        onClick = {
                            onFiltrarRango(
                                if (filtro.rangoFecha == RangoFecha.ULTIMOS_7_DIAS) RangoFecha.TODOS
                                else RangoFecha.ULTIMOS_7_DIAS
                            )
                        }
                    )

                    val siguienteOrden = when (filtro.orden) {
                        OrdenGasto.MAS_RECIENTE -> OrdenGasto.MAYOR_MONTO
                        OrdenGasto.MAYOR_MONTO -> OrdenGasto.MENOR_MONTO
                        OrdenGasto.MENOR_MONTO -> OrdenGasto.MAS_RECIENTE
                    }
                    val labelOrden = when (filtro.orden) {
                        OrdenGasto.MAS_RECIENTE -> "Reciente"
                        OrdenGasto.MAYOR_MONTO -> "Mayor monto"
                        OrdenGasto.MENOR_MONTO -> "Menor monto"
                    }
                    FilterChipPill(
                        texto = "Orden: $labelOrden",
                        activo = filtro.orden != OrdenGasto.MAS_RECIENTE,
                        colorActivo = colorScheme.primary,
                        onClick = { onCambiarOrden(siguienteOrden) }
                    )

                    if (hayFiltrosActivos) {
                        FilterChipPill(
                            texto = "Reiniciar",
                            activo = true,
                            colorActivo = CyberErrorText,
                            onClick = onLimpiarFiltros
                        )
                    }
                }
            }
        }

        if (registrosFiltrados.isEmpty()) {
            item(key = "history_empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EmptyWalletIllustration(
                            accent = colorScheme.primary,
                            muted = colorScheme.onSurfaceVariant,
                            sizeDp = 56.dp
                        )
                        Text(
                            text = if (hayFiltrosActivos) "Sin coincidencias" else "Historial vacío",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onBackground
                        )
                        Text(
                            text = if (hayFiltrosActivos) "Prueba ajustando los filtros o la búsqueda."
                            else "Tus gastos registrados aparecerán aquí.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item(key = "swipe_hint") {
                Text(
                    text = "Desliza a la izquierda para eliminar • Toca para detalles",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            items(registrosFiltrados, key = { it.id }) { registro ->
                SwipeableExpenseRow(
                    registro = registro,
                    esModoOscuro = esModoOscuro,
                    onClick = { onSeleccionarRegistro(registro) },
                    onDismissed = { onEliminarRegistro(registro) }
                )
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HistoryScreenPreview() {
    val muestra = listOf(
        Incidencia(1, "Almuerzo universitario", 6.50, "Comida", "Tarjeta", "06/12/2026 12:30", "Cafetería campus"),
        Incidencia(2, "Recarga transporte", 15.00, "Transporte", "Efectivo", "06/12/2026 08:15"),
        Incidencia(3, "Internet residencial", 39.99, "Servicios", "Transferencia", "05/12/2026 19:00"),
        Incidencia(4, "Cuadernos y marcadores", 12.25, "Compras", "Tarjeta", "04/12/2026 15:40"),
        Incidencia(5, "Café con equipo", 4.75, "Comida", "Efectivo", "03/12/2026 10:20")
    )
    RegistroIncidenciasTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HistoryScreen(
                registrosFiltrados = muestra,
                categoriasDisponibles = listOf("Comida", "Transporte", "Servicios", "Compras", "Ocio"),
                metodosPagoDisponibles = listOf("Efectivo", "Tarjeta", "Transferencia"),
                filtro = FiltroGastos(),
                esModoOscuro = true,
                contentPadding = PaddingValues(top = 16.dp),
                onSeleccionarRegistro = {},
                onEliminarRegistro = {},
                onActualizarBusqueda = {},
                onFiltrarCategoria = {},
                onFiltrarMetodo = {},
                onFiltrarRango = {},
                onCambiarOrden = {},
                onLimpiarFiltros = {},
                onCompartirResumen = {}
            )
        }
    }
}
