package com.example.financetracker.ui.operations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.data.demo.FinanceOperation
import com.example.financetracker.data.demo.OperationType
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceButton
import com.example.financetracker.ui.components.FinanceButtonVariant
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.FinanceTrackerTheme

@Composable
fun OperationDetailScreen(
    operation: FinanceOperation?,
    currencyCode: String,
    onBack: () -> Unit,
    onEdit: (FinanceOperation) -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    FinanceScreenColumn {
        FinanceTopBar(title = "Операция", onBack = onBack)
        DemoDataNotice()
        if (operation == null) {
            Text("Операция не найдена", style = MaterialTheme.typography.titleMedium)
            return@FinanceScreenColumn
        }

        FinanceCard {
            MoneyAmount(
                amount = if (operation.type == OperationType.EXPENSE) {
                    operation.amount.negate()
                } else {
                    operation.amount
                },
                currencyCode = currencyCode,
                style = MaterialTheme.typography.headlineLarge,
                color = if (operation.type == OperationType.EXPENSE) Error
                else MaterialTheme.colorScheme.primary
            )
            Text(
                operation.title,
                style = MaterialTheme.typography.titleLarge
            )
            DetailField("Тип", if (operation.type == OperationType.EXPENSE) "Расход" else "Доход")
            DetailField("Категория", operation.categoryName)
            DetailField("Дата", operation.dateLabel)
            DetailField(
                "Комментарий",
                operation.comment.ifBlank { "Комментарий не добавлен" }
            )
        }
        FinanceButton(
            label = "Изменить",
            onClick = { onEdit(operation) },
            modifier = Modifier.fillMaxWidth()
        )
        FinanceButton(
            label = "Удалить",
            onClick = { showDeleteConfirmation = true },
            modifier = Modifier.fillMaxWidth(),
            variant = FinanceButtonVariant.OUTLINED
        )
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Удалить операцию?") },
            text = { Text("Она будет удалена из текущего демонстрационного списка.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete()
                    }
                ) {
                    Text("Удалить", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    androidx.compose.foundation.layout.Column(
        verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xSmall)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun OperationDetailScreenPreview() {
    FinanceTrackerTheme {
        OperationDetailScreen(
            operation = FinanceDemoData.operations[1],
            currencyCode = "RUB",
            onBack = {},
            onEdit = {},
            onDelete = {}
        )
    }
}
