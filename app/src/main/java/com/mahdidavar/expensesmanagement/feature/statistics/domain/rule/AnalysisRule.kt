package com.mahdidavar.expensesmanagement.feature.statistics.domain.rule

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticsInsight

interface AnalysisRule {
    fun generate(
        dailyExpenses: List<DailyReport>,
        categoryExpenses: List<CategoryExpenses>,
        monthlyExpenses: List<MonthlyExpenses>
    ): StatisticsInsight?
}