package com.example.financetracker.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceButton
import com.example.financetracker.ui.components.FinanceButtonVariant
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceCardVariant
import com.example.financetracker.ui.components.FinanceProgressIndicator
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceSectionHeader
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.components.formatCurrency
import com.example.financetracker.ui.operations.FinanceMetric
import com.example.financetracker.ui.operations.OperationRow
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Primary
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import java.math.BigDecimal

@Composable
fun MainScreen(
    state: FinanceUiState,
    onOpenOperations: () -> Unit,
    onOpenOperation: (String) -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenForecast: () -> Unit,
    onAddOperation: () -> Unit
) {
    val currency = state.selectedCurrencyCode
    FinanceScreenColumn {
        FinanceTopBar(
            title = "Главная",
            actionIcon = LucideR.drawable.lucide_ic_user_round,
            actionDescription = "Профиль",
            onAction = onOpenProfile
        )
        DemoDataNotice()

        FinanceCard {
            Text(
                "Декабрь 2026 · общий баланс",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            MoneyAmount(
                FinanceDemoData.balance,
                currencyCode = currency,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(vertical = FinanceSpacing.small)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.xLarge)
            ) {
                FinanceMetric(
                    "Доходы",
                    FinanceDemoData.totalIncome,
                    currency,
                    modifier = Modifier.weight(1f),
                    amountColor = Primary,
                    compact = true
                )
                FinanceMetric(
                    "Расходы",
                    FinanceDemoData.totalExpenses,
                    currency,
                    modifier = Modifier.weight(1f),
                    compact = true
                )
            }

        }

        FinanceCard {
            FinanceSectionHeader("Можно потратить до конца месяца")
            MoneyAmount(
                FinanceDemoData.monthlyBudget.subtract(FinanceDemoData.totalExpenses),
                currencyCode = currency,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                "Потрачено 71 % из ${formatCurrency(FinanceDemoData.monthlyBudget, currency)} · 14 дней",
                color = OnSurfaceVariant
            )
            FinanceProgressIndicator(
                progress = 0.71f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = FinanceSpacing.small)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = FinanceSpacing.medium),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Можно потратить сегодня", style = MaterialTheme.typography.bodyMedium)
                MoneyAmount(
                    FinanceDemoData.dailyTarget,
                    currencyCode = currency,
                    style = MaterialTheme.typography.titleMedium,
                    color = Primary
                )
            }
        }

        FinanceCard(variant = FinanceCardVariant.AI_HINT) {
            Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_sparkles),
                    contentDescription = null,
                    tint = Primary
                )
                Text("Совет AI-помощника", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "Расходы на кафе выше лимита на 300 ₽. Если до конца месяца готовить дома, перерасход общего бюджета будет меньше.",
                style = MaterialTheme.typography.bodyMedium
            )
            FinanceButton(
                label = "Почему такой совет",
                onClick = onOpenForecast,
                variant = FinanceButtonVariant.TEXT
            )
        }

        FinanceSectionHeader(
            title = "Расходы по категориям",
            actionLabel = "Аналитика",
            onAction = onOpenAnalytics
        )
        FinanceCard {
            FinanceDemoData.categories
                .filter { it.monthlySpent > BigDecimal.ZERO }
                .sortedByDescending { it.monthlySpent }
                .take(3)
                .forEach { category ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = FinanceSpacing.small),
                        horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)
                    ) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(category.iconRes),
                            contentDescription = null,
                            tint = category.style.content
                        )
                        Text(
                            category.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        MoneyAmount(
                            category.monthlySpent,
                            currencyCode = currency,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
        }

        FinanceSectionHeader(
            title = "Последние операции",
            actionLabel = "Все операции",
            onAction = onOpenOperations
        )
        FinanceCard {
            state.operations.take(3).forEach { operation ->
                OperationRow(
                    operation = operation,
                    currencyCode = currency,
                    onClick = { onOpenOperation(operation.id) }
                )
            }
        }
        FinanceButton(
            label = "Добавить операцию",
            onClick = onAddOperation,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    FinanceTrackerTheme {
        MainScreen(
            state = FinanceUiState(),
            onOpenOperations = {},
            onOpenOperation = {},
            onOpenAnalytics = {},
            onOpenProfile = {},
            onOpenForecast = {},
            onAddOperation = {}
        )
    }
}
