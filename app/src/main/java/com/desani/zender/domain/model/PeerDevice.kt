package com.desani.zender.domain.model

data class PeerDevice(
    val deviceId: String,
    val displayName: String,
    val hostAddress: String?,
    val port: Int,
    val bluetoothMacAddress: String? = null,
    val connectionMethod: ConnectionMethod,
    val isAuthenticated: Boolean = false,
    val tlsCertificateFingerprint: String? = null,
    val signalStrengthLevel: Int = 4,
    val lastSeenEpochMillis: Long = System.currentTimeMillis()
)
