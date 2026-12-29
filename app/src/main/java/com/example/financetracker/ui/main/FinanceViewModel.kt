package com.example.financetracker.ui.main

import androidx.lifecycle.ViewModel
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.data.demo.FinanceGoal
import com.example.financetracker.data.demo.FinanceOperation
import com.example.financetracker.data.demo.OperationType
import com.example.financetracker.data.repository.FinanceRepository
import com.example.financetracker.data.repository.InMemoryFinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal

data class OperationFilters(
    val period: String = "Месяц",
    val type: String = "Все",
    val categoryId: String? = null
)

data class OperationFormState(
    val type: OperationType = OperationType.EXPENSE,
    val amount: String = "",
    val categoryId: String = FinanceDemoData.categories.first().id,
    val dateLabel: String = "Сегодня, 29 декабря",
    val comment: String = "",
    val error: String? = null
)

data class FinanceUiState(
    val operations: List<FinanceOperation> = FinanceDemoData.operations,
    val goals: List<FinanceGoal> = FinanceDemoData.goals,
    val searchQuery: String = "",
    val operationFilters: OperationFilters = OperationFilters(),
    val form: OperationFormState = OperationFormState(),
    val selectedAnalyticsPeriod: String = "Месяц",
    val selectedCurrencyCode: String = "RUB",
    val isEditingOperation: Boolean = false
)

class FinanceViewModel(
    private val repository: FinanceRepository = InMemoryFinanceRepository()
) : ViewModel() {
    private val mutableState = MutableStateFlow(
        FinanceUiState(
            operations = repository.getOperations(),
            goals = repository.getGoals()
        )
    )
    val state: StateFlow<FinanceUiState> = mutableState.asStateFlow()

    fun setSearchQuery(query: String) {
        mutableState.value = mutableState.value.copy(searchQuery = query)
    }

    fun setOperationFilters(filters: OperationFilters) {
        mutableState.value = mutableState.value.copy(operationFilters = filters)
    }

    fun setAnalyticsPeriod(period: String) {
        mutableState.value = mutableState.value.copy(selectedAnalyticsPeriod = period)
    }

    fun selectCurrency(currencyCode: String) {
        mutableState.value = mutableState.value.copy(selectedCurrencyCode = currencyCode)
    }

    fun visibleOperations(): List<FinanceOperation> {
        val current = mutableState.value
        val query = current.searchQuery.trim()
        val filters = current.operationFilters
        return current.operations.filter { operation ->
            val matchesQuery = query.isBlank() ||
                operation.title.contains(query, ignoreCase = true) ||
                operation.categoryName.contains(query, ignoreCase = true)
            val matchesType = when (filters.type) {
                "Расходы" -> operation.type == OperationType.EXPENSE
                "Доходы" -> operation.type == OperationType.INCOME
                else -> true
            }
            val matchesCategory = filters.categoryId == null ||
                operation.categoryId == filters.categoryId
            val matchesPeriod = when (filters.period) {
                "Неделя" -> operation.dateLabel.contains("17 декабря") ||
                    operation.dateLabel.contains("16 декабря") ||
                    operation.dateLabel.contains("15 декабря") ||
                    operation.dateLabel.contains("12 декабря")
                else -> true
            }
            matchesQuery && matchesType && matchesCategory && matchesPeriod
        }
    }

    fun operationById(operationId: String?): FinanceOperation? =
        mutableState.value.operations.firstOrNull { it.id == operationId }

    fun beginNewOperation(type: OperationType = OperationType.EXPENSE) {
        mutableState.value = mutableState.value.copy(
            form = OperationFormState(type = type),
            isEditingOperation = false
        )
    }

    fun beginEditingOperation(operation: FinanceOperation) {
        mutableState.value = mutableState.value.copy(
            form = OperationFormState(
                type = operation.type,
                amount = operation.amount.toPlainString(),
                categoryId = FinanceDemoData.categories
                    .firstOrNull { it.id == operation.categoryId }
                    ?.id ?: FinanceDemoData.categories.first().id,
                dateLabel = operation.dateLabel,
                comment = operation.comment
            ),
            isEditingOperation = true
        )
    }

    fun updateForm(transform: (OperationFormState) -> OperationFormState) {
        val current = mutableState.value
        mutableState.value = current.copy(
            form = transform(current.form).copy(error = null)
        )
    }

    fun saveOperation(editingId: String? = null): Boolean {
        val current = mutableState.value
        val form = current.form
        val amount = form.amount.replace(',', '.').toBigDecimalOrNull()
        if (amount == null || amount <= BigDecimal.ZERO) {
            mutableState.value = current.copy(
                form = form.copy(error = "Введите сумму больше нуля")
            )
            return false
        }
        val category = FinanceDemoData.categories.firstOrNull { it.id == form.categoryId }
            ?: FinanceDemoData.categories.first()
        val existing = editingId?.let { id ->
            current.operations.firstOrNull { it.id == id }
        }
        val operation = FinanceOperation(
            id = existing?.id ?: "demo-${System.currentTimeMillis()}",
            title = form.comment.ifBlank { category.name },
            categoryId = category.id,
            categoryName = category.name,
            amount = amount,
            type = form.type,
            dateLabel = form.dateLabel,
            comment = form.comment
        )
        repository.saveOperation(operation)
        mutableState.value = current.copy(operations = repository.getOperations())
        return true
    }

    fun deleteOperation(operationId: String) {
        repository.deleteOperation(operationId)
        mutableState.value = mutableState.value.copy(
            operations = repository.getOperations()
        )
    }

    fun addGoal(name: String, targetAmount: String): Boolean {
        val amount = targetAmount.replace(',', '.').toBigDecimalOrNull()
        if (name.isBlank() || amount == null || amount <= BigDecimal.ZERO) return false
        val goal = FinanceGoal(
            id = "goal-${System.currentTimeMillis()}",
            name = name.trim(),
            targetAmount = amount,
            savedAmount = BigDecimal.ZERO,
            targetDate = "дата не выбрана",
            monthlyContribution = BigDecimal.ZERO
        )
        repository.addGoal(goal)
        mutableState.value = mutableState.value.copy(goals = repository.getGoals())
        return true
    }
}
