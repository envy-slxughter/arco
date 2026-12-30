package com.envyslxughter.arco

import androidx.compose.ui.graphics.Color
import com.envyslxughter.arco.data.settings.CustomizationSettings
import com.envyslxughter.arco.data.settings.MiniPlayerColor
import com.envyslxughter.arco.ui.player.accentSubtext
import com.envyslxughter.arco.ui.player.inkContrast
import com.envyslxughter.arco.ui.player.squiggleSecondary
import com.envyslxughter.arco.ui.player.tonalInk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Google theme's mini player in the second accent: Accent by default, its words readable. */
class MiniPlayerColorTest {

    @Test
    fun accentIsTheDefault() {
        assertEquals(MiniPlayerColor.ACCENT, CustomizationSettings.miniPlayerColor.value)
    }

    @Test
    fun wordsReadOnTheSecondAccent() {
        listOf(
            Color(0xFFE8C46A), Color(0xFF7FA8FF), Color(0xFFFF7FAA), Color(0xFF2E5BFF),
            Color(0xFF3E2723), Color(0xFF8CE6A0), Color(0xFFFFF59D),
        ).forEach { primary ->
            val fill = squiggleSecondary(primary, emptyList())
            assertTrue("title on $fill", inkContrast(tonalInk(fill), fill) >= 4.5f)
            assertTrue("artist on $fill", inkContrast(accentSubtext(fill), fill) >= 4.5f)
        }
    }
}