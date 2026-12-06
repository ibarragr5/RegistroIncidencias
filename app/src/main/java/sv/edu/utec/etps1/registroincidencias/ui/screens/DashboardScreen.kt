package sv.edu.utec.etps1.registroincidencias.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.preferences.PerfilUsuario
import sv.edu.utec.etps1.registroincidencias.ui.components.AppBrandVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.BoltVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.CategoryBreakdownCard
import sv.edu.utec.etps1.registroincidencias.ui.components.ChevronRightIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ExpenseRowCard
import sv.edu.utec.etps1.registroincidencias.ui.components.HeroBalanceCard
import sv.edu.utec.etps1.registroincidencias.ui.components.ThemeToggleIcon
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberSuccess
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import sv.edu.utec.etps1.registroincidencias.viewmodel.EstadoPresupuesto

@Composable
fun DashboardScreen(
    perfilUsuario: PerfilUsuario,
    registros: List<Incidencia>,
    totalGastado: Double,
    totalesPorCategoria: Map<String, Double>,
    estadoPresupuesto: EstadoPresupuesto,
    esModoOscuro: Boolean,
    sensorDisponible: Boolean,
    estadoMovimiento: String,
    contentPadding: PaddingValues,
    onAbrirPerfil: () -> Unit,
    onAlternarTema: () -> Unit,
    onAbrirGastoRapido: () -> Unit,
    onConfigurarPresupuesto: () -> Unit,
    onVerTodoHistorial: () -> Unit,
    onSeleccionarRegistro: (Incidencia) -> Unit,
    onAbrirNuevoGasto: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val recientes = registros.take(4)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header personalizado estilo Silicon Valley (saludo + avatar o ícono de marca)
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onAbrirPerfil() }
                        .padding(end = 8.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (perfilUsuario.estaConfigurado) {
                        UserAvatarBadge(perfil = perfilUsuario, sizeDp = 44.dp)
                    } else {
                        AppBrandVectorIcon(sizeDp = 42.dp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (perfilUsuario.estaConfigurado) {
                                "Hola, ${perfilUsuario.primerNombre}"
                            } else {
                                "Mis Gastos"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (sensorDisponible) CyberSuccess else colorScheme.primary)
                            )
                            Text(
                                text = when {
                                    perfilUsuario.objetivoFinanciero.isNotBlank() -> perfilUsuario.objetivoFinanciero
                                    sensorDisponible -> "$estadoMovimiento • Agita para rápido"
                                    perfilUsuario.estaConfigurado -> perfilUsuario.ocupacion.ifBlank { "Resumen personal" }
                                    else -> "Personalizar perfil"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!perfilUsuario.estaConfigurado) {
                                ChevronRightIcon(tint = colorScheme.primary, sizeDp = 12.dp)
                            }
                        }
                    }
                }

                // Acciones rápidas del header con área táctil >= 44dp
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { onAbrirGastoRapido() },
                        shape = CircleShape,
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            BoltVectorIcon(tint = colorScheme.primary, sizeDp = 19.dp)
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { onAlternarTema() },
                        shape = CircleShape,
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemeToggleIcon(esModoOscuro = esModoOscuro, tint = colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 2. Hero Balance + Presupuesto
        item(key = "hero") {
            HeroBalanceCard(
                totalGastado = totalGastado,
                cantidadRegistros = registros.size,
                estadoPresupuesto = estadoPresupuesto,
                esModoOscuro = esModoOscuro,
                onConfigurarPresupuesto = onConfigurarPresupuesto
            )
        }

        // 3. Gráfico de Distribución por Categoría
        item(key = "donut") {
            CategoryBreakdownCard(
                totalesPorCategoria = totalesPorCategoria,
                totalGastado = totalGastado,
                esModoOscuro = esModoOscuro
            )
        }

        // 4. Encabezado de Actividad Reciente
        item(key = "recents_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Actividad reciente",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onBackground
                )

                if (registros.isNotEmpty()) {
                    Text(
                        text = "Ver todo",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onVerTodoHistorial() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 5. Lista de últimos movimientos o CTA limpio de estado vacío
        if (recientes.isEmpty()) {
            item(key = "recents_empty") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onAbrirNuevoGasto() },
                    shape = RoundedCornerShape(20.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Registra tu primer gasto",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Toca aquí o presiona el botón + para comenzar tu control.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+ Nuevo gasto",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }
            }
        } else {
            items(recientes, key = { "recent_${it.id}" }) { registro ->
                ExpenseRowCard(
                    registro = registro,
                    esModoOscuro = esModoOscuro,
                    onClick = { onSeleccionarRegistro(registro) }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    val muestra = listOf(
        Incidencia(1, "Almuerzo universitario", 6.50, "Comida", "Tarjeta", "06/12/2026 12:30"),
        Incidencia(2, "Recarga transporte", 15.00, "Transporte", "Efectivo", "06/12/2026 08:15"),
        Incidencia(3, "Internet residencial", 39.99, "Servicios", "Transferencia", "05/12/2026 19:00"),
        Incidencia(4, "Cuadernos y marcadores", 12.25, "Compras", "Tarjeta", "04/12/2026 15:40")
    )
    RegistroIncidenciasTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                perfilUsuario = PerfilUsuario(
                    nombre = "Carlos Méndez",
                    alias = "@carlos",
                    ocupacion = "Ingeniería en Sistemas",
                    objetivoFinanciero = "Ahorrar 20% mensual"
                ),
                registros = muestra,
                totalGastado = 73.74,
                totalesPorCategoria = mapOf(
                    "Servicios" to 39.99,
                    "Transporte" to 15.00,
                    "Compras" to 12.25,
                    "Comida" to 6.50
                ),
                estadoPresupuesto = EstadoPresupuesto(
                    limite = 250.0,
                    gastado = 73.74,
                    porcentaje = 0.295f,
                    excedido = false
                ),
                esModoOscuro = true,
                sensorDisponible = true,
                estadoMovimiento = "Estable",
                contentPadding = PaddingValues(top = 16.dp),
                onAbrirPerfil = {},
                onAlternarTema = {},
                onAbrirGastoRapido = {},
                onConfigurarPresupuesto = {},
                onVerTodoHistorial = {},
                onSeleccionarRegistro = {},
                onAbrirNuevoGasto = {}
            )
        }
    }
}
