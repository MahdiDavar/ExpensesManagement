package com.mahdidavar.expensesmanagement.feature.budget.presentation.model

data class BudgetAnalysisResult(
    val progress : BudgetProgressUiModel ,
    val warning : BudgetWarningUiModel
)
