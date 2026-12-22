package com.mahdidavar.expensesmanagement.widget.data

import androidx.datastore.preferences.core.Preferences
import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.data.local.database.entity.UserEntity
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetAnalysisResult
import com.mahdidavar.expensesmanagement.feature.budget.domain.model.BudgetWarningType
import com.mahdidavar.expensesmanagement.core.common.date.PersianDate
import com.mahdidavar.expensesmanagement.widget.domain.ExpenseWidgetState
import javax.inject.Inject

class ExpenseWidgetStateMapper @Inject constructor() {
    fun map(
        analysis: BudgetAnalysisResult,
        lastInvoice: InvoicesEntity? ,
        user : UserEntity? ,
        persianDate: PersianDate
    ): ExpenseWidgetState {
        return ExpenseWidgetState(
            username = user?.username ?: "",
            currentDate = "${persianDate.year}/${persianDate.month}/${persianDate.day}" ,
            weekDay = persianDate.strWeekDay ,
            totalBudget = analysis.progress.totalBudget,
            spentAmount = analysis.progress.spentAmount,
            remainingAmount = analysis.progress.remainingAmount,
            progress = analysis.progress.progress,
            lastInvoiceTitle = lastInvoice?.subCategory ?: "",
            lastInvoicePrice = lastInvoice?.price ?: 0L,
            lastInvoiceId = lastInvoice?.id ?: 0,
            warningType = analysis.warning.type
        )
    }

    fun map(
        preferences: Preferences
    ): ExpenseWidgetState {
        return ExpenseWidgetState(
            currentDate = preferences[ExpensesWidgetKeys.CURRENT_DATE] ?: "",
            weekDay = preferences[ExpensesWidgetKeys.CURRENT_WEEK_DAY] ?: "",
            username = preferences[ExpensesWidgetKeys.USERNAME] ?: "",
            totalBudget = preferences[ExpensesWidgetKeys.TOTAL_BUDGET] ?: 0L,
            spentAmount = preferences[ExpensesWidgetKeys.SPENT_AMOUNT] ?: 0L,
            remainingAmount = preferences[ExpensesWidgetKeys.REMAINING_AMOUNT] ?: 0L,
            progress = preferences[ExpensesWidgetKeys.PROGRESS] ?: 0f,
            lastInvoiceTitle = preferences[ExpensesWidgetKeys.LAST_TITLE] ?: "",
            lastInvoicePrice = preferences[ExpensesWidgetKeys.LAST_PRICE] ?: 0L,
            lastInvoiceId = preferences[ExpensesWidgetKeys.LAST_INVOICE_ID] ?: 0,
            warningType = preferences[ExpensesWidgetKeys.WARNING_TYPE]
                ?.let { BudgetWarningType.valueOf(it) }
                ?: BudgetWarningType.NORMAL
        )
    }
}
