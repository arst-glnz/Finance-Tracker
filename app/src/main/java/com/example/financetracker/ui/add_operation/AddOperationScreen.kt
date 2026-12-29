package com.example.financetracker.ui.add_operation

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.tooling.preview.Preview
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.data.demo.OperationType
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceButton
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceChip
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceTextField
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.main.FinanceViewModel
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddOperationScreen(
    viewModel: FinanceViewModel,
    operationId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val form = state.form
    val context = LocalContext.current

    LaunchedEffect(operationId) {
        if (operationId != null) {
            viewModel.operationById(operationId)?.let(viewModel::beginEditingOperation)
        } else if (state.isEditingOperation) {
            viewModel.beginNewOperation()
        }
    }

    FinanceScreenColumn {
        FinanceTopBar(
            title = if (operationId == null) "Новая операция" else "Изменить операцию",
            onBack = onBack
        )
        DemoDataNotice()

        Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
            FinanceChip(
                label = "Расход",
                selected = form.type == OperationType.EXPENSE,
                onClick = {
                    viewModel.updateForm { it.copy(type = OperationType.EXPENSE) }
                }
            )
            FinanceChip(
                label = "Доход",
                selected = form.type == OperationType.INCOME,
                onClick = {
                    viewModel.updateForm { it.copy(type = OperationType.INCOME) }
                }
            )
        }

        FinanceTextField(
            value = form.amount,
            onValueChange = { value ->
                viewModel.updateForm { it.copy(amount = value.filter { char ->
                    char.isDigit() || char == ',' || char == '.'
                }) }
            },
            label = "Сумма",
            placeholder = "0 ₽",
            isError = form.error != null,
            supportingText = form.error,
            leadingIcon = {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_badge_russian_ruble),
                    contentDescription = null
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
            Text("Категория", style = MaterialTheme.typography.titleMedium)
            FinanceDemoData.categories.forEach { category ->
                FinanceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.updateForm { it.copy(categoryId = category.id) }
                        }
                ) {
                    Row(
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
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (form.categoryId == category.id) {
                            Text("Выбрана", color = OnSurfaceVariant)
                        }
                    }
                }
            }
        }

        FinanceTextField(
            value = form.dateLabel,
            onValueChange = {},
            label = "Дата",
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val today = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val date = Calendar.getInstance().apply {
                                set(year, month, day)
                            }.time
                            val label = SimpleDateFormat(
                                "d MMMM yyyy",
                                Locale.forLanguageTag("ru-RU")
                            ).format(date)
                            viewModel.updateForm { it.copy(dateLabel = label) }
                        },
                        today.get(Calendar.YEAR),
                        today.get(Calendar.MONTH),
                        today.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
            trailingIcon = {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_calendar_days),
                    contentDescription = "Выбрать дату"
                )
            }
        )
        FinanceTextField(
            value = form.comment,
            onValueChange = { value ->
                viewModel.updateForm { it.copy(comment = value) }
            },
            label = "Комментарий (необязательно)",
            placeholder = "Например, обед с коллегами",
            singleLine = false,
            modifier = Modifier.fillMaxWidth()
        )
        FinanceButton(
            label = if (form.type == OperationType.EXPENSE) "Сохранить расход"
            else "Сохранить доход",
            onClick = {
                if (viewModel.saveOperation(operationId)) onSaved()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AddOperationScreenPreview() {
    FinanceTrackerTheme {
        AddOperationScreen(
            viewModel = FinanceViewModel(),
            operationId = null,
            onBack = {},
            onSaved = {}
        )
    }
}
