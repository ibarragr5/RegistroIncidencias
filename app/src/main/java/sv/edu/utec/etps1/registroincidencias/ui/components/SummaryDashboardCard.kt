package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberErrorText
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberWarning
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan
import sv.edu.utec.etps1.registroincidencias.viewmodel.EstadoPresupuesto
import java.util.Locale

/**
 * Tarjeta Hero de Balance + Presupuesto mensual.
 * Aplica Jerarquía Visual, Ley de Proximidad y ausencia de objetivos táctiles en conflicto.
 */
@Composable
fun HeroBalanceCard(
    totalGastado: Double,
    cantidadRegistros: Int,
    estadoPresupuesto: EstadoPresupuesto,
    esModoOscuro: Boolean,
    onConfigurarPresupuesto: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val totalAnimado by animateFloatAsState(
        targetValue = totalGastado.toFloat(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "heroBalanceTotal"
    )

    val progresoAnimado by animateFloatAsState(
        targetValue = estadoPresupuesto.porcentaje,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "budgetProgress"
    )

    val barColorTarget = when {
        estadoPresupuesto.limite <= 0.0 -> colorScheme.primary
        estadoPresupuesto.excedido || estadoPresupuesto.porcentaje >= 0.9f -> CyberErrorText
        estadoPresupuesto.porcentaje >= 0.7f -> CyberWarning
        else -> colorScheme.primary
    }
    val barColor by animateColorAsState(targetValue = barColorTarget, label = "barColor")

    val heroTopAlpha by animateFloatAsState(
        targetValue = if (esModoOscuro) 0.22f else 0.07f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "heroTopAlpha"
    )
    val heroBottomAlpha by animateFloatAsState(
        targetValue = if (esModoOscuro) 0.08f else 0.06f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "heroBottomAlpha"
    )
    val heroBorderAlpha by animateFloatAsState(
        targetValue = if (esModoOscuro) 0.7f else 0.9f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "heroBorderAlpha"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = heroBorderAlpha)),
        shadowElevation = if (esModoOscuro) 0.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            DeepDiagonalBlue.copy(alpha = heroTopAlpha),
                            Color.Transparent,
                            ElectricCyan.copy(alpha = heroBottomAlpha)
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                // Encabezado + contador sutil
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gasto total",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurfaceVariant
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (cantidadRegistros == 1) "1 movimiento" else "$cantidadRegistros movimientos",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary
                        )
                    }
                }

                // Monto principal con dígitos tabulares (tnum)
                Text(
                    text = "$${String.format(Locale.US, "%,.2f", totalAnimado)}",
                    style = MaterialTheme.typography.displaySmall,
                    color = colorScheme.onSurface
                )

                // Sección de presupuesto integrada sin ruido visual
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = if (esModoOscuro) 0.55f else 0.75f))
                        .clickable { onConfigurarPresupuesto() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (estadoPresupuesto.limite > 0.0) {
                                val pct = ((estadoPresupuesto.gastado / estadoPresupuesto.limite) * 100).toInt()
                                if (estadoPresupuesto.excedido) {
                                    "Presupuesto excedido ($pct%)"
                                } else {
                                    "Meta mensual: $${String.format(Locale.US, "%,.0f", estadoPresupuesto.limite)} ($pct%)"
                                }
                            } else {
                                "Meta mensual sin definir"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (estadoPresupuesto.excedido) CyberErrorText else colorScheme.onSurface
                        )

                        Text(
                            text = if (estadoPresupuesto.limite > 0.0) "Ajustar" else "Definir",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }

                    if (estadoPresupuesto.limite > 0.0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progresoAnimado)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(barColor.copy(alpha = 0.75f), barColor)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta independiente de distribución por categoría (Donut interactivo + leyenda limpia).
 */
@Composable
fun CategoryBreakdownCard(
    totalesPorCategoria: Map<String, Double>,
    totalGastado: Double,
    esModoOscuro: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    var categoriaEnfoque by remember { mutableStateOf<String?>(null) }

    val progresoAnimado by animateFloatAsState(
        targetValue = if (totalGastado > 0.0) 1f else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "donutAnim"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = if (esModoOscuro) 0.55f else 0.85f)),
        shadowElevation = if (esModoOscuro) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Distribución por categoría",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )
                if (categoriaEnfoque != null) {
                    Text(
                        text = "Ver total",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { categoriaEnfoque = null }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (totalGastado <= 0.0) {
                // Estado vacío limpio y amigable
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EmptyWalletIllustration(
                        accent = colorScheme.primary,
                        muted = colorScheme.onSurfaceVariant,
                        sizeDp = 48.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Sin movimientos todavía",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Cuando registres gastos verás aquí el gráfico por categoría.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val montoCentro = if (categoriaEnfoque != null) {
                        totalesPorCategoria[categoriaEnfoque] ?: 0.0
                    } else {
                        totalGastado
                    }

                    Box(
                        modifier = Modifier.size(112.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(112.dp)) {
                            val strokeWidth = 13.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            val topLeft = Offset(inset, inset)

                            drawArc(
                                color = colorScheme.outline.copy(alpha = 0.35f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth)
                            )

                            var startAngle = -90f
                            val gap = 5f
                            val nonZeroCount = totalesPorCategoria.count { it.value > 0.0 }
                            val totalGap = if (nonZeroCount > 1) gap * nonZeroCount else 0f
                            val available = (360f - totalGap) * progresoAnimado

                            totalesPorCategoria.forEach { (cat, valor) ->
                                if (valor > 0.0) {
                                    val sweep = ((valor / totalGastado).toFloat()) * available
                                    val catColor = colorDeCategoria(cat, esModoOscuro)
                                    val alpha = if (categoriaEnfoque == null || categoriaEnfoque == cat) 1f else 0.22f
                                    val grosor = if (categoriaEnfoque == cat) strokeWidth * 1.18f else strokeWidth

                                    drawArc(
                                        color = catColor.copy(alpha = alpha),
                                        startAngle = startAngle,
                                        sweepAngle = sweep.coerceAtLeast(1f),
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = grosor, cap = StrokeCap.Round)
                                    )
                                    startAngle += sweep + (if (nonZeroCount > 1) gap else 0f)
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = categoriaEnfoque ?: "Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = "$${String.format(Locale.US, "%.0f", montoCentro)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    // Leyenda interactiva limpia
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        totalesPorCategoria.entries.forEach { (cat, subtotal) ->
                            val catColor = colorDeCategoria(cat, esModoOscuro)
                            val seleccionada = categoriaEnfoque == cat
                            val porcentaje = ((subtotal / totalGastado) * 100.0).toInt()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (seleccionada) catColor.copy(alpha = 0.14f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        categoriaEnfoque = if (seleccionada) null else cat
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(catColor)
                                    )
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium,
                                        color = if (seleccionada) catColor else colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", subtotal)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$porcentaje%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
