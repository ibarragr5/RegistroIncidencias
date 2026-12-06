package sv.edu.utec.etps1.registroincidencias.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryFoodDark
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryFoodLight
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryLeisureDark
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryLeisureLight
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryServicesDark
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryServicesLight
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryTransportDark
import sv.edu.utec.etps1.registroincidencias.ui.theme.CategoryTransportLight
import sv.edu.utec.etps1.registroincidencias.ui.theme.DeepDiagonalBlue
import sv.edu.utec.etps1.registroincidencias.ui.theme.ElectricCyan
import sv.edu.utec.etps1.registroincidencias.ui.theme.PureFrostWhite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val CustomCategoryDarkPalette = listOf(
    Color(0xFF34D399), // Esmeralda
    Color(0xFFFBBF24), // Ámbar
    Color(0xFF818CF8), // Índigo
    Color(0xFFFB923C), // Naranja coral
    Color(0xFF2DD4BF), // Turquesa
    Color(0xFFE879F9)  // Fucsia suave
)

private val CustomCategoryLightPalette = listOf(
    Color(0xFF059669),
    Color(0xFFD97706),
    Color(0xFF4F46E5),
    Color(0xFFEA580C),
    Color(0xFF0D9488),
    Color(0xFFC026D3)
)

fun colorDeCategoria(categoria: String, esModoOscuro: Boolean): Color {
    return when (categoria.lowercase()) {
        "comida" -> if (esModoOscuro) CategoryFoodDark else CategoryFoodLight
        "transporte" -> if (esModoOscuro) CategoryTransportDark else CategoryTransportLight
        "servicios" -> if (esModoOscuro) CategoryServicesDark else CategoryServicesLight
        "ocio" -> if (esModoOscuro) CategoryLeisureDark else CategoryLeisureLight
        else -> {
            val palette = if (esModoOscuro) CustomCategoryDarkPalette else CustomCategoryLightPalette
            palette[abs(categoria.lowercase().hashCode()) % palette.size]
        }
    }
}

/**
 * Ícono vectorial de marca (billetera + tendencia financiera) coherente con el ícono de launcher.
 */
@Composable
fun AppBrandVectorIcon(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height

        // Fondo redondeado con degradado financiero
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0F1F44), DeepDiagonalBlue)
            ),
            cornerRadius = CornerRadius(w * 0.28f)
        )

        // Tarjeta superior cian asomando
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(ElectricCyan, Color(0xFF38BDF8))),
            topLeft = Offset(w * 0.26f, h * 0.17f),
            size = Size(w * 0.44f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.08f)
        )

        // Cuerpo de billetera
        drawRoundRect(
            color = PureFrostWhite,
            topLeft = Offset(w * 0.18f, h * 0.26f),
            size = Size(w * 0.60f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.13f)
        )

        // Barras de crecimiento internas
        drawRect(DeepDiagonalBlue, Offset(w * 0.28f, h * 0.56f), Size(w * 0.07f, h * 0.13f))
        drawRect(Color(0xFF3B82F6), Offset(w * 0.38f, h * 0.47f), Size(w * 0.07f, h * 0.22f))
        drawRect(ElectricCyan, Offset(w * 0.48f, h * 0.38f), Size(w * 0.07f, h * 0.31f))

        // Broche lateral
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(DeepDiagonalBlue, ElectricCyan)),
            topLeft = Offset(w * 0.59f, h * 0.44f),
            size = Size(w * 0.24f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.08f)
        )
        drawCircle(
            color = PureFrostWhite,
            radius = w * 0.036f,
            center = Offset(w * 0.67f, h * 0.53f)
        )
    }
}

