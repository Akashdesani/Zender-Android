package com.desani.zender.domain.model

enum class ConnectionMethod(
    val displayName: String,
    val gujaratiName: String,
    val maxSpeedLabel: String,
    val isBulkCapable: Boolean
) {
    WIFI_DIRECT(
        displayName = "Wi-Fi Direct (P2P)",
        gujaratiName = "વાઇ-ફાઇ ડાયરેક્ટ",
        maxSpeedLabel = "Up to 45 MB/s",
        isBulkCapable = true
    ),
    LOCAL_HOTSPOT(
        displayName = "Local-Only Hotspot",
        gujaratiName = "લોકલ હોટસ્પોટ",
        maxSpeedLabel = "Up to 38 MB/s",
        isBulkCapable = true
    ),
    LOCAL_WIFI_NSD(
        displayName = "Same Wi-Fi Network (NSD)",
        gujaratiName = "સમાન વાઇ-ફાઇ નેટવર્ક",
        maxSpeedLabel = "Up to 50 MB/s",
        isBulkCapable = true
    ),
    BLUETOOTH_RFCOMM(
        displayName = "Bluetooth Classic (Small File Fallback)",
        gujaratiName = "બ્લૂટૂથ ક્લાસિક (નાની ફાઇલ માટે)",
        maxSpeedLabel = "Up to 180 KB/s",
        isBulkCapable = false
    );
}
