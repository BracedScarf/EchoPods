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

package me.kavishdevar.librepods.presentation.screens.settings

import android.content.Intent
import android.os.Process
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import me.kavishdevar.librepods.BuildConfig
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.app.ColorStyle
import me.kavishdevar.librepods.data.app.DesignSystem
import me.kavishdevar.librepods.data.app.FontFamilyOption
import me.kavishdevar.librepods.data.app.IconStyle
import me.kavishdevar.librepods.data.app.NightTheme
import me.kavishdevar.librepods.presentation.components.common.AppInfoCard
import me.kavishdevar.librepods.presentation.components.common.DesignSystemSwitcher
import me.kavishdevar.librepods.presentation.components.common.DeviceInfoCard
import me.kavishdevar.librepods.presentation.components.common.ThemePresetStrip
import me.kavishdevar.librepods.presentation.components.primitives.StyledButton
import me.kavishdevar.librepods.presentation.components.primitives.StyledConfirmationDialog
import me.kavishdevar.librepods.presentation.components.primitives.StyledList
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItem
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItemOrientation
import me.kavishdevar.librepods.presentation.components.primitives.StyledScaffold
import me.kavishdevar.librepods.presentation.components.primitives.styledListItem
import me.kavishdevar.librepods.presentation.components.primitives.styledToggle
import me.kavishdevar.librepods.presentation.design.LocalDesign
import me.kavishdevar.librepods.presentation.design.appleSpecularBorder
import me.kavishdevar.librepods.presentation.design.echoPodsBackdrop
import me.kavishdevar.librepods.presentation.icons.LocalIcons
import me.kavishdevar.librepods.presentation.viewmodel.AppSettingsViewModel
import me.kavishdevar.librepods.utils.XposedState
import kotlin.system.exitProcess

