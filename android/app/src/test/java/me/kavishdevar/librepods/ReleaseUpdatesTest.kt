package me.kavishdevar.librepods

import me.kavishdevar.librepods.utils.ReleaseUpdates
import me.kavishdevar.librepods.utils.ReleaseUpdates.Asset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseUpdatesTest {
    private val tag = "v1.0.4-r4"
    private val base = "https://github.com/SpawRon/LibrePods-Full/releases/download/$tag/"
    private fun asset(name: String) = Asset(name, base + name)
    private val apk = asset("LibrePods-1.0.4-r4.apk")
    private fun resolve(vararg files: Asset) =
        ReleaseUpdates.destination("1.0.4-r3", tag, files.toList())

    @Test fun selectsVersionedReleaseAlongsideCompatibilityAndChecksumFiles() {
        assertEquals(apk.url, resolve(asset("LibrePods-Full.apk"), apk, asset("SHA256SUMS")))
        val next = asset("LibrePods-1.1.0.apk")
        assertEquals(next.url, resolve(next))
    }

    @Test fun exactVersionDoesNotRedownload() {
        assertNull(ReleaseUpdates.destination("1.0.4-r4", tag, listOf(apk)))
    }

    @Test fun ambiguousOrMissingAssetsUseReleasePage() {
        assertEquals(ReleaseUpdates.PAGE, resolve())
        assertEquals(ReleaseUpdates.PAGE, resolve(apk, asset("LibrePods-2.0.0.apk")))
        assertEquals(ReleaseUpdates.PAGE, resolve(asset("LibrePods-1.0.4-debug.apk")))
        assertEquals(ReleaseUpdates.PAGE, resolve(asset("LibrePods-Full.apk")))
    }

    @Test fun urlMustMatchRepositoryTagFilenameAndHttpsExactly() {
        for (url in listOf(
            apk.url.replace("https:", "http:"),
            apk.url.replace("github.com", "github.com.example.com"),
            apk.url.replace("SpawRon", "Other"),
            apk.url.replace("LibrePods-Full", "Other"),
            apk.url.replace(tag, "other"),
            apk.url.replace(apk.name, "other.apk"),
            apk.url + "?download=1"
        )) assertEquals(ReleaseUpdates.PAGE, resolve(apk.copy(url = url)))
        val invalid = apk.copy(url = apk.url.replace(tag, "../other"))
        assertEquals(ReleaseUpdates.PAGE, ReleaseUpdates.destination("1.0.4-r3", "../other", listOf(invalid)))
    }
}
