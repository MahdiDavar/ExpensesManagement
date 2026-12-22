package com.mahdidavar.expensesmanagement.feature.budget.domain.provider

import com.mahdidavar.expensesmanagement.feature.budget.domain.model.BudgetPeriod
import com.mahdidavar.expensesmanagement.core.common.date.PersianDate
import javax.inject.Inject

class PersianBudgetPeriodProvider @Inject constructor(
    private val persianDate: PersianDate
) : BudgetPeriodProvider{
    override fun current() =
        BudgetPeriod(
            persianDate.year,
            persianDate.month
        )

}