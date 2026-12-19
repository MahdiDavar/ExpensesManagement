package com.mahdidavar.expensesmanagement.feature.statistics.domain.rule

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticsInsight

class HighestExpensesRule : AnalysisRule {
    override fun generate(
        dailyExpenses: List<DailyReport>,
        categoryExpenses: List<CategoryExpenses>,
        monthlyExpenses: List<MonthlyExpenses>
    ): StatisticsInsight? {
        val maxDay =
            dailyExpenses.maxByOrNull { it.total } ?: return null
        return StatisticsInsight(
            icon ="\uD83D\uDCC5" ,
            title = "پر هزینه ترین روز" ,
            description = maxDay.date
        )
    }
}