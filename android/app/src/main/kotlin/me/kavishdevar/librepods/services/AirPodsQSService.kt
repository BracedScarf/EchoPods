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

package me.kavishdevar.librepods.services

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.drawable.Icon
import android.os.IBinder
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.bluetooth.aacp.types.ControlCommandIdentifier
import me.kavishdevar.librepods.core.devices.AirPodsSpecs
import me.kavishdevar.librepods.core.devices.AppleDevice
import me.kavishdevar.librepods.core.devices.BaseCapability
import me.kavishdevar.librepods.core.devices.ConnectionState
import me.kavishdevar.librepods.core.devices.NoiseControlMode

class AirPodsQSService : TileService() {

    private data class ActiveTileSnapshot(
        val device: AppleDevice,
        val mode: Int,
        val allowOff: Boolean,
        val supportsAdaptive: Boolean,
        val deviceName: String
    )

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observeJob: Job? = null

    private var librePodsService: LibrePodsService? = null
    private var isBound: Boolean = false

    private var activeDevice: AppleDevice? = null
    private var currentAncMode: Int = NoiseControlMode.TRANSPARENCY.ordinal + 1
    private var allowOffOption: Boolean = false
    private var supportsAdaptive: Boolean = false
    private var activeDeviceName: String = "AirPods"

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? LibrePodsService.LocalBinder ?: return
            val boundService = binder.getService()
            librePodsService = boundService
            Log.d(TAG, "Bound to LibrePodsService")
            observeDevices(boundService)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d(TAG, "Disconnected from LibrePodsService")
            observeJob?.cancel()
            observeJob = null
            librePodsService = null
            activeDevice = null
            updateTile()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        Log.d(TAG, "onStartListening")
        if (!isBound) {
            val intent = Intent(this, LibrePodsService::class.java)
            isBound = bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
        updateTile()
    }

    override fun onStopListening() {
        super.onStopListening()
        Log.d(TAG, "onStopListening")
        observeJob?.cancel()
        observeJob = null
        if (isBound) {
            try {
                unbindService(serviceConnection)
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "Service already unbound: ${e.message}")
            }
            isBound = false
        }
        librePodsService = null
        activeDevice = null
    }

    override fun onDestroy() {
        super.onDestroy()
        observeJob?.cancel()
        serviceScope.cancel()
    }

    override fun onClick() {
        super.onClick()
        val device = activeDevice
        if (device == null) {
            Log.d(TAG, "Tile clicked but no AppleDevice is connected.")
            updateTile()
            return
        }
        val nextMode = getNextAncMode()
        Log.d(TAG, "Cycling ANC mode to: $nextMode for ${device.macAddress}")
        serviceScope.launch(Dispatchers.IO) {
            device.setControlCommand(ControlCommandIdentifier.LISTENING_MODE, nextMode)
        }
    }

    private fun observeDevices(service: LibrePodsService) {
        observeJob?.cancel()
        observeJob = serviceScope.launch {
            service.devices
                .flatMapLatest { deviceMap ->
                    val appleDevices = deviceMap.values.filterIsInstance<AppleDevice>()
                    if (appleDevices.isEmpty()) {
                        flowOf(null)
                    } else {
                        val deviceFlows = appleDevices.map { device ->
                            combine(
                                device.connectionState,
                                device.state,
                                device.metadata
                            ) { connState, state, metadata ->
                                if (connState == ConnectionState.CONNECTED) {
                                    val spec = AirPodsSpecs.getSpec(metadata.model)
                                    ActiveTileSnapshot(
                                        device = device,
                                        mode = state.controlStates[ControlCommandIdentifier.LISTENING_MODE]
                                            ?.getOrNull(0)?.toInt()
                                            ?: (NoiseControlMode.TRANSPARENCY.ordinal + 1),
                                        allowOff = state.controlStates[ControlCommandIdentifier.ALLOW_OFF_OPTION]
                                            ?.getOrNull(0)?.toInt() == 1,
                                        supportsAdaptive = spec.baseCapabilities.contains(BaseCapability.ADAPTIVE_AUDIO),
                                        deviceName = metadata.name.ifBlank { "AirPods" }
                                    )
                                } else {
                                    null
                                }
                            }
                        }
                        combine(deviceFlows) { snapshots ->
                            snapshots.firstOrNull { it != null }
                        }
                    }
                }
                .collect { snapshot ->
                    if (snapshot != null) {
                        activeDevice = snapshot.device
                        currentAncMode = snapshot.mode
                        allowOffOption = snapshot.allowOff
                        supportsAdaptive = snapshot.supportsAdaptive
                        activeDeviceName = snapshot.deviceName
                    } else {
                        activeDevice = null
                        allowOffOption = false
                        supportsAdaptive = false
                    }
                    updateTile()
                }
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val connected = activeDevice != null

        if (connected) {
            tile.state = Tile.STATE_ACTIVE
            tile.label = getModeLabel(currentAncMode)
            tile.subtitle = activeDeviceName
            tile.icon = Icon.createWithResource(this, getModeIcon(currentAncMode))
        } else {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = getString(R.string.app_name)
            tile.subtitle = getString(R.string.airpods_not_connected)
            tile.icon = Icon.createWithResource(this, R.drawable.ic_airpods)
        }

        try {
            tile.updateTile()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating tile: ${e.message}")
        }
    }

    private fun getAvailableModes(): List<Int> {
        val modes = mutableListOf<Int>()
        if (allowOffOption) {
            modes.add(NoiseControlMode.OFF.ordinal + 1)
        }
        modes.add(NoiseControlMode.TRANSPARENCY.ordinal + 1)
        if (supportsAdaptive) {
            modes.add(NoiseControlMode.ADAPTIVE.ordinal + 1)
        }
        modes.add(NoiseControlMode.NOISE_CANCELLATION.ordinal + 1)
        return modes
    }

    private fun getNextAncMode(): Int {
        val availableModes = getAvailableModes()
        val currentIndex = availableModes.indexOf(currentAncMode)
        val nextIndex = if (currentIndex == -1) 0 else (currentIndex + 1) % availableModes.size
        return availableModes[nextIndex]
    }

    private fun getModeLabel(mode: Int): String {
        return when (mode) {
            NoiseControlMode.OFF.ordinal + 1 -> getString(R.string.off)
            NoiseControlMode.TRANSPARENCY.ordinal + 1 -> getString(R.string.transparency)
            NoiseControlMode.ADAPTIVE.ordinal + 1 -> getString(R.string.adaptive)
            NoiseControlMode.NOISE_CANCELLATION.ordinal + 1 -> getString(R.string.noise_cancellation)
            else -> getString(R.string.listening_mode)
        }
    }

    private fun getModeIcon(mode: Int): Int {
        return when (mode) {
            NoiseControlMode.OFF.ordinal + 1 -> R.drawable.ic_noise_cancellation
            NoiseControlMode.TRANSPARENCY.ordinal + 1 -> R.drawable.ic_transparency
            NoiseControlMode.ADAPTIVE.ordinal + 1 -> R.drawable.ic_adaptive
            NoiseControlMode.NOISE_CANCELLATION.ordinal + 1 -> R.drawable.ic_noise_cancellation
            else -> R.drawable.ic_airpods
        }
    }

    companion object {
        private const val TAG = "AirPodsQSService"
    }
}
