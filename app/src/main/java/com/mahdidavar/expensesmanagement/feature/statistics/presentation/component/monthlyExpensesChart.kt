package com.mahdidavar.expensesmanagement.feature.statistics.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshoe.charty.bar.BarChart
import com.himanshoe.charty.bar.data.BarData
import com.himanshoe.charty.color.ChartyColor
import com.himanshoe.charty.common.config.ChartScaffoldConfig
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter.formatPrice
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.domain.model.MonthlyExpenses

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyExpensesChart(
    data: List<MonthlyExpenses>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    val monthData = remember(data) {
        data.map { item ->
            BarData(
                label = "${getMonthName(item.month)} ${item.year}",
                value = item.total.toFloat(),
                color = ChartyColor.Solid(color = colors.primaryDark)
            )
        }
    }

    var selectedMonth by remember {
        mutableStateOf<MonthlyExpenses?>(null)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (monthData.isEmpty()) {
            Text(
                text = "اطلاعاتی وجود ندارد",
                color = colors.textPrimary
            )
            return@Column
        }

        BarChart(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(280.dp),
            data = { monthData },
            color = ChartyColor.Solid(color = colors.primaryDark),
            scaffoldConfig = ChartScaffoldConfig(
                axisColor = colors.border,
                gridColor = colors.border,
                labelTextStyle = TextStyle(
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
            ),
            onBarClick = { bar ->
                val index = monthData.indexOfFirst {
                    it.label == bar.label
                }
                if (index != -1) {
                    selectedMonth = data[index]
                }
            }
        )
    }
    selectedMonth?.let { month ->
        ModalBottomSheet(
            containerColor = colors.surfaceVariant,
            onDismissRequest = {
                selectedMonth = null
            }
        ) {
            MonthDetailSheet(
                month = month,
                textColor = colors.textPrimary
            )
        }
    }
}


fun getMonthName(month: Int): String {
    return when (month) {
        1 -> "فروردین"
        2 -> "اردیبهشت"
        3 -> "خرداد"
        4 -> "تیر"
        5 -> "مرداد"
        6 -> "شهریور"
        7 -> "مهر"
        8 -> "آبان"
        9 -> "آذر"
        10 -> "دی"
        11 -> "بهمن"
        12 -> "اسفند"
        else -> ""
    }
}

@Composable
fun MonthDetailSheet(
    month: MonthlyExpenses,
    textColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AppSpacing.LG),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = NumberFormatter.formatPersianDigits("${getMonthName(month.month)} ${month.year}"),
            style = MaterialTheme.typography.headlineSmall,
            color = textColor
        )
        Spacer(Modifier.height(AppSpacing.LG))
        Text(
            text = "مجموع هزینه",
            color = textColor
        )
        Text(
            text = formatPrice(month.total),
            color = textColor
        )
        Spacer(Modifier.height(AppSpacing.LG))
        Text(
            text = "تعداد تراکنش",
            color = textColor
        )
        Text(
            text = NumberFormatter.formatPersianDigits(month.count.toString()),
            style = MaterialTheme.typography.titleMedium,
            color = textColor
        )
    }
}
