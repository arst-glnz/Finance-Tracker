package com.example.financetracker.ui.budgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.tooling.preview.Preview
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.ui.components.BudgetStatus
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceButton
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceProgressIndicator
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceSectionHeader
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.components.StatusBadge
import com.example.financetracker.ui.main.FinanceUiState
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import java.math.BigDecimal

@Composable
fun BudgetsScreen(
    state: FinanceUiState,
    onOpenGoals: () -> Unit
) {
    val currency = state.selectedCurrencyCode
    val expenses = FinanceDemoData.totalExpenses
    val remaining = FinanceDemoData.monthlyBudget.subtract(expenses)
    FinanceScreenColumn {
        FinanceTopBar(title = "Бюджеты")
        DemoDataNotice()
        Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
            FinanceButton(label = "Лимиты", onClick = {}, modifier = Modifier.weight(1f))
            FinanceButton(
                label = "Цели",
                onClick = onOpenGoals,
                modifier = Modifier.weight(1f),
                variant = com.example.financetracker.ui.components.FinanceButtonVariant.TONAL
            )
        }

        FinanceCard {
            Text("Месячный лимит · декабрь", style = MaterialTheme.typography.titleMedium)
            MoneyAmount(
                FinanceDemoData.monthlyBudget,
                currencyCode = currency,
                style = MaterialTheme.typography.headlineMedium
            )
            FinanceProgressIndicator(
                progress = expenses.divide(
                    FinanceDemoData.monthlyBudget,
                    2,
                    java.math.RoundingMode.HALF_UP
                ).toFloat(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = FinanceSpacing.small)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ColumnMetric("Потрачено", expenses, currency)
                ColumnMetric("Остаток", remaining, currency)
            }
        }

        FinanceSectionHeader(title = "По категориям")
        FinanceDemoData.categories.forEach { category ->
            val limit = category.monthlyLimit ?: BigDecimal.ZERO
            val fraction = if (limit == BigDecimal.ZERO) 0f else {
                category.monthlySpent.divide(
                    limit,
                    2,
                    java.math.RoundingMode.HALF_UP
                ).toFloat()
            }
            val status = when {
                fraction > 1f -> BudgetStatus.EXCEEDED
                fraction >= 0.8f -> BudgetStatus.NEAR_LIMIT
                else -> BudgetStatus.WITHIN_LIMIT
            }
            FinanceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)
                ) {
                    Icon(
                        painter = painterResource(category.iconRes),
                        contentDescription = null,
                        tint = category.style.content
                    )
                    Text(
                        category.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall
                    )
                    MoneyAmount(
                        category.monthlySpent,
                        currencyCode = currency,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text("из", color = OnSurfaceVariant)
                    MoneyAmount(
                        limit,
                        currencyCode = currency,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                FinanceProgressIndicator(
                    progress = fraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = FinanceSpacing.small),
                    color = if (status == BudgetStatus.EXCEEDED) Error
                    else MaterialTheme.colorScheme.primary
                )
                StatusBadge(status)
                Text(
                    when (status) {
                        BudgetStatus.EXCEEDED -> "Сверх лимита ${
                            com.example.financetracker.ui.components.formatCurrency(
                                category.monthlySpent.subtract(limit),
                                currency
                            )
                        }"
                        BudgetStatus.NEAR_LIMIT -> "Осталось ${
                            com.example.financetracker.ui.components.formatCurrency(
                                limit.subtract(category.monthlySpent),
                                currency
                            )
                        }"
                        BudgetStatus.WITHIN_LIMIT -> "Осталось ${
                            com.example.financetracker.ui.components.formatCurrency(
                                limit.subtract(category.monthlySpent),
                                currency
                            )
                        }"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ColumnMetric(label: String, amount: BigDecimal, currency: String) {
    androidx.compose.foundation.layout.Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        MoneyAmount(amount, currencyCode = currency, style = MaterialTheme.typography.titleMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun BudgetsScreenPreview() {
    FinanceTrackerTheme {
        BudgetsScreen(state = FinanceUiState(), onOpenGoals = {})
    }
}
