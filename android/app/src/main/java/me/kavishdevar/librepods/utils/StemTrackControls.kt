package me.kavishdevar.librepods.utils

import me.kavishdevar.librepods.bluetooth.AACPManager.Companion.StemPressType
import me.kavishdevar.librepods.data.StemAction

// Raw mode is shared by both buds. Leave unrequested gestures to the headset.
internal class StemTrackControls(
    private val enabled: Boolean,
    inCall: Boolean,
    customDouble: Boolean = false,
    customTriple: Boolean = false
) {
    val rawDouble = !inCall && (enabled || customDouble)
    val rawTriple = !inCall && (enabled || customTriple)

    fun action(press: StemPressType, configured: StemAction?): StemAction? = when {
        press == StemPressType.DOUBLE_PRESS && rawDouble -> if (enabled) StemAction.NEXT_TRACK else configured
        press == StemPressType.TRIPLE_PRESS && rawTriple -> if (enabled) StemAction.PREVIOUS_TRACK else configured
        else -> null
    }

    companion object {
        const val PREFERENCE = "stem_track_controls"
    }
}
