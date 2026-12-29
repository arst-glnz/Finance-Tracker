package com.example.financetracker.data.repository

import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.data.demo.FinanceGoal
import com.example.financetracker.data.demo.FinanceOperation

interface FinanceRepository {
    fun getOperations(): List<FinanceOperation>
    fun saveOperation(operation: FinanceOperation)
    fun deleteOperation(operationId: String)
    fun getGoals(): List<FinanceGoal>
    fun addGoal(goal: FinanceGoal)
}

class InMemoryFinanceRepository : FinanceRepository {
    private val operations = FinanceDemoData.operations.toMutableList()
    private val goals = FinanceDemoData.goals.toMutableList()

    override fun getOperations(): List<FinanceOperation> = operations.toList()

    override fun saveOperation(operation: FinanceOperation) {
        val index = operations.indexOfFirst { it.id == operation.id }
        if (index < 0) {
            operations.add(0, operation)
        } else {
            operations[index] = operation
        }
    }

    override fun deleteOperation(operationId: String) {
        operations.removeAll { it.id == operationId }
    }

    override fun getGoals(): List<FinanceGoal> = goals.toList()

    override fun addGoal(goal: FinanceGoal) {
        goals.add(goal)
    }
}
