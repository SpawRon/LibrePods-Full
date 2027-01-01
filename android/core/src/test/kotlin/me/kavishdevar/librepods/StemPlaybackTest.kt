package me.kavishdevar.librepods

import me.kavishdevar.librepods.core.bluetooth.aacp.packet.StemPressPacket
import me.kavishdevar.librepods.core.data.StemAction
import me.kavishdevar.librepods.core.data.StemPressBud
import me.kavishdevar.librepods.core.data.StemPressType
import me.kavishdevar.librepods.core.data.stemTrackAction
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class StemPlaybackTest {
    private fun packet(press: Byte, bud: Byte) =
        byteArrayOf(0x04, 0x00, 0x04, 0x00, 0x19, 0x00, press, bud)

    @Test fun eitherStemSkipsForwardOnDoublePressAndBackOnTriplePress() {
        for ((budCode, bud) in listOf(0x01.toByte() to StemPressBud.LEFT, 0x02.toByte() to StemPressBud.RIGHT)) {
            for ((pressCode, type, action) in listOf(
                Triple(0x06.toByte(), StemPressType.DOUBLE_PRESS, StemAction.NEXT_TRACK),
                Triple(0x07.toByte(), StemPressType.TRIPLE_PRESS, StemAction.PREVIOUS_TRACK)
            )) {
                val raw = packet(pressCode, budCode)
                val event = StemPressPacket.parse(raw)
                assertArrayEquals(raw, event.rawPacket)
                assertEquals(bud, event.stemPressBud)
                assertEquals(type, event.stemPressType)
                assertEquals(action, stemTrackAction(event.stemPressType, enabled = true, inCall = false))
            }
        }
    }

    @Test fun singleAndLongPressRemainAvailableForOtherControls() {
        for (bud in byteArrayOf(0x01, 0x02)) {
            for (press in byteArrayOf(0x05, 0x08)) {
                val event = StemPressPacket.parse(packet(press, bud))
                assertNull(stemTrackAction(event.stemPressType, enabled = true, inCall = false))
            }
        }
    }

    @Test fun disabledControlsAndCallsNeverSkipTracks() {
        for (bud in byteArrayOf(0x01, 0x02)) {
            for (press in byteArrayOf(0x05, 0x06, 0x07, 0x08)) {
                val type = StemPressPacket.parse(packet(press, bud)).stemPressType
                assertNull(stemTrackAction(type, enabled = false, inCall = false))
                assertNull(stemTrackAction(type, enabled = true, inCall = true))
                assertNull(stemTrackAction(type, enabled = false, inCall = true))
            }
        }
    }

    @Test fun invalidLengthsAndUnknownPressOrBudAreRejected() {
        val valid = packet(0x06, 0x01)
        for (invalid in listOf(
            byteArrayOf(), valid.copyOf(7), valid.copyOf(9),
            packet(0x00, 0x01), packet(0x09, 0x02),
            packet(0x06, 0x00), packet(0x07, 0x03)
        )) {
            assertThrows(IllegalArgumentException::class.java) { StemPressPacket.parse(invalid) }
        }
    }
}
