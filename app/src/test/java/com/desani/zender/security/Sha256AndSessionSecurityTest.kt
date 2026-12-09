package com.desani.zender.security

import com.desani.zender.domain.model.ConnectionMethod
import com.desani.zender.domain.model.QrPairingPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class Sha256AndSessionSecurityTest {

    @Test
    fun `computes streaming SHA-256 checksum accurately`() {
        val payload = "Zender Offline High-Speed File Transfer Engine by Akash Desani".toByteArray(Charsets.UTF_8)
        val streamDigest = Sha256Verifier.computeSha256(ByteArrayInputStream(payload))
        val directDigest = Sha256Verifier.sha256Bytes(payload)

        assertEquals(64, streamDigest.length)
        assertTrue(Sha256Verifier.verifyHash(expectedHex = directDigest, actualHex = streamDigest))
        assertFalse(Sha256Verifier.verifyHash(expectedHex = directDigest, actualHex = "0".repeat(64)))
    }

    @Test
    fun `blocks expired and replayed QR pairing sessions`() {
        val tokenManager = SessionTokenManager()
        val now = 1_750_000_000_000L
        val session = tokenManager.createEphemeralSession(nowMillis = now)

        val qrPayload = QrPairingPayload(
            protocolVersion = QrPayloadCodec.CURRENT_PROTOCOL_VERSION,
            sessionId = session.sessionId,
            sessionTokenHash = session.tokenHashSha256,
            ephemeralChallengeNonce = session.challengeNonce,
            peerDisplayName = "Pixel 9 Pro",
            connectionMethod = ConnectionMethod.WIFI_DIRECT,
            hostAddress = "192.168.49.1",
            port = 9443,
            tlsCertSha256Fingerprint = "a".repeat(64),
            issuedAtEpochMillis = session.issuedAtMillis,
            expiresAtEpochMillis = session.expiresAtMillis
        )

        val encoded = QrPayloadCodec.encode(qrPayload)

        // First scan within validity window succeeds
        val firstScan = QrPayloadCodec.decodeAndValidate(encoded, tokenManager, nowMillis = now + 5_000L)
        assertTrue(firstScan is QrPayloadCodec.ValidationResult.Valid)

        // Second scan of exact same QR payload is rejected (Replay Protection)
        val replayScan = QrPayloadCodec.decodeAndValidate(encoded, tokenManager, nowMillis = now + 6_000L)
        assertTrue(replayScan is QrPayloadCodec.ValidationResult.Rejected)

        // Expired QR scan is rejected
        val session2 = tokenManager.createEphemeralSession(nowMillis = now)
        val expiredPayload = qrPayload.copy(
            sessionId = session2.sessionId,
            sessionTokenHash = session2.tokenHashSha256,
            ephemeralChallengeNonce = session2.challengeNonce,
            issuedAtEpochMillis = session2.issuedAtMillis,
            expiresAtEpochMillis = session2.expiresAtMillis
        )
        val expiredEncoded = QrPayloadCodec.encode(expiredPayload)
        val expiredScan = QrPayloadCodec.decodeAndValidate(
            expiredEncoded,
            tokenManager,
            nowMillis = session2.expiresAtMillis + 1_000L
        )
        assertTrue(expiredScan is QrPayloadCodec.ValidationResult.Rejected)
    }
}
