package com.mahdidavar.expensesmanagement.feature.budget.presentation.model

import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity

data class BudgetUiState(
    val budget: BudgetEntity? = null,
    val progressUiModel: BudgetProgressUiModel = BudgetProgressUiModel.Empty,
    val warning: BudgetWarningUiModel = BudgetWarningUiModel.Empty,
    val isLoading: Boolean = false,
    val error: String? = null
)