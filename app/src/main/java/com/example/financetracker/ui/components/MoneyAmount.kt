package com.example.financetracker.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.example.financetracker.ui.theme.OnSurface
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun formatRubles(amount: BigDecimal): String {
    return formatCurrency(amount, "RUB")
}

fun formatCurrency(amount: BigDecimal, currencyCode: String): String {
    val currency = Currency.getInstance(currencyCode)
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("ru-RU")).apply {
        this.currency = currency
        minimumFractionDigits = if (amount.stripTrailingZeros().scale() > 0) {
            currency.defaultFractionDigits.coerceAtLeast(2)
        } else {
            0
        }
        maximumFractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
        roundingMode = RoundingMode.HALF_UP
    }
    return formatter.format(amount)
}

@Composable
fun MoneyAmount(
    amount: BigDecimal,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = OnSurface,
    currencyCode: String = "RUB"
) {
    val formattedAmount = remember(amount, currencyCode) {
        formatCurrency(amount, currencyCode)
    }
    Text(
        text = formattedAmount,
        modifier = modifier,
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color
    )
}
