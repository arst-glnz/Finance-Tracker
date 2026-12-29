package com.example.financetracker

import com.example.financetracker.data.demo.OperationType
import com.example.financetracker.ui.main.FinanceViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceViewModelTest {
    @Test
    fun savingValidOperationUpdatesDemoOperationList() {
        val viewModel = FinanceViewModel()
        val initialCount = viewModel.state.value.operations.size
        viewModel.updateForm {
            it.copy(
                type = OperationType.EXPENSE,
                amount = "320",
                categoryId = "cafes",
                comment = "Кофе"
            )
        }

        assertTrue(viewModel.saveOperation())
        assertEquals(initialCount + 1, viewModel.state.value.operations.size)
        assertEquals("Кофе", viewModel.state.value.operations.first().title)
    }

    @Test
    fun invalidAmountDoesNotCreateOperation() {
        val viewModel = FinanceViewModel()
        val initialCount = viewModel.state.value.operations.size

        assertFalse(viewModel.saveOperation())
        assertEquals(initialCount, viewModel.state.value.operations.size)
        assertEquals("Введите сумму больше нуля", viewModel.state.value.form.error)
    }

    @Test
    fun filtersCanFindOperationsByTypeAndCategory() {
        val viewModel = FinanceViewModel()
        viewModel.setOperationFilters(
            com.example.financetracker.ui.main.OperationFilters(
                type = "Доходы",
                categoryId = null
            )
        )

        assertTrue(viewModel.visibleOperations().isNotEmpty())
        assertTrue(
            viewModel.visibleOperations().all {
                it.type == OperationType.INCOME
            }
        )
    }
}
