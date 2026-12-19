package com.mahdidavar.expensesmanagement.feature.statistics.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.core.design.components.ChartCard
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.InsightItem
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticsInsight

@Composable
fun InsightSection(
    insights: List<StatisticsInsight>,
    modifier: Modifier = Modifier
) {
    if (insights.isEmpty()) return

    ChartCard(
        title = "تحلیل هوشمند",
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.MD)
        ) {
            insights.forEach {
                InsightItem(it)
            }
        }
    }
}