@Composable
fun AppSettingsScreen(
    viewModel: AppSettingsViewModel = viewModel(),
    navigateBack: (() -> Unit)?,
    navigateToPurchase: () -> Unit,
    navigateToOpenSourceLicenses: () -> Unit,
    navigateToReleaseNotesScreen: () -> Unit,
    navigateToBleSettingsScreen: () -> Unit,
    navigateToAppAppearanceScreen: () -> Unit,
    navigateToAppAccessibilityScreen: () -> Unit,
    navigateToIslandSettingsScreen: () -> Unit,
    navigateToProxCardSizeAndPosition: () -> Unit,
    navigateToProxCardCustomize: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val state by viewModel.uiState.collectAsState()
    val design = LocalDesign.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val m3eEnabled = design.system == DesignSystem.Material

    val backdrop = rememberLayerBackdrop()

    StyledScaffold(
        title = stringResource(R.string.settings),
        navigateBack = navigateBack
    ) { topPadding, bottomPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .echoPodsBackdrop(isApple = !m3eEnabled, isDark = isDark)
                .layerBackdrop(backdrop)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(topPadding))

            Spacer(modifier = Modifier.height(16.dp))

            val brandShape = RoundedCornerShape(if (m3eEnabled) 24.dp else 28.dp)
            val gearTransition = rememberInfiniteTransition(label = "settingsBrandGear")
            val gearAngle by gearTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 12000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "gearSpin"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(brandShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, brandShape)
                    .then(
                        if (!m3eEnabled) Modifier.appleSpecularBorder(brandShape, isDark)
                        else Modifier
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LocalIcons.current.AirPodsPro3,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} • ${if (m3eEnabled) "Material Expressive" else "iOS Glass"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = LocalIcons.current.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { rotationZ = gearAngle }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!state.isPremium && state.state.hasConnectedToAACP) {
                StyledButton(
                    onClick = navigateToPurchase,
                    backdrop = rememberLayerBackdrop(),
                    modifier = Modifier.fillMaxWidth(),
                    maxScale = 0.05f,
                    surfaceColor = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        stringResource(R.string.unlock_advanced_features),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            StyledListItem(
                contentText = stringResource(R.string.appearance),
                supportingText = "Custom themes, colors, fonts & blur",
                onClick = navigateToAppAppearanceScreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            DesignSystemSwitcher(
                designSystem = state.settings.designSystem,
                nightMode = state.settings.nightMode,
                onSelectApple = {
                    viewModel.updateSettings {
                        it.copy(
                            designSystem = DesignSystem.Apple,
                            iconStyle = IconStyle.Apple,
                            fontSettings = it.fontSettings.copy(fontFamilyOption = FontFamilyOption.Inter),
                            progressiveBlurTopBar = true
                        )
                    }
                },
                onSelectMaterial = {
                    viewModel.updateSettings {
                        it.copy(
                            designSystem = DesignSystem.Material,
                            iconStyle = IconStyle.Material,
                            fontSettings = it.fontSettings.copy(fontFamilyOption = FontFamilyOption.RobotoFlexExpressive)
                        )
                    }
                },
                onSelectNightMode = { mode ->
                    viewModel.updateSettings {
                        it.copy(nightMode = mode)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ThemePresetStrip(
                colorStyle = state.settings.colorStyle,
                selectedSeedColor = state.settings.overrideMaterialColor,
                onSelectDefault = {
                    viewModel.updateSettings {
                        it.copy(colorStyle = ColorStyle.Default)
                    }
                },
                onSelectPreset = { preset ->
                    viewModel.updateSettings {
                        it.copy(
                            colorStyle = ColorStyle.Custom,
                            overrideMaterialColor = preset.seedColor,
                            amoledMode = preset.preferAmoled
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            StyledList(title = stringResource(R.string.interaction)) {
                    styledToggle(
                        label = stringResource(R.string.swipe_anywhere_to_go_back),
                        checked = state.settings.swipeAnywhereForBack,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings {
                                it.copy(swipeAnywhereForBack = checked)
                            }
                        },
                    )

                    styledToggle(
                        label = stringResource(R.string.use_highest_refresh_rate),
                        checked = state.settings.useHighestRefreshRate,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings {
                                it.copy(useHighestRefreshRate = checked)
                            }
                        }
                    )
                }

            Spacer(modifier = Modifier.height(16.dp))

            StyledListItem(
                contentText = stringResource(R.string.accessibility),
                onClick = navigateToAppAccessibilityScreen
            )

            if (state.state.hasConnectedToAACP) {
                Spacer(modifier = Modifier.height(16.dp))

                StyledListItem(
                    contentText = stringResource(R.string.island_settings),
                    onClick = navigateToIslandSettingsScreen
                )

                Spacer(modifier = Modifier.height(16.dp))

                StyledList(
                    title = stringResource(R.string.proximity_card),
                    description = stringResource(R.string.proximity_card_description)
                ) {
                    styledListItem(
                        contentText = stringResource(R.string.size_and_position),
                        onClick = navigateToProxCardSizeAndPosition
                    )
                    styledListItem(
                        contentText = stringResource(R.string.customize),
                        onClick = navigateToProxCardCustomize
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            StyledList(
                title = stringResource(R.string.advanced_options),
                description = stringResource(R.string.do_not_change)
            ) {
                if (XposedState.isAvailable && XposedState.bluetoothScopeEnabled) {
                    val restartBluetoothText =
                        stringResource(R.string.found_offset_restart_bluetooth)
                    styledToggle(
                        label = stringResource(R.string.act_as_an_apple_device) + " (${
                            stringResource(
                                R.string.requires_xposed
                            )
                        })",
                        description = stringResource(R.string.act_as_an_apple_device_description),
                        checked = state.vendorIdHook,
                        onCheckedChange = { checked ->
                            Toast.makeText(context, restartBluetoothText, Toast.LENGTH_SHORT).show()
                            viewModel.setVendorIdHook(checked)
                        }
                    )
                }

                styledToggle(
                    label = stringResource(R.string.enable_debug_mode),
                    description = stringResource(R.string.debug_mode_description),
                    checked = state.settings.debugMode,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings {
                            it.copy(debugMode = checked)
                        }
                    }
                )

                styledListItem(
                    contentText = stringResource(R.string.ble_settings),
                    orientation = StyledListItemOrientation.Vertical,
                    onClick = navigateToBleSettingsScreen
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            DeviceInfoCard()

            Spacer(modifier = Modifier.height(16.dp))

            AppInfoCard(navigateToReleaseNotesScreen)

            Spacer(modifier = Modifier.height(16.dp))

            StyledListItem(
                contentText =  stringResource(R.string.open_source_licenses),
                onClick = navigateToOpenSourceLicenses,
            )

            Spacer(modifier = Modifier.height(16.dp))

            StyledListItem(
                contentText =  stringResource(R.string.reset_app_settings),
                onClick = viewModel::showResetDialog,
            )


            Spacer(modifier = Modifier.height(bottomPadding))

//        if (state.showCameraDialog) {
//            AlertDialog(onDismissRequest = { viewModel.setShowCameraDialog(false) }, title = {
//                Text(
//                    stringResource(R.string.set_custom_camera_package),
//                    style = MaterialTheme.typography.titleSmall,
//                )
//            }, text = {
//                Column {
//                    Text(
//                        stringResource(R.string.enter_custom_camera_package),
//                        style = MaterialTheme.typography.bodyMedium,
//                        modifier = Modifier.padding(bottom = 8.dp)
//                    )
//
//                    OutlinedTextField(
//                        value = state.cameraPackageValue,
//                        onValueChange = {
//                            viewModel.setCameraPackageValue(it)
//                            viewModel.setCameraPackageError(null)
//                        },
//                        modifier = Modifier.fillMaxWidth(),
//                        isError = state.cameraPackageError != null,
//                        keyboardOptions = KeyboardOptions(
//                            keyboardType = KeyboardType.Ascii,
//                            capitalization = KeyboardCapitalization.None
//                        ),
//                        colors = OutlinedTextFieldDefaults.colors(
//                            focusedBorderColor = if (isDarkTheme) Color(0xFF007AFF) else Color(
//                                0xFF3C6DF5
//                            ),
//                            unfocusedBorderColor = if (isDarkTheme) Color.Gray else Color.LightGray
//                        ),
//                        supportingText = {
//                            if (state.cameraPackageError != null) {
//                                Text(
//                                    state.cameraPackageError ?: "",
//                                    color = MaterialTheme.colorScheme.error
//                                )
//                            }
//                        },
//                        label = { Text(stringResource(R.string.custom_camera_package)) })
//                }
//            }, confirmButton = {
//                val successText = stringResource(R.string.custom_camera_package_set_success)
//                TextButton(
//                    onClick = {
//                        viewModel.saveCameraPackage()
//                        Toast.makeText(context, successText, Toast.LENGTH_SHORT).show()
//                    }) {
//                    Text(
//                        "Save",
//                        style = MaterialTheme.typography.labelMedium
//                    )
//                }
//            }, dismissButton = {
//                TextButton(
//                    onClick = { viewModel.setShowCameraDialog(false) }) {
//                    Text(
//                        "Cancel",
//                        style = MaterialTheme.typography.labelMedium
//                    )
//                }
//            })
//        }
        }
    }

    val showResetDialog = remember(state.showResetDialog) { mutableStateOf(state.showResetDialog) }

    StyledConfirmationDialog(
        showDialog = showResetDialog,
        title = stringResource(R.string.reset_app_settings),
        message = stringResource(R.string.reset_app_settings_description),
        confirmText = stringResource(R.string.reset),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            viewModel.resetAppSettings {
                Process.killProcess(Process.myPid())
                exitProcess(0)
            }
        },
        onDismiss = viewModel::resetDialogDismissed,
        backdrop = backdrop
    )
}
