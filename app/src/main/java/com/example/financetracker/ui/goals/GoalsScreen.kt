package com.example.financetracker.ui.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.financetracker.data.demo.FinanceGoal
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceButton
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceProgressIndicator
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceTextField
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.main.FinanceUiState
import com.example.financetracker.ui.main.FinanceViewModel
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun GoalsScreen(
    state: FinanceUiState,
    viewModel: FinanceViewModel,
    onBack: () -> Unit
) {
    var showAddGoal by remember { mutableStateOf(false) }
    val totalSaved = state.goals.fold(BigDecimal.ZERO) { total, goal ->
        total.add(goal.savedAmount)
    }
    val totalTarget = state.goals.fold(BigDecimal.ZERO) { total, goal ->
        total.add(goal.targetAmount)
    }
    FinanceScreenColumn {
        FinanceTopBar(title = "Финансовые цели", onBack = onBack)
        DemoDataNotice()
        FinanceCard {
            Text("Накоплено по всем целям", style = MaterialTheme.typography.titleMedium)
            MoneyAmount(
                totalSaved,
                currencyCode = state.selectedCurrencyCode,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                "из ${com.example.financetracker.ui.components.formatCurrency(totalTarget, state.selectedCurrencyCode)}",
                color = OnSurfaceVariant
            )
            FinanceProgressIndicator(
                progress = totalSaved.divide(totalTarget.takeIf { it > BigDecimal.ZERO }
                    ?: BigDecimal.ONE, 2, RoundingMode.HALF_UP).toFloat(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        state.goals.forEach { goal ->
            GoalCard(goal, state.selectedCurrencyCode)
        }
        FinanceButton(
            label = "Новая цель",
            onClick = { showAddGoal = true },
            modifier = Modifier.fillMaxWidth()
        )
    }
    if (showAddGoal) {
        AddGoalDialog(
            onDismiss = { showAddGoal = false },
            onAdd = { name, amount ->
                val added = viewModel.addGoal(name, amount)
                if (added) showAddGoal = false
                added
            }
        )
    }
}

@Composable
private fun GoalCard(goal: FinanceGoal, currency: String) {
    val progress = goal.savedAmount.divide(
        goal.targetAmount.takeIf { it > BigDecimal.ZERO } ?: BigDecimal.ONE,
        2,
        RoundingMode.HALF_UP
    ).toFloat()
    FinanceCard {
        Text(goal.name, style = MaterialTheme.typography.titleMedium)
        Text("К дате: ${goal.targetDate}", color = OnSurfaceVariant)
        FinanceProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth()
        )
        Text("${(progress * 100).toInt()} %", style = MaterialTheme.typography.labelLarge)
        MoneyAmount(goal.savedAmount, currencyCode = currency, style = MaterialTheme.typography.titleMedium)
        Text(
            "из ${com.example.financetracker.ui.components.formatCurrency(goal.targetAmount, currency)}",
            color = OnSurfaceVariant
        )
        Text(
            "Откладывать ≈ ${
                com.example.financetracker.ui.components.formatCurrency(
                    goal.monthlyContribution,
                    currency
                )
            } в месяц",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun AddGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Boolean
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая цель") },
        text = {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)
            ) {
                FinanceTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Название цели"
                )
                FinanceTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = "Необходимая сумма",
                    placeholder = "0 ₽",
                    isError = error,
                    supportingText = if (error) "Введите название и сумму больше нуля" else null
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { error = !onAdd(name, amount) }
            ) {
                Text("Создать")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Preview(showBackground = true)
@Composable
private fun GoalsScreenPreview() {
    FinanceTrackerTheme {
        val viewModel = remember { FinanceViewModel() }
        val state by viewModel.state.collectAsState()
        GoalsScreen(state, viewModel, onBack = {})
    }
}
