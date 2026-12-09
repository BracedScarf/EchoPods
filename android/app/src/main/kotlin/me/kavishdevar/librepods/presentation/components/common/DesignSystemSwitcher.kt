package me.kavishdevar.librepods.presentation.components.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.data.app.NightTheme
import me.kavishdevar.librepods.presentation.design.LocalDesign
import me.kavishdevar.librepods.presentation.design.MotionSystem
import me.kavishdevar.librepods.presentation.design.appleSpecularBorder
import me.kavishdevar.librepods.presentation.design.sectionHeader
import me.kavishdevar.librepods.presentation.icons.AppleIcons
import me.kavishdevar.librepods.presentation.icons.LocalIcons
import me.kavishdevar.librepods.presentation.icons.MaterialIcons

@Composable
fun DesignSystemSwitcher(
    designSystem: DesignSystem,
    nightMode: NightTheme,
    onSelectApple: () -> Unit,
    onSelectMaterial: () -> Unit,
    onSelectNightMode: (NightTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val design = LocalDesign.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val m3eEnabled = design.system == DesignSystem.Material
    val outerShape = RoundedCornerShape(if (m3eEnabled) 24.dp else 28.dp)
    val innerShape = RoundedCornerShape(if (m3eEnabled) 18.dp else 22.dp)
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = outerShape
            )
            .then(
                if (!m3eEnabled) Modifier.appleSpecularBorder(outerShape, isDark)
                else Modifier
            )
            .clip(outerShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.design_system),
                color = if (m3eEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.sectionHeader,
                style = MaterialTheme.typography.labelMediumEmphasized,
            )
            Text(
                text = if (designSystem == DesignSystem.Apple) "iOS Glass" else "Expressive",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StylePreviewTile(
                title = "iOS Glass",
                subtitle = "Frosted cards & pill controls",
                isAppleTile = true,
                selected = designSystem == DesignSystem.Apple,
                shape = innerShape,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onSelectApple()
                },
                modifier = Modifier.weight(1f)
            )

            StylePreviewTile(
                title = "Material Expressive",
                subtitle = "Playful shapes & bold color",
                isAppleTile = false,
                selected = designSystem == DesignSystem.Material,
                shape = innerShape,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onSelectMaterial()
                },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val themes = listOf(
                NightTheme.Light to R.string.light,
                NightTheme.System to R.string.system,
                NightTheme.Dark to R.string.dark
            )
            themes.forEach { (themeOption, labelRes) ->
                val isSelected = nightMode == themeOption
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                    animationSpec = MotionSystem.StandardSpatialColor,
                    label = "nightPillBg"
                )
                val pillText by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = MotionSystem.StandardSpatialColor,
                    label = "nightPillText"
                )
                val pillShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(pillShape)
                        .background(pillBg, pillShape)
                        .then(
                            if (isSelected && !m3eEnabled) {
                                Modifier.appleSpecularBorder(pillShape, isDark)
                            } else Modifier
                        )
                        .pointerInput(themeOption) {
                            detectTapGestures(
                                onTap = {
                                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onSelectNightMode(themeOption)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = pillText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StylePreviewTile(
    title: String,
    subtitle: String,
    isAppleTile: Boolean,
    selected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = MotionSystem.ExpressiveBounceFloat,
        label = "styleTileScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
        },
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "styleTileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        },
        animationSpec = MotionSystem.StandardSpatialColor,
        label = "styleTileBorder"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgColor, shape)
            .border(
                width = if (selected) 1.5.dp else 0.5.dp,
                color = borderColor,
                shape = shape
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Miniature theme-aware UI mockup showing the visual language cleanly
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val previewShape = RoundedCornerShape(if (isAppleTile) 16.dp else 12.dp)
        val previewBg = MaterialTheme.colorScheme.surfaceContainer
        val previewCardBg = MaterialTheme.colorScheme.surfaceContainerLow
        val accentColor = MaterialTheme.colorScheme.primary
        val secondaryAccent = MaterialTheme.colorScheme.tertiary

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(previewShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            previewBg,
                            accentColor.copy(alpha = if (isDark) 0.14f else 0.10f)
                        )
                    )
                )
                .border(
                    width = 0.75.dp,
                    color = if (isAppleTile) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.18f else 0.10f)
                    } else {
                        accentColor.copy(alpha = 0.35f)
                    },
                    shape = previewShape
                )
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(
                                    if (isAppleTile) CircleShape
                                    else MaterialShapes.SoftBurst.normalized().toShape()
                                )
                                .background(accentColor.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAppleTile) AppleIcons.AirPodsPro3 else MaterialIcons.Headphones,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        )
                    }

                    // Miniature toggle pill contrasting iOS capsule vs Material Expressive thumb
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(14.dp)
                            .clip(if (isAppleTile) CircleShape else RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.28f))
                            .padding(2.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(if (isAppleTile) CircleShape else RoundedCornerShape(4.dp))
                                .background(accentColor)
                        )
                    }
                }

                // Miniature control strip (iOS segmented pill vs Material connected squircle pills)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(if (isAppleTile) CircleShape else RoundedCornerShape(9.dp))
                        .background(previewCardBg.copy(alpha = 0.9f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(if (isAppleTile) CircleShape else RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.85f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(if (isAppleTile) CircleShape else RoundedCornerShape(6.dp))
                            .background(secondaryAccent.copy(alpha = 0.24f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(if (isAppleTile) CircleShape else RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    )
                }
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LocalIcons.current.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
