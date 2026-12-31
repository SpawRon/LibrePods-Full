package me.kavishdevar.librepods

import me.kavishdevar.librepods.core.devices.AppleMetadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FirmwareTest {
    @Test fun generationsUseTheEntireNumericPrefix() {
        for ((version, major) in listOf("7A1" to 7, "8B34" to 8, "9.1" to 9, " 10C42" to 10)) {
            assertEquals(major, AppleMetadata(version3 = version).firmwareMajor)
        }
    }

    @Test fun malformedVersionsDoNotEnableGenerationSpecificControls() {
        for (version in listOf("", " ", "unknown", "v9", "99999999999999B")) {
            assertNull(AppleMetadata(version3 = version).firmwareMajor)
        }
    }
}
