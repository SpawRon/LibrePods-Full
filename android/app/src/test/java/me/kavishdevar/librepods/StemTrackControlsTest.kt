package me.kavishdevar.librepods

import me.kavishdevar.librepods.bluetooth.AACPManager.Companion.StemPressBudType
import me.kavishdevar.librepods.bluetooth.AACPManager.Companion.StemPressType
import me.kavishdevar.librepods.data.StemAction
import me.kavishdevar.librepods.utils.StemTrackControls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StemTrackControlsTest {
    @Test fun eitherBudUsesDoubleForNextAndTripleForPrevious() {
        val controls = StemTrackControls(enabled = true, inCall = false)
        assertTrue(controls.rawDouble && controls.rawTriple)
        for (bud in StemPressBudType.entries) {
            val saved = if (bud == StemPressBudType.LEFT) StemAction.DIGITAL_ASSISTANT else StemAction.PLAY_PAUSE
            assertEquals(StemAction.NEXT_TRACK, controls.action(StemPressType.DOUBLE_PRESS, saved))
            assertEquals(StemAction.PREVIOUS_TRACK, controls.action(StemPressType.TRIPLE_PRESS, saved))
            assertNull(controls.action(StemPressType.SINGLE_PRESS, saved))
            assertNull(controls.action(StemPressType.LONG_PRESS, saved))
        }
    }

    @Test fun nativePlaybackAndCallsDoNotGenerateExtraMediaCommands() {
        for (controls in listOf(
            StemTrackControls(enabled = false, inCall = false),
            StemTrackControls(enabled = true, inCall = true),
            StemTrackControls(enabled = false, inCall = true, customDouble = true, customTriple = true)
        )) {
            assertFalse(controls.rawDouble || controls.rawTriple)
            for (press in StemPressType.entries) {
                assertNull(controls.action(press, StemAction.defaultActions[press]))
            }
        }
    }

    @Test fun disabledFallbackPreservesExistingOverridesOnlyForTheirOwnGesture() {
        val controls = StemTrackControls(enabled = false, inCall = false, customTriple = true)
        assertFalse(controls.rawDouble)
        assertTrue(controls.rawTriple)
        assertNull(controls.action(StemPressType.DOUBLE_PRESS, StemAction.NEXT_TRACK))
        assertEquals(StemAction.DIGITAL_ASSISTANT, controls.action(StemPressType.TRIPLE_PRESS, StemAction.DIGITAL_ASSISTANT))
    }
}
