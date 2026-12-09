package com.desani.zender.security

import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.QrPairingPayload
import org.json.JSONObject

/**
 * Serializes and validates Zender QR pairing payloads.
 * Never embeds Wi-Fi passwords or reusable static secrets in QR codes.
 */
object QrPayloadCodec {

    const val CURRENT_PROTOCOL_VERSION = 1
    private const val SCHEME_PREFIX = "ZENDER_PAIR_V1:"

    sealed class ValidationResult {
        data class Valid(val payload: QrPairingPayload) : ValidationResult()
        data class Rejected(val reason: String) : ValidationResult()
    }

    fun encode(payload: QrPairingPayload): String {
        val json = JSONObject().apply {
            put("v", payload.protocolVersion)
            put("sid", payload.sessionId)
            put("th", payload.sessionTokenHash)
            put("nonce", payload.ephemeralChallengeNonce)
            put("peer", payload.peerDisplayName)
            put("cm", payload.connectionMethod.name)
            put("host", payload.hostAddress)
            put("port", payload.port)
            put("ssid", payload.hotspotSsidHint ?: "")
            put("fp", payload.tlsCertSha256Fingerprint)
            put("iat", payload.issuedAtEpochMillis)
            put("exp", payload.expiresAtEpochMillis)
        }
        return SCHEME_PREFIX + json.toString()
    }

    fun decodeAndValidate(
        rawQrString: String,
        tokenManager: SessionTokenManager,
        nowMillis: Long = System.currentTimeMillis()
    ): ValidationResult {
        if (!rawQrString.startsWith(SCHEME_PREFIX)) {
            return ValidationResult.Rejected("Unrecognized QR prefix. Only official Zender pairing codes are accepted.")
        }
        val jsonBody = rawQrString.removePrefix(SCHEME_PREFIX).trim()
        return try {
            val json = JSONObject(jsonBody)
            val version = json.optInt("v", -1)
            if (version != CURRENT_PROTOCOL_VERSION) {
                return ValidationResult.Rejected("Unsupported Zender protocol version: $version")
            }

            val sessionId = json.optString("sid", "")
            val tokenHash = json.optString("th", "")
            val nonce = json.optString("nonce", "")
            val peerName = json.optString("peer", "").trim()
            val methodStr = json.optString("cm", "")
            val host = json.optString("host", "").trim()
            val port = json.optInt("port", -1)
            val ssidHint = json.optString("ssid", "").takeIf { it.isNotBlank() }
            val fingerprint = json.optString("fp", "").trim().lowercase()
            val issuedAt = json.optLong("iat", 0L)
            val expiresAt = json.optLong("exp", 0L)

            if (sessionId.length < 16 || tokenHash.length != 64 || nonce.length < 8) {
                return ValidationResult.Rejected("Malformed session identifier or cryptographic token hash.")
            }
            if (peerName.isEmpty() || peerName.length > 64) {
                return ValidationResult.Rejected("Invalid peer display name in QR payload.")
            }
            if (port !in 1024..65535 || host.isEmpty()) {
                return ValidationResult.Rejected("Invalid socket endpoint ($host:$port) in QR payload.")
            }
            if (fingerprint.length != 64) {
                return ValidationResult.Rejected("Missing or invalid SHA-256 TLS certificate fingerprint.")
            }

            val connectionMethod = runCatching { ConnectionMethod.valueOf(methodStr) }.getOrNull()
                ?: return ValidationResult.Rejected("Unknown offline connection method: $methodStr")

            val payload = QrPairingPayload(
                protocolVersion = version,
                sessionId = sessionId,
                sessionTokenHash = tokenHash,
                ephemeralChallengeNonce = nonce,
                peerDisplayName = peerName,
                connectionMethod = connectionMethod,
                hostAddress = host,
                port = port,
                hotspotSsidHint = ssidHint,
                tlsCertSha256Fingerprint = fingerprint,
                issuedAtEpochMillis = issuedAt,
                expiresAtEpochMillis = expiresAt
            )

            if (payload.isExpired(nowMillis)) {
                return ValidationResult.Rejected("QR pairing session has expired. Please refresh the QR code on the peer phone.")
            }

            val nonceValid = tokenManager.validateAndConsumeNonce(
                sessionId = sessionId,
                challengeNonce = nonce,
                expiresAtMillis = expiresAt,
                nowMillis = nowMillis
            )
            if (!nonceValid) {
                return ValidationResult.Rejected("QR pairing session was already used (replay attack prevented) or expired.")
            }

            ValidationResult.Valid(payload)
        } catch (e: Exception) {
            ValidationResult.Rejected("Malformed QR JSON structure: ${e.message}")
        }
    }
}
