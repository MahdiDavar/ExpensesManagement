package com.mahdidavar.expensesmanagement.feature.statistics.domain.rule

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticsInsight
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter

class AverageExpensesRule : AnalysisRule {
    override fun generate(
        dailyExpenses: List<DailyReport>,
        categoryExpenses: List<CategoryExpenses>,
        monthlyExpenses: List<MonthlyExpenses>
    ): StatisticsInsight? {
        if (dailyExpenses.isEmpty())
            return null

        val average = dailyExpenses.sumOf { it.total } / dailyExpenses.size

        return StatisticsInsight(
            icon = "\uD83D\uDCCA" ,
            title = "میانگین هزینه ها" ,
            description = NumberFormatter.formatPrice(average)
        )
    }
}