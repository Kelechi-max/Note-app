package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Accessible note-coloring scheme for Light/Dark modes
data class NoteColorPalette(
    val bg: Color,
    val text: Color,
    val label: String
)

object NoteColors {
    fun getColorsForIndex(index: Int, isDark: Boolean): NoteColorPalette {
        return if (isDark) {
            when (index) {
                1 -> NoteColorPalette(Color(0xFF4C1C1F), Color(0xFFFFDAD9), "Peach")
                2 -> NoteColorPalette(Color(0xFF4D2B0F), Color(0xFFFFDDB3), "Amber")
                3 -> NoteColorPalette(Color(0xFF423C00), Color(0xFFFFF9C4), "Yellow")
                4 -> NoteColorPalette(Color(0xFF1B3D2A), Color(0xFFD1F2D9), "Mint")
                5 -> NoteColorPalette(Color(0xFF142F4D), Color(0xFFD2E4FF), "Sky")
                6 -> NoteColorPalette(Color(0xFF381245), Color(0xFFF3E5F5), "Lavender")
                7 -> NoteColorPalette(Color(0xFF4A1033), Color(0xFFFFD8E4), "Rose")
                else -> NoteColorPalette(Color(0xFF28282C), Color(0xFFE3E2E6), "Default")
            }
        } else {
            when (index) {
                1 -> NoteColorPalette(Color(0xFFFFDAD9), Color(0xFF410002), "Peach")
                2 -> NoteColorPalette(Color(0xFFFFDDB3), Color(0xFF291800), "Amber")
                3 -> NoteColorPalette(Color(0xFFFFF59D), Color(0xFF333000), "Yellow")
                4 -> NoteColorPalette(Color(0xFFE8F5E9), Color(0xFF00391A), "Mint")
                5 -> NoteColorPalette(Color(0xFFE3F2FD), Color(0xFF001D40), "Sky")
                6 -> NoteColorPalette(Color(0xFFF3E5F5), Color(0xFF30003A), "Lavender")
                7 -> NoteColorPalette(Color(0xFFFFE0B2), Color(0xFF3C0020), "Rose")
                else -> NoteColorPalette(Color(0xFFF7F2FA), Color(0xFF1C1B1F), "Default")
            }
        }
    }

    val availableIndices = listOf(0, 1, 2, 3, 4, 5, 6, 7)
}

