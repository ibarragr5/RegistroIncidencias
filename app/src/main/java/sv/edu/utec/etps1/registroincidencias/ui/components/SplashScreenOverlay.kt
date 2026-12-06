package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan
import sv.edu.utec.etps1.registroincidencias.ui.theme.MutedSlateText
import sv.edu.utec.etps1.registroincidencias.ui.theme.ObsidianBlack
import sv.edu.utec.etps1.registroincidencias.ui.theme.PureFrostWhite
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme

/**
 * Splash screen animado con el ícono vectorial de la app.
 * Se enlaza de forma continua con `Theme.RegistroIncidencias.Splash` (#070B14)
 * para evitar parpadeos al iniciar.
 */
@Composable
fun SplashScreenOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    val iconScale = remember { Animatable(if (isPreview) 1f else 0.76f) }
    val iconAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val haloScale = remember { Animatable(if (isPreview) 1.15f else 0.7f) }
    val textAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val textOffsetY = remember { Animatable(if (isPreview) 0f else 20f) }
    val progressFraction = remember { Animatable(if (isPreview) 0.65f else 0f) }

    LaunchedEffect(visible) {
        if (!visible || isPreview) return@LaunchedEffect

        launch {
            iconAlpha.animateTo(1f, animationSpec = tween(260, easing = FastOutSlowInEasing))
        }
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            haloScale.animateTo(1.15f, animationSpec = tween(850, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            textAlpha.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            textOffsetY.animateTo(0f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            progressFraction.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 980, easing = FastOutSlowInEasing)
            )
        }

        delay(1150)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(380, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.07f, animationSpec = tween(380, easing = FastOutSlowInEasing)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            // Resplandor ambiental Cyber-Electric centrado detrás del ícono
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.45f)
                val radius = size.minDimension * 0.52f * haloScale.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.22f),
                            DeepDiagonalBlue.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                // Ícono vectorial principal (misma identidad que el launcher)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(124.dp)
                        .scale(iconScale.value)
                        .alpha(iconAlpha.value)
                ) {
                    AppBrandVectorIcon(sizeDp = 104.dp)
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = textAlpha.value
                        translationY = textOffsetY.value
                    }
                ) {
                    Text(
                        text = "Mis Gastos",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = PureFrostWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Control financiero personal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlateText
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Barra de progreso minimalista con gradiente
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .width(120.dp * progressFraction.value)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(DeepDiagonalBlue, ElectricCyan)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    RegistroIncidenciasTheme(darkTheme = true) {
        SplashScreenOverlay(visible = true, onFinished = {})
    }
}
