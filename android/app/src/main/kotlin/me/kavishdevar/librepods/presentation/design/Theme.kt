/*
    LibrePods - AirPods liberated from Apple’s ecosystem
    Copyright (C) 2025 LibrePods contributors

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

package me.kavishdevar.librepods.presentation.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.material3.rememberDynamicColorScheme
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.LocalHazePerformanceMode
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.blur.LocalHazeBlurStyle
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.glass.GlassAccessibilitySettings
import dev.chrisbanes.haze.glass.LocalGlassAccessibilitySettings
import me.kavishdevar.librepods.data.app.AccessibilitySettings
import me.kavishdevar.librepods.data.app.ColorStyle
import me.kavishdevar.librepods.data.app.Design
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.data.app.FontFamilyOption
import me.kavishdevar.librepods.data.app.FontSettings
import me.kavishdevar.librepods.data.app.IconStyle
import me.kavishdevar.librepods.data.app.LibrePodsHazeBlurStyle
import me.kavishdevar.librepods.presentation.design.typography.InterTypography
import me.kavishdevar.librepods.presentation.design.typography.RobotoFlexExpressiveTypography
import me.kavishdevar.librepods.presentation.design.typography.RobotoFlexTypography
import me.kavishdevar.librepods.presentation.icons.AppleIcons
import me.kavishdevar.librepods.presentation.icons.LocalIcons
import me.kavishdevar.librepods.presentation.icons.MaterialIcons

val ColorScheme.sectionHeader: Color
    get() = onBackground.copy(alpha = 0.6f)

private val AppleDarkColorScheme = darkColorScheme(
    background = Color(0xFF05060A),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF05060A),
    surfaceContainer = Color(0xFF05060A),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF8E96A8),
    surfaceDim = Color(0x40888888),
    primary = Color(0xFF0A84FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF0C2A4D),
    onPrimaryContainer = Color(0xFFBFE0FF),
    secondaryContainer = Color(0xFF1F4B7A),
    onSecondaryContainer = Color(0xFFF2F6FC),
    tertiary = Color(0xFF5AC8FA),
    scrim = Color(0x8C000000),
    outlineVariant = Color(0xFF2B3345),
    surfaceContainerLow = Color(0xFF1B2130),
    surfaceContainerHigh = Color(0xFF11151E),
    surfaceContainerHighest = Color(0xFF3E475C)
)

private val AppleLightColorScheme = lightColorScheme(
    background = Color(0xFFF2F4F9),
    onBackground = Color(0xFF070A12),
    surface = Color(0xFFF2F4F9),
    surfaceContainer = Color(0xFFF2F4F9),
    onSurface = Color(0xFF070A12),
    onSurfaceVariant = Color(0xFF5C6475),
    surfaceDim = Color(0x40D9D9D9),
    primary = Color(0xFF007AFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6EAFF),
    onPrimaryContainer = Color(0xFF003166),
    secondaryContainer = Color(0xFF7BC8FF),
    onSecondaryContainer = Color(0xFF0C2D4D),
    tertiary = Color(0xFF00A6FB),
    scrim = Color(0xD9F2F4F9),
    outlineVariant = Color(0xFFC9D2E3),
    surfaceContainerLow = Color(0xFFE5EBF5),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFF8E96A8)
)

private val MaterialDarkColorScheme = darkColorScheme(
    background = Color(0xFF11111B),
    onBackground = Color(0xFFF4F1FF),
    surface = Color(0xFF11111B),
    surfaceContainer = Color(0xFF11111B),
    onSurface = Color(0xFFF4F1FF),
    onSurfaceVariant = Color(0xFFB8B2CC),
    surfaceDim = Color(0x407C72A6),
    primary = Color(0xFFC0B0FF),
    onPrimary = Color(0xFF241466),
    primaryContainer = Color(0xFF3C2F7C),
    onPrimaryContainer = Color(0xFFEAE3FF),
    secondaryContainer = Color(0xFF353059),
    onSecondaryContainer = Color(0xFFE3DEFF),
    tertiary = Color(0xFFFFB4A2),
    scrim = Color(0x8C0D0C16),
    outlineVariant = Color(0xFF454166),
    surfaceContainerLow = Color(0xFF2A2842),
    surfaceContainerHigh = Color(0xFF1E1D30),
    surfaceContainerHighest = Color(0xFF58537A)
)

private val MaterialLightColorScheme = lightColorScheme(
    background = Color(0xFFF7F4FF),
    onBackground = Color(0xFF18142C),
    surface = Color(0xFFF7F4FF),
    surfaceContainer = Color(0xFFF7F4FF),
    onSurface = Color(0xFF18142C),
    onSurfaceVariant = Color(0xFF5E5875),
    surfaceDim = Color(0x40C6BDE8),
    primary = Color(0xFF5E4AE3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3DCFF),
    onPrimaryContainer = Color(0xFF1E1066),
    secondaryContainer = Color(0xFFDED6FF),
    onSecondaryContainer = Color(0xFF2B1F6B),
    tertiary = Color(0xFFD95D39),
    scrim = Color(0xD9F7F4FF),
    outlineVariant = Color(0xFFCCC4E6),
    surfaceContainerLow = Color(0xFFECE6FF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFF8C84A8)
)

@Composable
private fun animateSchemeColor(target: Color): Color = animateColorAsState(
    targetValue = target,
    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f),
    label = "themeColor"
).value

@Composable
private fun ColorScheme.animated(): ColorScheme = copy(
    background = animateSchemeColor(background),
    onBackground = animateSchemeColor(onBackground),
    surface = animateSchemeColor(surface),
    onSurface = animateSchemeColor(onSurface),
    onSurfaceVariant = animateSchemeColor(onSurfaceVariant),
    surfaceContainer = animateSchemeColor(surfaceContainer),
    surfaceContainerLow = animateSchemeColor(surfaceContainerLow),
    surfaceContainerHigh = animateSchemeColor(surfaceContainerHigh),
    primary = animateSchemeColor(primary),
    onPrimary = animateSchemeColor(onPrimary),
    primaryContainer = animateSchemeColor(primaryContainer),
    onPrimaryContainer = animateSchemeColor(onPrimaryContainer),
    secondaryContainer = animateSchemeColor(secondaryContainer),
    onSecondaryContainer = animateSchemeColor(onSecondaryContainer),
    tertiary = animateSchemeColor(tertiary),
    outlineVariant = animateSchemeColor(outlineVariant)
)

@Composable
fun LibrePodsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    design: Design = Design(),
    accessibilitySettings: AccessibilitySettings = AccessibilitySettings(),
    fontSettings: FontSettings = FontSettings(),
    content: @Composable () -> Unit
) {
    val typography = when(fontSettings.fontFamilyOption) {
        FontFamilyOption.SystemDefault -> Typography()
        FontFamilyOption.RobotoFlex -> RobotoFlexTypography
        FontFamilyOption.RobotoFlexExpressive -> RobotoFlexExpressiveTypography
        FontFamilyOption.Inter -> InterTypography
    }

    CompositionLocalProvider(
        LocalDesign provides design,
        LocalAccessibilitySettings provides accessibilitySettings,
        LocalIcons provides when (design.iconStyle) {
            IconStyle.Material -> MaterialIcons
            IconStyle.Apple -> AppleIcons
        },
        LocalGlassAccessibilitySettings provides GlassAccessibilitySettings(
            reduceTransparency = accessibilitySettings.reduceTransparency,
            increaseContrast = accessibilitySettings.increaseContrast,
            showBorders = accessibilitySettings.showBorders,
        ),
        LocalHazePerformanceMode provides HazePerformanceMode.Fixed(design.hazePerformanceMode),
    ) {
        val context = LocalContext.current
        val colorScheme = when (design.colorStyle) {
            ColorStyle.Custom -> {
                val preset = EchoThemePreset.findBySeed(design.overrideMaterialColor)
                if (preset != null) {
                    val base = if (darkTheme) preset.darkScheme else preset.lightScheme
                    if (darkTheme && design.amoledMode) {
                        base.copy(
                            background = Color(0xFF000000),
                            surface = Color(0xFF000000),
                            surfaceContainer = Color(0xFF000000)
                        )
                    } else {
                        base
                    }
                } else {
                    rememberDynamicColorScheme(
                        seedColor = design.overrideMaterialColor,
                        isDark = darkTheme,
                        contrastLevel = design.contrastLevel,
                        isAmoled = design.amoledMode,
                        style = design.paletteStyle,
                    )
                }
            }
            ColorStyle.Default -> when (design.system) {
                DesignSystem.Apple -> if (darkTheme) AppleDarkColorScheme else AppleLightColorScheme
                DesignSystem.Material -> if (darkTheme) MaterialDarkColorScheme else MaterialLightColorScheme
            }
            ColorStyle.Wallpaper -> if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        MaterialExpressiveTheme(
            colorScheme = colorScheme.animated(),
            motionScheme = MotionScheme.expressive(),
            typography = typography
        ) {
            val containerColor = when {
                design.colorStyle == ColorStyle.Custom && darkTheme -> MaterialTheme.colorScheme.surfaceContainer.copy(0.26f)
                design.colorStyle == ColorStyle.Custom && !darkTheme -> MaterialTheme.colorScheme.surfaceContainer.copy(0.45f)
                design.system == DesignSystem.Apple && darkTheme -> MaterialTheme.colorScheme.surfaceContainer.copy(0.26f)
                design.system == DesignSystem.Apple && !darkTheme -> MaterialTheme.colorScheme.surfaceContainer.copy(0.45f)
                else -> MaterialTheme.colorScheme.surfaceContainer.copy(0.28f)
            }

            val hazeBlurStyle = when(design.hazeBlurStyle) {
                LibrePodsHazeBlurStyle.UltraThin -> HazeMaterials.ultraThin(containerColor).then {
                    progressive(if (design.progressiveBlurEnabled) HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f) else null)
                }
                LibrePodsHazeBlurStyle.Thin -> HazeMaterials.thin(containerColor).then {
                    progressive(if (design.progressiveBlurEnabled) HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f) else null)
                }
                LibrePodsHazeBlurStyle.Regular -> HazeMaterials.regular(containerColor).then {
                    progressive(if (design.progressiveBlurEnabled) HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f) else null)
                }
                LibrePodsHazeBlurStyle.Thick -> HazeMaterials.thick(containerColor).then {
                    progressive(if (design.progressiveBlurEnabled) HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f) else null)
                }
                LibrePodsHazeBlurStyle.UltraThick -> HazeMaterials.ultraThick(containerColor).then {
                    progressive(if (design.progressiveBlurEnabled) HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f) else null)
                }
                LibrePodsHazeBlurStyle.Custom -> HazeBlurDefaults.style.then {
                    backgroundColor(containerColor)
                    blurRadius(design.hazeBlurRadius)
                    noiseFactor(design.hazeNoiseFactor)
                    alpha(design.alpha)
                    progressive(if (design.progressiveBlurEnabled) HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f) else null)
                }
            }

            CompositionLocalProvider(
                LocalHazeBlurStyle provides hazeBlurStyle,
            ) {
                content()
            }
        }
    }
}
