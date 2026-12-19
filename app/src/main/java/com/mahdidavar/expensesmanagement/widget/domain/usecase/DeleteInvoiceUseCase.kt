package com.mahdidavar.expensesmanagement.widget.domain.usecase

import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import javax.inject.Inject

class DeleteInvoiceUseCase @Inject constructor(
    private val repository: InvoiceRepository
) {
    suspend operator fun invoke(invoices: InvoicesEntity) {
        repository.deleteInvoice(invoices)
    }
}