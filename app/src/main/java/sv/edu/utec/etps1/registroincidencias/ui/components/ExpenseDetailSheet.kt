package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.data.local.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.local.montoFormateado
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberErrorText
import sv.edu.utec.etps1.registroincidencias.ui.theme.DarkVoid
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailSheet(
    registro: Incidencia,
    esModoOscuro: Boolean,
    onDismiss: () -> Unit,
    onEditar: () -> Unit,
    onDuplicar: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val catColor = colorDeCategoria(registro.categoria, esModoOscuro)
    val fechaDetalle = if (registro.diagnostico.contains("•")) {
        registro.diagnostico.substringAfter("•").trim()
    } else {
        registro.diagnostico.trim()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero del movimiento
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(catColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                CategoryVectorIcon(categoria = registro.categoria, tint = catColor, sizeDp = 26.dp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$${registro.montoFormateado}",
                    style = MaterialTheme.typography.displaySmall,
                    color = colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = registro.concepto,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }

            // Tarjeta de metadatos limpia
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailRow(label = "Categoría") {
                        Text(
                            text = registro.categoria,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = catColor
                        )
                    }

                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.5f))

                    DetailRow(label = "Método de pago") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PaymentMethodIcon(
                                metodo = registro.metodoPago,
                                tint = colorScheme.onSurface,
                                sizeDp = 15.dp
                            )
                            Text(
                                text = registro.metodoPago,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    if (fechaDetalle.isNotEmpty()) {
                        HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.5f))
                        DetailRow(label = "Fecha") {
                            Text(
                                text = fechaDetalle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    if (registro.nota.isNotBlank()) {
                        HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.5f))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Nota",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = registro.nota,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Jerarquía de acciones: Primario (Editar) + Secundario (Duplicar) + Destructivo sutil (Eliminar)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (esModoOscuro) {
                                    listOf(DeepDiagonalBlue, ElectricCyan)
                                } else {
                                    listOf(DeepDiagonalBlue, Color(0xFF0284C7))
                                }
                            )
                        )
                        .clickable { onEditar() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Editar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (esModoOscuro) DarkVoid else Color.White
                    )
                }

                OutlinedButton(
                    onClick = onDuplicar,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Duplicar",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurface
                    )
                }
            }

            TextButton(onClick = onEliminar) {
                TrashVectorIcon(tint = CyberErrorText, sizeDp = 16.dp)
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "Eliminar movimiento",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberErrorText
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    valueContent: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        valueContent()
    }
}
