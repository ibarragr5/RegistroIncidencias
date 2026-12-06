package sv.edu.utec.etps1.registroincidencias.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import sv.edu.utec.etps1.registroincidencias.data.preferences.PerfilUsuario
import sv.edu.utec.etps1.registroincidencias.ui.components.AvatarGradientPresets
import sv.edu.utec.etps1.registroincidencias.ui.components.BoltVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ChevronRightIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.PaymentMethodIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ProfileNavIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ShieldWarningIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.SlidersVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.ThemeToggleIcon
import sv.edu.utec.etps1.registroincidencias.ui.components.TrashVectorIcon
import sv.edu.utec.etps1.registroincidencias.ui.theme.DarkVoid
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import sv.edu.utec.etps1.registroincidencias.ui.theme.THEME_TRANSITION_DURATION_MS
import sv.edu.utec.etps1.registroincidencias.viewmodel.RegistroIncidenciasViewModel
import java.util.Locale

@Composable
fun UserAvatarBadge(
    perfil: PerfilUsuario,
    sizeDp: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val preset = AvatarGradientPresets[perfil.avatarColorIndex.coerceIn(0, AvatarGradientPresets.lastIndex)]
    val startColor by animateColorAsState(
        targetValue = preset.first,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "avatarStart"
    )
    val endColor by animateColorAsState(
        targetValue = preset.second,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "avatarEnd"
    )

    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .border(1.5.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (perfil.estaConfigurado) {
            Text(
                text = perfil.iniciales,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (sizeDp.value * 0.36f).sp,
                letterSpacing = 0.5.sp
            )
        } else {
            ProfileNavIcon(tint = Color.White, sizeDp = sizeDp * 0.48f)
        }
    }
}

