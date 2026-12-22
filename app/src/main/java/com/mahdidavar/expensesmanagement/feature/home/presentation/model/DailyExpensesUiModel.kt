package com.mahdidavar.expensesmanagement.feature.home.presentation.model

data class DailyExpensesUiModel(
    val date: String,
    val dayName: String,
    val amount: Long
)