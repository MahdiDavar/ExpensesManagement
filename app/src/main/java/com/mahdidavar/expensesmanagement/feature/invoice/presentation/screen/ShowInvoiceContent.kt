@file:Suppress("DEPRECATION")

package com.mahdidavar.expensesmanagement.feature.invoice.presentation.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter
import com.mahdidavar.expensesmanagement.core.design.components.CategoryIcon
import com.mahdidavar.expensesmanagement.core.design.icons.AppIcons
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceDayGroupUiModel
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceListItemUiModel
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceListUiState
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoicePeriodFilter
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.model.InvoiceSortOption
import info.alirezaahmadi.persian_date_picker.controller.OnDatePickerEvents
import info.alirezaahmadi.persian_date_picker.view.PersianDatePickerDialog
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt


@Composable
fun ShowInvoicesContent(
    state: InvoiceListUiState,
    modifier: Modifier = Modifier,
    onSearchQueryChange: (String) -> Unit,
    onSortSelected: (InvoiceSortOption) -> Unit,
    onPeriodSelected: (InvoicePeriodFilter) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onInvoiceClick: (Int) -> Unit,
    onProfileClick: () -> Unit,
    onDateRangeSelected: (startDateNum: Int, endDateNum: Int) -> Unit = { _, _ -> },
    onEditInvoice: (Int) -> Unit = {},
    onDeleteInvoice: (Int) -> Unit = {},
    onClearFilter: () -> Unit,
    onRetry: () -> Unit
) {
    val colors = LocalAppColors.current

    var showStartDatePicker by remember {
        mutableStateOf(false)
    }
    var showEndDatePicker by remember {
        mutableStateOf(false)
    }
    var selectedStartDateNum by remember {
        mutableStateOf<Int?>(null)
    }
    var selectedStartDateLabel by remember {
        mutableStateOf<String?>(null)
    }
    var localDateRangeLabel by remember {
        mutableStateOf<String?>(null)
    }
    if (showStartDatePicker) {
        PersianDatePickerDialog(
            onDismissRequest = {
                showStartDatePicker = false
            },
            controller = object : OnDatePickerEvents {
                override fun onConfirmButtonClick(year: Int, month: Int, day: Int) {
                    selectedStartDateNum =
                        year * 10000 + month * 100 + day
                    selectedStartDateLabel =
                        formatPersianDateLabel(
                            year = year,
                            month = month,
                            day = day
                        )

                    showStartDatePicker = false
                    showEndDatePicker = true
                }

                override fun onClose() {
                    showStartDatePicker = false
                }
            }
        )
    }
    if (showEndDatePicker) {
        PersianDatePickerDialog(
            onDismissRequest = {
                showEndDatePicker = false
            },
            controller = object : OnDatePickerEvents {
                override fun onConfirmButtonClick(year: Int, month: Int, day: Int) {
                    val startNum =
                        selectedStartDateNum ?: return

                    val startLabel =
                        selectedStartDateLabel ?: return

                    val endNum =
                        year * 10000 + month * 100 + day

                    val endLabel =
                        formatPersianDateLabel(
                            year = year,
                            month = month,
                            day = day
                        )

                    // مرتب ‌سازی تاریخ‌ها حتی اگر
                    // کاربر تاریخ پایان را زودتر انتخاب کند
                    val rangeStart = minOf(startNum, endNum)
                    val rangeEnd = maxOf(startNum, endNum)

                    localDateRangeLabel =
                        if (startNum <= endNum) {
                            "$startLabel - $endLabel"
                        } else {
                            "$endLabel - $startLabel"
                        }

                    // ارسال بازه به لایه بیرونی
                    onDateRangeSelected(
                        rangeStart,
                        rangeEnd
                    )
                    showEndDatePicker = false
                }

                override fun onClose() {
                    showEndDatePicker = false
                }
            }
        )
    }

    val visibleTotalAmount = state.dailyGroup.sumOf { it.totalAmount }

    val visibleInvoiceCount = state.dailyGroup.sumOf { it.invoices.size }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(color = colors.background),
        contentPadding = PaddingValues(
            end = 16.dp,
            start = 16.dp,
            top = 16.dp,
            bottom = 120.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            InvoiceListHeader(
                onProfileClick = onProfileClick
            )
        }
        item {
            MonthlyInvoiceSummary(
                monthTitle = state.monthTitle,
                monthlyTotal = visibleTotalAmount,
                invoiceCount = visibleInvoiceCount,
                onCustomDateRangeClick = {
                    selectedStartDateNum = null
                    selectedStartDateLabel = null

                    showEndDatePicker = false
                    showStartDatePicker = true
                },
                customDateRange = localDateRangeLabel
                    ?: state.customDateRange
            )
        }
        item {
            InvoiceSearchAndSort(
                query = state.searchQuery,
                onQueryChange = onSearchQueryChange,
                selectedSort = state.selectedSort,
                onSortSelected = onSortSelected
            )
        }
        item {
            InvoicePeriodFilters(
                selectedPeriod = state.selectedPeriod,
                onPeriodSelected = onPeriodSelected
            )
        }
        if (state.availableCategories.isNotEmpty()) {
            item {
                InvoiceCategoryFilter(
                    categories = state.availableCategories,
                    selectedCategory = state.selectedCategory,
                    onCategorySelected = onCategorySelected
                )
            }
        }
        item {
            ActiveInvoiceFilters(
                state = state,
                onClearFilters = onClearFilter
            )
        }
        when {
            state.isLoading -> {
                item {
                    InvoiceLoadingState()
                }
            }

            state.errorMessage != null -> {
                item {
                    ErrorState(
                        message = state.errorMessage,
                        onRetry = onRetry
                    )
                }
            }

            state.dailyGroup.isEmpty() -> {
                item {
                    InvoiceEmptyState(
                        hasAnyInvoices = state.invoices.isNotEmpty(),
                        onClearFilters = onClearFilter
                    )
                }
            }

            else -> {
                items(
                    items = state.dailyGroup,
                    key = { it.dateKey }
                ) { group ->
                    InvoiceDayGroup(
                        group = group,
                        onInvoiceClick = onInvoiceClick,
                        onEditInvoice = onEditInvoice,
                        onDeleteInvoice = onDeleteInvoice
                    )
                }
            }
        }
    }
}

