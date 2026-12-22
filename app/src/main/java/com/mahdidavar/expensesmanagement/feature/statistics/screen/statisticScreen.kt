package com.mahdidavar.expensesmanagement.feature.statistics.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mahdidavar.expensesmanagement.core.design.components.ErrorState
import com.mahdidavar.expensesmanagement.core.design.components.LoadingState
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.component.CategoryChartSection
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.component.DailyChartSection
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.component.DashboardSection
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.component.InsightSection
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.component.MonthlyExpensesSection
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.ChartPeriod
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.StatisticsUiState
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.viewModel.ChartsViewModel

@Composable
fun StatisticScreen(
    viewModel: ChartsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()

    StatisticContent(
        uiState = uiState,
        period = filter,
        onPeriodChange = viewModel::changeFilter
    )
}


@Composable
private fun StatisticContent(
    uiState: StatisticsUiState,
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    when {
        uiState.isLoading -> {
            LoadingState()
        }

        uiState.error != null -> {
            ErrorState()
        }

        else -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(color = colors.background)
                    .padding(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.MD),
                contentPadding = PaddingValues(AppSpacing.MD)
            ) {
                item {
                    uiState.dashboard?.let { dashboard ->
                        DashboardSection(model = dashboard)
                    }
                }
                item {
                    DailyChartSection(
                        dailyExpenses = uiState.dailyExpenses,
                        period = period,
                        onPeriodChange = onPeriodChange,
                        textColor = colors.textSecondary
                    )
                }
                item {
                    CategoryChartSection(
                        categoryExpenses = uiState.categoryExpenses,
                        textColor = colors.textSecondary
                    )
                }
                item {
                    MonthlyExpensesSection(
                        monthlyExpenses = uiState.monthlyExpenses,
                        textColor = colors.textSecondary
                    )
                }
                item {
                    InsightSection(
                        insights = uiState.analysis?.insights.orEmpty()
                    )
                }
            }
        }
    }
}