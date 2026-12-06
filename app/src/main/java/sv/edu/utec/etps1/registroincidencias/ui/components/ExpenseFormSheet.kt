package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.ui.theme.CyberWarning
import sv.edu.utec.etps1.registroincidencias.ui.theme.DarkVoid
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan
import sv.edu.utec.etps1.registroincidencias.viewmodel.RegistroIncidenciasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormSheet(
    vm: RegistroIncidenciasViewModel,
    esModoOscuro: Boolean,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current

    val categorias by vm.categoriasDisponibles.collectAsState()
    val metodosPago by vm.metodosPagoDisponibles.collectAsState()

    var mostrarNota by remember(vm.idEnEdicion) { mutableStateOf(vm.nota.isNotBlank()) }
    var gestionarCategorias by remember { mutableStateOf(false) }
    var gestionarMetodos by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary
    val subtleBorder = colorScheme.outline
    val surfaceElevated = colorScheme.surfaceVariant
    val isEditing = vm.idEnEdicion != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEditing) "Editar gasto" else "Nuevo gasto",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = if (isEditing) "Registro #${vm.idEnEdicion}" else "Ingresa los datos del movimiento",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Limpiar",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            vm.limpiarFormulario()
                            mostrarNota = false
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            // Bloque Hero de Monto CENTRADO + Alerta inline justo debajo
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = surfaceElevated.copy(alpha = if (esModoOscuro) 0.75f else 0.7f),
                    border = BorderStroke(
                        width = if (vm.errorMonto != null) 1.5.dp else 1.dp,
                        color = if (vm.errorMonto != null) colorScheme.error else subtleBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Monto",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )

                        // Monto estrictamente centrado (vacío, escribiendo o en modo edición)
                        BasicTextField(
                            value = vm.monto,
                            onValueChange = vm::actualizarMonto,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.displaySmall.copy(
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            ),
                            cursorBrush = SolidColor(accent),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            decorationBox = { innerTextField ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "$",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (vm.errorMonto != null) colorScheme.error else accent,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(IntrinsicSize.Min)
                                            .widthIn(min = 36.dp, max = 240.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Medidor invisible para ajustar el ancho exacto al número y mantenerlo centrado
                                        Text(
                                            text = vm.monto.ifEmpty { "0.00" },
                                            style = MaterialTheme.typography.displaySmall,
                                            color = if (vm.monto.isEmpty()) {
                                                colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            } else {
                                                Color.Transparent
                                            },
                                            maxLines = 1,
                                            softWrap = false,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        innerTextField()
                                    }
                                }
                            }
                        )

                        // Chips rápidos (+$1, +$5, +$10, +$20)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1.0, 5.0, 10.0, 20.0).forEach { incremento ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent.copy(alpha = 0.12f))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            vm.agregarMontoRapido(incremento)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+$${incremento.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }

                // Mensaje de error justo debajo del campo de Monto
                AnimatedVisibility(visible = vm.errorMonto != null) {
                    InlineFieldErrorText(mensaje = vm.errorMonto.orEmpty())
                }
            }

            // Concepto con límite de 50 caracteres + error inline justo debajo
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = vm.concepto,
                    onValueChange = vm::actualizarConcepto,
                    label = { Text("Concepto") },
                    placeholder = { Text("Ej. Almuerzo, Uber, Internet...") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = subtleBorder,
                        errorBorderColor = colorScheme.error,
                        focusedContainerColor = surfaceElevated.copy(alpha = 0.45f),
                        unfocusedContainerColor = surfaceElevated.copy(alpha = 0.45f)
                    ),
                    isError = vm.errorConcepto != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                FieldFooterRow(
                    errorText = vm.errorConcepto,
                    currentLength = vm.concepto.length,
                    maxLength = RegistroIncidenciasViewModel.MAX_CONCEPTO_CHARS
                )
            }

            // Categorías personalizables
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Categoría",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Personalizar",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { gestionarCategorias = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorias.forEach { cat ->
                        val seleccionada = vm.categoria == cat
                        val catColor = colorDeCategoria(cat, esModoOscuro)
                        val bgColor by animateColorAsState(
                            targetValue = if (seleccionada) catColor.copy(alpha = 0.18f) else surfaceElevated.copy(alpha = 0.55f),
                            label = "catBg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (seleccionada) catColor else Color.Transparent,
                            label = "catBorder"
                        )

                        Column(
                            modifier = Modifier
                                .widthIn(min = 78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bgColor)
                                .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.seleccionarCategoria(cat)
                                }
                                .padding(vertical = 11.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CategoryVectorIcon(
                                categoria = cat,
                                tint = if (seleccionada) catColor else colorScheme.onSurfaceVariant,
                                sizeDp = 18.dp
                            )
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium,
                                color = if (seleccionada) catColor else colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    // Acceso directo + Nueva categoría
                    Column(
                        modifier = Modifier
                            .widthIn(min = 72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.08f))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .clickable { gestionarCategorias = true }
                            .padding(vertical = 11.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlusVectorIcon(tint = accent, sizeDp = 18.dp)
                        Text(
                            text = "Nueva",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            maxLines = 1
                        )
                    }
                }
            }

            // Métodos de pago personalizables
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Método de pago",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Personalizar",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { gestionarMetodos = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    metodosPago.forEach { metodo ->
                        val seleccionado = vm.metodoPago == metodo
                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (seleccionado) accent.copy(alpha = 0.16f)
                                    else surfaceElevated.copy(alpha = 0.6f)
                                )
                                .border(
                                    width = if (seleccionado) 1.5.dp else 1.dp,
                                    color = if (seleccionado) accent else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { vm.seleccionarMetodoPago(metodo) }
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PaymentMethodIcon(
                                metodo = metodo,
                                tint = if (seleccionado) accent else colorScheme.onSurfaceVariant,
                                sizeDp = 16.dp
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = metodo,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (seleccionado) accent else colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.08f))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable { gestionarMetodos = true }
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlusVectorIcon(tint = accent, sizeDp = 14.dp)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = "Nuevo",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }

            // Nota opcional con límite de 160 caracteres + contador y error inline justo debajo
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (mostrarNota) "Ocultar nota" else "+ Agregar nota opcional",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { mostrarNota = !mostrarNota }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                )

                AnimatedVisibility(visible = mostrarNota) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = vm.nota,
                            onValueChange = vm::actualizarNota,
                            placeholder = { Text("Detalle o comentario adicional...") },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = subtleBorder,
                                errorBorderColor = colorScheme.error,
                                focusedContainerColor = surfaceElevated.copy(alpha = 0.45f),
                                unfocusedContainerColor = surfaceElevated.copy(alpha = 0.45f)
                            ),
                            isError = vm.errorNota != null,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        FieldFooterRow(
                            errorText = vm.errorNota,
                            currentLength = vm.nota.length,
                            maxLength = RegistroIncidenciasViewModel.MAX_NOTA_CHARS
                        )
                    }
                }
            }

            // Botón Primario Full-Width
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (esModoOscuro) {
                                listOf(DeepDiagonalBlue, ElectricCyan)
                            } else {
                                listOf(DeepDiagonalBlue, Color(0xFF0284C7))
                            }
                        )
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        vm.registrarGasto { feedback ->
                            onSaved(feedback)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEditing) "Guardar cambios" else "Guardar gasto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (esModoOscuro) DarkVoid else Color.White
                )
            }
        }
    }

    if (gestionarCategorias) {
        ManageCustomOptionsDialog(
            titulo = "Personalizar categorías",
            subtitulo = "Agrega tus propias categorías o elimina las que no uses.",
            placeholder = "Ej. Salud, Mascotas, Educación",
            opciones = categorias,
            esModoOscuro = esModoOscuro,
            onDismiss = { gestionarCategorias = false },
            onAgregar = vm::agregarCategoria,
            onEliminar = vm::eliminarCategoria
        )
    }

    if (gestionarMetodos) {
        ManageCustomOptionsDialog(
            titulo = "Personalizar métodos de pago",
            subtitulo = "Agrega tarjetas, billeteras digitales o cuentas propias.",
            placeholder = "Ej. Chivo Wallet, PayPal, Débito",
            opciones = metodosPago,
            esModoOscuro = esModoOscuro,
            onDismiss = { gestionarMetodos = false },
            onAgregar = vm::agregarMetodoPago,
            onEliminar = vm::eliminarMetodoPago
        )
    }
}

@Composable
fun InlineFieldErrorText(mensaje: String) {
    Text(
        text = mensaje,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun FieldFooterRow(
    errorText: String?,
    currentLength: Int,
    maxLength: Int
) {
    val colorScheme = MaterialTheme.colorScheme
    val counterColor = when {
        currentLength >= maxLength -> colorScheme.error
        currentLength >= (maxLength * 0.85f).toInt() -> CyberWarning
        else -> colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.error
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$currentLength / $maxLength",
            style = MaterialTheme.typography.labelSmall,
            color = counterColor
        )
    }
}
