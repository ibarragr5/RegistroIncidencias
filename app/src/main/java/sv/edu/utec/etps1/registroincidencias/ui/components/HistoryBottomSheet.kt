package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.local.montoFormateado
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberErrorBg
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberErrorText

/**
 * Fila reutilizable de gasto para mantener Consistencia visual entre Resumen e Historial.
 */
@Composable
fun ExpenseRowCard(
    registro: Incidencia,
    esModoOscuro: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val catColor = colorDeCategoria(registro.categoria, esModoOscuro)
    val fechaSolo = if (registro.diagnostico.contains("•")) {
        registro.diagnostico.substringAfter("•").trim()
    } else {
        registro.diagnostico.trim()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = if (esModoOscuro) 0.5f else 0.85f)),
        shadowElevation = if (esModoOscuro) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(catColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                CategoryVectorIcon(categoria = registro.categoria, tint = catColor, sizeDp = 20.dp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = registro.concepto,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${registro.categoria} • ${registro.metodoPago}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (fechaSolo.isNotEmpty()) {
                    Text(
                        text = fechaSolo,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }

            Text(
                text = "-$${registro.montoFormateado}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SwipeableExpenseRow(
    registro: Incidencia,
    esModoOscuro: Boolean,
    onClick: () -> Unit,
    onDismissed: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDismissed()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CyberErrorBg)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrashVectorIcon(tint = CyberErrorText, sizeDp = 18.dp)
                    Text(
                        text = "Eliminar",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberErrorText
                    )
                }
            }
        }
    ) {
        ExpenseRowCard(
            registro = registro,
            esModoOscuro = esModoOscuro,
            onClick = onClick
        )
    }
}

@Composable
fun FilterChipPill(
    texto: String,
    activo: Boolean,
    colorActivo: Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (activo) colorActivo.copy(alpha = 0.16f)
                else colorScheme.surfaceVariant.copy(alpha = 0.65f)
            )
            .border(
                width = 1.dp,
                color = if (activo) colorActivo else Color.Transparent,
                shape = RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
            color = if (activo) colorActivo else colorScheme.onSurfaceVariant
        )
    }
}
