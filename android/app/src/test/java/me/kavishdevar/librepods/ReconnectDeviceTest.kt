package me.kavishdevar.librepods

import me.kavishdevar.librepods.utils.selectReconnectDevice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReconnectDeviceTest {
    private val devices = mapOf("10:AA" to "saved", "20:BB" to "airpods", "30:CC" to "speaker")

    @Test fun bondedSavedAddressWinsEvenWithMissingCachedUuids() {
        assertEquals("saved", selectReconnectDevice(devices, "10:aa") { it == "airpods" })
    }

    @Test fun firstConnectionOrForgottenAddressUsesASingleCompatiblePair() {
        for (address in listOf(null, "", "40:DD")) {
            assertEquals("airpods", selectReconnectDevice(devices, address) { it == "airpods" })
        }
    }

    @Test fun multipleCompatiblePairsRequireAnExplicitChoiceUnlessSaved() {
        assertNull(selectReconnectDevice(devices, null) { it != "speaker" })
        assertEquals("airpods", selectReconnectDevice(devices, "20:BB") { it != "speaker" })
    }

    @Test fun noCompatiblePairedDeviceFallsBackToBluetooth() {
        assertNull(selectReconnectDevice(emptyMap<String, String>(), null) { true })
        assertNull(selectReconnectDevice(devices, "40:DD") { false })
        assertNull(selectReconnectDevice(mapOf("30:CC" to "speaker"), "") { false })
    }
}
