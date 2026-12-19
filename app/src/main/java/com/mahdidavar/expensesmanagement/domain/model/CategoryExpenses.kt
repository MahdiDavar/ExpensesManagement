package com.mahdidavar.expensesmanagement.domain.model

import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.ExpensesCategory

data class CategoryExpenses(
    val category : ExpensesCategory,
    val total : Long,
    val count : Int
)


data class CategoryExpensesDB(
    val category: String ,
    val total: Long ,
    val count : Int
)