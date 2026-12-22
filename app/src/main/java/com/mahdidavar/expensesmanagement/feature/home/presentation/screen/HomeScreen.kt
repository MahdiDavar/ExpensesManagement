package com.mahdidavar.expensesmanagement.feature.home.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter
import com.mahdidavar.expensesmanagement.core.common.presentation.viewModel.TimeViewModel
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppElevation
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetProgressUiModel
import com.mahdidavar.expensesmanagement.feature.budget.presentation.viewModel.BudgetViewModel
import com.mahdidavar.expensesmanagement.feature.home.presentation.model.DailyExpensesUiModel
import com.mahdidavar.expensesmanagement.feature.home.viewModel.HomeViewModel
import com.mahdidavar.expensesmanagement.feature.profile.presentation.viewModel.UserViewModel
import com.mahdidavar.expensesmanagement.navigation.BottomNavigation
import com.mahdidavar.expensesmanagement.navigation.Routes

@Composable
fun HomeScreenContent(
    navController: NavHostController,
    budgetViewModel: BudgetViewModel = hiltViewModel(),
    timeViewModel: TimeViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val colors = LocalAppColors.current

    val budgetUiState by budgetViewModel.uiState.collectAsStateWithLifecycle()
    val daileExpenses by homeViewModel.dailyExpensesReport.collectAsStateWithLifecycle()
    val user by userViewModel.getUser().collectAsStateWithLifecycle(null)

    Box {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(color = colors.background),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                HomeHeader(
                    username = user?.username ?: stringResource(R.string.username_default),
                    date = NumberFormatter.formatPersianDigits(timeViewModel.getDateInfo()),
                    onSettingClicked = {
                        navController.navigate(Routes.SettingPage) {
                            popUpTo(Routes.HomePage) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            item {
                MonthlyExpensesReport(
                    month = timeViewModel.getMonthName(),
                    totalExpenses = budgetUiState.progressUiModel.spentAmount
                )
            }

            item {
                QuickActions(
                    onAddInvoice = {
                        navController.navigate(Routes.AddInvoicesPage())
                    },
                    onInvoicesClick = {
                        navController.navigate(Routes.ShowInvoicesPage)
                    }
                )
            }

            item {
                Spacer(Modifier.height(AppSpacing.MD))
                BudgetReport(
                    model = budgetUiState.progressUiModel
                ) {
                    navController.navigate(Routes.BudgetSection)
                }
            }

            item {
                Spacer(Modifier.height(AppSpacing.MD))
                ElevatedCard(
                    modifier = Modifier.padding(horizontal = AppSpacing.MD),
                    shape = AppShapes.Large,
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = AppElevation.Medium
                    ),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = colors.surface
                    )
                )
                {
                    HomeExpenseChart(
                        dailyExpenses = daileExpenses
                    ) {
                        navController.navigate(Routes.ChartPage)
                    }
                }
            }

        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentAlignment = Alignment.BottomCenter
        ) {
            BottomNavigation(navController)
        }
    }
}

// هدر صفحه اصلی
@Suppress("SameParameterValue")
@Composable
private fun HomeHeader(
    username: String,
    date: String,
    onSettingClicked: () -> Unit
) {
    val colors = LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        //تصویر پس زمینه
        Image(
            painter = painterResource(
                id = R.drawable.nature3
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        //گرادیان برای خوانایی متن
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.background.copy(alpha = 0.15f),
                            colors.background.copy(alpha = 0.35f),
                            colors.background.copy(alpha = 0.95f)
                        )
                    )
                )
        )
        //محتوای هدر
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterEnd)
                .padding(
                    horizontal = 22.dp,
                    vertical = 20.dp
                ),
            horizontalAlignment = Alignment.End
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.say_hi) +" "+ username,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                    maxLines = 1,
                    color = colors.textPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(AppSpacing.SM))
                Text(
                    text = "☀️",
                    fontSize = 24.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = date,
                    color = colors.textPrimary.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
                Spacer(Modifier.width(7.dp))
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = colors.textPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.height(AppSpacing.SM))
            Text(
                text =stringResource(R.string.greeting_title),
                color = colors.textPrimary.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }
        //آیکون تنظیمات
        IconButton(
            onClick = onSettingClicked,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = AppSpacing.MD, top = AppSpacing.LG)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "تنظیمات",
                tint = colors.textPrimary
            )
        }
    }
}

// میانبرها
@Composable
private fun QuickActions(
    onAddInvoice: () -> Unit,
    onInvoicesClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.MD),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionItem(
            title = stringResource(R.string.all_invoices_txt),
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            color = colors.textPrimary,
            onClick = onInvoicesClick,
            Modifier.weight(1f)
        )

        QuickActionItem(
            title = stringResource(R.string.new_invoices_txt),
            Icons.Default.Add,
            color = colors.primaryDark,
            onClick = onAddInvoice,
            Modifier.weight(1f)
        )
    }
}

