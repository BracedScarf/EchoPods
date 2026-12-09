package me.kavishdevar.librepods.presentation.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import me.kavishdevar.librepods.data.app.ColorStyle
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.echoPodsBackdrop(
    isApple: Boolean,
    isDark: Boolean
): Modifier = composed {
    val design = LocalDesign.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    val transition = rememberInfiniteTransition(label = "echoAurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraPhase"
    )

    val preset = if (design.colorStyle == ColorStyle.Custom) {
        EchoThemePreset.findBySeed(design.overrideMaterialColor)
    } else null

    val topOrbColor = when {
        preset != null -> if (isDark) preset.auroraTopDark else preset.auroraTopLight
        design.colorStyle != ColorStyle.Default -> primaryColor.copy(alpha = if (isDark) 0.18f else 0.11f)
        isApple && isDark -> Color(0xFF0A84FF).copy(alpha = 0.16f)
        isApple && !isDark -> Color(0xFF007AFF).copy(alpha = 0.11f)
        !isApple && isDark -> Color(0xFF8C7AFF).copy(alpha = 0.22f)
        else -> Color(0xFF5E4AE3).copy(alpha = 0.12f)
    }

    val bottomOrbColor = when {
        preset != null -> if (isDark) preset.auroraBottomDark else preset.auroraBottomLight
        design.colorStyle != ColorStyle.Default -> tertiaryColor.copy(alpha = if (isDark) 0.11f else 0.08f)
        isApple && isDark -> Color(0xFF5AC8FA).copy(alpha = 0.10f)
        isApple && !isDark -> Color(0xFF00A6FB).copy(alpha = 0.08f)
        !isApple && isDark -> Color(0xFFFFB4A2).copy(alpha = 0.12f)
        else -> Color(0xFFD95D39).copy(alpha = 0.08f)
    }

    drawBehind {
        val driftX = cos(phase) * size.width * 0.07f
        val driftY = sin(phase) * size.height * 0.04f

        val orb1Center = Offset(size.width * 0.22f + driftX, size.height * 0.14f + driftY)
        val orb1Radius = size.maxDimension * 0.56f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(topOrbColor, Color.Transparent),
                center = orb1Center,
                radius = orb1Radius
            ),
            radius = orb1Radius,
            center = orb1Center
        )

        val orb2Center = Offset(size.width * 0.84f - driftX, size.height * 0.68f - driftY)
        val orb2Radius = size.maxDimension * 0.48f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bottomOrbColor, Color.Transparent),
                center = orb2Center,
                radius = orb2Radius
            ),
            radius = orb2Radius,
            center = orb2Center
        )
    }
}