@Composable
fun ThemeToggleIcon(
    esModoOscuro: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (esModoOscuro) 0f else 180f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "themeIconRotation"
    )

    AnimatedContent(
        targetState = esModoOscuro,
        transitionSpec = {
            (fadeIn(tween(260)) + scaleIn(initialScale = 0.65f, animationSpec = tween(300))) togetherWith
                (fadeOut(tween(200)) + scaleOut(targetScale = 0.65f, animationSpec = tween(220)))
        },
        modifier = modifier.rotate(rotation),
        label = "themeIconMorph"
    ) { dark ->
        Canvas(modifier = Modifier.size(20.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            if (dark) {
                val sunRadius = size.minDimension * 0.24f
                drawCircle(color = tint, radius = sunRadius, center = center)
                val innerRay = size.minDimension * 0.35f
                val outerRay = size.minDimension * 0.46f
                for (i in 0 until 8) {
                    val angleRad = Math.toRadians((i * 45).toDouble())
                    drawLine(
                        color = tint,
                        start = Offset(
                            x = center.x + (innerRay * cos(angleRad)).toFloat(),
                            y = center.y + (innerRay * sin(angleRad)).toFloat()
                        ),
                        end = Offset(
                            x = center.x + (outerRay * cos(angleRad)).toFloat(),
                            y = center.y + (outerRay * sin(angleRad)).toFloat()
                        ),
                        strokeWidth = 1.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                val r = size.minDimension * 0.40f
                val mainCircle = Path().apply {
                    addOval(Rect(center = Offset(center.x - r * 0.08f, center.y), radius = r))
                }
                val cutoutCircle = Path().apply {
                    addOval(Rect(center = Offset(center.x + r * 0.36f, center.y - r * 0.24f), radius = r * 0.82f))
                }
                val crescentMoon = Path().apply {
                    op(mainCircle, cutoutCircle, PathOperation.Difference)
                }
                drawPath(path = crescentMoon, color = tint)
                drawCircle(
                    color = tint,
                    radius = 1.5.dp.toPx(),
                    center = Offset(center.x + r * 0.58f, center.y - r * 0.48f)
                )
            }
        }
    }
}

@Composable
fun CategoryVectorIcon(
    categoria: String,
    tint: Color,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.75.dp.toPx()

        when (categoria.lowercase()) {
            "comida" -> {
                drawLine(tint, Offset(w * 0.32f, h * 0.16f), Offset(w * 0.32f, h * 0.84f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.21f, h * 0.16f), Offset(w * 0.21f, h * 0.40f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.43f, h * 0.16f), Offset(w * 0.43f, h * 0.40f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.21f, h * 0.40f), Offset(w * 0.43f, h * 0.40f), stroke, StrokeCap.Round)
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.60f, h * 0.16f),
                    size = Size(w * 0.24f, h * 0.32f),
                    style = Stroke(width = stroke)
                )
                drawLine(tint, Offset(w * 0.72f, h * 0.48f), Offset(w * 0.72f, h * 0.84f), stroke, StrokeCap.Round)
            }

            "transporte" -> {
                val body = Path().apply {
                    moveTo(w * 0.14f, h * 0.56f)
                    lineTo(w * 0.24f, h * 0.28f)
                    lineTo(w * 0.76f, h * 0.28f)
                    lineTo(w * 0.86f, h * 0.56f)
                    lineTo(w * 0.86f, h * 0.74f)
                    lineTo(w * 0.14f, h * 0.74f)
                    close()
                }
                drawPath(body, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
                drawLine(tint, Offset(w * 0.22f, h * 0.52f), Offset(w * 0.78f, h * 0.52f), stroke * 0.85f)
                drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.28f, h * 0.77f))
                drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.72f, h * 0.77f))
            }

            "servicios" -> {
                val bolt = Path().apply {
                    moveTo(w * 0.58f, h * 0.12f)
                    lineTo(w * 0.24f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.88f)
                    lineTo(w * 0.76f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.44f)
                    close()
                }
                drawPath(bolt, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
            }

            "ocio" -> {
                val star = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.61f, h * 0.38f)
                    lineTo(w * 0.88f, h * 0.40f)
                    lineTo(w * 0.67f, h * 0.58f)
                    lineTo(w * 0.74f, h * 0.86f)
                    lineTo(w * 0.50f, h * 0.70f)
                    lineTo(w * 0.26f, h * 0.86f)
                    lineTo(w * 0.33f, h * 0.58f)
                    lineTo(w * 0.12f, h * 0.40f)
                    lineTo(w * 0.39f, h * 0.38f)
                    close()
                }
                drawPath(star, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
            }

            else -> {
                // Etiqueta personalizada
                val tag = Path().apply {
                    moveTo(w * 0.18f, h * 0.20f)
                    lineTo(w * 0.54f, h * 0.20f)
                    lineTo(w * 0.84f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.18f, h * 0.52f)
                    close()
                }
                drawPath(tag, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.38f))
            }
        }
    }
}

