package com.mahdidavar.expensesmanagement.feature.statistics.presentation.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mahdidavar.expensesmanagement.core.design.components.ChartCard
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.ChartPeriod
import com.mahdidavar.expensesmanagement.domain.model.DailyReport

@Composable
fun DailyChartSection(
    dailyExpenses: List<DailyReport>,
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color
) {
    ChartCard(
        title = "گزارش روزانه",
        modifier = modifier,
        action = {
            PeriodMenu(
                selected = period,
                onSelected = onPeriodChange,
                textColor = textColor
            )
        }

    ) {
        if (dailyExpenses.isEmpty()) {
            Text(
                text = "هنوز هیج هزینه ای ثبت نشده ",
                color = textColor
            )
        } else {
            DailyChartView(
                dailyExpenses = dailyExpenses
            )
        }
    }
}