@Composable
fun ProfileScreen(
    perfil: PerfilUsuario,
    totalGastado: Double,
    cantidadRegistros: Int,
    presupuestoMensual: Double,
    cantidadCategorias: Int,
    cantidadMetodos: Int,
    cantidadGastosRapidos: Int,
    esModoOscuro: Boolean,
    contentPadding: PaddingValues,
    onGuardarPerfil: (
        nombre: String,
        alias: String,
        ocupacion: String,
        objetivo: String,
        avatarColorIndex: Int
    ) -> Map<String, String>,
    onPerfilGuardado: (String) -> Unit,
    onAlternarTema: () -> Unit,
    onConfigurarPresupuesto: () -> Unit,
    onAbrirGastosRapidos: () -> Unit,
    onGestionarCategorias: () -> Unit,
    onGestionarMetodosPago: () -> Unit,
    onBorrarTodosLosGastos: () -> Unit,
    onBorrarUsuarioYDatos: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    var nombreInput by remember { mutableStateOf(perfil.nombre) }
    var aliasInput by remember { mutableStateOf(perfil.alias) }
    var ocupacionInput by remember { mutableStateOf(perfil.ocupacion) }
    var objetivoInput by remember { mutableStateOf(perfil.objetivoFinanciero) }
    var avatarIndex by remember { mutableIntStateOf(perfil.avatarColorIndex) }

    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorAlias by remember { mutableStateOf<String?>(null) }
    var errorOcupacion by remember { mutableStateOf<String?>(null) }
    var errorObjetivo by remember { mutableStateOf<String?>(null) }

    var confirmarBorrarGastos by remember { mutableStateOf(false) }
    var confirmarBorrarUsuario by remember { mutableStateOf(false) }

    // Sincronizar campos si el usuario resetea o actualiza el perfil externamente
    LaunchedEffect(perfil) {
        nombreInput = perfil.nombre
        aliasInput = perfil.alias
        ocupacionInput = perfil.ocupacion
        objetivoInput = perfil.objetivoFinanciero
        avatarIndex = perfil.avatarColorIndex
        errorNombre = null
        errorAlias = null
        errorOcupacion = null
        errorObjetivo = null
    }

    val perfilVistaPrevia = PerfilUsuario(
        nombre = nombreInput,
        alias = aliasInput,
        ocupacion = ocupacionInput,
        objetivoFinanciero = objetivoInput,
        avatarColorIndex = avatarIndex
    )
    val presetActual = AvatarGradientPresets[avatarIndex.coerceIn(0, AvatarGradientPresets.lastIndex)]
    val accentStart by animateColorAsState(
        targetValue = presetActual.first,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "profileHeroStart"
    )
    val accentEnd by animateColorAsState(
        targetValue = presetActual.second,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "profileHeroEnd"
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colorScheme.primary,
        unfocusedBorderColor = colorScheme.outline,
        errorBorderColor = colorScheme.error,
        focusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f),
        unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.35f),
        errorContainerColor = colorScheme.errorContainer.copy(alpha = 0.2f),
        focusedTextColor = colorScheme.onSurface,
        unfocusedTextColor = colorScheme.onSurface,
        cursorColor = colorScheme.primary
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Header Silicon Valley
        item(key = "profile_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Personalización",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorScheme.onBackground
                    )
                    Text(
                        text = "Identidad y preferencias de tu espacio",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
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

        // 2. Hero Identity Card (vista previa en tiempo real)
        item(key = "profile_hero") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.75f)),
                shadowElevation = if (esModoOscuro) 0.dp else 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accentStart.copy(alpha = if (esModoOscuro) 0.24f else 0.11f),
                                    Color.Transparent,
                                    accentEnd.copy(alpha = if (esModoOscuro) 0.14f else 0.08f)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            UserAvatarBadge(perfil = perfilVistaPrevia, sizeDp = 64.dp)

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = perfilVistaPrevia.nombre.trim().ifEmpty { "Configura tu perfil" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (perfilVistaPrevia.alias.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(accentStart.copy(alpha = 0.16f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = perfilVistaPrevia.alias.trim(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (esModoOscuro) accentEnd else accentStart,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Text(
                                        text = perfilVistaPrevia.ocupacion.trim()
                                            .ifEmpty { if (perfilVistaPrevia.estaConfigurado) "Perfil personal" else "Agrega tu nombre abajo" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (perfilVistaPrevia.objetivoFinanciero.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = "Objetivo: ${perfilVistaPrevia.objetivoFinanciero.trim()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Telemetría compacta (estilo Silicon Valley)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colorScheme.surfaceVariant.copy(alpha = if (esModoOscuro) 0.45f else 0.7f))
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TelemetryMetric(
                                value = cantidadRegistros.toString(),
                                label = "Gastos",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(colorScheme.outline.copy(alpha = 0.5f))
                            )
                            TelemetryMetric(
                                value = "$${String.format(Locale.US, "%.2f", totalGastado)}",
                                label = "Acumulado",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(colorScheme.outline.copy(alpha = 0.5f))
                            )
                            TelemetryMetric(
                                value = cantidadCategorias.toString(),
                                label = "Categorías",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 3. Card: Información Personal
        item(key = "profile_form") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Información personal",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )

                    // Selector de color de avatar
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Estilo de avatar",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarGradientPresets.forEachIndexed { index, pair ->
                                val selected = index == avatarIndex
                                val scale by animateFloatAsState(
                                    targetValue = if (selected) 1.12f else 1f,
                                    animationSpec = tween(220),
                                    label = "avatarChoiceScale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .scale(scale)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(pair.first, pair.second)))
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.5.dp, colorScheme.onSurface, CircleShape)
                                            } else {
                                                Modifier.border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                            }
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            avatarIndex = index
                                        }
                                )
                            }
                        }
                    }

                    // Campo Nombre (requerido para identificar perfil)
                    ProfileInputField(
                        label = "Nombre *",
                        placeholder = "Ej. Enrique Ibarra",
                        value = nombreInput,
                        maxChars = RegistroIncidenciasViewModel.MAX_NOMBRE_CHARS,
                        errorText = errorNombre,
                        fieldColors = fieldColors,
                        imeAction = ImeAction.Next,
                        onValueChange = { valor ->
                            if (valor.length <= RegistroIncidenciasViewModel.MAX_NOMBRE_CHARS) {
                                nombreInput = valor
                                errorNombre = null
                            } else {
                                nombreInput = valor.take(RegistroIncidenciasViewModel.MAX_NOMBRE_CHARS)
                                errorNombre = "Máximo ${RegistroIncidenciasViewModel.MAX_NOMBRE_CHARS} caracteres."
                            }
                        }
                    )

                    // Campo Alias (opcional)
                    ProfileInputField(
                        label = "Alias o etiqueta (opcional)",
                        placeholder = "Ej. @enrique o Personal",
                        value = aliasInput,
                        maxChars = RegistroIncidenciasViewModel.MAX_ALIAS_CHARS,
                        errorText = errorAlias,
                        fieldColors = fieldColors,
                        imeAction = ImeAction.Next,
                        onValueChange = { valor ->
                            if (valor.length <= RegistroIncidenciasViewModel.MAX_ALIAS_CHARS) {
                                aliasInput = valor
                                errorAlias = null
                            } else {
                                aliasInput = valor.take(RegistroIncidenciasViewModel.MAX_ALIAS_CHARS)
                                errorAlias = "Máximo ${RegistroIncidenciasViewModel.MAX_ALIAS_CHARS} caracteres."
                            }
                        }
                    )

                    // Campo Ocupación (opcional)
                    ProfileInputField(
                        label = "Ocupación o rol (opcional)",
                        placeholder = "Ej. Estudiante, Desarrollador, Emprendedor",
                        value = ocupacionInput,
                        maxChars = RegistroIncidenciasViewModel.MAX_OCUPACION_CHARS,
                        errorText = errorOcupacion,
                        fieldColors = fieldColors,
                        imeAction = ImeAction.Next,
                        onValueChange = { valor ->
                            if (valor.length <= RegistroIncidenciasViewModel.MAX_OCUPACION_CHARS) {
                                ocupacionInput = valor
                                errorOcupacion = null
                            } else {
                                ocupacionInput = valor.take(RegistroIncidenciasViewModel.MAX_OCUPACION_CHARS)
                                errorOcupacion = "Máximo ${RegistroIncidenciasViewModel.MAX_OCUPACION_CHARS} caracteres."
                            }
                        }
                    )

                    // Campo Objetivo financiero (opcional)
                    ProfileInputField(
                        label = "Objetivo financiero (opcional)",
                        placeholder = "Ej. Ahorrar para un viaje o fondo de emergencia",
                        value = objetivoInput,
                        maxChars = RegistroIncidenciasViewModel.MAX_OBJETIVO_CHARS,
                        errorText = errorObjetivo,
                        fieldColors = fieldColors,
                        singleLine = false,
                        imeAction = ImeAction.Done,
                        onValueChange = { valor ->
                            if (valor.length <= RegistroIncidenciasViewModel.MAX_OBJETIVO_CHARS) {
                                objetivoInput = valor
                                errorObjetivo = null
                            } else {
                                objetivoInput = valor.take(RegistroIncidenciasViewModel.MAX_OBJETIVO_CHARS)
                                errorObjetivo = "Máximo ${RegistroIncidenciasViewModel.MAX_OBJETIVO_CHARS} caracteres."
                            }
                        }
                    )

                    val ctaTextColor by animateColorAsState(
                        targetValue = if (esModoOscuro) DarkVoid else Color.White,
                        animationSpec = tween(THEME_TRANSITION_DURATION_MS),
                        label = "saveProfileCtaText"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(accentStart, accentEnd)))
                            .clickable {
                                val errores = onGuardarPerfil(
                                    nombreInput,
                                    aliasInput,
                                    ocupacionInput,
                                    objetivoInput,
                                    avatarIndex
                                )
                                errorNombre = errores["nombre"]
                                errorAlias = errores["alias"]
                                errorOcupacion = errores["ocupacion"]
                                errorObjetivo = errores["objetivo"]
                                if (errores.isEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPerfilGuardado("Perfil guardado: ${nombreInput.trim()}")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (perfil.estaConfigurado) "Actualizar perfil" else "Guardar perfil",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = ctaTextColor
                        )
                    }
                }
            }
        }

        // 4. Card: Preferencias de experiencia (accesos rápidos centralizados)
        item(key = "profile_preferences") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Preferencias de la app",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )

                    // Apariencia con Switch animado
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAlternarTema() }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemeToggleIcon(esModoOscuro = esModoOscuro, tint = colorScheme.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Modo oscuro",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = if (esModoOscuro) "Tema oscuro Fintech activo" else "Tema claro minimalista activo",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = esModoOscuro,
                            onCheckedChange = { onAlternarTema() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colorScheme.onPrimary,
                                checkedTrackColor = colorScheme.primary
                            )
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colorScheme.outline.copy(alpha = 0.35f)
                    )

                    PreferenceActionRow(
                        title = "Meta mensual",
                        subtitle = if (presupuestoMensual > 0.0) {
                            "Límite actual: $${String.format(Locale.US, "%.2f", presupuestoMensual)}"
                        } else {
                            "Sin definir"
                        },
                        icon = { SlidersVectorIcon(tint = colorScheme.primary, sizeDp = 18.dp) },
                        onClick = onConfigurarPresupuesto
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colorScheme.outline.copy(alpha = 0.35f)
                    )

                    PreferenceActionRow(
                        title = "Gastos rápidos",
                        subtitle = "$cantidadGastosRapidos accesos personalizables",
                        icon = { BoltVectorIcon(tint = colorScheme.primary, sizeDp = 18.dp) },
                        onClick = onAbrirGastosRapidos
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colorScheme.outline.copy(alpha = 0.35f)
                    )

                    PreferenceActionRow(
                        title = "Categorías",
                        subtitle = "$cantidadCategorias categorías configuradas",
                        icon = { SlidersVectorIcon(tint = colorScheme.secondary, sizeDp = 18.dp) },
                        onClick = onGestionarCategorias
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colorScheme.outline.copy(alpha = 0.35f)
                    )

                    PreferenceActionRow(
                        title = "Métodos de pago",
                        subtitle = "$cantidadMetodos métodos disponibles",
                        icon = { PaymentMethodIcon(metodo = "Tarjeta", tint = colorScheme.secondary, sizeDp = 18.dp) },
                        onClick = onGestionarMetodosPago
                    )
                }
            }
        }

        // 5. Card: Zona de peligro (Borrar datos / Borrar usuario)
        item(key = "profile_danger_zone") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colorScheme.errorContainer.copy(alpha = if (esModoOscuro) 0.32f else 0.45f),
                border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShieldWarningIcon(tint = colorScheme.error, sizeDp = 20.dp)
                        Column {
                            Text(
                                text = "Zona de control de datos",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.error
                            )
                            Text(
                                text = "Acciones permanentes sobre tus registros y usuario",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Acción 1: Borrar solo todos los gastos
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { confirmarBorrarGastos = true },
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TrashVectorIcon(tint = colorScheme.error, sizeDp = 18.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Borrar todos los gastos",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colorScheme.error
                                )
                                Text(
                                    text = "Elimina tus $cantidadRegistros movimiento(s), conserva tu perfil.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Acción 2: Borrar usuario y todos los datos ingresados
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.error)
                            .clickable { confirmarBorrarUsuario = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrashVectorIcon(tint = Color.White, sizeDp = 18.dp)
                            Text(
                                text = "Borrar usuario y todos los datos",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // Diálogo de confirmación: Borrar todos los gastos
    if (confirmarBorrarGastos) {
        DestructiveConfirmDialog(
            titulo = "¿Borrar todos los gastos?",
            descripcion = "Se eliminarán permanentemente todos los movimientos registrados ($cantidadRegistros). Tu perfil, categorías y métodos de pago se mantendrán intactos.",
            textoConfirmar = "Sí, borrar gastos",
            onDismiss = { confirmarBorrarGastos = false },
            onConfirm = {
                confirmarBorrarGastos = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onBorrarTodosLosGastos()
            }
        )
    }

    // Diálogo de confirmación: Borrar usuario y todos los datos
    if (confirmarBorrarUsuario) {
        DestructiveConfirmDialog(
            titulo = "¿Borrar usuario y todos los datos?",
            descripcion = "Esta acción eliminará tu perfil personal, todos los gastos guardados, tu meta mensual, gastos rápidos, categorías y métodos personalizados. La app volverá a su estado inicial.",
            textoConfirmar = "Borrar todo",
            onDismiss = { confirmarBorrarUsuario = false },
            onConfirm = {
                confirmarBorrarUsuario = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onBorrarUsuarioYDatos()
            }
        )
    }
}

@Composable
private fun TelemetryMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileInputField(
    label: String,
    placeholder: String,
    value: String,
    maxChars: Int,
    errorText: String?,
    fieldColors: androidx.compose.material3.TextFieldColors,
    singleLine: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    onValueChange: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            },
            isError = errorText != null,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 2,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = imeAction
            ),
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = errorText != null,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(120))
                ) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.error
                    )
                }
            }
            Text(
                text = "${value.length} / $maxChars",
                style = MaterialTheme.typography.labelSmall,
                color = if (value.length >= maxChars) colorScheme.error else colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PreferenceActionRow(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
        ChevronRightIcon(tint = colorScheme.onSurfaceVariant, sizeDp = 16.dp)
    }
}

