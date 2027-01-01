package me.kavishdevar.librepods.services

import android.media.AudioManager
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import me.kavishdevar.librepods.core.bluetooth.aacp.types.AppleEvent
import me.kavishdevar.librepods.core.data.StemAction
import me.kavishdevar.librepods.core.data.stemTrackAction
import me.kavishdevar.librepods.core.devices.AppleDevice
import me.kavishdevar.librepods.core.devices.ConnectionState
import me.kavishdevar.librepods.utils.MediaController

// Normally the earbuds send standard media keys directly. Subscribe only when
// the owner asks for Android media controls via LibrePods on this specific pair.
internal fun CoroutineScope.observeStemPlayback(
    device: AppleDevice,
    mode: StateFlow<Int>,
    audio: AudioManager
) {
    val delegated = AtomicBoolean(false)
    launch {
        device.events.collect { event ->
            if (event !is AppleEvent.StemPress ||
                device.connectionState.value != ConnectionState.CONNECTED) return@collect

            val action = stemTrackAction(
                event.pressType,
                enabled = delegated.get() && device.settings.value.stemTrackControls,
                inCall = audio.mode != AudioManager.MODE_NORMAL
            )
            when (action) {
                StemAction.NEXT_TRACK -> MediaController.sendNextTrack()
                StemAction.PREVIOUS_TRACK -> MediaController.sendPreviousTrack()
                else -> Unit
            }
        }
    }

    launch {
        combine(device.connectionState, device.settings, mode) { connection, settings, audioMode ->
            if (connection != ConnectionState.CONNECTED) null
            else settings.stemTrackControls && audioMode == AudioManager.MODE_NORMAL
        }.distinctUntilChanged().collectLatest { requested ->
            if (requested == null) {
                delegated.set(false)
                return@collectLatest
            }
            if (!requested && !delegated.get()) return@collectLatest

            // The AACP connection is initialized asynchronously. Repeat once after
            // the second handshake on reconnection. A setting change cancels this.
            repeat(2) { attempt ->
                if (attempt == 1) delay(if (requested) 4400L else 500L)
                if (device.connectionState.value != ConnectionState.CONNECTED) return@collectLatest
                val sent = device.aacp.sendRawGesturesConfig(
                    doublePressCustomized = requested,
                    triplePressCustomized = requested
                )
                if (sent) {
                    delegated.set(requested)
                    if (!requested) return@collectLatest
                } else if (attempt == 1) {
                    Log.w("StemPlayback", "Could not send the track control setting")
                }
            }
        }
    }
}
