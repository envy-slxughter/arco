package com.envyslxughter.arco

import com.envyslxughter.arco.data.dialReleaseNotes
import com.envyslxughter.arco.data.withoutVersionTitle
import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseNotesBrandTest {

    @Test
    fun `old title line reads Arco`() {
        assertEquals("Arco 1.4.1\n\n### Replay", dialReleaseNotes("Arco Arco 1.4.1\n\n### Replay"))
        assertEquals("# Arco 1.2.0", dialReleaseNotes("# Arco 1.2.0"))
    }

    @Test
    fun `only the title line is renamed`() {
        val notes = "Arco 1.5.0\n- instead of the Arco logo"
        assertEquals(notes, dialReleaseNotes(notes))
        assertEquals(
            "Arco 1.4.1\n- Arco Arco mark",
            dialReleaseNotes("Arco Arco 1.4.1\n- Arco Arco mark"),
        )
    }

    @Test
    fun `the version title line is dropped`() {
        assertEquals("### Player\n- one", withoutVersionTitle("Arco 1.8.7\n\n### Player\n- one"))
        assertEquals("- two", withoutVersionTitle("# v1.9.0\n- two"))
        assertEquals("- three", withoutVersionTitle("\nArco Arco 1.4.1\r\n- three"))
    }

    @Test
    fun `other first lines stay`() {
        val notes = "### Player\n- Arco 1.8.7 fixes"
        assertEquals(notes, withoutVersionTitle(notes))
        assertEquals("Arco is faster\n- x", withoutVersionTitle("Arco is faster\n- x"))
    }
}