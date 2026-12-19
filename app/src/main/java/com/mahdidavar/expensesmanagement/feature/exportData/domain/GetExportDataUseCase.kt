package com.mahdidavar.expensesmanagement.feature.exportData.domain

import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity
import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.feature.exportData.model.ExportFilter
import com.mahdidavar.expensesmanagement.feature.budget.domain.usecase.GetAllBudgetUseCase
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class ExportData(
    val invoices : List<InvoicesEntity> ,
    val budget : List<BudgetEntity>
)

class GetExportDataUseCase @Inject constructor(
    private val invoiceRepository: InvoiceRepository ,
    private val getAllBudgetUseCase : GetAllBudgetUseCase
){
    suspend operator fun invoke(
        filter : ExportFilter
    ): ExportData{

        // بررسی معتبر بودن فیلترها
        require(filter.isDateRangeValid()){
            "بازه تاریخ انتخاب‌شده معتبر نیست."
        }

        require(filter.hasSelectedData()){
            "حداقل یک نوع اطلاعات را انتخاب کنید."
        }

        // دریافت و فیلتر فاکتورها
        val invoices = if (filter.includeInvoice){
            invoiceRepository.getAllInvoices()
                .first()
                .filter { invoice->
                    val matchesStartDate = filter.startDate == null ||
                            invoice.date >= filter.startDate

                    val matchesEndDate = filter.endDate == null ||
                            invoice.date <= filter.endDate

                    val matchesCategory = filter.category == null ||
                            invoice.category == filter.category

                    matchesStartDate && matchesEndDate && matchesCategory
                }
        } else {
            emptyList()
        }

        // دریافت و فیلتر بودحه ها
        val budgets = if (filter.includeBudget){
            getAllBudgetUseCase().first().filter { budget->
                // تبدیل سال و ماه به کلید YYYYMM
                val budgetMonth = budget.year * 100 + budget.month

                // تاریخ روزانه به ماه و سال تبدیل می‌شود
                val startMonth = filter.startDate?.div(100)
                val endMonth = filter.endDate?.div(100)

                val matchesStartMonth =
                    startMonth == null ||
                            budgetMonth >= startMonth

                val matchesEndMonth =
                    endMonth == null ||
                            budgetMonth <= endMonth

                matchesStartMonth && matchesEndMonth
            }
        } else {
            emptyList()
        }

        return ExportData(
            invoices = invoices ,
            budget = budgets
        )
    }
}