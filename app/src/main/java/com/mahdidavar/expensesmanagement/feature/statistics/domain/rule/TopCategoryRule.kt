package com.mahdidavar.expensesmanagement.feature.statistics.domain.rule

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticsInsight

class TopCategoryRule : AnalysisRule {
    override fun generate(
        dailyExpenses: List<DailyReport>,
        categoryExpenses: List<CategoryExpenses>,
        monthlyExpenses: List<MonthlyExpenses>
    ): StatisticsInsight? {
       val top = categoryExpenses.maxByOrNull { it.total } ?: return  null
        return StatisticsInsight(
            icon = "\uD83C\uDFC6" ,
            title = "بیشترین هزینه" ,
            description = " بیشترین هزینه شما مربوط به ${top.category.title} است "
        )
    }
}