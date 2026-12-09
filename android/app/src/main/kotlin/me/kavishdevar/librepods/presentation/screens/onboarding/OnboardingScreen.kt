package me.kavishdevar.librepods.presentation.screens.onboarding

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.app.ColorStyle
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.data.app.NightTheme
import me.kavishdevar.librepods.presentation.components.common.DesignSystemSwitcher
import me.kavishdevar.librepods.presentation.components.common.ThemePresetStrip
import me.kavishdevar.librepods.presentation.design.EchoThemePreset
import me.kavishdevar.librepods.presentation.design.LibrePodsTheme
import me.kavishdevar.librepods.presentation.design.LocalDesign
import me.kavishdevar.librepods.presentation.design.MotionSystem
import me.kavishdevar.librepods.presentation.design.appleSpecularBorder
import me.kavishdevar.librepods.presentation.design.echoPodsBackdrop
import me.kavishdevar.librepods.presentation.icons.LocalIcons
import me.kavishdevar.librepods.utils.XposedState
import me.kavishdevar.librepods.utils.bypassDeviceCheck
import me.kavishdevar.librepods.utils.isSupported

private enum class OnboardingStep(val progressIndex: Int) {
    WELCOME(0),
    STYLE(1),
    PRIVACY(2),
    COMPATIBILITY(3),
    PERMISSIONS(3)
}

