package com.example.financetracker.ui.theme

import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF1D5BD6)
val PrimaryContainer = Color(0xFFE5EEFF)
val SecondaryContainer = Color(0xFFF0F5FF)
val Background = Color(0xFFF5F7FB)
val Surface = Color(0xFFFFFFFF)
val OnSurface = Color(0xFF1B2130)
val OnSurfaceVariant = Color(0xFF5B6478)
val Outline = Color(0xFF8690A6)
val OutlineVariant = Color(0xFFE1E6EF)
val SurfaceVariant = Color(0xFFE9EDF5)

val Success = Color(0xFF117A46)
val SuccessContainer = Color(0xFFE3F4EA)
val Error = Color(0xFFC23434)
val ErrorContainer = Color(0xFFFCE9E9)
val Warning = Color(0xFF8F5A00)
val WarningContainer = Color(0xFFFFF1D4)

data class FinanceCategoryStyle(
    val content: Color,
    val container: Color
)

object FinanceCategoryStyles {
    val housing = FinanceCategoryStyle(Color(0xFF315DB5), Color(0xFFE9F0FF))
    val groceries = FinanceCategoryStyle(Color(0xFF7048A8), Color(0xFFF1EAFE))
    val cafes = FinanceCategoryStyle(Color(0xFF9A5B20), Color(0xFFFFF0E0))
    val transport = FinanceCategoryStyle(Color(0xFF28718A), Color(0xFFE5F3F8))
    val entertainment = FinanceCategoryStyle(Color(0xFF535E9B), Color(0xFFEBEDFA))
    val shopping = FinanceCategoryStyle(Color(0xFF596477), Color(0xFFEEF1F5))
}