//گزارش هزینه های ماه
@Suppress("SameParameterValue")
@Composable
private fun MonthlyExpensesReport(
    month: String,
    totalExpenses: Long
) {
    val colors = LocalAppColors.current

    ElevatedCard(
        modifier = Modifier
            .offset(y = (-32).dp)
            .padding(horizontal = AppSpacing.MD),
        shape = AppShapes.Large,
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = AppElevation.Medium
        ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colors.surface
        )
    )
    {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.LG),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text =stringResource(R.string.monthly_balance_title)+" "+month ,
                    modifier = Modifier.weight(1f),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(AppSpacing.MD))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = AppSpacing.MD),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.currency_title),
                    fontSize = 21.sp,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(AppSpacing.SM))
                Text(
                    text = NumberFormatter.formatPrice(totalExpenses),
                    fontSize = 25.sp,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// گزارش بودجه
@Suppress("SameParameterValue")
@Composable
private fun BudgetReport(
    model: BudgetProgressUiModel,
    onBudgetClicked: () -> Unit
) {
    val colors = LocalAppColors.current

    ElevatedCard(
        modifier = Modifier
            .padding(horizontal = AppSpacing.MD),
        onClick = onBudgetClicked,
        shape = AppShapes.Large,
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = AppElevation.Medium
        ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colors.surface
        )
    )
    {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.MD, vertical = AppSpacing.LG),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                BudgetDonut(
                    progress = model.progress
                )
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text =stringResource(R.string.monthly_budget_title),
                        modifier = Modifier.padding(end = AppSpacing.MD),
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(AppSpacing.SM))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.currency_title),
                            modifier = Modifier.padding(end = AppSpacing.MD),
                            color = colors.textSecondary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = NumberFormatter.formatPrice(model.totalBudget),
                            modifier = Modifier.padding(end = AppSpacing.MD),
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}


// نمودار خطی
@Composable
private fun HomeExpenseChart(
    dailyExpenses: List<DailyExpensesUiModel>,
    onChartClick: () -> Unit
) {
    val colors = LocalAppColors.current

    val maxAmount = dailyExpenses.maxOfOrNull { it.amount }
        ?.coerceAtLeast(1L) ?: 1L
    val values = dailyExpenses.map { expense ->
        expense.amount.toFloat() / maxAmount
    }
    val labels = dailyExpenses.map { expense ->
        expense.dayName
    }

    val chartColorGrid = colors.border
    val chartColorPath = colors.primary
    val chartColorPoint = colors.primaryDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChartClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        )
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                text = NumberFormatter.formatPersianDigits( stringResource(R.string.last_week_activity)),
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                style = TextStyle(textDirection = TextDirection.Rtl),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.LG)
            )

            Spacer(Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {

                for (i in 0..3) {
                    val y = size.height * i / 3
                    drawLine(
                        color = chartColorGrid,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (values.isEmpty()) {
                    return@Canvas
                }

                val step = if (values.size > 1) {
                    size.width / (values.size - 1)
                } else {
                    0f
                }

                val points = values.mapIndexed { index, value ->
                    Offset(
                        x = index * step,
                        y = size.height * (1f - value)
                    )
                }

                if (points.size >= 2) {
                    val areaPath = Path().apply {
                        moveTo(points.first().x, points.first().y)

                        points.drop(1).forEach {
                            lineTo(x = it.x, y = it.y)
                        }
                        lineTo(x = points.last().x, y = size.height)
                        lineTo(x = points.first().x, y = size.height)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                chartColorPath.copy(alpha = 0.35f),
                                chartColorPath.copy(alpha = 0.01f)
                            )
                        )
                    )

                    val linePath = Path().apply {
                        moveTo(x = points.first().x, y = points.first().y)
                        points.drop(1).forEach {
                            lineTo(x = it.x, y = it.y)
                        }
                    }

                    drawPath(
                        path = linePath,
                        color = chartColorPath,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }

                points.forEach {
                    drawCircle(
                        color = chartColorPoint,
                        radius = 3.dp.toPx(),
                        center = it
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Card(
        modifier = modifier.height(80.dp),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = AppElevation.Medium
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(27.dp)
            )

            Spacer(Modifier.height(7.dp))

            Text(
                text = title,
                modifier = Modifier.padding(horizontal = 4.dp),
                fontSize = 13.sp,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
private fun BudgetDonut(
    progress: Float
) {
    val colors = LocalAppColors.current
    val containerColor = colors.surfaceVariant

    Box(
        modifier = Modifier.size(90.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 13.dp.toPx()

            drawArc(
                color = containerColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = colors.primary,
                //BudgetDonutColor,
                startAngle = -90f,
                sweepAngle = progress,// * 360f,
                useCenter = false,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }

        Text(
            text = NumberFormatter.formatPersianDigits("${progress.toInt()}%"),
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp
        )
    }
}