package com.mahdidavar.expensesmanagement.domain.model

data class MonthlyExpenses(
    val year: Int,
    val month: Int,
    val total: Long ,
   val count: Int
)