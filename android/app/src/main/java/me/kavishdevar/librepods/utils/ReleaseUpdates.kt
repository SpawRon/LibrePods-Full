package me.kavishdevar.librepods.utils

import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal object ReleaseUpdates {
    private const val REPO = "SpawRon/LibrePods-Full"
    private const val RELEASES = "https://github.com/$REPO/releases"
    const val PAGE = "$RELEASES/latest"
    private const val API = "https://api.github.com/repos/$REPO/releases/latest"
    private val tagPattern = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,95}")
    private val filename = Regex("""LibrePods-([0-9]+\.[0-9]+\.[0-9]+(?:-r[0-9]+)?)\.apk""")

    data class Asset(val name: String, val url: String)

    // A null link means this exact release is installed. Unverified releases go to the page.
    fun destination(installed: String, tag: String, assets: List<Asset>): String? {
        if (!tagPattern.matches(tag)) return PAGE
        val asset = assets.singleOrNull { filename.matches(it.name) } ?: return PAGE
        val expected = "$RELEASES/download/$tag/${asset.name}"
        if (asset.url != expected) return PAGE
        val version = filename.matchEntire(asset.name)!!.groupValues[1]
        return if (version == installed) null else expected
    }

    // Blocking I/O, invoked only by a tap on the update row.
    fun check(installed: String): String? {
        return try {
            val connection = URL(API).openConnection() as HttpsURLConnection
            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 8_000
                connection.instanceFollowRedirects = false
                connection.useCaches = false
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("User-Agent", "LibrePods-Android")
                if (connection.responseCode != 200) return PAGE

                val json = connection.inputStream.bufferedReader().use { reader ->
                    val buffer = CharArray(4096)
                    val body = StringBuilder()
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        if (body.length + count > 524_288) return PAGE
                        body.append(buffer, 0, count)
                    }
                    JSONObject(body.toString())
                }
                if (json.getBoolean("draft") || json.getBoolean("prerelease")) return PAGE
                val files = json.getJSONArray("assets")
                val assets = List(files.length()) { index ->
                    val file = files.getJSONObject(index)
                    Asset(file.getString("name"), file.getString("browser_download_url"))
                }
                destination(installed, json.getString("tag_name"), assets)
            } finally {
                connection.disconnect()
            }
        } catch (_: IOException) {
            PAGE
        } catch (_: JSONException) {
            PAGE
        } catch (_: SecurityException) {
            PAGE
        }
    }
}
