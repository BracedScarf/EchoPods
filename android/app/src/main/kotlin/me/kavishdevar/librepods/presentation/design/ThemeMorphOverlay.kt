package me.kavishdevar.librepods.presentation.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.presentation.icons.AppleIcons
import me.kavishdevar.librepods.presentation.icons.MaterialIcons
import kotlin.math.hypot

@Composable
fun ThemeMorphHost(
    designSystem: DesignSystem,
    darkTheme: Boolean,
    themeTriggerKey: String = designSystem.name,
    themeToastLabel: String = if (designSystem == DesignSystem.Apple) "iOS Glass" else "Material Expressive",
    content: @Composable () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var previousKey by remember { mutableStateOf(themeTriggerKey) }
    var activeToastLabel by remember { mutableStateOf<String?>(null) }
    var activeToastApple by remember { mutableStateOf(designSystem == DesignSystem.Apple) }

    val shockwave = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(themeTriggerKey) {
        if (themeTriggerKey != previousKey) {
            previousKey = themeTriggerKey
            activeToastLabel = themeToastLabel
            activeToastApple = designSystem == DesignSystem.Apple
            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)

            launch {
                popScale.snapTo(0.974f)
                popScale.animateTo(1f, MotionSystem.ExpressiveBounceFloat)
            }
            launch {
                shockwave.snapTo(0.01f)
                shockwave.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                )
                shockwave.snapTo(0f)
            }
            delay(1500)
            if (activeToastLabel == themeToastLabel) {
                activeToastLabel = null
            }
        }
    }

    val ringPrimary = MaterialTheme.colorScheme.primary
    val ringSecondary = MaterialTheme.colorScheme.tertiary
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val s = popScale.value
                scaleX = s
                scaleY = s
            }
            .drawWithContent {
                drawContent()
                val progress = shockwave.value
                if (progress > 0f && progress < 1f) {
                    val center = Offset(size.width * 0.5f, size.height * 0.42f)
                    val maxRadius = hypot(size.width, size.height) * 0.72f
                    val radius = (maxRadius * progress).coerceAtLeast(1f)
                    val fade = (1f - progress).coerceIn(0f, 1f)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                ringSecondary.copy(alpha = 0.22f * fade),
                                ringPrimary.copy(alpha = 0.34f * fade),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius * 1.15f
                        ),
                        radius = radius * 1.15f,
                        center = center
                    )

                    drawCircle(
                        color = ringSecondary.copy(alpha = 0.65f * fade),
                        radius = radius,
                        center = center,
                        style = Stroke(width = (10f * (1f - progress * 0.6f)).dp.toPx())
                    )
                }
            }
    ) {
        content()

        AnimatedVisibility(
            visible = activeToastLabel != null,
            enter = slideInVertically(MotionSystem.StandardSpatialIntOffset) { -it } +
                fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
            exit = slideOutVertically(MotionSystem.StandardSpatialIntOffset) { -it } +
                fadeOut(tween(150)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f), CircleShape)
                    .appleSpecularBorder(CircleShape, darkTheme)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (activeToastApple) AppleIcons.AirPodsPro3 else MaterialIcons.Headphones,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = activeToastLabel ?: "",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
