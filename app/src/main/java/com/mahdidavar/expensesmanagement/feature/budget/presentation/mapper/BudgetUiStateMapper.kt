package com.mahdidavar.expensesmanagement.feature.budget.presentation.mapper

import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetAnalysisResult
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetProgressUiModel
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetWarningUiModel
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