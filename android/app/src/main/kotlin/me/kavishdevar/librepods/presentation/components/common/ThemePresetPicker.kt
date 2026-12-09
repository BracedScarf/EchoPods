package me.kavishdevar.librepods.presentation.components.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.data.app.ColorStyle
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.presentation.design.EchoThemePreset
import me.kavishdevar.librepods.presentation.design.LocalDesign
import me.kavishdevar.librepods.presentation.design.MotionSystem
import me.kavishdevar.librepods.presentation.design.appleSpecularBorder
import me.kavishdevar.librepods.presentation.design.sectionHeader
import me.kavishdevar.librepods.presentation.icons.LocalIcons

@Composable
fun ThemePresetStrip(
    colorStyle: ColorStyle,
    selectedSeedColor: Color,
    onSelectDefault: () -> Unit,
    onSelectPreset: (EchoThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val design = LocalDesign.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val m3eEnabled = design.system == DesignSystem.Material
    val outerShape = RoundedCornerShape(if (m3eEnabled) 24.dp else 28.dp)
    val activePreset = if (colorStyle == ColorStyle.Custom) {
        EchoThemePreset.findBySeed(selectedSeedColor)
    } else null
    val activeLabel = when {
        colorStyle == ColorStyle.Default -> "Default"
        colorStyle == ColorStyle.Wallpaper -> "Wallpaper"
        activePreset != null -> activePreset.displayName
        else -> "Custom"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, outerShape)
            .then(
                if (!m3eEnabled) Modifier.appleSpecularBorder(outerShape, isDark)
                else Modifier
            )
            .clip(outerShape)
            .padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Popular Themes",
                color = if (m3eEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.sectionHeader,
                style = MaterialTheme.typography.labelMediumEmphasized
            )
            Text(
                text = activeLabel,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val defaultPrimary = if (design.system == DesignSystem.Apple) Color(0xFF0A84FF) else Color(0xFF5E4AE3)
            val defaultAccent = if (design.system == DesignSystem.Apple) Color(0xFF5AC8FA) else Color(0xFFFFB4A2)
            val defaultSurface = if (isDark) {
                if (design.system == DesignSystem.Apple) Color(0xFF05060A) else Color(0xFF11111B)
            } else {
                if (design.system == DesignSystem.Apple) Color(0xFFF2F4F9) else Color(0xFFF7F4FF)
            }

            ThemeSwatchPill(
                name = "Default",
                primary = defaultPrimary,
                accent = defaultAccent,
                surface = defaultSurface,
                selected = colorStyle == ColorStyle.Default,
                onClick = onSelectDefault
            )

            EchoThemePreset.entries.forEach { preset ->
                ThemeSwatchPill(
                    name = preset.displayName,
                    primary = preset.previewPrimary,
                    accent = preset.previewAccent,
                    surface = if (isDark) preset.previewSurfaceDark else preset.previewSurfaceLight,
                    selected = activePreset == preset,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }
    }
}

@Composable
private fun ThemeSwatchPill(
    name: String,
    primary: Color,
    accent: Color,
    surface: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = MotionSystem.ExpressiveBounceFloat,
        label = "swatchScale"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
        },
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "swatchBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        },
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "swatchBorder"
    )

    val pillShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(86.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(pillShape)
            .background(bg, pillShape)
            .border(if (selected) 1.5.dp else 0.5.dp, borderColor, pillShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onClick()
                    }
                )
            }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(surface)
                .border(1.dp, primary.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(primary, accent))),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = LocalIcons.current.Check,
                        contentDescription = null,
                        tint = if (primary.luminance() > 0.65f) Color.Black else Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ThemePresetGrid(
    colorStyle: ColorStyle,
    selectedSeedColor: Color,
    onSelectPreset: (EchoThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val design = LocalDesign.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val m3eEnabled = design.system == DesignSystem.Material
    val activePreset = if (colorStyle == ColorStyle.Custom) {
        EchoThemePreset.findBySeed(selectedSeedColor)
    } else null
    val outerShape = RoundedCornerShape(if (m3eEnabled) 24.dp else 28.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, outerShape)
            .then(
                if (!m3eEnabled) Modifier.appleSpecularBorder(outerShape, isDark)
                else Modifier
            )
            .clip(outerShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Curated Themes",
                color = if (m3eEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.sectionHeader,
                style = MaterialTheme.typography.labelMediumEmphasized
            )
            Text(
                text = activePreset?.tagline ?: "10 Studio Palettes",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        EchoThemePreset.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { preset ->
                    ThemeGridCard(
                        preset = preset,
                        isDark = isDark,
                        selected = activePreset == preset,
                        onClick = { onSelectPreset(preset) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeGridCard(
    preset: EchoThemePreset,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = MotionSystem.ExpressiveBounceFloat,
        label = "gridThemeScale"
    )
    val cardBg by animateColorAsState(
        targetValue = if (selected) {
            preset.previewPrimary.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f)
        },
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "gridThemeBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) preset.previewPrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "gridThemeBorder"
    )
    val shape = RoundedCornerShape(18.dp)
    val surfaceColor = if (isDark) preset.previewSurfaceDark else preset.previewSurfaceLight

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(cardBg, shape)
            .border(if (selected) 1.5.dp else 0.5.dp, borderColor, shape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onClick()
                    }
                )
            }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(surfaceColor)
                .border(1.dp, preset.previewPrimary.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(preset.previewPrimary)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(preset.previewAccent)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.tagline,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) preset.previewPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(preset.previewPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LocalIcons.current.Check,
                    contentDescription = null,
                    tint = if (preset.previewPrimary.luminance() > 0.65f) Color.Black else Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
