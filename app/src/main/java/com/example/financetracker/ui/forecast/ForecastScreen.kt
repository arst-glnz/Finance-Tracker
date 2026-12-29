package com.example.financetracker.ui.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceLineChart
import com.example.financetracker.ui.components.FinanceProgressIndicator
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceSectionHeader
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.main.FinanceUiState
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Primary
import java.math.BigDecimal

@Composable
fun ForecastScreen(
    state: FinanceUiState,
    onBack: () -> Unit,
    onOpenBudget: () -> Unit
) {
    val currency = state.selectedCurrencyCode
    val projected = BigDecimal("44560")
    val budget = BigDecimal("40000")
    FinanceScreenColumn {
        FinanceTopBar(title = "Прогноз расходов", onBack = onBack)
        DemoDataNotice()
        FinanceCard {
            Text("Ожидаемые расходы к 31 декабря", style = MaterialTheme.typography.titleMedium)
            MoneyAmount(
                projected,
                currencyCode = currency,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                "Диапазон ${
                    com.example.financetracker.ui.components.formatCurrency(
                        BigDecimal("43060"),
                        currency
                    )
                } – ${
                    com.example.financetracker.ui.components.formatCurrency(
                        BigDecimal("46060"),
                        currency
                    )
                }",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            Text(
                "Возможно превышение на ${
                    com.example.financetracker.ui.components.formatCurrency(
                        projected.subtract(budget),
                        currency
                    )
                }",
                style = MaterialTheme.typography.titleSmall,
                color = Error
            )
        }

        FinanceCard {
            FinanceSectionHeader("Расходы нарастающим итогом")
            FinanceLineChart(
                values = listOf(
                    0.08f, 0.15f, 0.2f, 0.26f, 0.31f, 0.38f, 0.44f,
                    0.5f, 0.57f, 0.63f, 0.7f, 0.76f, 0.83f, 0.9f, 0.94f, 1f
                ),
                forecastStartIndex = 8,
                contentDescription = "Фактические и прогнозируемые расходы"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 дек", color = OnSurfaceVariant)
                Text("17 дек", color = OnSurfaceVariant)
                Text("31 дек", color = OnSurfaceVariant)
            }
            FinanceProgressIndicator(
                progress = 1f,
                modifier = Modifier.fillMaxWidth(),
                color = Error
            )
            Text(
                "Бюджет ${com.example.financetracker.ui.components.formatCurrency(budget, currency)}",
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.large)) {
                LegendDot("Факт", Primary)
                LegendDot("Прогноз", Error)
                LegendDot("Бюджет", OnSurfaceVariant)
            }
        }

        FinanceCard {
            FinanceSectionHeader("Чтобы уложиться в бюджет")
            Text(
                "Не более ${
                    com.example.financetracker.ui.components.formatCurrency(
                        BigDecimal("821"),
                        currency
                    )
                } в день",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "Это на 326 ₽ меньше текущего среднего",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            androidx.compose.material3.TextButton(onClick = onOpenBudget) {
                Text("Открыть бюджеты")
            }
        }

        FinanceCard {
            FinanceSectionHeader("Как считается прогноз")
            Text(
                "Средние повседневные расходы за 1–17 декабря (1 147 ₽) × 14 оставшихся дней + фактические расходы. Разовые платежи (жильё) не переносятся на будущие дни.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text("Средняя ошибка (MAPE) · 9,4 %", style = MaterialTheme.typography.labelMedium)
            Text(
                "Пример значения на тестовых данных",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xSmall)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Preview(showBackground = true)
@Composable
private fun ForecastScreenPreview() {
    FinanceTrackerTheme {
        ForecastScreen(FinanceUiState(), onBack = {}, onOpenBudget = {})
    }
}
