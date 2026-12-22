package com.mahdidavar.expensesmanagement.data.repository

import android.util.Log
import com.mahdidavar.expensesmanagement.data.local.database.dao.InvoiceDao
import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import com.mahdidavar.expensesmanagement.domain.model.CategoryExpenses
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.ExpensesCategory
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses
import com.mahdidavar.expensesmanagement.core.common.date.PersianDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InvoicesRepositoryImpl @Inject constructor(
    private val invoiceDao: InvoiceDao,
    private val date: PersianDate
) : InvoiceRepository {
    private fun getHour(): String =
        "${date.hour.toString().padStart(2, '0')}:" +
                date.min.toString().padStart(2, '0')

    override fun currentDate() =
        "${date.year}/${date.month}/${date.day}"

    override fun currentDateNum(): Int {
        return date.year * 10000 +
                date.month * 100 +
                date.day
    }


    override fun getAllInvoices() =
        invoiceDao.getAllInvoices()

    override suspend fun getInvoiceById(id: Int): InvoicesEntity? {
        return invoiceDao.getInvoiceById(id)
    }

    override suspend fun addInvoice(
        price: Long,
        category: String,
        subCategory: String,
        desc: String?,
        time: String?,
        dateFa: String?,
        dateNum: Int?
    ): Boolean {
        return executeInvoiceOperation("add invoice") {
            val enterInvoice = InvoicesEntity(
                price = price,
                category = category,
                subCategory = subCategory,
                des = desc,
                time = time
                    ?.takeIf { it.isNotBlank() }
                    ?: getHour(),
                persianDate = dateFa
                    ?.takeIf { it.isNotBlank() }
                    ?: currentDate(),
                date = dateNum ?: currentDateNum()
            )
            Log.d(
                "INVOICE_DEBUG",
                "dateNum=$dateNum, currentDateNum=${currentDateNum()}, dateFa=$dateFa"
            )
            val result = invoiceDao.insertInvoice(enterInvoice)
            Log.d(
                "INVOICE_DEBUG",
                "invoiceDate=${enterInvoice.date}, persianDate=${enterInvoice.persianDate}"
            )
            result > 0
        }
    }

    override suspend fun clearInvoices(): Boolean =
        executeInvoiceOperation("Clear Invoices") {
            invoiceDao.clearData()
            true
        }

    override suspend fun updateInvoice(invoice: InvoicesEntity): Boolean {
        return executeInvoiceOperation("update invoice") {
            val result = invoiceDao.updateInvoice(invoice)
            result > 0
        }
    }

    override suspend fun deleteInvoice(invoice: InvoicesEntity): Boolean =
        executeInvoiceOperation("delete invoice") {
            invoiceDao.deleteInvoice(invoice)
            true
        }

    override fun getInvoicesByRange(start: Int, end: Int): Flow<List<InvoicesEntity>> =
        invoiceDao.getInvoicesByDateRange(start = start, end = end)

    override fun getDailyExpenses(): Flow<List<DailyReport>> =
        invoiceDao.getDailyExpenses()

    override fun getCategoryExpenses(): Flow<List<CategoryExpenses>> {
        return invoiceDao
            .getCategoryExpenses()
            .map { list ->
                list.map {
                    CategoryExpenses(
                        category = ExpensesCategory.fromTitle(it.category),
                        total = it.total,
                        count = it.count
                    )
                }
            }
    }

    override fun getCategoryExpensesByRange(
        startDate: Int,
        endDate: Int
    ): Flow<List<CategoryExpenses>> {
        return invoiceDao
            .getCategoryExpensesByRange(startDate, endDate)
            .map { list ->
                list.map {
                    CategoryExpenses(
                        category = ExpensesCategory.fromTitle(it.category),
                        total = it.total,
                        count = it.count
                    )
                }
            }
    }

    override fun getMonthlyExpensesByRange(
        startDate: Int,
        endDate: Int
    ): Flow<List<MonthlyExpenses>> {
        return invoiceDao.getMonthlyExpensesByRange(
            startDate,
            endDate
        )
    }

    override fun getInvoiceOfMonth(
        year: Int,
        month: Int
    ): Flow<List<InvoicesEntity>> {
        return invoiceDao.getInvoiceOfMonth(
            year,
            month
        )
    }

    override fun getInvoiceCount() =
        invoiceDao.getInvoiceCount()

    override fun getInvoiceCountByRange(
        startDate: Int,
        endDate: Int
    ): Flow<Int> {
        return invoiceDao.getInvoiceCountByRange(
            startDate,
            endDate
        )
    }

    override fun getDailyExpensesByDate(startDate: Int, endDate: Int): Flow<List<DailyReport>> {
        return invoiceDao.getDailyExpensesByRange(
            startDate = startDate,
            endDate = endDate
        )
    }

    private suspend fun executeInvoiceOperation(
        operation: String,
        action: suspend () -> Boolean
    ): Boolean {
        return try {
            action()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "INVOICE_ERROR",
                "Failed to $operation",
                e
            )
            false
        }
    }

}