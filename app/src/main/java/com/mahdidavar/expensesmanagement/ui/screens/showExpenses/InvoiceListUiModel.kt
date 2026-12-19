package com.mahdidavar.expensesmanagement.ui.screens.showExpenses

import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity

data class InvoiceListItemUiModel(
    val id: Int,
    val title: String,
    val category: String,
    val amount: Long,
    val timeLabel: String
)

data class InvoiceDayGroupUiModel(
    val dateKey: String,
    val dateLabel: String,
    val totalAmount: Long,
    val invoices: List<InvoiceListItemUiModel>
)

enum class InvoicePeriodFilter(
    val title: String
) {
    ALL("همه"),
    TODAY("امروز"),
    THIS_WEEK ("این هفته") ,
    THIS_MONTH("این ماه")
}

enum class InvoiceSortOption(
    val title: String
) {
    NEWEST_FIRST("جدیدترین"),
    OLDEST_FIRST("قدیمی ترین"),
    HIGHEST_AMOUNT("بیشترین مبلغ"),
    LOWEST_AMOUNT("کمترین مبلغ")
}

data class InvoiceListUiState(
    // اطلاعات خلاصه صفحه
    val monthTitle: String = "",
    val monthlyTotal: Long = 0L,
    val invoiceCount: Int = 0,

    // فیلترها
    val searchQuery: String = "",
    val selectedPeriod: InvoicePeriodFilter =
        InvoicePeriodFilter.THIS_MONTH,
    val availableCategories: List<String> = emptyList(),
    val selectedCategory: String? = null,

    // فهرست هزینه‌ها
    val dailyGroup: List<InvoiceDayGroupUiModel> = emptyList(),

    // تمام فاکتورهای دریافت‌شده از Room
    val invoices : List<InvoicesEntity> = emptyList() ,

    // بازه زمانی دلخواه
    val customDateRange: String? = null,

    // وضعیت بارگذاری
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // مدیریت حذف
    val selectedForDelete : InvoicesEntity? = null ,
    val showDelete : Boolean = false ,


    // مدیریت جزئیات
    val selectedForDetail: InvoicesEntity? = null,
    val showDetail: Boolean= false ,

    val startDate: String = "",
    val endDate: String = "",

    val selectedSort: InvoiceSortOption = InvoiceSortOption.NEWEST_FIRST
)