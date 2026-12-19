package com.mahdidavar.expensesmanagement.feature.budget.domain.usecase

import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity
import com.mahdidavar.expensesmanagement.domain.repository.BudgetRepository
import javax.inject.Inject

class DeleteBudgetUseCase @Inject constructor(
    private val repository: BudgetRepository
) {
    suspend operator fun invoke(budget: BudgetEntity) {
        repository.deleteBudget(budget)
    }
}