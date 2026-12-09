package com.desani.zender.domain.model

data class DeviceCapabilityReport(
    val sdkInt: Int,
    val isWifiDirectSupported: Boolean,
    val isWifiEnabled: Boolean,
    val isLocalHotspotSupported: Boolean,
    val isNsdLocalWifiAvailable: Boolean,
    val isBluetoothSupported: Boolean,
    val isBluetoothEnabled: Boolean,
    val isCameraAvailable: Boolean,
    val isLocationServiceEnabled: Boolean,
    val localIpAddress: String?,
    val recommendedMethod: ConnectionMethod,
    val hardwareLimitationNotes: List<String>
)
