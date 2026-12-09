package com.desani.zender.security

import java.io.File

/**
 * Validates and sanitizes incoming filenames and relative folder paths
 * to prevent path traversal (../), null-byte injection, control characters,
 * or reserved filesystem tokens. Also handles safe duplicate resolution.
 */
object FileNameSanitizer {

    private val ILLEGAL_CHARS_REGEX = Regex("""[\\/:*?"<>|\u0000-\u001F]""")
    private val TRAVERSAL_SEGMENT_REGEX = Regex("""(^|[/\\])\.\.([/\\]|$)""")

    fun isSafeFileName(rawName: String): Boolean {
        if (rawName.isBlank()) return false
        if (rawName.contains("..") || rawName.contains('/') || rawName.contains('\\')) return false
        if (rawName.any { it.code < 32 }) return false
        return rawName != "." && rawName != ".."
    }

    fun sanitizeFileName(rawName: String, fallbackName: String = "zender_file.bin"): String {
        val strippedPath = rawName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .trim()
        val cleaned = strippedPath
            .replace(ILLEGAL_CHARS_REGEX, "_")
            .trimStart('.', ' ')
            .trimEnd(' ')

        if (cleaned.isEmpty() || cleaned == "." || cleaned == "..") {
            return fallbackName
        }
        return if (cleaned.length > 200) {
            val ext = cleaned.substringAfterLast('.', "")
            val base = cleaned.substringBeforeLast('.').take(185)
            if (ext.isNotEmpty() && ext.length <= 12) "$base.$ext" else cleaned.take(200)
        } else {
            cleaned
        }
    }

    fun sanitizeRelativeDirectory(rawRelativePath: String): String {
        if (rawRelativePath.isBlank()) return ""
        if (TRAVERSAL_SEGMENT_REGEX.containsMatchIn(rawRelativePath)) return ""
        val segments = rawRelativePath
            .replace('\\', '/')
            .split('/')
            .map { sanitizeFileName(it, "") }
            .filter { it.isNotEmpty() && it != "." && it != ".." }
        return segments.joinToString("/")
    }

    /**
     * Resolves duplicate filenames safely without overwriting existing user files.
     * Example: "report.pdf" -> "report (1).pdf", "report (2).pdf"
     */
    fun resolveUniqueFileName(desiredName: String, existingNames: Set<String>): String {
        val safeName = sanitizeFileName(desiredName)
        if (!existingNames.contains(safeName)) {
            return safeName
        }
        val dotIndex = safeName.lastIndexOf('.')
        val baseName = if (dotIndex > 0) safeName.substring(0, dotIndex) else safeName
        val extension = if (dotIndex > 0) safeName.substring(dotIndex) else ""

        var counter = 1
        while (counter < 10_000) {
            val candidate = "$baseName ($counter)$extension"
            if (!existingNames.contains(candidate)) {
                return candidate
            }
            counter++
        }
        return "${baseName}_${System.currentTimeMillis()}$extension"
    }

    fun resolveUniqueFileInDirectory(directory: File, desiredName: String): File {
        val safeName = sanitizeFileName(desiredName)
        val initial = File(directory, safeName)
        if (!initial.exists()) return initial

        val existing = directory.list()?.toSet().orEmpty()
        val resolvedName = resolveUniqueFileName(safeName, existing)
        return File(directory, resolvedName)
    }
}
