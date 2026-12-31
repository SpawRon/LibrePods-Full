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

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.IBinder
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.core.bluetooth.aacp.types.ControlCommandIdentifier
import me.kavishdevar.librepods.core.devices.AirPodsModel
import me.kavishdevar.librepods.core.devices.AirPodsSpecs
import me.kavishdevar.librepods.core.devices.AppleDevice
import me.kavishdevar.librepods.core.devices.BaseCapability
import me.kavishdevar.librepods.core.devices.ConnectionState
import me.kavishdevar.librepods.core.devices.NoiseControlMode

class AirPodsQSService : TileService() {
    private data class Target(
        val device: AppleDevice,
        val name: String,
        val mode: NoiseControlMode,
        val next: NoiseControlMode
    )

    private var connection: ServiceConnection? = null
    private var scope: CoroutineScope? = null
    private var service: LibrePodsService? = null
    private var command: Job? = null
    private var target: Target? = null

    private fun canConnect() =
        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    override fun onStartListening() {
        super.onStartListening()
        stopObserving()
        render(null)
        if (!canConnect()) return

        val binding = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                if (connection !== this) return
                val service = (binder as? LibrePodsService.LocalBinder)?.getService()
                if (service == null || !canConnect()) {
                    onBindingDied(name)
                    return
                }
                observe(service)
            }

            override fun onServiceDisconnected(name: ComponentName) {
                if (connection !== this) return
                clearSession()
                render(null)
            }

            override fun onBindingDied(name: ComponentName) {
                if (connection !== this) return
                stopObserving()
                render(null)
            }

            override fun onNullBinding(name: ComponentName) = onBindingDied(name)
        }
        connection = binding
        // The shade must not start Bluetooth discovery or a foreground service.
        try {
            if (!bindService(Intent(this, LibrePodsService::class.java), binding, 0)) {
                stopObserving()
            }
        } catch (_: SecurityException) {
            stopObserving()
        }
    }

    private fun observe(service: LibrePodsService) {
        clearSession()
        val session = CoroutineScope(Dispatchers.Main.immediate)
        scope = session
        this.service = service
        session.launch {
            service.devices.collectLatest { devices ->
                val targets = devices.values.filterIsInstance<AppleDevice>().map { device ->
                    combine(device.connectionState, device.metadata, device.state) { _, _, _ ->
                        device.tileTarget()
                    }.distinctUntilChanged()
                }
                if (targets.isEmpty()) {
                    render(null)
                } else {
                    combine(targets) { candidates -> candidates.firstOrNull { it != null } }
                        .distinctUntilChanged()
                        .collect { render(it) }
                }
            }
        }
    }

    private fun AppleDevice.tileTarget(): Target? {
        if (connectionState.value != ConnectionState.CONNECTED || !canConnect()) return null
        val info = metadata.value
        // Unknown models get permissive defaults in AirPodsSpecs. Wait for identification.
        if (info.model == AirPodsModel.UNKNOWN) return null
        val capabilities = AirPodsSpecs.getSpec(info.model).baseCapabilities
        if (BaseCapability.LISTENING_MODE !in capabilities) return null

        val controls = state.value.controlStates
        val value = controls[ControlCommandIdentifier.LISTENING_MODE]?.firstOrNull()?.toInt()
            ?: return null
        val current = NoiseControlMode.entries.getOrNull(value - 1) ?: return null
        val modes = buildList {
            if (controls[ControlCommandIdentifier.ALLOW_OFF_OPTION]?.firstOrNull()?.toInt() == 1) {
                add(NoiseControlMode.OFF)
            }
            add(NoiseControlMode.TRANSPARENCY)
            if (BaseCapability.ADAPTIVE_AUDIO in capabilities) add(NoiseControlMode.ADAPTIVE)
            add(NoiseControlMode.NOISE_CANCELLATION)
        }
        val next = modes[(modes.indexOf(current) + 1) % modes.size]
        return Target(this, info.name, current, next)
    }

    override fun onClick() {
        super.onClick()
        val selected = target ?: return
        val session = scope ?: return
        val source = service ?: return
        if (command?.isActive == true) return
        command = session.launch {
            val sent = withContext(Dispatchers.IO) {
                val device = selected.device
                if (source.devices.value[device.macAddress] !== device) return@withContext false
                val current = device.tileTarget() ?: return@withContext false
                device.setControlCommand(ControlCommandIdentifier.LISTENING_MODE, current.next.ordinal + 1)
            }
            // The transport updates its cache before writing, even if the write fails.
            if (!sent && target?.device === selected.device) {
                render(null)
                stopObserving()
            }
        }
    }

    private fun render(selected: Target?) {
        target = selected
        val tile = qsTile ?: return
        val (label, icon) = when (selected?.mode) {
            NoiseControlMode.OFF -> R.string.off to R.drawable.ic_airpods
            NoiseControlMode.TRANSPARENCY -> R.string.transparency to R.drawable.ic_transparency
            NoiseControlMode.ADAPTIVE -> R.string.adaptive to R.drawable.ic_adaptive
            NoiseControlMode.NOISE_CANCELLATION -> R.string.noise_cancellation to R.drawable.ic_noise_cancellation
            null -> R.string.listening_mode to R.drawable.ic_airpods
        }
        tile.state = if (selected == null) Tile.STATE_UNAVAILABLE else Tile.STATE_ACTIVE
        tile.label = getString(label)
        tile.subtitle = selected?.name ?: getString(R.string.not_available)
        tile.icon = Icon.createWithResource(this, icon)
        tile.updateTile()
    }

    private fun clearSession() {
        scope?.cancel()
        scope = null
        service = null
        command = null
        target = null
    }

    private fun stopObserving() {
        clearSession()
        val binding = connection ?: return
        connection = null
        try {
            unbindService(binding)
        } catch (_: IllegalArgumentException) {
            // Android may reject the binding before registering the connection.
        }
    }

    override fun onStopListening() {
        stopObserving()
        super.onStopListening()
    }

    override fun onDestroy() {
        stopObserving()
        super.onDestroy()
    }
}
