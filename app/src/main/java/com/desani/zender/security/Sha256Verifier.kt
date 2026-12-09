package com.desani.zender.security

import java.io.InputStream
import java.security.MessageDigest

/**
 * Computes streaming SHA-256 checksums using bounded 64 KB buffers
 * so multi-gigabyte files never exhaust heap memory.
 */
object Sha256Verifier {

    private const val STREAM_BUFFER_SIZE = 64 * 1024 // 64 KB bounded buffer

    fun computeSha256(inputStream: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(STREAM_BUFFER_SIZE)
        var bytesRead: Int
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            digest.update(buffer, 0, bytesRead)
        }
        return bytesToHex(digest.digest())
    }

    fun sha256String(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytesToHex(hash)
    }

    fun sha256Bytes(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return bytesToHex(digest.digest(bytes))
    }

    fun verifyHash(expectedHex: String, actualHex: String): Boolean {
        if (expectedHex.isBlank() || actualHex.isBlank()) return false
        val cleanExpected = expectedHex.trim().lowercase()
        val cleanActual = actualHex.trim().lowercase()
        if (cleanExpected.length != 64 || cleanActual.length != 64) return false
        return MessageDigest.isEqual(
            cleanExpected.toByteArray(Charsets.UTF_8),
            cleanActual.toByteArray(Charsets.UTF_8)
        )
    }

    fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        val digits = "0123456789abcdef"
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hexChars[i * 2] = digits[v ushr 4]
            hexChars[i * 2 + 1] = digits[v and 0x0F]
        }
        return String(hexChars)
    }
}
