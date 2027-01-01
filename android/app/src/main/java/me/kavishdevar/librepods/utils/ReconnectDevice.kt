package me.kavishdevar.librepods.utils

// Android can temporarily omit cached SDP records even for a known headset.
internal fun <T : Any> selectReconnectDevice(
    bonded: Map<String, T>,
    savedAddress: String?,
    supportsAacp: (T) -> Boolean
): T? {
    if (!savedAddress.isNullOrBlank()) {
        bonded.entries.find { it.key.equals(savedAddress, ignoreCase = true) }?.let { return it.value }
    }
    return bonded.values.singleOrNull(supportsAacp)
}
