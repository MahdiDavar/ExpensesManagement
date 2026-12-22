package com.mahdidavar.expensesmanagement.feature.budget.domain.provider

import com.mahdidavar.expensesmanagement.feature.budget.domain.model.BudgetPeriod

interface BudgetPeriodProvider {
    fun current(): BudgetPeriod
}