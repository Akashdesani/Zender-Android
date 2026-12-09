package com.desani.zender.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileNameSanitizerTest {

    @Test
    fun `rejects path traversal and directory separators`() {
        assertFalse(FileNameSanitizer.isSafeFileName("../secret.txt"))
        assertFalse(FileNameSanitizer.isSafeFileName("..\\system.apk"))
        assertFalse(FileNameSanitizer.isSafeFileName("sub/file.pdf"))
        assertTrue(FileNameSanitizer.isSafeFileName("Vacation_Photo_2026.jpg"))
    }

    @Test
    fun `sanitizes dangerous path traversal filenames safely`() {
        val cleaned = FileNameSanitizer.sanitizeFileName("../../etc/passwd")
        assertEquals("passwd", cleaned)

        val cleanedIllegal = FileNameSanitizer.sanitizeFileName("my:bad*file?.mp4")
        assertEquals("my_bad_file_.mp4", cleanedIllegal)
    }

    @Test
    fun `resolves duplicate filenames without overwriting existing files`() {
        val existing = setOf("invoice.pdf", "invoice (1).pdf")
        val resolved = FileNameSanitizer.resolveUniqueFileName("invoice.pdf", existing)
        assertEquals("invoice (2).pdf", resolved)
    }

    @Test
    fun `blocks traversal inside relative folder paths`() {
        assertEquals("", FileNameSanitizer.sanitizeRelativeDirectory("../../private/data"))
        assertEquals("Photos/Diwali2026", FileNameSanitizer.sanitizeRelativeDirectory("Photos/Diwali2026"))
    }
}
