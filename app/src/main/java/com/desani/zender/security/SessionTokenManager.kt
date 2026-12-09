package com.desani.zender.security

import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generates cryptographically secure random session tokens, short-lived pairing sessions,
 * and enforces replay protection across QR pairing and socket handshakes.
 */
@Singleton
class SessionTokenManager @Inject constructor() {

    private val secureRandom = SecureRandom()
    private val activeSessions = ConcurrentHashMap<String, PairingSessionRecord>()
    private val consumedNonces = ConcurrentHashMap<String, Long>()

    companion object {
        const val SESSION_TTL_MILLIS = 120_000L // 2 minutes short-lived QR pairing window
        private const val REPLAY_CACHE_RETENTION_MILLIS = 600_000L // 10 minutes
    }

    data class PairingSessionRecord(
        val sessionId: String,
        val rawEphemeralSecret: ByteArray,
        val tokenHashSha256: String,
        val challengeNonce: String,
        val issuedAtMillis: Long,
        val expiresAtMillis: Long,
        @Volatile var isConsumed: Boolean = false
    )

    fun createEphemeralSession(nowMillis: Long = System.currentTimeMillis()): PairingSessionRecord {
        purgeExpiredRecords(nowMillis)

        val sessionIdBytes = ByteArray(16)
        val secretBytes = ByteArray(32)
        val nonceBytes = ByteArray(16)
        secureRandom.nextBytes(sessionIdBytes)
        secureRandom.nextBytes(secretBytes)
        secureRandom.nextBytes(nonceBytes)

        val sessionId = Sha256Verifier.bytesToHex(sessionIdBytes)
        val challengeNonce = Base64.getUrlEncoder().withoutPadding().encodeToString(nonceBytes)
        val tokenHash = Sha256Verifier.sha256Bytes(secretBytes)

        val record = PairingSessionRecord(
            sessionId = sessionId,
            rawEphemeralSecret = secretBytes,
            tokenHashSha256 = tokenHash,
            challengeNonce = challengeNonce,
            issuedAtMillis = nowMillis,
            expiresAtMillis = nowMillis + SESSION_TTL_MILLIS,
            isConsumed = false
        )
        activeSessions[sessionId] = record
        return record
    }

    /**
     * Validates an incoming session handshake or QR scan against expiry and replay attacks.
     */
    @Synchronized
    fun validateAndConsumeNonce(
        sessionId: String,
        challengeNonce: String,
        expiresAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        purgeExpiredRecords(nowMillis)

        if (nowMillis > expiresAtMillis) {
            return false
        }
        val replayKey = "$sessionId:$challengeNonce"
        if (consumedNonces.containsKey(replayKey)) {
            return false
        }
        val localSession = activeSessions[sessionId]
        if (localSession != null) {
            if (localSession.isConsumed || nowMillis > localSession.expiresAtMillis) {
                return false
            }
            if (localSession.challengeNonce != challengeNonce) {
                return false
            }
            localSession.isConsumed = true
        }
        consumedNonces[replayKey] = expiresAtMillis + REPLAY_CACHE_RETENTION_MILLIS
        return true
    }

    fun computeHandshakeHmac(keyMaterial: String, sessionId: String, nonce: String, certFingerprint: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        val keySpec = SecretKeySpec(keyMaterial.toByteArray(Charsets.UTF_8), "HmacSHA256")
        mac.init(keySpec)
        val payload = "$sessionId|$nonce|${certFingerprint.lowercase()}"
        return Sha256Verifier.bytesToHex(mac.doFinal(payload.toByteArray(Charsets.UTF_8)))
    }

    private fun purgeExpiredRecords(nowMillis: Long) {
        activeSessions.entries.removeIf { nowMillis > it.value.expiresAtMillis }
        consumedNonces.entries.removeIf { nowMillis > it.value }
    }
}
