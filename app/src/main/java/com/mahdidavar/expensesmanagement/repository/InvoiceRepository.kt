package com.mahdidavar.expensesmanagement.repository

import com.mahdidavar.expensesmanagement.data.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.presentation.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.presentation.model.DailyReport
import com.mahdidavar.expensesmanagement.presentation.model.MonthlyExpenses
import kotlinx.coroutines.flow.Flow

interface InvoiceRepository {

    fun currentDate(): String

    fun currentDateNum(): Int

    suspend fun addInvoice(
        price: Long,
        category: String,
        subCategory: String,
        desc: String?,
        time: String?,
        dateFa: String?,
        dateNum: Int?,
    ): Boolean

    fun getAllInvoices(): Flow<List<InvoicesEntity>>

    fun getInvoiceOfMonth(
        year: Int,
        month: Int
    ): Flow<List<InvoicesEntity>>

    fun getInvoiceCount(): Flow<Int>

    fun getInvoiceCountByRange(startDate: Int, endDate: Int): Flow<Int>

    fun getDailyExpenses(): Flow<List<DailyReport>>

    fun getCategoryExpenses(): Flow<List<CategoryExpenses>>

    fun getCategoryExpensesByRange(startDate: Int, endDate: Int): Flow<List<CategoryExpenses>>

    fun getMonthlyExpensesByRange(startDate: Int, endDate: Int): Flow<List<MonthlyExpenses>>

    fun getDailyExpensesByDate(startDate: Int, endDate: Int): Flow<List<DailyReport>>

    suspend fun updateInvoice(
        invoice: InvoicesEntity
    ): Boolean

    suspend fun getInvoiceById(
        id: Int
    ): InvoicesEntity?

    fun getInvoicesByRange(
        start: Int,
        end: Int
    ): Flow<List<InvoicesEntity>>

    suspend fun deleteInvoice(
        invoice: InvoicesEntity
    ): Boolean

    suspend fun clearInvoices(): Boolean
}
