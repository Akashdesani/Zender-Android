package com.desani.zender.domain.model

data class QrPairingPayload(
    val protocolVersion: Int,
    val sessionId: String,
    val sessionTokenHash: String,
    val ephemeralChallengeNonce: String,
    val peerDisplayName: String,
    val connectionMethod: ConnectionMethod,
    val hostAddress: String,
    val port: Int,
    val hotspotSsidHint: String? = null,
    val tlsCertSha256Fingerprint: String,
    val issuedAtEpochMillis: Long,
    val expiresAtEpochMillis: Long
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return nowMillis > expiresAtEpochMillis || expiresAtEpochMillis <= issuedAtEpochMillis
    }
}
