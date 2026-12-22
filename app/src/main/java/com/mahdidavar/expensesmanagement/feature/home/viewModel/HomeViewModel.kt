package com.mahdidavar.expensesmanagement.feature.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import com.mahdidavar.expensesmanagement.feature.home.presentation.model.DailyExpensesUiModel
import com.mahdidavar.expensesmanagement.core.common.date.PersianDate
import com.mahdidavar.expensesmanagement.core.common.date.PersianDateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val invoiceRepository: InvoiceRepository,
    private val persianDate: PersianDate
) : ViewModel() {

    private val today = PersianDateUtils.toDateNumber(
        year = persianDate.year,
        month = persianDate.month,
        day = persianDate.day
    )

    private val startDate = PersianDateUtils.subtrackDays(
        year = persianDate.year,
        month = persianDate.month,
        day = persianDate.day,
        days = 6
    )

    private val endDate = today

    val dailyExpensesReport: StateFlow<List<DailyExpensesUiModel>> =
        invoiceRepository.getDailyExpensesByDate(
            startDate = startDate,
            endDate = endDate
        )
            .map { reports ->
                mapToChartData(reports)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private fun getDayName(daysAgo: Int): String {
        val weekDays = listOf(
            "شنبه",
            "یکشنبه",
            "دوشنبه",
            "سه شنبه",
            "چهارشنبه",
            "پنجشنبه",
            "جمعه"
        )
        val todayIndex = weekDays.indexOf(persianDate.strWeekDay)

        if (todayIndex == -1) return ""
        val index = (todayIndex - daysAgo + 7) % 7
        return weekDays[index]
    }

    private fun mapToChartData(
        report: List<DailyReport>
    ): List<DailyExpensesUiModel> {

        val reportsByDate = report.associateBy { report ->
            report.date
                .split("/")
                .map { it.toIntOrNull() ?: 0 }
                .let { part ->
                    if (part.size == 3) {
                        "${part[0]}/${part[1]}/${part[2]}"
                    } else {
                        report.date
                    }
                }
        }

        return (6 downTo 0).map { daysAgo ->
            val targetDate = PersianDateUtils.subtrackDays(
                year = persianDate.year,
                month = persianDate.month,
                day = persianDate.day,
                days = daysAgo
            )
            val dateText = buildString {
                append(targetDate / 10000)
                append("/")
                append((targetDate / 100) % 100)
                append("/")
                append(targetDate % 100)
            }

            val report = reportsByDate[dateText]

            DailyExpensesUiModel(
                date = dateText,
                dayName = getDayName(daysAgo),
                amount = report?.total ?: 0L
            )
        }
    }
}