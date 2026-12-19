package com.mahdidavar.expensesmanagement.feature.exportData.model

enum class ExportFormat{
    EXCEL ,
    PDF
}

data class ExportFilter(
    val startDate : Int? = null ,
    val endDate : Int? = null ,
    val category : String? =null ,
    val includeInvoice : Boolean = true ,
    val includeBudget : Boolean = true
){
    // بررسی اعتبار بازه زمانی
    fun isDateRangeValid(): Boolean{
        return startDate == null ||
                endDate == null ||
                 startDate<=endDate
    }

    // حداقل یکی از منابع اطلاعاتی باید انتخاب شده باشد
    fun hasSelectedData(): Boolean{
        return includeInvoice || includeBudget
    }
}