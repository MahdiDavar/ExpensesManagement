package com.mahdidavar.expensesmanagement.presentation.budget.model

import javax.inject.Inject

class BudgetUiStateMapper @Inject constructor() {
  fun toProgressUi(
      analysis: BudgetAnalysisResult
  ): BudgetProgressUiModel {
      return analysis.progress
  }

    fun toWarningUi(
        analysis: BudgetAnalysisResult
    ): BudgetWarningUiModel {
        return analysis.warning
    }
}