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
}
