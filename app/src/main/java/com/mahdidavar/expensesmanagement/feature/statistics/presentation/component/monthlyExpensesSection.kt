package com.mahdidavar.expensesmanagement.feature.statistics.presentation.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mahdidavar.expensesmanagement.core.design.components.ChartCard
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses

@Composable
fun MonthlyExpensesSection(
    monthlyExpenses: List<MonthlyExpenses> ,
    modifier: Modifier = Modifier ,
    textColor: Color
){
    ChartCard(
        title = "گزارش ماهانه" ,
        modifier = modifier
    ) {
        if (monthlyExpenses.isEmpty()){
            Text(
                text = "هنوز هیج هزینه ای ثبت نشده " ,
                color = textColor
            )
        } else {
            MonthlyExpensesChart(
                data = monthlyExpenses
            )
        }
    }
}