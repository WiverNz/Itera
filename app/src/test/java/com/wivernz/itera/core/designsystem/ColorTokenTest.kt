package com.wivernz.itera.core.designsystem
import androidx.compose.ui.graphics.Color
import com.wivernz.itera.core.designsystem.theme.DarkColors
import com.wivernz.itera.core.designsystem.theme.IteraColors
import com.wivernz.itera.core.designsystem.theme.LightColors
import com.wivernz.itera.core.designsystem.theme.SkillColors
import com.wivernz.itera.core.designsystem.theme.colors
import com.wivernz.itera.domain.model.Skill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class ColorTokenTest {
    @Test fun exactPalettes() {
        fun tokens(c: IteraColors) = listOf(
            c.bg,
            c.surface,
            c.surface2,
            c.ink,
            c.ink2,
            c.ink3,
            c.line,
            c.accent,
            c.accentSoft,
            c.onInk,
            c.scrim
        )
        assertEquals(
            listOf(
                0xFFF6F4EF,
                0xFFFFFCF8,
                0xFFEFEBE4,
                0xFF28332E,
                0xFF58645D,
                0xFFA3AAA3,
                0xFFDADFD6,
                0xFF46745D,
                0xFFE1ECE3,
                0xFFF6F4EF,
                0x6B28332E
            ).map {
                Color(it)
            },
            tokens(LightColors)
        )
        assertEquals(
            listOf(
                0xFF1B211E,
                0xFF252D28,
                0xFF303A33,
                0xFFE9EDE6,
                0xFFB3BFB5,
                0xFF66726A,
                0xFF414C44,
                0xFF96C3A6,
                0xFF34483B,
                0xFF1B211E,
                0x99000000
            ).map {
                Color(it)
            },
            tokens(DarkColors)
        )
        assertFalse(LightColors.isDark)
        assertTrue(DarkColors.isDark)
    }

    @Test fun exactSkillPairs() {
        val light = listOf(
            Triple(0xFFE4ECF6, 0xFF385F8A, 0xFF426D9C),
            Triple(0xFFF5E9D1, 0xFF8B5C1C, 0xFF94651F),
            Triple(0xFFEEE6F6, 0xFF6C5096, 0xFF765A9F),
            Triple(0xFFE1EFE5, 0xFF3E6E54, 0xFF467A60),
            Triple(0xFFF7E5EA, 0xFF94435B, 0xFFA05066),
            Triple(0xFFE0EFF0, 0xFF306B70, 0xFF377A80)
        )
        val dark = listOf(
            0xFF303E51 to 0xFF9BBCE8,
            0xFF493D29 to 0xFFE0B66F,
            0xFF40354F to 0xFFC4AFE8,
            0xFF30483A to 0xFF95C9A6,
            0xFF4C333C to 0xFFE7A8BA,
            0xFF2B4548 to 0xFF92CFD0
        )
        Skill.entries.forEachIndexed { i, skill ->
            assertEquals(
                SkillColors(
                    Color(light[i].first),
                    Color(light[i].second),
                    Color(light[i].third),
                    Color(0xFFFFFFFF)
                ),
                skill.colors(false)
            )
            assertEquals(
                SkillColors(
                    Color(dark[i].first),
                    Color(dark[i].second),
                    Color(dark[i].second),
                    Color(0xFF1B211E)
                ),
                skill.colors(true)
            )
        }
    }

    /** Black keeps the exact pre-018 dark values; filled actions are the original light neutral on near-black. */
    @Test fun blackIsTheOriginalDarkPalette() {
        val c = com.wivernz.itera.core.designsystem.theme.BlackColors
        assertEquals(
            listOf(
                0xFF111311,
                0xFF1B1E1B,
                0xFF262A26,
                0xFFEDECE6,
                0xFFA6AAA2,
                0xFF5C605A,
                0xFF2D312D
            ).map {
                Color(it)
            },
            listOf(c.bg, c.surface, c.surface2, c.ink, c.ink2, c.ink3, c.line)
        )
        assertEquals(Color(0xFFEDECE6), c.accent)
        assertEquals(Color(0xFF111311), c.onAccent)
        assertTrue(c.isDark)
        assertTrue(c.isBlack)
        assertFalse(DarkColors.isBlack)
        val original = listOf(
            0xFF1C2736 to 0xFF93B5E6,
            0xFF2E2618 to 0xFFE2B669,
            0xFF261F36 to 0xFFB9A3EC,
            0xFF18291E to 0xFF88C99E,
            0xFF321C1F to 0xFFEA9CA4,
            0xFF183032 to 0xFF91CED0
        )
        Skill.entries.forEachIndexed { i, skill ->
            val sc = skill.colors(c)
            assertEquals(Color(original[i].first), sc.container)
            assertEquals(Color(original[i].second), sc.content)
            assertEquals(Color(original[i].second), sc.accent)
        }
        // Light and Dark are untouched by the Black theme.
        assertEquals(Skill.FOCUS.colors(true), Skill.FOCUS.colors(DarkColors))
    }
}
