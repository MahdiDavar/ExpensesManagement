package com.mahdidavar.expensesmanagement.feature.statistics.presentation.model

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport

data class StatisticAnalysis(
    val totalExpenses : Long,
    val averageExpenses : Long,
    val maxExpenseDay : DailyReport?,
    val topCategory : CategoryExpenses?,
    val invoiceCount : Int,
    val insights : List<StatisticsInsight>
)
