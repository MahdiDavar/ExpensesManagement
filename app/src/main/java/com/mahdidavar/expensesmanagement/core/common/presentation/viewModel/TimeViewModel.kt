package com.mahdidavar.expensesmanagement.core.common.presentation.viewModel

import androidx.lifecycle.ViewModel
import com.mahdidavar.expensesmanagement.core.common.date.PersianDate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TimeViewModel @Inject constructor(
    private val date: PersianDate
) : ViewModel() {
    fun getDay() = "${date.year}/${date.month}/${date.day}"

    fun getHour() = "${date.hour} : ${date.min}"

    fun getDayName() = date.strWeekDay

    fun getMonthName() = date.strMonth

    fun getDateInfo() = "${date.year} ${getDayName()} ${date.day} ${getMonthName()}"
}