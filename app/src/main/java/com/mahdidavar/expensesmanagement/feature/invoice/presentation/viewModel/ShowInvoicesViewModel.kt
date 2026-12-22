package com.mahdidavar.expensesmanagement.feature.invoice.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.domain.model.CategoryList
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceDayGroupUiModel
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceListItemUiModel
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceListUiState
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoicePeriodFilter
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceSortOption
import com.mahdidavar.expensesmanagement.core.common.date.PersianWeekUtils
import com.mahdidavar.expensesmanagement.widget.domain.usecase.DeleteInvoiceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ShowInvoicesViewModel @Inject constructor(
    private val repository: InvoiceRepository,
    private val deleteInvoiceUseCase: DeleteInvoiceUseCase
) : ViewModel() {

    private val _invoiceListUiState =
        MutableStateFlow(
            InvoiceListUiState(
                isLoading = true,
                availableCategories = CategoryList.categoryItems.map { it.name }
            )
        )
    val invoiceListUiState = _invoiceListUiState.asStateFlow()

    private var sourceInvoices: List<InvoicesEntity> = emptyList()

    private var customStartDate: Int? = null
    private var customEndDate: Int? = null

    private var invoiceObserverJob: Job? = null

    init {
        invoicesObserver()
    }

    private fun invoicesObserver() {
        invoiceObserverJob?.cancel()

        invoiceObserverJob = viewModelScope.launch {
            repository.getAllInvoices()
                .catch {
                    _invoiceListUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "دریافت اطلاعات هزینه‌ها با خطا مواجه شد."
                        )
                    }
                }
                .collect { list ->
                    sourceInvoices = list
                    refreshInvoiceListUiState()
                }
        }
    }

    fun onInvoiceSearchChange(query: String) {
        _invoiceListUiState.update {
            it.copy(searchQuery = query)
        }
        refreshInvoiceListUiState()
    }

    fun onInvoicePeriodSelected(
        period: InvoicePeriodFilter
    ) {
        customStartDate = null
        customEndDate = null

        _invoiceListUiState.update {
            it.copy(
                selectedPeriod = period,
                customDateRange = null
            )
        }
        refreshInvoiceListUiState()
    }

    fun onInvoiceCategorySelected(category: String?) {
        _invoiceListUiState.update {
            it.copy(
                selectedCategory = category
            )
        }
        refreshInvoiceListUiState()
    }

    fun onInvoiceDateRangeSelected(
        startDate: Int,
        endDate: Int
    ) {
        customStartDate = minOf(startDate, endDate)
        customEndDate = maxOf(startDate, endDate)

        val startLabel =
            formatInvoiceDateLabel(customStartDate!!)
        val endLabel =
            formatInvoiceDateLabel(customEndDate!!)

        _invoiceListUiState.update {
            it.copy(
                selectedPeriod = InvoicePeriodFilter.ALL,
                customDateRange =
                    "$startLabel - $endLabel"
            )
        }
        refreshInvoiceListUiState()
    }

    fun deleteRequest(invoice: InvoicesEntity) {
        _invoiceListUiState.update {
            it.copy(
                selectedForDelete = invoice,
                showDelete = true
            )
        }
    }

    fun deleteConfirmed() {
        val invoice = _invoiceListUiState.value.selectedForDelete ?: return

        viewModelScope.launch {
            try {
                deleteInvoiceUseCase(invoice)

                _invoiceListUiState.update {
                    it.copy(
                        selectedForDelete = null,
                        showDelete = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _invoiceListUiState.update {
                    it.copy(
                        errorMessage = "حذف فاکتور با خطا مواجه شد."
                    )
                }
            }
        }
    }

    fun dismissDeleteDialog() {
        _invoiceListUiState.update {
            it.copy(
                selectedForDelete = null,
                showDelete = false
            )
        }
    }

    fun detailRequest(invoice: InvoicesEntity) {
        _invoiceListUiState.update {
            it.copy(
                selectedForDetail = invoice,
                showDetail = true
            )
        }
    }

    fun dismissDetailButton() {
        _invoiceListUiState.update {
            it.copy(
                selectedForDetail = null,
                showDetail = false
            )
        }
    }

    fun openInvoiceFromWidget(invoiceId: Int) {
        if (invoiceId <= 0) return

        val invoice = sourceInvoices
            .find { it.id == invoiceId }

        invoice?.let {
            detailRequest(it)
        }
    }

    private fun refreshInvoiceListUiState() {
        val state = _invoiceListUiState.value

        val currentDate = repository.currentDateNum()

        var filteredInvoices = sourceInvoices

        val startDate = customStartDate
        val endDate = customEndDate

        if (
            startDate != null && endDate != null
        ) {
            filteredInvoices = filteredInvoices.filter {
                it.date in startDate..endDate
            }
        } else {
            filteredInvoices = when (state.selectedPeriod) {
                InvoicePeriodFilter.ALL -> {
                    filteredInvoices
                }

                InvoicePeriodFilter.TODAY -> {
                    filteredInvoices.filter {
                        it.date == currentDate
                    }
                }

                InvoicePeriodFilter.THIS_WEEK -> {
                    val weekRange =
                        PersianWeekUtils.currentWeekRange(currentDate)
                    filteredInvoices.filter {
                        it.date in
                                weekRange.startDateNum..weekRange.endDateNum
                    }
                }

                InvoicePeriodFilter.THIS_MONTH -> {
                    filteredInvoices.filter {
                        it.date / 100 == currentDate / 100
                    }
                }
            }
        }

        val query = normalizeInvoiceSearchText(
            state.searchQuery
        )
        if (query.isNotBlank()) {
            val queryDigits = query.filter {
                it in '0'..'9'
            }

            filteredInvoices = filteredInvoices.filter { invoice ->

                val searchableField = listOf(
                    invoice.category,
                    invoice.subCategory,
                    invoice.des.orEmpty(),
                    invoice.persianDate,
                    invoice.time
                )

                val textMatches = searchableField.any { field ->
                    normalizeInvoiceSearchText(field).contains(query)
                }

                val amountMatches =
                    queryDigits.isNotEmpty() && invoice.price.toString().contains(queryDigits)

                textMatches || amountMatches

                /*    it.category.contains(query, ignoreCase = true) ||
                            it.subCategory.contains(query, ignoreCase = true) ||
                            it.des.orEmpty().contains(query, ignoreCase = true) ||
                            it.price.toString().contains(query)*/
            }

        }

        state.selectedCategory?.let { category ->
            filteredInvoices = filteredInvoices.filter {
                it.category == category
            }
        }

        val sortedInvoices = when (state.selectedSort) {
            InvoiceSortOption.NEWEST_FIRST -> {
                filteredInvoices.sortedWith(
                    compareByDescending<InvoicesEntity> { it.date }
                        .thenByDescending { it.time }
                )
            }

            InvoiceSortOption.OLDEST_FIRST -> {
                filteredInvoices.sortedWith(
                    compareBy<InvoicesEntity> { it.date }
                        .thenBy { it.time }
                )
            }

            InvoiceSortOption.HIGHEST_AMOUNT -> {
                filteredInvoices.sortedWith(
                    compareByDescending<InvoicesEntity> { it.date }
                        .thenByDescending { it.price }
                        .thenByDescending { it.time }
                )
            }

            InvoiceSortOption.LOWEST_AMOUNT -> {
                filteredInvoices.sortedWith(
                    compareByDescending<InvoicesEntity> { it.date }
                        .thenBy { it.price }
                        .thenByDescending { it.time }
                )
            }
        }

        val dailyGroup = sortedInvoices
            .groupBy { it.date }
            .map { (dateKey, invoices) ->
                InvoiceDayGroupUiModel(
                    dateKey = dateKey.toString(),
                    dateLabel = formatInvoiceDateLabel(dateKey),
                    totalAmount = invoices.sumOf { it.price },
                    invoices = invoices.map { invoice ->
                        InvoiceListItemUiModel(
                            id = invoice.id,
                            title = invoice.subCategory.ifBlank {
                                invoice.des.orEmpty().ifBlank { invoice.category }
                            },
                            category = invoice.category,
                            amount = invoice.price,
                            timeLabel = invoice.time
                        )
                    }
                )
            }

        val monthTitle = when {
            customStartDate != null ->
                "بازه انتخاب‌شده"

            state.selectedPeriod == InvoicePeriodFilter.TODAY ->
                "امروز"

            state.selectedPeriod == InvoicePeriodFilter.THIS_WEEK ->
                "این هفته"

            state.selectedPeriod == InvoicePeriodFilter.ALL ->
                "تمام هزینه‌ها"

            else -> getCurrentPersianMonthTitle()
        }

        val orderedDailyGroup =
            when (state.selectedSort) {
                InvoiceSortOption.OLDEST_FIRST ->
                    dailyGroup.sortedBy {
                        it.dateKey.toIntOrNull() ?: 0
                    }

                else ->
                    dailyGroup.sortedByDescending {
                        it.dateKey.toIntOrNull() ?: 0
                    }
            }

        _invoiceListUiState.update {
            it.copy(
                monthTitle = monthTitle,
                monthlyTotal = sourceInvoices.sumOf { invoice ->
                    invoice.price
                },
                invoiceCount = sourceInvoices.size,
                dailyGroup = orderedDailyGroup,
                invoices = sourceInvoices,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    fun retryLoading() {
        _invoiceListUiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }
        invoicesObserver()
    }

    fun onInvoiceSortSelected(
        sort: InvoiceSortOption
    ) {
        _invoiceListUiState.update {
            it.copy(
                selectedSort = sort
            )
        }
        refreshInvoiceListUiState()
    }

    private fun getCurrentPersianMonthTitle(): String {
        val parts = repository.currentDate().split("/")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val month = parts.getOrNull(1)?.toIntOrNull() ?: 1

        val months = listOf(
            "فروردین",
            "اردیبهشت",
            "خرداد",
            "تیر",
            "مرداد",
            "شهریور",
            "مهر",
            "آبان",
            "آذر",
            "دی",
            "بهمن",
            "اسفند"
        )

        return "${months.getOrNull(month - 1) ?: "ماه"} $year"
    }

    fun clearInvoiceFilter() {

        // پاک کردن بازه زمانی دلخواه
        customStartDate = null
        customEndDate = null

        // پاک کردن بازه زمانی دلخواه
        _invoiceListUiState.update {
            it.copy(
                searchQuery = "",
                selectedPeriod = InvoicePeriodFilter.THIS_MONTH,
                selectedCategory = null,
                customDateRange = null

            )
        }

        // محاسبه مجدد فهرست
        refreshInvoiceListUiState()
    }

}

private fun List<InvoicesEntity>.filterBySearch(query: String): List<InvoicesEntity> {
    if (query.isBlank()) return this
    return filter {
        it.category.contains(query, true) ||
                it.subCategory.contains(query, true)
    }
}

private fun List<InvoicesEntity>.filterByDate(
    start: String,
    end: String
): List<InvoicesEntity> {

    if (start.isBlank() || end.isBlank()) return this

    val startNum = start.replace("/", "").toInt()
    val endNum = end.replace("/", "").toInt()

    return filter {
        it.date in startNum..endNum
    }
}

private fun formatInvoiceDateLabel(
    date: Int
): String {
    val year = date / 10000
    val month = (date / 100) % 100
    val day = date % 100

    val value = String.format(
        Locale.US,
        "%04d/%02d/%02d",
        year,
        month,
        day
    )

    return value.map { char ->
        if (char in '0'..'9') {
            ('۰'.code + char.code - '0'.code).toChar()
        } else {
            char
        }
    }.joinToString("")
}

private fun normalizeInvoiceSearchText(
    value: String
): String {

    return buildString {

        value.trim().forEach { char ->

            when (char) {

                // اعداد فارسی
                in '۰'..'۹' -> {
                    append(
                        ('0'.code + char.code - '۰'.code)
                            .toChar()
                    )
                }

                // اعداد عربی
                in '٠'..'٩' -> {
                    append(
                        ('0'.code + char.code - '٠'.code)
                            .toChar()
                    )
                }

                // یکسان‌سازی حروف
                'ي', 'ى' -> append('ی')
                'ك' -> append('ک')

                // یکسان‌سازی الف
                'أ', 'إ', 'آ', 'ٱ' -> append('ا')

                // حذف نیم‌فاصله و فاصله و علائم
                else -> {
                    if (char.isLetterOrDigit()) {
                        append(char)
                    }
                }
            }
        }

    }.lowercase(Locale.ROOT)
}