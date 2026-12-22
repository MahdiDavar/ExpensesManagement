package com.mahdidavar.expensesmanagement.feature.invoice.presentation.model

import androidx.annotation.StringRes
import com.mahdidavar.expensesmanagement.R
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
    @param:StringRes val title: Int
) {
    ALL(title = R.string.all_category_title),
    TODAY(title = R.string.today_category_title),
    THIS_WEEK (title = R.string.this_week_category_title) ,
    THIS_MONTH(title = R.string.this_month_category_title)
}

enum class InvoiceSortOption(
    @param:StringRes val title: Int
) {
    NEWEST_FIRST(title = R.string.newest_first_title),
    OLDEST_FIRST(title = R.string.oldest_first_title),
    HIGHEST_AMOUNT(title = R.string.highest_amount_title),
    LOWEST_AMOUNT(title = R.string.lowest_amount_title)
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
    val invoices : List<InvoicesEntity> = emptyList(),

    // بازه زمانی دلخواه
    val customDateRange: String? = null,

    // وضعیت بارگذاری
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // مدیریت حذف
    val selectedForDelete : InvoicesEntity? = null,
    val showDelete : Boolean = false,


    // مدیریت جزئیات
    val selectedForDetail: InvoicesEntity? = null,
    val showDetail: Boolean= false,

    val startDate: String = "",
    val endDate: String = "",

    val selectedSort: InvoiceSortOption = InvoiceSortOption.NEWEST_FIRST
)