@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package com.mahdidavar.expensesmanagement.ui.screens.budgetScreen

import android.icu.util.Calendar
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mahdidavar.expensesmanagement.core.design.tokens.AppElevation
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.data.local.database.entity.BudgetEntity
import com.mahdidavar.expensesmanagement.feature.budget.component.BudgetBottomSheetContent
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetProgressUiModel
import com.mahdidavar.expensesmanagement.feature.budget.model.BudgetWarningType
import com.mahdidavar.expensesmanagement.feature.budget.presentation.model.BudgetWarningUiModel
import com.mahdidavar.expensesmanagement.ui.screens.dialogs.MyDeleteDialog
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.utills.NumberFormatter
import com.mahdidavar.expensesmanagement.utills.byLocate
import com.mahdidavar.expensesmanagement.utills.byLocateAndSeparator
import com.mahdidavar.expensesmanagement.viewModel.BudgetViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBudgetContent(
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dateInfo by viewModel.dateInfo.collectAsStateWithLifecycle()

    val currentMonthTitle = dateInfo.monthTitle
    val remainingDays = dateInfo.remainingDays

    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.RESUMED
        ) {
            // به‌روزرسانی تاریخ هنگام ورود یا بازگشت به صفحه
            viewModel.refreshDate()

            // بررسی تغییر روز در زمان باز بودن صفحه
            while (isActive) {
                val nowMillis = System.currentTimeMillis()

                // محاسبه زمان نیمه‌شب بعدی براساس ساعت دستگاه
                val nextMidnight = Calendar.getInstance().apply {
                    timeInMillis = nowMillis

                    add(Calendar.DAY_OF_YEAR, 1)

                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val delayMillis = (nextMidnight.timeInMillis - nowMillis)
                    .coerceAtLeast(1L)


                // انتظار تا شروع روز بعد
                delay(delayMillis)

                // به‌روزرسانی تاریخ و اطلاعات بودجه
                viewModel.refreshDate()
            }
        }
    }

    val colors = LocalAppColors.current

    val isOverBudget = uiState.progressUiModel.remainingAmount < 0L

    var showBottomSheet by rememberSaveable { mutableStateOf(false) }

    var showDeleteBudgetDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(color = colors.background),
        verticalArrangement = Arrangement.Center,
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // نمایش اطلاعات بودجه فقط در صورت وجود بودجه
        if (uiState.budget != null) {
            // نمودار پیشرفت بودجه
            item {
                BudgetProgressCard(
                    model = uiState.progressUiModel,
                    month = currentMonthTitle
                )
                Spacer(Modifier.height(10.dp))
            }
            // کارت هشدار بودجه
            item {
                BudgetWarningCard(
                    model = uiState.warning,
                    //   progressColor = uiState.progressUiModel.progressColor,
                    days = remainingDays
                )
                Spacer(Modifier.height(10.dp))
            }
            // کارت‌های آمار بودجه
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.MD),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val remainingColor = if (isOverBudget) colors.error else colors.primaryDark

                    BudgetStatItem(
                        title = if (isOverBudget) "مبلغ مازاد" else "باقی مانده",
                        value = NumberFormatter.formatPrice(
                            price = kotlin.math.abs(
                                uiState.progressUiModel.remainingAmount
                            )
                        ),
                        textColor = remainingColor,
                        containerColor = colors.surfaceVariant,
                        border = remainingColor,
                        icon = if (isOverBudget) Icons.Default.Warning else Icons.Default.AccountBalanceWallet,
                        iconTint = remainingColor,
                        modifier = Modifier.weight(1f)
                    )
                    BudgetStatItem(
                        title = "خرج شده",
                        value = NumberFormatter.formatPrice(price = uiState.progressUiModel.spentAmount),
                        textColor = colors.textPrimary,
                        containerColor = colors.surfaceVariant,
                        border = colors.primaryDark,
                        icon = Icons.Default.Payments,
                        iconTint = colors.primaryDark,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        // کارت بودجه همیشه نمایش داده می‌شود
        item {
            BudgetHeaderCard(
                budget = uiState.budget,
                onEditClick = { showBottomSheet = true },
                onDeleteClick = { showDeleteBudgetDialog = true }
            )
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
            }
        ) {
            BudgetBottomSheetContent(
                currentBudget = uiState.budget?.amount,
                onSave = {
                    viewModel.saveBudget(it)
                    showBottomSheet = false
                }
            )
        }
    }

    if (showDeleteBudgetDialog) {
        MyDeleteDialog(
            title = "حذف بودجه ماهانه",
            message = "آیا از حذف بودجه این ماه مطمئن هستید؟",
            warningMessage = "با حذف بودجه، اطلاعات آن قابل بازیابی نیست",
            confirmText = "حذف بودجه",
            onDismiss = {
                showDeleteBudgetDialog = false
            },
            onConfirmButton = {
                showDeleteBudgetDialog = false
                viewModel.deleteBudget()
            }
        )
    }
}


