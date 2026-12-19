package com.mahdidavar.expensesmanagement.feature.budget.domain.usecase

import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity
import com.mahdidavar.expensesmanagement.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBudgetUseCase @Inject constructor(
    private val repository: BudgetRepository
) {
    operator fun invoke(year: Int, month: Int): Flow<BudgetEntity?> {
        return repository.getBudget(year, month)
    }
}