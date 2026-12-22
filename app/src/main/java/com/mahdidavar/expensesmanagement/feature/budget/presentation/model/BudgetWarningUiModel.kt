package com.mahdidavar.expensesmanagement.feature.budget.presentation.model

import com.mahdidavar.expensesmanagement.feature.budget.domain.model.BudgetWarningType

data class BudgetWarningUiModel(
    val title : String ,
    val message : String ,
    val type : BudgetWarningType
){
    companion object {
        val Empty = BudgetWarningUiModel (
            title = "" ,
            message = "" ,
            type = BudgetWarningType.NORMAL
        )
    }
}