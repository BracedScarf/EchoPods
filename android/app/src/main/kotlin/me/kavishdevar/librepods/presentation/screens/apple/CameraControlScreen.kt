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

package me.kavishdevar.librepods.presentation.screens.apple

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.data.StemPressType
import me.kavishdevar.librepods.presentation.components.primitives.StyledList
import me.kavishdevar.librepods.presentation.components.primitives.StyledListItem
import me.kavishdevar.librepods.presentation.components.primitives.StyledScaffold
import me.kavishdevar.librepods.presentation.components.primitives.styledListItem
import me.kavishdevar.librepods.presentation.viewmodel.AppleViewModel
import me.kavishdevar.librepods.services.LibrePodsAccessibilityService

@Composable
fun CameraControlRoute(
    viewModel: AppleViewModel,
    navigateBack: (() -> Unit)?
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val accessibilityService by LibrePodsAccessibilityService.instance.collectAsState()

    CameraControlScreen(
        navigateBack = navigateBack,
        cameraAction = uiState.settings.cameraAction,
        accessibilityEnabled = accessibilityService != null,
        onSelectAction = { action ->
            if (action != null && accessibilityService == null) {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } else {
                viewModel.updateSettings { it.copy(cameraAction = action) }
            }
        },
        openAccessibilitySettings = {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    )
}

@Composable
fun CameraControlScreen(
    navigateBack: (() -> Unit)?,
    cameraAction: StemPressType?,
    accessibilityEnabled: Boolean,
    onSelectAction: (StemPressType?) -> Unit,
    openAccessibilitySettings: () -> Unit
) {
    val scrollState = rememberScrollState()

    StyledScaffold(
        title = stringResource(R.string.camera_control),
        navigateBack = navigateBack
    ) { topPadding, bottomPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(topPadding))

            StyledList(
                title = stringResource(R.string.camera_remote),
                description = stringResource(R.string.camera_control_description)
            ) {
                styledListItem(
                    contentText = stringResource(R.string.off),
                    selected = cameraAction == null,
                    onClick = { onSelectAction(null) }
                )
                styledListItem(
                    contentText = stringResource(R.string.press_once),
                    selected = cameraAction == StemPressType.SINGLE_PRESS,
                    onClick = { onSelectAction(StemPressType.SINGLE_PRESS) }
                )
                styledListItem(
                    contentText = stringResource(R.string.press_and_hold_airpods),
                    selected = cameraAction == StemPressType.LONG_PRESS,
                    onClick = { onSelectAction(StemPressType.LONG_PRESS) }
                )
            }

            if (!accessibilityEnabled) {
                StyledListItem(
                    contentText = stringResource(R.string.app_listener_service_label),
                    supportingText = stringResource(R.string.app_listener_service_description),
                    onClick = openAccessibilitySettings
                )
            }

            Spacer(modifier = Modifier.height(bottomPadding))
        }
    }
}
