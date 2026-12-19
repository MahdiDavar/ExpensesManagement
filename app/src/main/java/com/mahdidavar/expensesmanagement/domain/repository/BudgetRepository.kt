package com.mahdidavar.expensesmanagement.domain.repository

import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    suspend fun saveBudget(
        budget: BudgetEntity
    )

    fun getBudget(
        year: Int,
        month: Int
    ): Flow<BudgetEntity?>

    fun getAllBudgets(): Flow<List<BudgetEntity>>

    suspend fun deleteBudget(budget: BudgetEntity)
}