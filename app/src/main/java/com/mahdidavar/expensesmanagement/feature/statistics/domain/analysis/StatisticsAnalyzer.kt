package com.mahdidavar.expensesmanagement.feature.statistics.domain.analysis

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses
import com.mahdidavar.expensesmanagement.feature.statistics.domain.rule.AverageExpensesRule
import com.mahdidavar.expensesmanagement.feature.statistics.domain.rule.HighestExpensesRule
import com.mahdidavar.expensesmanagement.feature.statistics.domain.rule.TopCategoryRule
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticAnalysis
import javax.inject.Inject

class StatisticsAnalyzer @Inject constructor() {
    private val rules = listOf(
        TopCategoryRule(),
        HighestExpensesRule(),
        AverageExpensesRule()
    )

    fun analyze(
        dailyExpenses: List<DailyReport>,
        categoryExpenses: List<CategoryExpenses>,
        monthlyExpenses: List<MonthlyExpenses>
    ): StatisticAnalysis {

        val insight = rules.mapNotNull {
            it.generate(
                dailyExpenses,
                categoryExpenses,
                monthlyExpenses
            )
        }

        val totalExpenses =
            dailyExpenses.sumOf { it.total }

        val averageExpenses =
            if (dailyExpenses.isEmpty())
                0
            else
                totalExpenses / dailyExpenses.size

        val maxExpensesDay =
            dailyExpenses.maxByOrNull { it.total }

        val topCategory =
            categoryExpenses.maxByOrNull { it.total }

        val invoiceCount =
            dailyExpenses.size

        return StatisticAnalysis(
            totalExpenses = totalExpenses,
            averageExpenses = averageExpenses,
            maxExpenseDay = maxExpensesDay,
            topCategory = topCategory,
            invoiceCount = invoiceCount,
            insights = insight
        )
    }

}