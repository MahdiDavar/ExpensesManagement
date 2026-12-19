package com.mahdidavar.expensesmanagement.feature.statistics.presentation.model

    data class DashboardUiModel(
        val totalExpenses : String = "0",
        val averageExpense : String = "0",
        val invoiceCount : String = "0",
        val topCategory : String? = null
    )
