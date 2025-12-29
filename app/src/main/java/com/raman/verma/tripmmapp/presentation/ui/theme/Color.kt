package com.raman.verma.tripmmapp.presentation.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)


object TripExpenseColors {
    val Purple600 = Color(0xFF9333EA)
    val Purple700 = Color(0xFF7E22CE)
    val Blue600 = Color(0xFF2563EB)
    val Blue700 = Color(0xFF1D4ED8)
    val Emerald400 = Color(0xFF34D399)
    val Emerald500 = Color(0xFF10B981)
    val Emerald600 = Color(0xFF059669)
    val Emerald100 = Color(0xFFD1FAE5) // Added
    val Orange500 = Color(0xFFF97316)
    val Red600 = Color(0xFFDC2626)
    val Purple50 = Color(0xFFFAF5FF)
    val Purple100 = Color(0xFFF3E8FF)
    val Blue100 = Color(0xFFDBEAFE)
    val Gray50 = Color(0xFFF9FAFB)
    val Gray100 = Color(0xFFF3F4F6)
    val Gray200 = Color(0xFFE5E7EB)
    val Gray300 = Color(0xFFD1D5DB)
    val Gray400 = Color(0xFF9CA3AF)
    val Gray500 = Color(0xFF6B7280)
    val Gray600 = Color(0xFF4B5563)
    val Gray700 = Color(0xFF374151)
    val Gray800 = Color(0xFF1F2937)
}

val diagonalGradient = Brush.linearGradient(
    colors = listOf(
        TripExpenseColors.Purple600,
        TripExpenseColors.Purple700,
        TripExpenseColors.Blue700
    ),
    start = Offset(0f, 0f),
    end = Offset(800f, 800f)
)
