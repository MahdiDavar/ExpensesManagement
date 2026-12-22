package com.mahdidavar.expensesmanagement.feature.budget.presentation.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import com.mahdidavar.expensesmanagement.feature.budget.domain.analyzer.BudgetAnalyzer
import com.mahdidavar.expensesmanagement.feature.budget.domain.usecase.DeleteBudgetUseCase
import com.mahdidavar.expensesmanagement.feature.budget.domain.usecase.GetBudgetUseCase
import com.mahdidavar.expensesmanagement.feature.budget.domain.usecase.SaveBudgetUseCase
import com.mahdidavar.expensesmanagement.feature.budget.presentation.mapper.BudgetUiStateMapper
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetUiState
import com.mahdidavar.expensesmanagement.core.common.date.PersianDate
import com.mahdidavar.expensesmanagement.core.common.date.PersianDateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetDateUiModel(
    val monthTitle: String,
    val remainingDays: Int
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val saveBudgetUseCase: SaveBudgetUseCase,
    private val getBudgetUseCase: GetBudgetUseCase,
    private val deleteBudgetUseCase: DeleteBudgetUseCase,
    private val invoicesRepository: InvoiceRepository,
    private val analyzer: BudgetAnalyzer,
    private val mapper: BudgetUiStateMapper,
    private val persianDate: PersianDate
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState = _uiState.asStateFlow()

    // اطلاعات تاریخ مورد استفاده در رابط کاربری
    private val _dateInfo = MutableStateFlow(
        createDateUiModel()
    )
    val dateInfo = _dateInfo.asStateFlow()

    // نگهداری ماه و سالی که اطلاعاتش در حال مشاهده است
    private var observedYear = persianDate.year
    private var observedMonth = persianDate.month

    // مدیریت و لغو درخواست قبلی مشاهده بودجه
    private var budgetObservationJob: Job? = null

    init {
        observeCurrentMonthBudget()
    }

    fun saveBudget(amount: Long) {
        val (year, month) = createDate()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try {
                saveBudgetUseCase(
                    BudgetEntity(
                        amount = amount,
                        year = year,
                        month = month
                    )
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "خطا در ذخیره بودجه"
                    )
                }
            }
        }
    }

    fun deleteBudget() {
        val budget = _uiState.value.budget ?: return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try {
                deleteBudgetUseCase(budget)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "خطا در حذف بودجه"
                    )
                }
            }
        }
    }

    private fun observeCurrentMonthBudget() {
        val (year, month) = createDate()

        budgetObservationJob?.cancel()

        budgetObservationJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                combine(
                    getBudgetUseCase(year, month),
                    invoicesRepository.getInvoiceOfMonth(year, month)
                ) { budget, invoices ->
                    budget to invoices
                }.collectLatest { (budget, invoices) ->
                    Log.d(
                        "BUDGET_DEBUG",
                        "budget=$budget, invoices=${invoices.size}, total=${invoices.sumOf { it.price }}"
                    )
                    if (budget == null) {
                        _uiState.update {
                            BudgetUiState(
                                isLoading = false
                            )
                        }
                        return@collectLatest
                    }
                    val analysis = analyzer.analyze(
                        budget = budget,
                        invoices = invoices
                    )
                    _uiState.update {
                        it.copy(
                            budget = budget,
                            progressUiModel = mapper.toProgressUi(analysis),
                            warning = mapper.toWarningUi(analysis),
                            isLoading = false,
                            error = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "خطا در دریافت اطلاعات بودجه"
                    )
                }
            }
        }
    }

    private fun createDate() =
        persianDate.year to persianDate.month

    private fun createDateUiModel(): BudgetDateUiModel {
        val totalDays = PersianDateUtils.daysInMonth(
            year = persianDate.year,
            month = persianDate.month
        )

        return BudgetDateUiModel(
            monthTitle = "${persianDate.strMonth} ${persianDate.year}",
            remainingDays = (totalDays - persianDate.day).coerceAtLeast(0)
        )
    }

    fun refreshDate() {
        // دریافت مجدد تاریخ و ساعت دستگاه
        persianDate.refresh()

        // به‌روزرسانی اطلاعات نمایشی تاریخ
        _dateInfo.value = createDateUiModel()

        // بررسی تغییر ماه یا سال
        val newYear = persianDate.year
        val newMonth = persianDate.month

        if (newYear != observedYear || newMonth != observedMonth) {
            observedYear = newYear
            observedMonth = newMonth

            // دریافت اطلاعات بودجه و فاکتورهای ماه جدید
            observeCurrentMonthBudget()
        }


    }

}