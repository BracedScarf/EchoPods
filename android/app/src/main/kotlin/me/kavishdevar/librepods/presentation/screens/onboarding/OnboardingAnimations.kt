package me.kavishdevar.librepods.presentation.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import me.kavishdevar.librepods.core.R as coreR
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.presentation.design.MotionSystem
import me.kavishdevar.librepods.presentation.design.appleSpecularBorder
import me.kavishdevar.librepods.presentation.icons.AppleIcons
import me.kavishdevar.librepods.presentation.icons.LocalIcons
import me.kavishdevar.librepods.presentation.icons.MaterialIcons
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EchoPodsOpeningHero(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary

    val openingBloom = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        openingBloom.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "openingEcho")
    val waveClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "echoWaveClock"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroFloatY"
    )

    Box(
        modifier = modifier.size(216.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension / 2f
            val bloom = openingBloom.value

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = (if (isDark) 0.30f else 0.18f) * bloom),
                        accentColor.copy(alpha = (if (isDark) 0.14f else 0.08f) * bloom),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxR
                ),
                radius = maxR,
                center = center
            )

            // 18-bar radial acoustic spectrum ring breathing with echo clock
            val spectrumInnerR = maxR * 0.56f * bloom
            val barCount = 18
            for (k in 0 until barCount) {
                val theta = (k * (360f / barCount) - 90f) * (Math.PI / 180.0)
                val wave = 0.5f + 0.5f * sin(waveClock * Math.PI * 2.0 * 2.0 + k * 0.7).toFloat()
                val barLen = (4.dp.toPx() + 9.dp.toPx() * wave) * bloom
                val startPos = Offset(
                    x = center.x + (spectrumInnerR * cos(theta)).toFloat(),
                    y = center.y + (spectrumInnerR * sin(theta)).toFloat()
                )
                val endPos = Offset(
                    x = center.x + ((spectrumInnerR + barLen) * cos(theta)).toFloat(),
                    y = center.y + ((spectrumInnerR + barLen) * sin(theta)).toFloat()
                )
                drawLine(
                    color = (if (k % 3 == 0) accentColor else primaryColor).copy(alpha = 0.36f * bloom),
                    start = startPos,
                    end = endPos,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Three continuous radiating acoustic echo rings
            for (i in 0..2) {
                val p = (waveClock + i / 3f) % 1f
                val ringRadius = (maxR * 0.34f + maxR * 0.64f * p) * bloom
                val ringAlpha = (1f - p) * (1f - p) * 0.55f * bloom
                drawCircle(
                    color = if (i % 2 == 0) accentColor.copy(alpha = ringAlpha) else primaryColor.copy(alpha = ringAlpha),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = (2.4f * (1f - p * 0.5f)).dp.toPx())
                )
            }

            // Orbiting acoustic sparks
            val orbitR = maxR * 0.72f * bloom
            for (j in 0..3) {
                val angle = (waveClock * 360f + j * 90f) * (Math.PI / 180.0)
                val dotCenter = Offset(
                    x = center.x + (orbitR * cos(angle)).toFloat(),
                    y = center.y + (orbitR * sin(angle)).toFloat()
                )
                drawCircle(
                    color = (if (j % 2 == 0) accentColor else primaryColor).copy(alpha = 0.65f * bloom),
                    radius = 2.5.dp.toPx(),
                    center = dotCenter
                )
            }
        }

        Image(
            bitmap = ImageBitmap.imageResource(coreR.drawable.img_airpods_pro_2_buds),
            contentDescription = null,
            modifier = Modifier
                .size(138.dp)
                .graphicsLayer {
                    val b = openingBloom.value
                    val s = 0.74f + 0.26f * b
                    scaleX = s
                    scaleY = s
                    alpha = b
                    translationY = floatY.dp.toPx()
                }
        )
    }
}