@Composable
fun PaymentMethodIcon(
    metodo: String,
    tint: Color,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()

        when (metodo.lowercase()) {
            "tarjeta" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.10f, h * 0.22f),
                    size = Size(w * 0.80f, h * 0.56f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(width = stroke)
                )
                drawLine(tint, Offset(w * 0.10f, h * 0.42f), Offset(w * 0.90f, h * 0.42f), stroke * 1.1f)
                drawLine(tint, Offset(w * 0.22f, h * 0.62f), Offset(w * 0.46f, h * 0.62f), stroke, StrokeCap.Round)
            }

            "efectivo" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.10f, h * 0.24f),
                    size = Size(w * 0.80f, h * 0.52f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = tint,
                    radius = h * 0.13f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = stroke)
                )
            }

            "transferencia" -> {
                drawLine(tint, Offset(w * 0.18f, h * 0.36f), Offset(w * 0.82f, h * 0.36f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.22f), Offset(w * 0.82f, h * 0.36f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.64f), Offset(w * 0.18f, h * 0.64f), stroke, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.78f), Offset(w * 0.18f, h * 0.64f), stroke, StrokeCap.Round)
            }

            else -> {
                // Billetera / método personalizado
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.24f),
                    size = Size(w * 0.72f, h * 0.52f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(width = stroke)
                )
                drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.68f, h * 0.50f))
            }
        }
    }
}

@Composable
fun ShareVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 18.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()
        val pTop = Offset(w * 0.72f, h * 0.22f)
        val pMid = Offset(w * 0.26f, h * 0.50f)
        val pBot = Offset(w * 0.72f, h * 0.78f)
        drawLine(tint, pMid, pTop, stroke, StrokeCap.Round)
        drawLine(tint, pMid, pBot, stroke, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.11f, center = pTop)
        drawCircle(tint, radius = w * 0.11f, center = pMid)
        drawCircle(tint, radius = w * 0.11f, center = pBot)
    }
}

@Composable
fun TrashVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 20.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.80f, h * 0.28f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.38f, h * 0.18f), Offset(w * 0.62f, h * 0.18f), stroke, StrokeCap.Round)
        val body = Path().apply {
            moveTo(w * 0.28f, h * 0.28f)
            lineTo(w * 0.33f, h * 0.84f)
            lineTo(w * 0.67f, h * 0.84f)
            lineTo(w * 0.72f, h * 0.28f)
        }
        drawPath(body, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.44f, h * 0.42f), Offset(w * 0.45f, h * 0.70f), stroke * 0.9f, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.56f, h * 0.42f), Offset(w * 0.55f, h * 0.70f), stroke * 0.9f, StrokeCap.Round)
    }
}

@Composable
fun EditVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 16.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()
        val pencil = Path().apply {
            moveTo(w * 0.20f, h * 0.80f)
            lineTo(w * 0.26f, h * 0.58f)
            lineTo(w * 0.68f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.32f)
            lineTo(w * 0.42f, h * 0.74f)
            close()
        }
        drawPath(pencil, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
    }
}

@Composable
fun DashboardNavIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 20.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val stroke = 1.8.dp.toPx()
        val gap = w * 0.12f
        val boxSize = (w - gap * 3f) / 2f
        val radius = CornerRadius(3.dp.toPx())

        drawRoundRect(tint, Offset(gap, gap), Size(boxSize, boxSize), radius, Stroke(stroke))
        drawRoundRect(tint, Offset(gap * 2f + boxSize, gap), Size(boxSize, boxSize), radius, Stroke(stroke))
        drawRoundRect(tint, Offset(gap, gap * 2f + boxSize), Size(boxSize, boxSize), radius, Stroke(stroke))
        drawRoundRect(tint, Offset(gap * 2f + boxSize, gap * 2f + boxSize), Size(boxSize, boxSize), radius, Stroke(stroke))
    }
}

@Composable
fun HistoryNavIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 20.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()
        val ys = listOf(0.26f, 0.50f, 0.74f)
        ys.forEach { y ->
            drawCircle(tint, radius = stroke * 0.7f, center = Offset(w * 0.20f, h * y))
            drawLine(
                color = tint,
                start = Offset(w * 0.36f, h * y),
                end = Offset(w * 0.84f, h * y),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun PlusVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 20.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.4.dp.toPx()
        drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.82f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), stroke, StrokeCap.Round)
    }
}