@Composable
fun BudgetProgressCard(
    model: BudgetProgressUiModel,
    month: String
) {
    val colors = LocalAppColors.current

    BudgetAppCard(
        containerColor = colors.surfaceVariant,
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "مصرف بودجه",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(AppSpacing.MD))
        Text(
            text = month.byLocate(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(AppSpacing.MD))
        BudgetGauge(
            progress = model.progress,
            progressColor = model.progressColor,
            textColor = colors.textSecondary,
            totalBudget = model.totalBudget.toString()
        )
    }
}

@Composable
private fun BudgetStatItem(
    title: String,
    value: String,
    textColor: Color,
    containerColor: Color,
    border: Color,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    // انیمیشن رنگ متن
    val animatedTextColor by animateColorAsState(
        targetValue = textColor,
        animationSpec = tween(500),
        label = "BudgetStatTextColor"
    )
    // انیمیشن رنگ حاشیه
    val animatedBorderColor by animateColorAsState(
        targetValue = border.copy(alpha = 0.35f),
        animationSpec = tween(500),
        label = "BudgetStatBorderColor"
    )
    // انیمیشن رنگ آیکون
    val animatedIconTint by animateColorAsState(
        targetValue = iconTint,
        animationSpec = tween(500),
        label = "BudgetStatIconColor"
    )

    Card(
        modifier = modifier
            .height(108.dp)
            .border(
                width = 1.dp,
                color = animatedBorderColor,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor.copy(alpha = 0.7f)
        )
    )
    {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // عنوان و آیکون
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    color = animatedTextColor,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            color = animatedIconTint.copy(alpha = 0.12f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = animatedIconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            // مبلغ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تومان",
                    color = animatedTextColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.width(4.dp))
                BoxWithConstraints(
                    modifier = Modifier.weight(1f)
                ) {
                    // تنظیم اندازه فونت براساس فضای موجود
                    val amountFontSize = when {
                        maxWidth < 80.dp -> 10.sp
                        maxWidth < 110.dp -> 12.sp
                        else -> 14.sp
                    }
                    AnimatedContent(
                        targetState = value,
                        modifier = Modifier.fillMaxWidth(),
                        transitionSpec = {
                            (
                                    fadeIn(
                                        animationSpec = tween(durationMillis = 300)
                                    ) + slideInVertically(
                                        animationSpec = tween(durationMillis = 300),
                                        initialOffsetY = { it / 4 }
                                    )
                                    ) togetherWith (
                                    fadeOut(
                                        animationSpec = tween(durationMillis = 200)
                                    ) + slideOutVertically(
                                        animationSpec = tween(200),
                                        targetOffsetY = { -it / 4 }
                                    )
                                    )
                        },
                        label = "BudgetAmountAnimation"
                    ) { animatedValue ->
                        Text(
                            text = animatedValue,
                            style = MaterialTheme.typography.titleMedium,
                            color = animatedTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = amountFontSize,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


// نمودار دایره‌ای بودجه
@Composable
fun BudgetGauge(
    progress: Float,
    progressColor: Color,
    textColor: Color,
    totalBudget: String,
    modifier: Modifier = Modifier
) {
    // جلوگیری از مقادیر نامعتبر و منفی
    val safeProgress = if (progress.isFinite()) {
        progress.coerceAtLeast(0f)
    } else 0f

    // محدودیت فقط برای طول قوس نمودار
    val targetProgress = safeProgress.coerceAtMost(100f)

    //انیمیشن حرکت قوس
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "BudgetGaugeProgress"
    )

    // انیمیشن درصد واقعی مصرف
    val animatedPercentage by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "BudgetGaugePercentage"
    )
    /*
        //تغییر رنگ براساس میزان مصرف بودجه
        val progressColor = when {
            safeProgress < 80f -> Color(0xFF22C878)
            safeProgress < 100f -> Color(0xFFFFB020)
            else -> Color(0xFFEF5350)
        }*/

    val animatedProgressColor by animateColorAsState(
        targetValue = progressColor,
        animationSpec = tween(durationMillis = 600),
        label = "BudgetGaugeColor"
    )

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(
                width = 240.dp,
                height = 145.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val stokeWidth = 14.dp.toPx()
                val diameter = size.width - stokeWidth
                val arcSize = Size(
                    width = diameter,
                    height = diameter
                )
                val topLeft = Offset(
                    x = stokeWidth / 2,
                    y = stokeWidth / 2
                )

                //مسیر کامل نیم دایره
                drawArc(
                    color = trackColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = stokeWidth,
                        cap = StrokeCap.Round
                    )
                )
                //مسیر پیشرفت بودجه
                drawArc(
                    color = animatedProgressColor,
                    startAngle = 180f,
                    sweepAngle = 180f * animatedProgress / 100f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = stokeWidth,
                        cap = StrokeCap.Round
                    )
                )

            }
            //اطلاعات وسط نمودار
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${animatedPercentage.roundToInt()}٪".byLocate(),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = animatedProgressColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "مصرف شده از",
                    fontSize = 10.sp,
                    color = textColor,
                )
                Row(
                    modifier = modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "تومان",
                        fontSize = 11.sp,
                        color = textColor,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = totalBudget.byLocateAndSeparator(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }
    }
}


