package com.wivernz.itera.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.wivernz.itera.domain.model.Skill

/**
 * Design tokens: the milestone 018 palette (docs/ux/04-design-system.md). Warm neutral surfaces, a sage primary
 * instead of near-black filled buttons, semantic status colors. Screens read these, never raw hex values.
 */
@Immutable
data class IteraColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    /** The global sage primary: filled actions, overall progress, selection. */
    val accent: Color,
    /** Tonal container of [accent]: tonal buttons, selected rows and chips. */
    val accentSoft: Color,
    val onInk: Color,
    val scrim: Color,
    val isDark: Boolean,
    val onAccent: Color,
    val accentPressed: Color,
    val onAccentSoft: Color,
    /** Selected navigation item and selected controls. */
    val selected: Color,
    val disabledBg: Color,
    val disabledFg: Color,
    val success: Color,
    val successSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color
)

val LightColors = IteraColors(
    bg = Color(0xFFF6F4EF),
    surface = Color(0xFFFFFCF8),
    surface2 = Color(0xFFEFEBE4),
    ink = Color(0xFF28332E),
    ink2 = Color(0xFF58645D),
    ink3 = Color(0xFFA3AAA3),
    line = Color(0xFFDADFD6),
    accent = Color(0xFF46745D),
    accentSoft = Color(0xFFE1ECE3),
    onInk = Color(0xFFF6F4EF),
    scrim = Color(0x6B28332E),
    isDark = false,
    onAccent = Color(0xFFFFFFFF),
    accentPressed = Color(0xFF345943),
    onAccentSoft = Color(0xFF315740),
    selected = Color(0xFFE1ECE3),
    disabledBg = Color(0xFFE5E5DF),
    disabledFg = Color(0xFF858D85),
    success = Color(0xFF326749),
    successSoft = Color(0xFFE1EFE5),
    info = Color(0xFF385F8A),
    infoSoft = Color(0xFFE4ECF6),
    warning = Color(0xFF8B5C1C),
    warningSoft = Color(0xFFF5E9D1),
    danger = Color(0xFF9A4541),
    dangerSoft = Color(0xFFF5E3E1)
)

val DarkColors = IteraColors(
    bg = Color(0xFF1B211E),
    surface = Color(0xFF252D28),
    surface2 = Color(0xFF303A33),
    ink = Color(0xFFE9EDE6),
    ink2 = Color(0xFFB3BFB5),
    ink3 = Color(0xFF66726A),
    line = Color(0xFF414C44),
    accent = Color(0xFF96C3A6),
    accentSoft = Color(0xFF34483B),
    onInk = Color(0xFF1B211E),
    scrim = Color(0x99000000),
    isDark = true,
    onAccent = Color(0xFF1B211E),
    accentPressed = Color(0xFF80AF91),
    onAccentSoft = Color(0xFFC1DCC8),
    selected = Color(0xFF34483B),
    disabledBg = Color(0xFF303A33),
    disabledFg = Color(0xFF78867C),
    success = Color(0xFFA6D3B4),
    successSoft = Color(0xFF30483A),
    info = Color(0xFF9BBCE8),
    infoSoft = Color(0xFF303E51),
    warning = Color(0xFFE0B66F),
    warningSoft = Color(0xFF493D29),
    danger = Color(0xFFE8AAA6),
    dangerSoft = Color(0xFF483031)
)

/**
 * Per-skill tokens: [container] tints icon tiles and soft surfaces, [content] is the readable foreground on that
 * container (and on neutral surfaces), [accent] fills the skill's primary actions and progress, [onAccent] sits on it.
 */
@Immutable
data class SkillColors(
    val container: Color,
    val content: Color,
    val accent: Color,
    val onAccent: Color
)

private val LightOnAccent = Color(0xFFFFFFFF)
private val DarkOnAccent = Color(0xFF1B211E)

fun Skill.colors(dark: Boolean): SkillColors = when (this) {
    Skill.FOCUS -> if (dark) {
        SkillColors(Color(0xFF303E51), Color(0xFF9BBCE8), Color(0xFF9BBCE8), DarkOnAccent)
    } else {
        SkillColors(Color(0xFFE4ECF6), Color(0xFF385F8A), Color(0xFF426D9C), LightOnAccent)
    }
    Skill.PLANNING -> if (dark) {
        SkillColors(Color(0xFF493D29), Color(0xFFE0B66F), Color(0xFFE0B66F), DarkOnAccent)
    } else {
        SkillColors(Color(0xFFF5E9D1), Color(0xFF8B5C1C), Color(0xFF94651F), LightOnAccent)
    }
    Skill.LEARNING -> if (dark) {
        SkillColors(Color(0xFF40354F), Color(0xFFC4AFE8), Color(0xFFC4AFE8), DarkOnAccent)
    } else {
        SkillColors(Color(0xFFEEE6F6), Color(0xFF6C5096), Color(0xFF765A9F), LightOnAccent)
    }
    Skill.HABITS -> if (dark) {
        SkillColors(Color(0xFF30483A), Color(0xFF95C9A6), Color(0xFF95C9A6), DarkOnAccent)
    } else {
        SkillColors(Color(0xFFE1EFE5), Color(0xFF3E6E54), Color(0xFF467A60), LightOnAccent)
    }
    Skill.MINDSET -> if (dark) {
        SkillColors(Color(0xFF2B4548), Color(0xFF92CFD0), Color(0xFF92CFD0), DarkOnAccent)
    } else {
        SkillColors(Color(0xFFE0EFF0), Color(0xFF306B70), Color(0xFF377A80), LightOnAccent)
    }
    Skill.REFLECTION -> if (dark) {
        SkillColors(Color(0xFF4C333C), Color(0xFFE7A8BA), Color(0xFFE7A8BA), DarkOnAccent)
    } else {
        SkillColors(Color(0xFFF7E5EA), Color(0xFF94435B), Color(0xFFA05066), LightOnAccent)
    }
}

val LocalIteraColors = staticCompositionLocalOf { LightColors }
