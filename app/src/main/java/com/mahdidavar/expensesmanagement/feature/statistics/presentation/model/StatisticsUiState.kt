package com.mahdidavar.expensesmanagement.feature.statistics.presentation.model

import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses

data class StatisticsUiState(
    //نمودار روزانه
    val dailyExpenses: List<DailyReport> = emptyList(),
    //نمودار دسته بندی
    val categoryExpenses: List<CategoryExpenses> = emptyList(),
    //نمودار ماهانه
    val monthlyExpenses: List<MonthlyExpenses> = emptyList(),
    //آنالیزور
    val analysis: StatisticAnalysis? = null,
    //داشبورد
    val dashboard : DashboardUiModel? = null,
    //کارت ها
    val totalExpense: Long = 0,
    val averageExpense: Long = 0,
    val maxExpense: Long = 0,
    //تعداد فاکتور ها
    val invoiceCount: Int = 0,
    //وضعیت لودینگ
    val isLoading: Boolean = false,
    //پیام خطا
    val error: String? = null
)