package me.kavishdevar.librepods.presentation.screens.onboarding

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.presentation.components.primitives.StyledList
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItem
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItemOrientation
import me.kavishdevar.librepods.presentation.components.primitives.styledListItem
import me.kavishdevar.librepods.presentation.design.LocalDesign
import me.kavishdevar.librepods.presentation.icons.LocalIcons

@Composable
fun PermissionsPage(
    onBackward: () -> Unit,
    onForward: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val design = LocalDesign.current
    val m3eEnabled = design.system == DesignSystem.Material
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var grantingAll by remember { mutableStateOf(false) }
    val canDrawOverlays = remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val healthConnectAvailable = remember(context) {
        try {
            HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
        } catch (_: Throwable) {
            false
        }
    }
    val heartRatePermission = remember { HealthPermission.getWritePermission(HeartRateRecord::class) }
    var healthGranted by remember { mutableStateOf(false) }

    suspend fun refreshHealthPermission() {
        if (!healthConnectAvailable) {
            healthGranted = false
            return
        }
        healthGranted = try {
            val client = HealthConnectClient.getOrCreate(context)
            heartRatePermission in client.permissionController.getGrantedPermissions()
        } catch (_: Throwable) {
            false
        }
    }

    fun launchOverlaySettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                "package:${context.packageName}".toUri()
            )
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    val healthLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions ->
        healthGranted = heartRatePermission in grantedPermissions
        if (grantingAll) {
            if (!canDrawOverlays.value) {
                grantingAll = false
                launchOverlaySettings()
            } else {
                grantingAll = false
            }
        }
    }

    val phonePermissionState = rememberMultiplePermissionsState(
        listOf(
            "android.permission.READ_PHONE_STATE",
            "android.permission.ANSWER_PHONE_CALLS"
        )
    ) {
        if (grantingAll) {
            when {
                healthConnectAvailable && !healthGranted -> healthLauncher.launch(setOf(heartRatePermission))
                !canDrawOverlays.value -> {
                    grantingAll = false
                    launchOverlaySettings()
                }
                else -> grantingAll = false
            }
        }
    }

    val notificationPermissionState = rememberPermissionState("android.permission.POST_NOTIFICATIONS") {
        if (grantingAll) {
            when {
                !phonePermissionState.allPermissionsGranted -> phonePermissionState.launchMultiplePermissionRequest()
                healthConnectAvailable && !healthGranted -> healthLauncher.launch(setOf(heartRatePermission))
                !canDrawOverlays.value -> {
                    grantingAll = false
                    launchOverlaySettings()
                }
                else -> grantingAll = false
            }
        }
    }

    val bluetoothPermissionsState = rememberMultiplePermissionsState(
        listOf(
            "android.permission.BLUETOOTH_CONNECT",
            "android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_ADVERTISE"
        )
    ) {
        if (grantingAll) {
            when {
                !notificationPermissionState.status.isGranted -> notificationPermissionState.launchPermissionRequest()
                !phonePermissionState.allPermissionsGranted -> phonePermissionState.launchMultiplePermissionRequest()
                healthConnectAvailable && !healthGranted -> healthLauncher.launch(setOf(heartRatePermission))
                !canDrawOverlays.value -> {
                    grantingAll = false
                    launchOverlaySettings()
                }
                else -> grantingAll = false
            }
        }
    }

    LaunchedEffect(Unit) {
        canDrawOverlays.value = Settings.canDrawOverlays(context)
        refreshHealthPermission()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlays.value = Settings.canDrawOverlays(context)
                scope.launch { refreshHealthPermission() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val allRecommendedGranted = bluetoothPermissionsState.allPermissionsGranted &&
        notificationPermissionState.status.isGranted &&
        phonePermissionState.allPermissionsGranted &&
        (!healthConnectAvailable || healthGranted) &&
        canDrawOverlays.value

    val buttonShape = if (m3eEnabled) CircleShape else RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PermissionRadarHero(
            grantedStates = listOf(
                bluetoothPermissionsState.allPermissionsGranted,
                notificationPermissionState.status.isGranted,
                phonePermissionState.allPermissionsGranted,
                if (healthConnectAvailable) healthGranted else true,
                canDrawOverlays.value
            ),
            isDark = isDark
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StyledList(title = stringResource(R.string.required_permissions)) {
                styledListItem(
                    contentText = stringResource(R.string.bluetooth),
                    onClick = if (!bluetoothPermissionsState.allPermissionsGranted) {
                        {
                            grantingAll = false
                            bluetoothPermissionsState.launchMultiplePermissionRequest()
                        }
                    } else null,
                    supportingText = stringResource(R.string.permission_description_bluetooth),
                    orientation = StyledListItemOrientation.Vertical,
                    leadingContent = {
                        PermissionBadge(
                            icon = LocalIcons.current.Bluetooth,
                            granted = bluetoothPermissionsState.allPermissionsGranted,
                            m3eEnabled = m3eEnabled,
                            isDark = isDark
                        )
                    },
                    trailingContent = {
                        PermissionStatusCheck(granted = bluetoothPermissionsState.allPermissionsGranted, isDark = isDark)
                    }
                )
            }

            StyledList(title = stringResource(R.string.optional_permissions)) {
                styledListItem(
                    contentText = stringResource(R.string.notifications),
                    onClick = if (!notificationPermissionState.status.isGranted) {
                        {
                            grantingAll = false
                            notificationPermissionState.launchPermissionRequest()
                        }
                    } else null,
                    supportingText = stringResource(R.string.permission_description_notification),
                    orientation = StyledListItemOrientation.Vertical,
                    leadingContent = {
                        PermissionBadge(
                            icon = LocalIcons.current.Notifications,
                            granted = notificationPermissionState.status.isGranted,
                            m3eEnabled = m3eEnabled,
                            isDark = isDark
                        )
                    },
                    trailingContent = {
                        PermissionStatusCheck(granted = notificationPermissionState.status.isGranted, isDark = isDark)
                    }
                )
                styledListItem(
                    contentText = stringResource(R.string.phone),
                    onClick = if (!phonePermissionState.allPermissionsGranted) {
                        {
                            grantingAll = false
                            phonePermissionState.launchMultiplePermissionRequest()
                        }
                    } else null,
                    supportingText = stringResource(R.string.permission_description_phone),
                    orientation = StyledListItemOrientation.Vertical,
                    leadingContent = {
                        PermissionBadge(
                            icon = LocalIcons.current.Call,
                            granted = phonePermissionState.allPermissionsGranted,
                            m3eEnabled = m3eEnabled,
                            isDark = isDark
                        )
                    },
                    trailingContent = {
                        PermissionStatusCheck(granted = phonePermissionState.allPermissionsGranted, isDark = isDark)
                    }
                )
            }

            if (healthConnectAvailable) {
                StyledListItem(
                    contentText = stringResource(R.string.permission_healthconnect),
                    onClick = if (!healthGranted) {
                        {
                            grantingAll = false
                            healthLauncher.launch(setOf(heartRatePermission))
                        }
                    } else null,
                    supportingText = stringResource(R.string.permission_description_healthconnect),
                    orientation = StyledListItemOrientation.Vertical,
                    leadingContent = {
                        PermissionBadge(
                            icon = LocalIcons.current.VitalSigns,
                            granted = healthGranted,
                            m3eEnabled = m3eEnabled,
                            isDark = isDark
                        )
                    },
                    trailingContent = {
                        PermissionStatusCheck(granted = healthGranted, isDark = isDark)
                    }
                )
            }

            StyledListItem(
                contentText = stringResource(R.string.permission_overlay),
                onClick = if (!canDrawOverlays.value) {
                    {
                        grantingAll = false
                        launchOverlaySettings()
                    }
                } else null,
                supportingText = stringResource(R.string.permission_description_overlay),
                orientation = StyledListItemOrientation.Vertical,
                leadingContent = {
                    PermissionBadge(
                        icon = LocalIcons.current.Overlay,
                        granted = canDrawOverlays.value,
                        m3eEnabled = m3eEnabled,
                        isDark = isDark
                    )
                },
                trailingContent = {
                    PermissionStatusCheck(granted = canDrawOverlays.value, isDark = isDark)
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!allRecommendedGranted) {
                FilledTonalButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        grantingAll = true
                        when {
                            !bluetoothPermissionsState.allPermissionsGranted -> bluetoothPermissionsState.launchMultiplePermissionRequest()
                            !notificationPermissionState.status.isGranted -> notificationPermissionState.launchPermissionRequest()
                            !phonePermissionState.allPermissionsGranted -> phonePermissionState.launchMultiplePermissionRequest()
                            healthConnectAvailable && !healthGranted -> healthLauncher.launch(setOf(heartRatePermission))
                            !canDrawOverlays.value -> {
                                grantingAll = false
                                launchOverlaySettings()
                            }
                            else -> grantingAll = false
                        }
                    },
                    shape = buttonShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text(
                        text = "Grant all",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onForward()
                },
                shape = buttonShape,
                enabled = bluetoothPermissionsState.allPermissionsGranted,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (allRecommendedGranted) "Finish" else "Continue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PermissionBadge(
    icon: ImageVector,
    granted: Boolean,
    m3eEnabled: Boolean,
    isDark: Boolean
) {
    val activeGreen = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
    val containerColor by animateColorAsState(
        targetValue = when {
            granted -> activeGreen.copy(alpha = 0.16f)
            m3eEnabled -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f),
        label = "permBadgeBg"
    )
    val tintColor by animateColorAsState(
        targetValue = if (granted) activeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f),
        label = "permBadgeTint"
    )
    val shape = if (m3eEnabled) MaterialShapes.SoftBurst.normalized().toShape() else RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(containerColor, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = tintColor
        )
    }
}

@Composable
private fun PermissionStatusCheck(
    granted: Boolean,
    isDark: Boolean
) {
    val activeGreen = if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
    AnimatedVisibility(
        visible = granted,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.7f),
        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.7f)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(activeGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = LocalIcons.current.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
