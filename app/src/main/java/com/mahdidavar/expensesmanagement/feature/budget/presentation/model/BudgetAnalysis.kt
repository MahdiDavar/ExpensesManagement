package com.mahdidavar.expensesmanagement.feature.budget.presentation.model

import com.mahdidavar.expensesmanagement.feature.budget.domain.model.BudgetWarningType

data class BudgetAnalysis (
    val totalBudget: Long,
    val spentAmount: Long,
    val remainingAmount: Long,
    val progress: Float ,
    val status : BudgetWarningType
)