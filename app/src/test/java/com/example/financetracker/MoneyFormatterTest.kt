package com.example.financetracker

import com.example.financetracker.ui.components.formatRubles
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class MoneyFormatterTest {
    @Test
    fun formatsWholeRublesWithoutFractionalDigits() {
        assertEquals("84 250 ₽", formatRubles(BigDecimal("84250.00")).normalizeSpaces())
    }

    @Test
    fun formatsKopeksWithTwoFractionalDigits() {
        assertEquals("1 234,50 ₽", formatRubles(BigDecimal("1234.50")).normalizeSpaces())
    }

    private fun String.normalizeSpaces(): String =
        replace('\u00A0', ' ').replace('\u202F', ' ')
}
