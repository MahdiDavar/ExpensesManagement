package com.mahdidavar.expensesmanagement.feature.invoice.domain.usecase

import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import javax.inject.Inject

class SaveInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository
) {
    suspend operator fun invoke(
        invoices: InvoicesEntity
    ): Boolean {
        return repository.addInvoice(
            price = invoices.price,
            category = invoices.category,
            subCategory = invoices.subCategory,
            desc = invoices.des,
            time = invoices.time,
            dateFa = invoices.persianDate,
            dateNum = invoices.date
        )
    }
}