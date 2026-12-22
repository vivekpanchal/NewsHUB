package com.vivekpanchal.newshub.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * "Wire desk meets vertical video" brand tokens.
 * Signal = breaking/live/urgent. Wave = trending/viral/active. Gold = rank numbers, used sparingly.
 */
object NewsHubColors {
    val Ink = Color(0xFF15130F)
    val Paper = Color(0xFFEFEEE8)
    val Signal = Color(0xFFE5402A)
    val Wave = Color(0xFF05D6C2)
    val Gold = Color(0xFFF2A93B)

    // Light-theme surfaces/text
    val SurfaceLight = Color(0xFFF7F6F1)
    val SurfaceVariantLight = Color(0xFFE7E4D9)
    val OutlineLight = Color(0xFFD9D6CB)
    val TextDimLight = Color(0xFF4A453C)
    val TextFaintLight = Color(0xFF8B8577)

    // Dark-theme surfaces/text
    val PageBgDark = Color(0xFF100E0B)
    val SurfaceDark = Color(0xFF17140F)
    val SurfaceVariantDark = Color(0xFF221E18)
    val OutlineDark = Color(0xFF3A352B)
    val TextDark = Color(0xFFF1EFE9)
    val TextDimDark = Color(0xFFB5AC9C)
    val TextFaintDark = Color(0xFF8A8171)

    val OnSignal = Color(0xFFFFFFFF)
    val OnWave = Color(0xFF06231F)
    val OnGold = Color(0xFF231705)

    /** Gold is unreadable on Paper; light theme uses this deeper cut for rank numerals. */
    val GoldDeep = Color(0xFF96610F)

    /** Deep fills for story artwork and topic tiles. All dark enough to carry white text. */
    val Plates = listOf(
        Color(0xFF1D4F4A),
        Color(0xFF7D2C1E),
        Color(0xFF2C3E5C),
        Color(0xFF6A4712),
        Color(0xFF50304F),
        Color(0xFF38502B),
    )
}