@Composable
private fun DestructiveConfirmDialog(
    titulo: String,
    descripcion: String,
    textoConfirmar: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.45f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colorScheme.errorContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        ShieldWarningIcon(tint = colorScheme.error, sizeDp = 20.dp)
                    }
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                }

                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.surfaceVariant)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancelar",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colorScheme.error)
                            .clickable { onConfirm() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = textoConfirmar,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    RegistroIncidenciasTheme(darkTheme = true) {
        ProfileScreen(
            perfil = PerfilUsuario(
                nombre = "Enrique Ibarra",
                alias = "@enrique",
                ocupacion = "Ingeniería en Sistemas",
                objetivoFinanciero = "Ahorrar el 20% mensual para fondo de emergencia",
                avatarColorIndex = 0
            ),
            totalGastado = 248.50,
            cantidadRegistros = 14,
            presupuestoMensual = 500.0,
            cantidadCategorias = 5,
            cantidadMetodos = 3,
            cantidadGastosRapidos = 4,
            esModoOscuro = true,
            contentPadding = PaddingValues(),
            onGuardarPerfil = { _, _, _, _, _ -> emptyMap() },
            onPerfilGuardado = {},
            onAlternarTema = {},
            onConfigurarPresupuesto = {},
            onAbrirGastosRapidos = {},
            onGestionarCategorias = {},
            onGestionarMetodosPago = {},
            onBorrarTodosLosGastos = {},
            onBorrarUsuarioYDatos = {}
        )
    }
}