@Composable
fun BoltVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 18.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        val bolt = Path().apply {
            moveTo(w * 0.56f, h * 0.12f)
            lineTo(w * 0.24f, h * 0.54f)
            lineTo(w * 0.49f, h * 0.54f)
            lineTo(w * 0.43f, h * 0.88f)
            lineTo(w * 0.76f, h * 0.44f)
            lineTo(w * 0.51f, h * 0.44f)
            close()
        }
        drawPath(bolt, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
    }
}

@Composable
fun SearchVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 18.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        drawCircle(
            color = tint,
            radius = w * 0.28f,
            center = Offset(w * 0.44f, h * 0.44f),
            style = Stroke(width = stroke)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.65f, h * 0.65f),
            end = Offset(w * 0.84f, h * 0.84f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun CloseVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 16.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()
        drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), stroke, StrokeCap.Round)
    }
}

@Composable
fun EmptyWalletIllustration(accent: Color, muted: Color, modifier: Modifier = Modifier, sizeDp: Dp = 52.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()
        drawCircle(color = accent.copy(alpha = 0.12f), radius = w * 0.46f, center = Offset(w * 0.5f, h * 0.5f))
        drawRoundRect(
            color = muted,
            topLeft = Offset(w * 0.22f, h * 0.30f),
            size = Size(w * 0.56f, h * 0.40f),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = Stroke(width = stroke)
        )
        drawRoundRect(
            color = accent,
            topLeft = Offset(w * 0.54f, h * 0.44f),
            size = Size(w * 0.24f, h * 0.14f),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(width = stroke)
        )
        drawCircle(color = accent, radius = 2.2.dp.toPx(), center = Offset(w * 0.63f, h * 0.51f))
    }
}

val AvatarGradientPresets: List<Pair<Color, Color>> = listOf(
    Color(0xFF2563EB) to Color(0xFF00D9F5), // Cyber Electric
    Color(0xFF7C3AED) to Color(0xFFEC4899), // Violet Nebula
    Color(0xFF059669) to Color(0xFF34D399), // Emerald Pulse
    Color(0xFFEA580C) to Color(0xFFFB7185), // Sunset Coral
    Color(0xFFD97706) to Color(0xFFFBBF24)  // Amber Gold
)

@Composable
fun ProfileNavIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 20.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        // Cabeza
        drawCircle(
            color = tint,
            radius = w * 0.19f,
            center = Offset(w * 0.50f, h * 0.33f),
            style = Stroke(width = stroke)
        )
        // Hombros / arco del torso
        val shoulders = Path().apply {
            moveTo(w * 0.18f, h * 0.84f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.84f)
        }
        drawPath(shoulders, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}

@Composable
fun ChevronRightIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 16.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()
        drawLine(tint, Offset(w * 0.36f, h * 0.22f), Offset(w * 0.68f, h * 0.50f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.68f, h * 0.50f), Offset(w * 0.36f, h * 0.78f), stroke, StrokeCap.Round)
    }
}

@Composable
fun SlidersVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 18.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()
        // Fila 1
        drawLine(tint, Offset(w * 0.14f, h * 0.28f), Offset(w * 0.86f, h * 0.28f), stroke, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.36f, h * 0.28f))
        // Fila 2
        drawLine(tint, Offset(w * 0.14f, h * 0.72f), Offset(w * 0.86f, h * 0.72f), stroke, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.64f, h * 0.72f))
    }
}

@Composable
fun ShieldWarningIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 18.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.75.dp.toPx()
        val triangle = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.82f)
            lineTo(w * 0.12f, h * 0.82f)
            close()
        }
        drawPath(triangle, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.50f, h * 0.40f), Offset(w * 0.50f, h * 0.60f), stroke, StrokeCap.Round)
        drawCircle(tint, radius = stroke * 0.65f, center = Offset(w * 0.50f, h * 0.71f))
    }
}

@Composable
fun CheckVectorIcon(tint: Color, modifier: Modifier = Modifier, sizeDp: Dp = 18.dp) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()
        val check = Path().apply {
            moveTo(w * 0.22f, h * 0.52f)
            lineTo(w * 0.43f, h * 0.73f)
            lineTo(w * 0.80f, h * 0.30f)
        }
        drawPath(
            path = check,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
