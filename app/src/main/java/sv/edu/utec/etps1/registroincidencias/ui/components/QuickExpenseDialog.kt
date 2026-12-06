package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.data.preferences.GastoRapidoPreset
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberErrorText
import sv.edu.utec.etps1.registroincidencias.ui.theme.DarkVoid
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan
import sv.edu.utec.etps1.registroincidencias.viewmodel.RegistroIncidenciasViewModel
import java.util.Locale

@Composable
fun QuickExpenseDialog(
    presets: List<GastoRapidoPreset>,
    categoriasDisponibles: List<String>,
    metodosPagoDisponibles: List<String>,
    esModoOscuro: Boolean,
    onDismiss: () -> Unit,
    onRegistrarPreset: (GastoRapidoPreset) -> Unit,
    onActualizarPreset: (
        id: Int,
        concepto: String,
        montoTexto: String,
        categoria: String,
        metodoPago: String
    ) -> Pair<String?, String?>,
    onRestablecerPresets: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var presetEnEdicion by remember { mutableStateOf<GastoRapidoPreset?>(null) }

    val editando = presetEnEdicion
    if (editando != null) {
        var conceptoEdit by remember(editando.id) { mutableStateOf(editando.concepto) }
        var montoEdit by remember(editando.id) {
            mutableStateOf(String.format(Locale.US, "%.2f", editando.monto))
        }
        var categoriaEdit by remember(editando.id) {
            mutableStateOf(
                if (categoriasDisponibles.contains(editando.categoria)) editando.categoria
                else categoriasDisponibles.firstOrNull() ?: "Comida"
            )
        }
        var metodoEdit by remember(editando.id) {
            mutableStateOf(
                if (metodosPagoDisponibles.contains(editando.metodoPago)) editando.metodoPago
                else metodosPagoDisponibles.firstOrNull() ?: "Efectivo"
            )
        }
        var errorConcepto by remember(editando.id) { mutableStateOf<String?>(null) }
        var errorMonto by remember(editando.id) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { presetEnEdicion = null },
            containerColor = colorScheme.surface,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Personalizar gasto rápido",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Concepto + error inline justo debajo
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = conceptoEdit,
                            onValueChange = {
                                if (it.length <= RegistroIncidenciasViewModel.MAX_CONCEPTO_CHARS) {
                                    conceptoEdit = it
                                    errorConcepto = null
                                } else {
                                    conceptoEdit = it.take(RegistroIncidenciasViewModel.MAX_CONCEPTO_CHARS)
                                    errorConcepto = "Máximo ${RegistroIncidenciasViewModel.MAX_CONCEPTO_CHARS} caracteres."
                                }
                            },
                            label = { Text("Nombre del gasto") },
                            singleLine = true,
                            isError = errorConcepto != null,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FieldFooterRow(
                            errorText = errorConcepto,
                            currentLength = conceptoEdit.length,
                            maxLength = RegistroIncidenciasViewModel.MAX_CONCEPTO_CHARS
                        )
                    }

                    // Monto + error inline justo debajo
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = montoEdit,
                            onValueChange = {
                                if (it.length <= RegistroIncidenciasViewModel.MAX_MONTO_CHARS) {
                                    montoEdit = it
                                    errorMonto = null
                                }
                            },
                            label = { Text("Monto ($)") },
                            placeholder = { Text("Ej. 4.50") },
                            singleLine = true,
                            isError = errorMonto != null,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        AnimatedVisibility(visible = errorMonto != null) {
                            InlineFieldErrorText(mensaje = errorMonto.orEmpty())
                        }
                    }

                    // Categoría
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Categoría",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categoriasDisponibles.forEach { cat ->
                                FilterChipPill(
                                    texto = cat,
                                    activo = categoriaEdit == cat,
                                    colorActivo = colorDeCategoria(cat, esModoOscuro),
                                    onClick = { categoriaEdit = cat }
                                )
                            }
                        }
                    }

                    // Método de pago
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Método de pago",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            metodosPagoDisponibles.forEach { metodo ->
                                FilterChipPill(
                                    texto = metodo,
                                    activo = metodoEdit == metodo,
                                    colorActivo = colorScheme.primary,
                                    onClick = { metodoEdit = metodo }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val (errC, errM) = onActualizarPreset(
                            editando.id,
                            conceptoEdit,
                            montoEdit,
                            categoriaEdit,
                            metodoEdit
                        )
                        errorConcepto = errC
                        errorMonto = errM
                        if (errC == null && errM == null) {
                            presetEnEdicion = null
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = if (esModoOscuro) DarkVoid else Color.White
                    )
                ) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { presetEnEdicion = null }) {
                    Text("Volver", color = colorScheme.onSurfaceVariant)
                }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = colorScheme.surface,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoltVectorIcon(tint = colorScheme.primary, sizeDp = 20.dp)
                        Text(
                            text = "Gastos rápidos",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Text(
                        text = "Restablecer",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onRestablecerPresets() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Toca una tarjeta para registrar al instante o el lápiz para cambiarla por otro gasto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    presets.forEach { preset ->
                        val catColor = colorDeCategoria(preset.categoria, esModoOscuro)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onRegistrarPreset(preset) },
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(catColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CategoryVectorIcon(
                                        categoria = preset.categoria,
                                        tint = catColor,
                                        sizeDp = 18.dp
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.concepto,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${preset.categoria} • ${preset.metodoPago}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = if (esModoOscuro) {
                                                    listOf(DeepDiagonalBlue, ElectricCyan)
                                                } else {
                                                    listOf(DeepDiagonalBlue, Color(0xFF0284C7))
                                                }
                                            )
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", preset.monto)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (esModoOscuro) DarkVoid else Color.White
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colorScheme.surface)
                                        .clickable { presetEnEdicion = preset },
                                    contentAlignment = Alignment.Center
                                ) {
                                    EditVectorIcon(tint = colorScheme.primary, sizeDp = 15.dp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cerrar", color = colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun BudgetConfigDialog(
    presupuestoActual: Double,
    esModoOscuro: Boolean,
    onDismiss: () -> Unit,
    onValidarYGuardar: (String) -> String?,
    onDesactivarMeta: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var textoLimite by remember(presupuestoActual) {
        mutableStateOf(
            if (presupuestoActual > 0.0) String.format(Locale.US, "%.2f", presupuestoActual)
            else ""
        )
    }
    var errorTexto by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surface,
        titleContentColor = colorScheme.onSurface,
        textContentColor = colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Presupuesto mensual",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Define una meta mensual para monitorear tu progreso y alertas antes de excederte.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )

                // Campo de límite + error inline justo debajo
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = textoLimite,
                        onValueChange = {
                            if (it.length <= RegistroIncidenciasViewModel.MAX_MONTO_CHARS) {
                                textoLimite = it
                                errorTexto = null
                            }
                        },
                        label = { Text("Límite ($)") },
                        placeholder = { Text("Ej. 500.00") },
                        singleLine = true,
                        isError = errorTexto != null,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = colorScheme.outline,
                            errorBorderColor = colorScheme.error
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = errorTexto != null) {
                        InlineFieldErrorText(mensaje = errorTexto.orEmpty())
                    }
                }

                // Presets rápidos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(100, 250, 500, 1000).forEach { preset ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colorScheme.primary.copy(alpha = 0.12f))
                                .clickable {
                                    textoLimite = "$preset.00"
                                    errorTexto = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$$preset",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                        }
                    }
                }

                // Acción explícita para desactivar la meta (nunca se desactiva por error de escritura)
                if (presupuestoActual > 0.0) {
                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.4f))
                    OutlinedButton(
                        onClick = onDesactivarMeta,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyberErrorText.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Desactivar meta mensual",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberErrorText
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val error = onValidarYGuardar(textoLimite)
                    if (error != null) {
                        errorTexto = error
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = if (esModoOscuro) DarkVoid else Color.White
                )
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun ManageCustomOptionsDialog(
    titulo: String,
    subtitulo: String,
    placeholder: String,
    opciones: List<String>,
    esModoOscuro: Boolean,
    onDismiss: () -> Unit,
    onAgregar: (String) -> String?,
    onEliminar: (String) -> String?
) {
    val colorScheme = MaterialTheme.colorScheme
    var nuevoNombre by remember { mutableStateOf("") }
    var errorCampo by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surface,
        titleContentColor = colorScheme.onSurface,
        textContentColor = colorScheme.onSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )

                // Campo de nueva opción + error inline justo debajo
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = nuevoNombre,
                            onValueChange = {
                                if (it.length <= RegistroIncidenciasViewModel.MAX_OPCION_CHARS) {
                                    nuevoNombre = it
                                    errorCampo = null
                                } else {
                                    nuevoNombre = it.take(RegistroIncidenciasViewModel.MAX_OPCION_CHARS)
                                    errorCampo = "Máximo ${RegistroIncidenciasViewModel.MAX_OPCION_CHARS} caracteres."
                                }
                            },
                            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            isError = errorCampo != null,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorScheme.primary)
                                .clickable {
                                    val err = onAgregar(nuevoNombre)
                                    if (err == null) {
                                        nuevoNombre = ""
                                        errorCampo = null
                                    } else {
                                        errorCampo = err
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            PlusVectorIcon(
                                tint = if (esModoOscuro) DarkVoid else Color.White,
                                sizeDp = 18.dp
                            )
                        }
                    }

                    FieldFooterRow(
                        errorText = errorCampo,
                        currentLength = nuevoNombre.length,
                        maxLength = RegistroIncidenciasViewModel.MAX_OPCION_CHARS
                    )
                }

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.45f))

                // Lista actual con opción de eliminar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    opciones.forEach { opcion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .border(1.dp, colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opcion,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface
                            )

                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val err = onEliminar(opcion)
                                        if (err != null) {
                                            errorCampo = err
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                TrashVectorIcon(
                                    tint = if (opciones.size > 1) CyberErrorText
                                    else colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                    sizeDp = 15.dp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", fontWeight = FontWeight.Bold, color = colorScheme.primary)
            }
        }
    )
}
