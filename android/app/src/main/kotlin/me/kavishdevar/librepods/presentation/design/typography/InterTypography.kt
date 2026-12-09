package me.kavishdevar.librepods.presentation.design.typography

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import me.kavishdevar.librepods.R


private val interFamily = FontFamily(Font(R.font.inter))

val InterTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = interFamily, letterSpacing = (-0.5).sp),
        displayMedium = displayMedium.copy(fontFamily = interFamily, letterSpacing = (-0.35).sp),
        displaySmall = displaySmall.copy(fontFamily = interFamily, letterSpacing = (-0.25).sp),

        headlineLarge = headlineLarge.copy(fontFamily = interFamily, letterSpacing = (-0.25).sp),
        headlineMedium = headlineMedium.copy(fontFamily = interFamily, letterSpacing = (-0.2).sp),
        headlineSmall = headlineSmall.copy(fontFamily = interFamily, letterSpacing = (-0.15).sp),

        titleLarge = titleLarge.copy(fontFamily = interFamily, letterSpacing = (-0.2).sp),
        titleMedium = titleMedium.copy(fontFamily = interFamily, letterSpacing = (-0.15).sp),
        titleSmall = titleSmall.copy(fontFamily = interFamily, letterSpacing = (-0.1).sp),

        bodyLarge = bodyLarge.copy(fontFamily = interFamily, letterSpacing = 0.sp),
        bodyMedium = bodyMedium.copy(fontFamily = interFamily, letterSpacing = 0.sp),
        bodySmall = bodySmall.copy(fontFamily = interFamily, letterSpacing = 0.05.sp),

        labelLarge = labelLarge.copy(fontFamily = interFamily, letterSpacing = 0.1.sp),
        labelMedium = labelMedium.copy(fontFamily = interFamily, letterSpacing = 0.1.sp),
        labelSmall = labelSmall.copy(fontFamily = interFamily, letterSpacing = 0.1.sp),

        displayLargeEmphasized = displayLargeEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.5).sp),
        displayMediumEmphasized = displayMediumEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.35).sp),
        displaySmallEmphasized = displaySmallEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.25).sp),

        headlineLargeEmphasized = headlineLargeEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.25).sp),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.2).sp),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.15).sp),

        titleLargeEmphasized = titleLargeEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.2).sp),
        titleMediumEmphasized = titleMediumEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.15).sp),
        titleSmallEmphasized = titleSmallEmphasized.copy(fontFamily = interFamily, letterSpacing = (-0.1).sp),

        bodyLargeEmphasized = bodyLargeEmphasized.copy(fontFamily = interFamily, letterSpacing = 0.sp),
        bodyMediumEmphasized = bodyMediumEmphasized.copy(fontFamily = interFamily, letterSpacing = 0.sp),
        bodySmallEmphasized = bodySmallEmphasized.copy(fontFamily = interFamily, letterSpacing = 0.05.sp),

        labelLargeEmphasized = labelLargeEmphasized.copy(fontFamily = interFamily, letterSpacing = 0.1.sp),
        labelMediumEmphasized = labelMediumEmphasized.copy(fontFamily = interFamily, letterSpacing = 0.1.sp),
        labelSmallEmphasized = labelSmallEmphasized.copy(fontFamily = interFamily, letterSpacing = 0.1.sp)
    )
}
