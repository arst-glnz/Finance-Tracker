package com.example.financetracker.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceBarChart
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceChip
import com.example.financetracker.ui.components.FinanceLineChart
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceSectionHeader
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.components.formatCurrency
import com.example.financetracker.ui.main.FinanceUiState
import com.example.financetracker.ui.main.FinanceViewModel
import com.example.financetracker.ui.operations.FinanceMetric
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Success
import java.math.BigDecimal

@Composable
fun AnalyticsScreen(
    state: FinanceUiState,
    viewModel: FinanceViewModel,
    onOpenForecast: () -> Unit
) {
    val period = state.selectedAnalyticsPeriod
    val values = FinanceDemoData.expenseValuesByPeriod[period]
        ?: FinanceDemoData.expenseValuesByPeriod.getValue("Месяц")
    val currency = state.selectedCurrencyCode
    FinanceScreenColumn {
        FinanceTopBar(title = "Аналитика")
        DemoDataNotice()
        Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
            listOf("Неделя", "Месяц", "Год").forEach { option ->
                FinanceChip(
                    label = option,
                    selected = period == option,
                    onClick = { viewModel.setAnalyticsPeriod(option) }
                )
            }
        }

        FinanceCard {
            Text(
                if (period == "Месяц") "Расходы 1–17 декабря"
                else "Расходы · $period",
                style = MaterialTheme.typography.titleMedium
            )
            MoneyAmount(
                FinanceDemoData.totalExpenses,
                currencyCode = currency,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                "+${formatCurrency(BigDecimal("2100"), currency)} (+8 %) к аналогичному периоду ноября",
                style = MaterialTheme.typography.bodyMedium,
                color = Error
            )
        }

        FinanceCard {
            FinanceSectionHeader("Расходы по дням, ${currencySymbol(currency)}")
            FinanceLineChart(
                values = values,
                contentDescription = "Динамика расходов за период $period"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1", color = OnSurfaceVariant)
                Text(if (period == "Месяц") "9" else "середина", color = OnSurfaceVariant)
                Text(if (period == "Месяц") "17" else "сейчас", color = OnSurfaceVariant)
            }
            Text(
                "Среднее ${formatCurrency(BigDecimal("1147"), currency)}/день · выше среднего",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }

        FinanceCard {
            FinanceSectionHeader("Прогноз до 31 декабря")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FinanceMetric(
                    "Ожидаемые расходы",
                    FinanceDemoData.projectedExpenses,
                    currency,
                    compact = true
                )
                Text(
                    "выше бюджета",
                    color = Error,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            androidx.compose.material3.TextButton(onClick = onOpenForecast) {
                Text("Подробнее о прогнозе")
            }
        }

        FinanceSectionHeader("Категории и изменение к ноябрю")
        FinanceDemoData.categories.forEachIndexed { index, category ->
            val percentage = listOf(32, 29, 15, 9, 8, 7).getOrElse(index) { 0 }
            FinanceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    androidx.compose.foundation.layout.Column {
                        Text(category.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$percentage % расходов",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                    MoneyAmount(
                        category.monthlySpent,
                        currencyCode = currency,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                FinanceBarChart(
                    values = listOf(
                        category.monthlySpent.toFloat().coerceAtLeast(0f),
                        category.monthlySpent.toFloat() * listOf(1f, 0.93f, 0.72f, 1.08f, 0.88f, 0.9f)
                            .getOrElse(index) { 1f }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = FinanceSpacing.small)
                )
                Text(
                    listOf("без изменений", "+600 ₽", "+1 200 ₽", "−200 ₽", "+300 ₽", "+200 ₽")
                        .getOrElse(index) { "без изменений" }
                            .replace("₽", currencySymbol(currency)),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (index == 3) Success else OnSurfaceVariant
                )
            }

        }
    }
}

private fun currencySymbol(code: String): String = when (code) {
    "RUB" -> "₽"
    "USD" -> "\$"
    "EUR" -> "€"
    else -> code
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsScreenPreview() {
    FinanceTrackerTheme {
        AnalyticsScreen(
            state = FinanceUiState(),
            viewModel = FinanceViewModel(),
            onOpenForecast = {}
        )
    }
}
