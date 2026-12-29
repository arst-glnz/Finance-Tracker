package com.example.financetracker.ui.operations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceChip
import com.example.financetracker.ui.components.FinanceEmptyState
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.FinanceTextField
import com.example.financetracker.ui.main.FinanceViewModel
import com.example.financetracker.ui.main.OperationFilters
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.FinanceTrackerTheme

@Composable
fun OperationsScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onOpenOperation: (String) -> Unit,
    onAddOperation: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showFilters by remember { mutableStateOf(false) }
    val operations = viewModel.visibleOperations()

    FinanceScreenColumn {
        FinanceTopBar(
            title = "Операции",
            onBack = onBack,
            actionIcon = LucideR.drawable.lucide_ic_plus,
            actionDescription = "Добавить операцию",
            onAction = onAddOperation
        )
        DemoDataNotice()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
        ) {
            FinanceTextField(
                value = state.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                label = "Поиск операций",
                modifier = Modifier.weight(1f),
                leadingIcon = {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            LucideR.drawable.lucide_ic_search
                        ),
                        contentDescription = null
                    )
                }
            )
            androidx.compose.material3.IconButton(onClick = { showFilters = true }) {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_sliders_horizontal),
                    contentDescription = "Фильтры"
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
        ) {
            FinanceChip(
                label = state.operationFilters.period,
                selected = true,
                onClick = { showFilters = true }
            )
            FinanceChip(
                label = state.operationFilters.type,
                selected = state.operationFilters.type != "Все",
                onClick = { showFilters = true }
            )
            FinanceChip(
                label = state.operationFilters.categoryId?.let { id ->
                    FinanceDemoData.categories.firstOrNull { it.id == id }?.name
                } ?: "Все категории",
                selected = state.operationFilters.categoryId != null,
                onClick = { showFilters = true }
            )
        }

        if (operations.isEmpty()) {
            FinanceEmptyState(
                title = "Операций не найдено",
                message = "Измените запрос или сбросьте фильтры."
            )
        } else {
            FinanceCard {
                var previousDate: String? = null
                operations.forEach { operation ->
                    if (operation.dateLabel != previousDate) {
                        Text(
                            text = operation.dateLabel,
                            modifier = Modifier,
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSurfaceVariant
                        )
                        previousDate = operation.dateLabel
                    }
                    OperationRow(
                        operation = operation,
                        currencyCode = state.selectedCurrencyCode,
                        onClick = { onOpenOperation(operation.id) }
                    )
                }
                Text(
                    "Показаны демонстрационные операции",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
        }
    }

    if (showFilters) {
        OperationFilterDialog(
            current = state.operationFilters,
            onDismiss = { showFilters = false },
            onApply = {
                viewModel.setOperationFilters(it)
                showFilters = false
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OperationsScreenPreview() {
    FinanceTrackerTheme {
        OperationsScreen(
            viewModel = FinanceViewModel(),
            onBack = {},
            onOpenOperation = {},
            onAddOperation = {}
        )
    }
}

@Composable
private fun OperationFilterDialog(
    current: OperationFilters,
    onDismiss: () -> Unit,
    onApply: (OperationFilters) -> Unit
) {
    var period by remember(current) { mutableStateOf(current.period) }
    var type by remember(current) { mutableStateOf(current.type) }
    var categoryId by remember(current) { mutableStateOf(current.categoryId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Фильтры") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)
            ) {
                Text("Период", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
                    listOf("Неделя", "Месяц", "Год").forEach { option ->
                        FinanceChip(
                            label = option,
                            selected = period == option,
                            onClick = { period = option }
                        )
                    }
                }
                Text("Тип операции", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
                    listOf("Все", "Расходы", "Доходы").forEach { option ->
                        FinanceChip(
                            label = option,
                            selected = type == option,
                            onClick = { type = option }
                        )
                    }
                }
                Text("Категории", style = MaterialTheme.typography.titleSmall)
                FinanceDemoData.categories.forEach { category ->
                    FinanceChip(
                        label = category.name,
                        selected = categoryId == category.id,
                        onClick = {
                            categoryId = if (categoryId == category.id) null else category.id
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(OperationFilters(period, type, categoryId))
                }
            ) {
                Text("Показать операции")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        onApply(OperationFilters())
                    }
                ) {
                    Text("Сбросить")
                }
            }
        }
    )
}