@Composable
private fun InvoiceListHeader(
    onProfileClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                start = 15.dp,
                end = 15.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.avatar_profile
            ),
            contentDescription = "پروفایل کاربری",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = colors.primary,
                    shape = CircleShape
                )
                .clickable(onClick = onProfileClick)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = stringResource(R.string.my_expenses_txt),
                color = colors.textPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.header_desc_txt),
                color = colors.textSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun MonthlyInvoiceSummary(
    monthTitle: String,
    monthlyTotal: Long,
    invoiceCount: Int,
    onCustomDateRangeClick: () -> Unit,
    customDateRange: String?
) {
    val colors = LocalAppColors.current

    Surface(
        shape = AppShapes.Large,
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.primaryDark,
                            colors.primaryDark,
                            colors.primary
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = customDateRange ?: NumberFormatter.formatPersianDigits(stringResource(R.string.monthly_invoices_title) + " " + monthTitle ),
                    fontSize = 14.sp,
                    color = Color.White
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = AppIcons.Calender,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.clickable {
                        onCustomDateRangeClick()
                    }
                )
            }
            Text(
                text = formatInvoiceAmount(monthlyTotal),
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(textDirection = TextDirection.Rtl),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = NumberFormatter.formatPersianDigits(" $invoiceCount " + stringResource(R.string.invoices__count_txt)),
                    color = Color.White,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun InvoiceSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        shape = AppShapes.Medium,
        placeholder = {
            Text(
                text = stringResource(R.string.search_box_placeholder),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
        },
        trailingIcon = {
            Icon(
                imageVector = AppIcons.Search,
                contentDescription = "جست وجو"
            )
        },
        colors = OutlinedTextFieldDefaults.colors(

            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,

            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,

            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.border,

            focusedPlaceholderColor = colors.textSecondary,
            unfocusedPlaceholderColor = colors.textSecondary,

            focusedLeadingIconColor = colors.primary,
            unfocusedLeadingIconColor = colors.textSecondary,

            cursorColor = colors.primary
        )
    )
}

@Composable
private fun InvoicePeriodFilters(
    selectedPeriod: InvoicePeriodFilter,
    onPeriodSelected: (InvoicePeriodFilter) -> Unit
) {
    val colors = LocalAppColors.current

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items(InvoicePeriodFilter.entries.toList()) { period ->
            FilterChip(
                selected = selectedPeriod == period,
                onClick = {
                    onPeriodSelected(period)
                },
                label = {
                    Text(
                        text = stringResource(period.title)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primary.copy(alpha = 0.12f),
                    selectedLabelColor = colors.primary,
                    containerColor = colors.surface,
                    labelColor = colors.textSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedPeriod == period,
                    borderColor = colors.border,
                    selectedBorderColor = colors.primary
                )
            )
        }
    }
}

