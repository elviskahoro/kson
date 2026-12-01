package org.kson.parser.behavior.embedblock

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class EmbedDelimTest {
    /**
     * Regression test for the case where a trailing slash would be incorrectly escaped
     */
    @Test
    fun testEscapeEmbedContentAtBoundary() {
        assertEquals("""
                %\%\n
            """.trimIndent(),
            EmbedDelim.Percent.escapeEmbedContent("""
                %%\n
            """.trimIndent()))
    }

    @Test
    fun testEscapeSubsequentEmbedDelims() {
        assertEquals("""
                %\%\%\%
            """.trimIndent(),
            EmbedDelim.Percent.escapeEmbedContent("""
                %%%%
            """.trimIndent()),
            "should detect the first and second embed-ends without double-counting")

        assertEquals("""
                %\\%\\%\\%
            """.trimIndent(),
            EmbedDelim.Percent.escapeEmbedContent("""
                %\%\%\%
            """.trimIndent()),
            "should detect the first and second embed-ends without double-counting")
    }

    @Test
    fun testEscapeEmbedContentForMultipleDelims() {
        /**
         * Test a noisy and subtle case: this should only add an escaping slash
         * between the first two %s, and then the second two %s.  All other slashes
         * are NOT %-delim escapes
         */
        assertEquals(
            """
                \%\\\\%\\%\\%\\n
            """.trimIndent(),
            EmbedDelim.Percent.escapeEmbedContent("""
                \%\\\%\%\%\\n
            """.trimIndent()))
    }

    @Test
    fun testUnescapeDelimWithTrailingSlash() {
        assertEquals(
            """
                %%\n
            """.trimIndent(),
            EmbedDelim.Percent.unescapeEmbedContent("""
                %\%\n
            """.trimIndent()))
    }

    @Test
    fun testEscapedRunsNeverContainAdjacentDelims() {
        for (n in 1..8) {
            val run = "%".repeat(n)
            val escaped = EmbedDelim.Percent.escapeEmbedContent(run)
            assertFalse(escaped.contains("%%"), "escaped run of $n must not contain a close delim: $escaped")
            assertEquals(run, EmbedDelim.Percent.unescapeEmbedContent(escaped))
        }
    }

    @Test
    fun testEscapeRoundTripsRunsWithBackslashes() {
        val alphabet = listOf("%", "\\", "a")
        // every string over a small alphabet, up to length 7
        var strings = listOf("")
        repeat(7) {
            strings = strings + strings.flatMap { s -> alphabet.map { s + it } }
            strings = strings.distinct()
        }
        for (s in strings) {
            val escaped = EmbedDelim.Percent.escapeEmbedContent(s)
            assertFalse(escaped.contains("%%"), "escaped form of '$s' must not contain a close delim: $escaped")
            assertEquals(s, EmbedDelim.Percent.unescapeEmbedContent(escaped), "round trip of '$s'")
        }
    }
}