@Composable
fun DualWorldMorphHero(
    designSystem: DesignSystem,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val isApple = designSystem == DesignSystem.Apple
    var prevSystem by remember { mutableStateOf(designSystem) }
    val ripple = remember { Animatable(0f) }
    val bounceScale = remember { Animatable(1f) }

    LaunchedEffect(designSystem) {
        if (designSystem != prevSystem) {
            prevSystem = designSystem
            launch {
                bounceScale.snapTo(0.95f)
                bounceScale.animateTo(1f, MotionSystem.ExpressiveBounceFloat)
            }
            launch {
                ripple.snapTo(0.01f)
                ripple.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
                ripple.snapTo(0f)
            }
        }
    }

    val corner by animateDpAsState(
        targetValue = if (isApple) 28.dp else 24.dp,
        animationSpec = spring<Dp>(dampingRatio = 0.72f, stiffness = 440f),
        label = "morphCardCorner"
    )
    val cardBg by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "morphCardBg"
    )
    val accent by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.primary,
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "morphAccent"
    )
    val secondaryAccent by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.tertiary,
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "morphSecAccent"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isApple) 1f else 1.06f,
        animationSpec = MotionSystem.ExpressiveBounceFloat,
        label = "morphBadgeScale"
    )

    val cardShape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp)
            .graphicsLayer {
                val s = bounceScale.value
                scaleX = s
                scaleY = s
            }
            .clip(cardShape)
            .background(cardBg, cardShape)
            .then(
                if (isApple) {
                    Modifier.appleSpecularBorder(cardShape, isDark)
                } else {
                    Modifier.border(1.5.dp, accent.copy(alpha = 0.45f), cardShape)
                }
            )
            .padding(18.dp)
    ) {
        // Local morph ripple overlay inside hero preview
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = ripple.value
            if (p > 0f && p < 1f) {
                val r = size.maxDimension * p * 0.9f
                val alpha = (1f - p) * 0.45f
                drawCircle(
                    color = accent.copy(alpha = alpha),
                    radius = r,
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    style = Stroke(width = 4.dp.toPx())
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .graphicsLayer {
                                scaleX = badgeScale
                                scaleY = badgeScale
                            }
                            .clip(
                                if (isApple) CircleShape
                                else MaterialShapes.SoftBurst.normalized().toShape()
                            )
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isApple) AppleIcons.AirPodsPro3 else MaterialIcons.Headphones,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "EchoPods Preview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isApple) "iOS Glass • Frosted & Pill" else "Material Expressive • Bold & Crisp",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Honest greyed-out disconnected status pill instead of fake "94%" battery
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f))
                        .border(
                            0.5.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
                    )
                    Text(
                        text = "Not Connected",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                // Disabled/greyed-out ANC preview bar while no earbuds are paired yet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .alpha(0.42f)
                        .clip(if (isApple) CircleShape else RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = if (isApple) CircleShape else RoundedCornerShape(14.dp)
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Off", "Transparency", "Adaptive", "ANC").forEach { modeLabel ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(if (isApple) CircleShape else RoundedCornerShape(10.dp))
                                .background(secondaryAccent.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = modeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Text(
                    text = "Connect earbuds to unlock live battery & ANC controls",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LocalVaultShieldHero(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val greenColor = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
    val transition = rememberInfiniteTransition(label = "vaultShield")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shieldSpin"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shieldPulse"
    )

    Canvas(modifier = modifier.size(96.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(greenColor.copy(alpha = 0.20f), Color.Transparent),
                center = c,
                radius = r
            ),
            radius = r,
            center = c
        )

        rotate(spin, pivot = c) {
            drawArc(
                color = primaryColor.copy(alpha = 0.45f),
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                topLeft = Offset(c.x - r * 0.84f, c.y - r * 0.84f),
                size = Size(r * 1.68f, r * 1.68f)
            )
            drawArc(
                color = greenColor.copy(alpha = 0.55f),
                startAngle = 180f,
                sweepAngle = 110f,
                useCenter = false,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                topLeft = Offset(c.x - r * 0.84f, c.y - r * 0.84f),
                size = Size(r * 1.68f, r * 1.68f)
            )
        }

        val shieldR = r * 0.50f * pulse
        val shield = Path().apply {
            moveTo(c.x, c.y - shieldR)
            lineTo(c.x + shieldR * 0.82f, c.y - shieldR * 0.55f)
            lineTo(c.x + shieldR * 0.82f, c.y + shieldR * 0.1f)
            cubicTo(
                c.x + shieldR * 0.82f, c.y + shieldR * 0.65f,
                c.x + shieldR * 0.25f, c.y + shieldR * 0.92f,
                c.x, c.y + shieldR
            )
            cubicTo(
                c.x - shieldR * 0.25f, c.y + shieldR * 0.92f,
                c.x - shieldR * 0.82f, c.y + shieldR * 0.65f,
                c.x - shieldR * 0.82f, c.y + shieldR * 0.1f
            )
            lineTo(c.x - shieldR * 0.82f, c.y - shieldR * 0.55f)
            close()
        }
        drawPath(path = shield, color = greenColor.copy(alpha = 0.18f))
        drawPath(
            path = shield,
            color = greenColor,
            style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round)
        )
    }
}

@Composable
fun StackScannerHero(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary
    val transition = rememberInfiniteTransition(label = "stackScanner")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .appleSpecularBorder(RoundedCornerShape(22.dp), isDark)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InterlockingGearsHero(
                modifier = Modifier.size(64.dp),
                isDark = isDark
            )

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                val midY = size.height / 2f
                val path1 = Path()
                val path2 = Path()
                val steps = 40
                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val x = t * size.width
                    val env = sin(t * Math.PI).toFloat()
                    val y1 = midY + sin(t * 10f + phase) * size.height * 0.26f * env
                    val y2 = midY + sin(t * 7f - phase * 1.2f) * size.height * 0.18f * env
                    if (i == 0) {
                        path1.moveTo(x, y1)
                        path2.moveTo(x, y2)
                    } else {
                        path1.lineTo(x, y1)
                        path2.lineTo(x, y2)
                    }
                }
                drawPath(
                    path = path2,
                    color = accentColor.copy(alpha = 0.55f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawPath(
                    path = path1,
                    color = primaryColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun InterlockingGearsHero(
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.tertiary,
    speedMultiplier: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "interlockingGears")
    val baseAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (9000f / speedMultiplier.coerceAtLeast(0.25f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "gearRotation"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = size.minDimension

        // Gear 1: 12-tooth primary gear turning clockwise
        val g1Center = Offset(w * 0.36f, h * 0.56f)
        val g1OuterR = unit * 0.32f
        val g1InnerR = g1OuterR * 0.76f
        rotate(baseAngle, pivot = g1Center) {
            drawPrecisionGear(
                center = g1Center,
                outerRadius = g1OuterR,
                rootRadius = g1InnerR,
                teeth = 12,
                color = primaryColor.copy(alpha = if (isDark) 0.90f else 0.85f)
            )
        }

        // Gear 2: 8-tooth meshing gear turning counter-clockwise at 12/8 = 1.5x angular velocity
        val pitchSum12 = (g1OuterR + g1InnerR) * 0.5f + (unit * 0.22f + unit * 0.22f * 0.74f) * 0.5f
        val g2Center = Offset(
            x = g1Center.x + pitchSum12 * 0.78f,
            y = g1Center.y - pitchSum12 * 0.62f
        )
        rotate(-baseAngle * 1.5f + 22.5f, pivot = g2Center) {
            drawPrecisionGear(
                center = g2Center,
                outerRadius = unit * 0.22f,
                rootRadius = unit * 0.22f * 0.74f,
                teeth = 8,
                color = accentColor.copy(alpha = if (isDark) 0.88f else 0.82f)
            )
        }

        // Gear 3: 6-tooth micro gear turning clockwise at 2.0x angular velocity
        val g3Center = Offset(
            x = g1Center.x + pitchSum12 * 0.85f,
            y = g1Center.y + pitchSum12 * 0.42f
        )
        rotate(baseAngle * 2f + 15f, pivot = g3Center) {
            drawPrecisionGear(
                center = g3Center,
                outerRadius = unit * 0.16f,
                rootRadius = unit * 0.16f * 0.72f,
                teeth = 6,
                color = primaryColor.copy(alpha = 0.65f)
            )
        }
    }
}

private fun DrawScope.drawPrecisionGear(
    center: Offset,
    outerRadius: Float,
    rootRadius: Float,
    teeth: Int,
    color: Color
) {
    val gearPath = Path()
    val step = (Math.PI * 2.0) / teeth
    for (i in 0 until teeth) {
        val base = i * step
        val a0 = base
        val a1 = base + step * 0.18
        val a2 = base + step * 0.30
        val a3 = base + step * 0.58
        val a4 = base + step * 0.70

        val p0 = Offset(center.x + (rootRadius * cos(a0)).toFloat(), center.y + (rootRadius * sin(a0)).toFloat())
        val p1 = Offset(center.x + (rootRadius * cos(a1)).toFloat(), center.y + (rootRadius * sin(a1)).toFloat())
        val p2 = Offset(center.x + (outerRadius * cos(a2)).toFloat(), center.y + (outerRadius * sin(a2)).toFloat())
        val p3 = Offset(center.x + (outerRadius * cos(a3)).toFloat(), center.y + (outerRadius * sin(a3)).toFloat())
        val p4 = Offset(center.x + (rootRadius * cos(a4)).toFloat(), center.y + (rootRadius * sin(a4)).toFloat())

        if (i == 0) gearPath.moveTo(p0.x, p0.y) else gearPath.lineTo(p0.x, p0.y)
        gearPath.lineTo(p1.x, p1.y)
        gearPath.lineTo(p2.x, p2.y)
        gearPath.lineTo(p3.x, p3.y)
        gearPath.lineTo(p4.x, p4.y)
    }
    gearPath.close()

    drawPath(path = gearPath, color = color.copy(alpha = 0.22f))
    drawPath(
        path = gearPath,
        color = color,
        style = Stroke(width = (outerRadius * 0.14f).coerceAtLeast(1.4.dp.toPx()), join = StrokeJoin.Round)
    )
    drawCircle(
        color = color,
        radius = rootRadius * 0.34f,
        center = center,
        style = Stroke(width = (outerRadius * 0.13f).coerceAtLeast(1.3.dp.toPx()))
    )
}

@Composable
fun PermissionRadarHero(
    grantedStates: List<Boolean>,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val greenColor = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
    val neutralColor = MaterialTheme.colorScheme.outlineVariant

    val transition = rememberInfiniteTransition(label = "permRadar")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarSweep"
    )

    val nodeAlphas = grantedStates.mapIndexed { idx, granted ->
        animateFloatAsState(
            targetValue = if (granted) 1f else 0.35f,
            animationSpec = MotionSystem.ExpressiveBounceFloat,
            label = "radarNodeAlpha$idx"
        ).value
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(96.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension / 2f

            drawCircle(
                color = primaryColor.copy(alpha = 0.12f),
                radius = maxR * 0.92f,
                center = c,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = primaryColor.copy(alpha = 0.18f),
                radius = maxR * 0.56f,
                center = c,
                style = Stroke(width = 1.dp.toPx())
            )

            rotate(sweepAngle, pivot = c) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1f to primaryColor.copy(alpha = 0.38f),
                        center = c
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(c.x - maxR * 0.92f, c.y - maxR * 0.92f),
                    size = Size(maxR * 1.84f, maxR * 1.84f)
                )
            }

            val orbitR = maxR * 0.80f
            val count = grantedStates.size.coerceAtLeast(1)
            grantedStates.forEachIndexed { idx, granted ->
                val deg = -90.0 + idx * (360.0 / count)
                val rad = Math.toRadians(deg)
                val pos = Offset(
                    c.x + (orbitR * cos(rad)).toFloat(),
                    c.y + (orbitR * sin(rad)).toFloat()
                )
                val a = nodeAlphas.getOrElse(idx) { 0.4f }
                val nodeColor = if (granted) greenColor else neutralColor
                if (granted) {
                    drawCircle(
                        color = greenColor.copy(alpha = 0.25f * a),
                        radius = 8.dp.toPx(),
                        center = pos
                    )
                }
                drawCircle(
                    color = nodeColor.copy(alpha = a),
                    radius = (if (granted) 4.8f else 3.8f).dp.toPx(),
                    center = pos
                )
            }
        }

        Icon(
            imageVector = LocalIcons.current.AirPodsPro3,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
    }
}
