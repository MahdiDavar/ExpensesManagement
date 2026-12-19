package com.mahdidavar.expensesmanagement.feature.statistics.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshoe.charty.color.ChartyColor
import com.himanshoe.charty.common.config.ChartScaffoldConfig
import com.himanshoe.charty.line.LineChart
import com.himanshoe.charty.line.config.LineChartConfig
import com.himanshoe.charty.line.data.LineData
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.domain.model.DailyReport
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.utills.NumberFormatter
import com.mahdidavar.expensesmanagement.utills.byLocate


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChartView(
    dailyExpenses: List<DailyReport>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    val chartData = remember(dailyExpenses) {
        dailyExpenses.mapIndexed {index , item ->
            LineData(
                label ="\u200B".repeat(index + 1),
                value = item.total.toFloat() / 1000f
            )
        }
    }
    /*  val chartData = remember(dailyExpenses) {
        dailyExpenses.map {
            LineData(
                label = it.date,
                value = it.total.toFloat() / 1000f
            )
        }
    }*/

    var selectedDay by remember {
        mutableStateOf<DailyReport?>(null)
    }

    if (chartData.isEmpty()) {
        Text(
            text = "اطلاعاتی وجود ندارد",
            color = colors.textPrimary
        )
        return
    }

    val density = LocalDensity.current
     val leftPadding = with(density){60f.toDp()}
     val rightPadding = with(density){20f.toDp()}
     val bottomPadding = with(density){50f.toDp()}

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        LineChart(
            modifier = modifier
                .fillMaxWidth()
                .height(280.dp),
            data = { chartData },
            color = ChartyColor.Solid(color = colors.primaryDark),
            onPointClick = { point ->
                val index = chartData.indexOfFirst {
                    it.label == point.label
                }
                selectedDay = dailyExpenses.getOrNull(index)
            },
            lineConfig = LineChartConfig(
                lineWidth = 5f,
                pointRadius = 10f
            ),
            scaffoldConfig = ChartScaffoldConfig(
                axisColor = colors.border,
                gridColor = colors.border,
                labelTextStyle = TextStyle(
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
            )
        )
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = leftPadding ,
                        end = rightPadding
                    )
                    .height(90.dp)
                    .offset(y = -bottomPadding)
            ){
                dailyExpenses.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight() ,
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.date.byLocate() ,
                            modifier = Modifier
                                .requiredWidth(90.dp)
                                .graphicsLayer{
                                    rotationZ = 90f
                    } ,
                            color = colors.textSecondary ,
                            fontSize = 8.sp ,
                            maxLines = 1 ,
                            softWrap = false ,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
    /*LineChart(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp),
        data = { chartData },
        color = ChartyColor.Solid(color = colors.primaryDark),
        onPointClick = { point ->
            selectedDay = dailyExpenses.firstOrNull {
                it.date == point.label
            }
        },
        lineConfig = LineChartConfig(
            lineWidth = 5f,
            pointRadius = 10f
        ),
        scaffoldConfig = ChartScaffoldConfig(
            axisColor = colors.border,
            gridColor = colors.border,
            labelTextStyle = TextStyle(
                color = colors.textSecondary,
                fontSize = 12.sp
            )
        )
    )*/

    selectedDay?.let { day ->
        ModalBottomSheet(
            containerColor = colors.surfaceVariant,
            onDismissRequest = { selectedDay = null }
        ) {
            DailyReportCard(
                day = day,
                textColor = colors.textPrimary
            )
        }
    }
}


@Composable
fun DailyReportCard(
    day: DailyReport,
    textColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.LG),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.date.byLocate(),
                fontSize = 18.sp,
                style = MaterialTheme.typography.headlineSmall,
                color = textColor
            )
            Spacer(Modifier.height(AppSpacing.LG))
            Text(
                text = "مجموع هزینه ها",
                fontSize = 18.sp,
                color = textColor
            )
            Text(
                text = NumberFormatter.formatPrice(day.total),
                fontSize = 18.sp,
                color = textColor
            )
            Spacer(Modifier.height(AppSpacing.LG))
            Text(
                text = "تعداد تراکنش",
                fontSize = 18.sp,
                color = textColor
            )
            Text(
                text = day.count.toString().byLocate(),
                fontSize = 18.sp,
                color = textColor
            )
        }
    }
}