@Composable
private fun InvoiceCategoryFilter(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    val colors = LocalAppColors.current

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        reverseLayout = true
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = {
                    onCategorySelected(null)
                },
                label = {
                    Text("همه دسته‌ها")
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primary.copy(alpha = 0.16f),
                    selectedLabelColor = colors.primary,
                    containerColor = colors.surface,
                    labelColor = colors.textSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == null,
                    borderColor = colors.border,
                    selectedBorderColor = colors.primary
                )
            )
        }
        items(categories.distinct()) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = {
                    onCategorySelected(category)
                },
                label = {
                    Text(text = category)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primary.copy(alpha = 0.16f),
                    selectedLabelColor = colors.primary,
                    containerColor = colors.surface,
                    labelColor = colors.textSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == category,
                    borderColor = colors.border,
                    selectedBorderColor = colors.primary
                )
            )
        }
    }
}

@Composable
private fun InvoiceDayGroup(
    group: InvoiceDayGroupUiModel,
    onInvoiceClick: (Int) -> Unit,
    onEditInvoice: (Int) -> Unit,
    onDeleteInvoice: (Int) -> Unit
) {
    val colors = LocalAppColors.current

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatInvoiceAmount(group.totalAmount),
                color = colors.primary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = group.dateLabel,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${group.invoices.size} هزینه",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surface
        ) {
            Column(
                Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 4.dp
                )
            ) {
                group.invoices.forEachIndexed { index, invoice ->
                    InvoiceRow(
                        invoice = invoice,
                        onClick = {
                            onInvoiceClick(invoice.id)
                        },
                        onEditInvoice = {
                            onEditInvoice(invoice.id)
                        },
                        onDeleteInvoice = {
                            onDeleteInvoice(invoice.id)
                        }
                    )
                    if (index < group.invoices.lastIndex) {
                        HorizontalDivider(
                            color = colors.border.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceRow(
    invoice: InvoiceListItemUiModel,
    onClick: () -> Unit,
    onEditInvoice: () -> Unit,
    onDeleteInvoice: () -> Unit
) {
    val colors = LocalAppColors.current

    val actionWidth = 144.dp
    val density = LocalDensity.current
    val actionWidthPx = with(density) {
        actionWidth.toPx()
    }
    val offsetX = remember(invoice.id) {
        Animatable(0f)
    }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .pointerInput(actionWidthPx) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            offsetX.snapTo(
                                (offsetX.value + dragAmount)
                                    .coerceIn(-actionWidthPx, 0f)
                            )
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            val targetOffset = if (offsetX.value <= -actionWidthPx * 0.4f) {
                                -actionWidthPx
                            } else {
                                0f
                            }
                            offsetX.animateTo(
                                targetValue = targetOffset,
                                animationSpec = tween(180)
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(180)
                            )
                        }
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier
                .align(AbsoluteAlignment.CenterRight)
                .height(78.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InvoiceSwipeAction(
                title = "ویرایش",
                icon = AppIcons.Edit,
                backgroundColor = colors.editAction,
                onClick = onEditInvoice
            )
            InvoiceSwipeAction(
                title = "حذف",
                icon = AppIcons.Delete,
                backgroundColor = colors.deleteAction,
                onClick = onDeleteInvoice
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        x = offsetX.value.roundToInt(),
                        y = 0
                    )
                }
                .background(
                    color = colors.surface
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatInvoiceAmount(invoice.amount),
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                style = TextStyle(textDirection = TextDirection.Rtl)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = invoice.title,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = invoice.category,
                    //  "${invoice.category} • ${toPersianDigits(invoice.timeLabel)}",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CategoryIcon(
                categoryName = invoice.category
            )
        }
    }
}

@Composable
private fun InvoiceSwipeAction(
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(70.dp)
            .fillMaxHeight()
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color.White,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = title,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
private fun InvoiceEmptyState(
    hasAnyInvoices: Boolean,
    onClearFilters: () -> Unit
) {
    val colors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp)
            .background(
                color = colors.surface,
                shape = AppShapes.Large
            )
            .padding(
                horizontal = 20.dp,
                vertical = 30.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(
                    color = colors.surfaceVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (hasAnyInvoices) {
                    AppIcons.Search
                } else {
                    Icons.AutoMirrored.Filled.ReceiptLong
                },
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = if (hasAnyInvoices) {
                "فاکتوری پیدا نشد"
            } else {
                "هنوز هزینه‌ای ثبت نکرده‌ای"
            },
            color = colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (hasAnyInvoices) {
                "عبارت جست‌وجو یا فیلترهای انتخاب‌شده را تغییر بده."
            } else {
                "هزینه‌های ثبت‌شده در این قسمت نمایش داده می‌شوند."
            },
            color = colors.textSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        if (hasAnyInvoices) {
            TextButton(
                onClick = onClearFilters
            ) {
                Icon(
                    imageVector = Icons.Default.FilterAltOff,
                    contentDescription = null,
                    tint = colors.primary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "پاک کردن فیلترها",
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun InvoiceLoadingState() {
    val colors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 45.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(38.dp),
            color = colors.primary,
            strokeWidth = 3.dp
        )
        Text(
            text = "در حال دریافت هزینه‌ها...",
            fontSize = 13.sp,
            color = colors.textSecondary
        )
    }

}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    val colors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 35.dp)
            .background(
                color = colors.surface,
                shape = RoundedCornerShape(22.dp)
            )
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = colors.error,
            modifier = Modifier.size(42.dp)
        )
        Text(
            text = "مشکلی پیش آمده",
            color = colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = message,
            color = colors.textSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        TextButton(
            onClick = onRetry
        ) {
            Text(
                text = "تلاش مجدد",
                color = colors.primary
            )
        }
    }
}

private fun formatInvoiceAmount(
    amount: Long
): String {
    val formattedAmount = NumberFormat
        .getIntegerInstance(Locale("fa", "IR"))
        .format(amount)

    return "$formattedAmount تومان"
}

private fun formatPersianDateLabel(
    year: Int,
    month: Int,
    day: Int
): String {
    val date = String.format(
        Locale.US,
        "%04d/%02d/%02d",
        year,
        month,
        day
    )

    return buildString {
        date.forEach { char ->
            append(
                if (char in '0'..'9') {
                    ('۰'.code + char.code - '0'.code)
                        .toChar()
                } else {
                    char
                }
            )
        }
    }
}


@Composable
private fun InvoiceSearchAndSort(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedSort: InvoiceSortOption,
    onSortSelected: (InvoiceSortOption) -> Unit
) {
    val colors = LocalAppColors.current

    var expanded by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InvoiceSearchField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.weight(1f)
        )
        Box {
            Surface(
                modifier = Modifier
                    .size(54.dp)
                    .clickable {
                        expanded = true
                    },
                shape = RoundedCornerShape(15.dp),
                color = colors.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.border
                )
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = "مرتب سازی",
                        tint = colors.primary,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                },
                containerColor = colors.surface,
                tonalElevation = 4.dp
            ) {
                InvoiceSortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(option.title),
                                color = colors.textPrimary,
                                fontSize = 14.sp
                            )
                        },
                        trailingIcon = {
                            if (selectedSort == option) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = colors.primary
                                )
                            }
                        },
                        onClick = {
                            onSortSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveInvoiceFilters(
    state: InvoiceListUiState,
    onClearFilters: () -> Unit
) {
    val colors = LocalAppColors.current

    val activeFilters = buildList {
        // بازه دلخواه
        if (state.customDateRange != null) {
            add(state.customDateRange)
        } else if (
            state.selectedPeriod != InvoicePeriodFilter.THIS_MONTH
        ) {
            add(stringResource((state.selectedPeriod.title)))
        }
        // دسته‌بندی
        state.selectedCategory?.let {
            add(it)
        }
        // عبارت جست‌وجو
        if (state.searchQuery.isNotBlank()) {
            add("جست‌وجو: ${state.searchQuery}")
        }
    }

    if (activeFilters.isNotEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onClearFilters,
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterAltOff,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "پاک کردن همه",
                        color = colors.primary,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "فیلترهای فعال",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeFilters) { filter ->
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = colors.surfaceVariant
                    ) {
                        Text(
                            text =filter,
                            color = colors.primary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            )
                        )
                    }
                }
            }
        }
    }
}