@Composable
fun OnboardingScreen(
    designSystem: DesignSystem = LocalDesign.current.system,
    nightMode: NightTheme = NightTheme.System,
    colorStyle: ColorStyle = LocalDesign.current.colorStyle,
    selectedSeedColor: Color = LocalDesign.current.overrideMaterialColor,
    onSelectApple: () -> Unit = {},
    onSelectMaterial: () -> Unit = {},
    onSelectNightMode: (NightTheme) -> Unit = {},
    onSelectDefaultColor: () -> Unit = {},
    onSelectThemePreset: (EchoThemePreset) -> Unit = {},
    onOnboardingComplete: () -> Unit,
) {
    val context = LocalContext.current
    val sharedPreferences = remember(context) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    }
    var isDeviceSupported by remember {
        mutableStateOf(isSupported(sharedPreferences) || XposedState.bluetoothScopeEnabled)
    }
    var currentStep by remember { mutableStateOf(OnboardingStep.WELCOME) }
    val haptics = LocalHapticFeedback.current

    val design = LocalDesign.current
    val m3eEnabled = design.system == DesignSystem.Material
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun navigateBackStep() {
        currentStep = when (currentStep) {
            OnboardingStep.WELCOME -> OnboardingStep.WELCOME
            OnboardingStep.STYLE -> OnboardingStep.WELCOME
            OnboardingStep.PRIVACY -> OnboardingStep.STYLE
            OnboardingStep.COMPATIBILITY -> OnboardingStep.PRIVACY
            OnboardingStep.PERMISSIONS -> if (isDeviceSupported) OnboardingStep.PRIVACY else OnboardingStep.COMPATIBILITY
        }
    }

    BackHandler(enabled = currentStep != OnboardingStep.WELCOME) {
        navigateBackStep()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .echoPodsBackdrop(isApple = !m3eEnabled, isDark = isDark)
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = currentStep != OnboardingStep.WELCOME,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.85f)
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            navigateBackStep()
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                            .then(
                                if (!m3eEnabled) Modifier.appleSpecularBorder(CircleShape, isDark)
                                else Modifier
                            )
                    ) {
                        Icon(
                            imageVector = LocalIcons.current.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { stepIndex ->
                    val isActive = currentStep.progressIndex == stepIndex
                    val isCompleted = stepIndex < currentStep.progressIndex
                    val pillWidth by animateDpAsState(
                        targetValue = if (isActive) 28.dp else 8.dp,
                        animationSpec = MotionSystem.ExpressiveBounceFloat.let {
                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f)
                        },
                        label = "stepPillWidth"
                    )
                    val pillColor by animateColorAsState(
                        targetValue = when {
                            isActive -> MaterialTheme.colorScheme.primary
                            isCompleted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        },
                        animationSpec = MotionSystem.StandardSpatialColor,
                        label = "stepPillColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(pillWidth)
                            .clip(CircleShape)
                            .background(pillColor)
                    )
                }
            }

            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                InterlockingGearsHero(
                    modifier = Modifier.size(40.dp),
                    isDark = isDark
                )
            }
        }

        AnimatedContent(
            targetState = currentStep,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                val slideSpec = spring<IntOffset>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 380f
                )
                val fadeSpec = tween<Float>(durationMillis = 200)
                if (forward) {
                    (slideInHorizontally(slideSpec) { it / 3 } + fadeIn(fadeSpec)) togetherWith
                        (slideOutHorizontally(slideSpec) { -it / 4 } + fadeOut(fadeSpec))
                } else {
                    (slideInHorizontally(slideSpec) { -it / 3 } + fadeIn(fadeSpec)) togetherWith
                        (slideOutHorizontally(slideSpec) { it / 4 } + fadeOut(fadeSpec))
                }
            },
            label = "onboardingStepContent"
        ) { step ->
            when (step) {
                OnboardingStep.WELCOME -> {
                    WelcomeStepContent(
                        m3eEnabled = m3eEnabled,
                        isDark = isDark,
                        onGetStarted = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            currentStep = OnboardingStep.STYLE
                        }
                    )
                }

                OnboardingStep.STYLE -> {
                    StyleStepContent(
                        designSystem = designSystem,
                        nightMode = nightMode,
                        colorStyle = colorStyle,
                        selectedSeedColor = selectedSeedColor,
                        m3eEnabled = m3eEnabled,
                        isDark = isDark,
                        onSelectApple = onSelectApple,
                        onSelectMaterial = onSelectMaterial,
                        onSelectNightMode = onSelectNightMode,
                        onSelectDefaultColor = onSelectDefaultColor,
                        onSelectThemePreset = onSelectThemePreset,
                        onContinue = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            currentStep = OnboardingStep.PRIVACY
                        }
                    )
                }

                OnboardingStep.PRIVACY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        OnboardingStepHeader(
                            title = stringResource(R.string.privacy_policy),
                            subtitle = "Zero analytics. Everything runs privately on your device."
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            LocalVaultShieldHero(isDark = isDark)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        PrivacyPolicyPage(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onForward = {
                                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                currentStep = if (isDeviceSupported) {
                                    OnboardingStep.PERMISSIONS
                                } else {
                                    OnboardingStep.COMPATIBILITY
                                }
                            }
                        )
                    }
                }

                OnboardingStep.COMPATIBILITY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        OnboardingStepHeader(
                            title = stringResource(R.string.not_supported),
                            subtitle = "Your ROM needs a quick Bluetooth stack check or bypass."
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        StackScannerHero(isDark = isDark)
                        Spacer(modifier = Modifier.height(14.dp))
                        NotSupportedPage(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            bypassCompatibilityCheck = {
                                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                bypassDeviceCheck(sharedPreferences)
                                isDeviceSupported = true
                                currentStep = OnboardingStep.PERMISSIONS
                            }
                        )
                    }
                }

                OnboardingStep.PERMISSIONS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        OnboardingStepHeader(
                            title = stringResource(R.string.permissions),
                            subtitle = "Grant Bluetooth to unlock live AirPods controls and telemetry."
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PermissionsPage(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onBackward = { navigateBackStep() },
                            onForward = onOnboardingComplete
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepHeader(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WelcomeStepContent(
    m3eEnabled: Boolean,
    isDark: Boolean,
    onGetStarted: () -> Unit
) {
    var headlineRevealed by remember { mutableStateOf(false) }
    var cardsRevealed by remember { mutableStateOf(false) }
    var ctaRevealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(220)
        headlineRevealed = true
        delay(180)
        cardsRevealed = true
        delay(160)
        ctaRevealed = true
    }

    val cardShape = RoundedCornerShape(if (m3eEnabled) 24.dp else 28.dp)
    val buttonShape = if (m3eEnabled) CircleShape else RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            EchoPodsOpeningHero(isDark = isDark)

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = headlineRevealed,
                enter = MotionSystem.sheetEnter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stringResource(R.string.welcome_to_appname)} ${stringResource(R.string.app_name)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.app_description),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(
                visible = cardsRevealed,
                enter = MotionSystem.sheetEnter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, cardShape)
                        .then(
                            if (!m3eEnabled) Modifier.appleSpecularBorder(cardShape, isDark)
                            else Modifier
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WelcomeFeatureRow(
                        icon = LocalIcons.current.AirPodsPro3,
                        title = stringResource(R.string.listening_mode),
                        subtitle = "Adaptive Audio, Transparency, and Noise Cancellation"
                    )
                    WelcomeFeatureRow(
                        icon = LocalIcons.current.Overlay,
                        title = stringResource(R.string.proximity_card),
                        subtitle = "Dynamic Island & case-open popups with live battery"
                    )
                    WelcomeFeatureRow(
                        icon = LocalIcons.current.Settings,
                        title = stringResource(R.string.camera_control),
                        subtitle = "Stem gestures, conversational awareness, and custom EQ"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = ctaRevealed,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.94f)
        ) {
            Button(
                onClick = onGetStarted,
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Begin Setup",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StyleStepContent(
    designSystem: DesignSystem,
    nightMode: NightTheme,
    colorStyle: ColorStyle,
    selectedSeedColor: Color,
    m3eEnabled: Boolean,
    isDark: Boolean,
    onSelectApple: () -> Unit,
    onSelectMaterial: () -> Unit,
    onSelectNightMode: (NightTheme) -> Unit,
    onSelectDefaultColor: () -> Unit,
    onSelectThemePreset: (EchoThemePreset) -> Unit,
    onContinue: () -> Unit
) {
    val buttonShape = if (m3eEnabled) CircleShape else RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
    ) {
        OnboardingStepHeader(
            title = stringResource(R.string.appearance),
            subtitle = "Switch style & custom color palettes to preview live."
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DualWorldMorphHero(
                designSystem = designSystem,
                isDark = isDark
            )

            DesignSystemSwitcher(
                designSystem = designSystem,
                nightMode = nightMode,
                onSelectApple = onSelectApple,
                onSelectMaterial = onSelectMaterial,
                onSelectNightMode = onSelectNightMode
            )

            ThemePresetStrip(
                colorStyle = colorStyle,
                selectedSeedColor = selectedSeedColor,
                onSelectDefault = onSelectDefaultColor,
                onSelectPreset = onSelectThemePreset
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onContinue,
            shape = buttonShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Continue",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview
@Composable
fun OnboardingScreenPreview() {
    LibrePodsTheme {
        OnboardingScreen {}
    }
}
