package me.kavishdevar.librepods.presentation.design

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

object MotionSystem {
    val FastSpatialFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 540f
    )

    val StandardSpatialFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 420f
    )

    val GentleSpatialFloat = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 280f
    )

    val ExpressiveBounceFloat = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 440f
    )

    val StandardSpatialIntOffset = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 400f
    )

    val StandardSpatialColor = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 420f
    )

    val dialogEnter: EnterTransition =
        scaleIn(initialScale = 1.04f, animationSpec = FastSpatialFloat) + fadeIn(tween(180))

    val dialogExit: ExitTransition =
        scaleOut(targetScale = 0.96f, animationSpec = FastSpatialFloat) + fadeOut(tween(130))

    val sheetEnter: EnterTransition =
        slideInVertically(animationSpec = StandardSpatialIntOffset) { it } + fadeIn(tween(180))

    val sheetExit: ExitTransition =
        slideOutVertically(animationSpec = StandardSpatialIntOffset) { it } + fadeOut(tween(140))

    fun rubberBand(offset: Float, dimension: Float, constant: Float = 0.55f): Float {
        if (dimension <= 0f) return 0f
        val d = abs(offset)
        val result = (1f - (1f / ((d * constant / dimension) + 1f))) * dimension
        return result * sign(offset)
    }
}

fun Modifier.staggeredEntrance(
    index: Int,
    maxStaggerIndex: Int = 6
): Modifier = composed {
    val density = LocalDensity.current
    val initialTranslationPx = with(density) { 14.dp.toPx() }
    var hasAnimated by rememberSaveable { mutableStateOf(false) }
    val alphaAnim = remember { Animatable(if (hasAnimated) 1f else 0f) }
    val translationYAnim = remember { Animatable(if (hasAnimated) 0f else initialTranslationPx) }

    LaunchedEffect(Unit) {
        if (!hasAnimated) {
            val stepDelay = index.coerceIn(0, maxStaggerIndex) * 28L
            if (stepDelay > 0L) delay(stepDelay)
            launch { alphaAnim.animateTo(1f, MotionSystem.FastSpatialFloat) }
            launch { translationYAnim.animateTo(0f, MotionSystem.StandardSpatialFloat) }
            hasAnimated = true
        }
    }

    graphicsLayer {
        alpha = alphaAnim.value
        translationY = translationYAnim.value
    }
}