@Composable
fun BudgetWarningCard(
    model: BudgetWarningUiModel,
    days: Int,
    modifier: Modifier = Modifier
) {
    val (accentColor, statusIcon) = when (model.type) {
        BudgetWarningType.NORMAL -> {
            Color(0xFF22C878) to Icons.Default.CheckCircle
        }

        BudgetWarningType.WARNING -> {
            Color(0xFFFFB020) to Icons.Default.Warning
        }

        BudgetWarningType.DANGER -> {
            Color(0xFFEF5350) to Icons.Default.Error
        }
    }

    // انیمیشن تغییر رنگ وضعیت
    val animatedAccentColor by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 500),
        label = "BudgetWarningColor"
    )

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(500))
                + slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = tween(500)
        )
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.MD),
                shape = AppShapes.Large,
                border = BorderStroke(
                    width = 1.dp,
                    color = animatedAccentColor.copy(alpha = 0.30f)
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = AppElevation.Medium
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.MD),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // آیکون وضعیت بودجه
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = animatedAccentColor.copy(alpha = 0.12f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = animatedAccentColor,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                    Spacer(Modifier.width(AppSpacing.MD))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = model.title,
                            color = animatedAccentColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(AppSpacing.XS))
                        Text(
                            text = model.message,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(AppSpacing.SM))
                        Row(
                            modifier = Modifier
                                .background(
                                    color = animatedAccentColor.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(50.dp)
                                )
                                .padding(
                                    vertical = AppSpacing.XS,
                                    horizontal = AppSpacing.SM
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.XS)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = animatedAccentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    days > 1 -> "$days روز تا پایان ماه".byLocate()
                                    days == 1 -> "فقط یک روز تا پایان ماه"
                                    else -> "پایان ماه"
                                },
                                color = animatedAccentColor,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun BudgetHeaderCard(
    budget: BudgetEntity?,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = LocalAppColors.current

    BudgetAppCard(
        containerColor = colors.surfaceVariant,
        modifier = Modifier
            .animateContentSize(
                animationSpec = tween(400)
            )
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            // عنوان و دکمه‌های مدیریت
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = colors.primary.copy(alpha = 0.12f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = colors.primaryDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(AppSpacing.SM))
                    Column {
                        Text(
                            text = "بودجه این ماه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (budget != null) "بودجه اختصاص ‌یافته به ماه جاری" else "هنوز بودجه‌ای ثبت نشده است",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                // دکمه ویرایش
                FilledTonalIconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(44.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.primary.copy(alpha = 0.12f),
                        contentColor = colors.primaryDark
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }


                // دکمه حذف فقط در صورت وجود بودجه
                if (budget != null) {
                    Spacer(Modifier.width(AppSpacing.XS))
                    FilledTonalIconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(44.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = colors.error.copy(alpha = 0.12f),
                            contentColor = colors.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف بودجه",
                            tint = colors.error
                        )
                    }
                }
            }
            Spacer(Modifier.height(AppSpacing.LG))

            // نمایش مبلغ بودجه
            AnimatedVisibility(
                visible = budget != null,
                enter = fadeIn(
                    animationSpec = tween(350)
                ) + expandVertically(
                    animationSpec = tween(350)
                ),
                exit = fadeOut(
                    animationSpec = tween(200)
                ) + shrinkVertically(
                    animationSpec = tween(200)
                )
            ) {
                budget?.let { currentBudget ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = colors.primary.copy(alpha = 0.07f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(
                                horizontal = AppSpacing.MD,
                                vertical = AppSpacing.SM
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "تومان",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.width(AppSpacing.SM))
                            AnimatedContent(
                                targetState = currentBudget.amount,
                                transitionSpec = {
                                    (
                                            fadeIn(animationSpec = tween(350))
                                                    + slideInVertically(
                                                animationSpec = tween(350),
                                                initialOffsetY = { it / 3 }
                                            )
                                            ) togetherWith (
                                            fadeOut(animationSpec = tween(250))
                                                    + slideOutVertically(
                                                animationSpec = tween(250),
                                                targetOffsetY = { -it / 3 }
                                            )
                                            )
                                },
                                label = "MonthlyBudgetAmountAnimation"
                            ) { animatedAmount ->
                                Text(
                                    text = NumberFormatter.formatPrice(price = animatedAmount),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = budget == null,
                enter = fadeIn(
                    animationSpec = tween(350)
                ) + expandVertically(
                    animationSpec = tween(350)
                ),
                exit = fadeOut(
                    animationSpec = tween(200)
                ) + shrinkVertically(
                    animationSpec = tween(200)
                )
            ) {
                Text(
                    text = "برای شروع، بودجه ماهانه خود را ثبت کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun BudgetAppCard(
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentPadding: PaddingValues = PaddingValues(AppSpacing.MD),
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = modifier,
        shape = AppShapes.Large,
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = AppElevation.Large
        ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}