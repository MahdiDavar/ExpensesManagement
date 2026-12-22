package com.mahdidavar.expensesmanagement.feature.invoice.presentation.screen

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter
import com.mahdidavar.expensesmanagement.core.design.components.CategoryIcon
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.negare
import com.mahdidavar.expensesmanagement.domain.model.Category
import com.mahdidavar.expensesmanagement.domain.model.CategoryList
import com.mahdidavar.expensesmanagement.core.design.components.dialog.MyConfirmDialog
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.viewModel.AddInvoicesViewModel
import info.alirezaahmadi.persian_date_picker.controller.OnDatePickerEvents
import info.alirezaahmadi.persian_date_picker.view.PersianDatePickerDialog

@Composable
fun AddInvoiceScreen(
    addViewModel: AddInvoicesViewModel = hiltViewModel(),
    invoiceId: Int? = null,
    onBackClick: () -> Unit = {}
) {
    val colors = LocalAppColors.current

    val categories = CategoryList.categoryItems

    val selectedCategory = categories.firstOrNull {
        it.name == addViewModel.category
    }

    var showSubCategoryDialog by remember {
        mutableStateOf(false)
    }
    var showSuccessDialog by remember {
        mutableStateOf(false)
    }
    var datePicker by remember {
        mutableStateOf(false)
    }
    var timePicker by remember {
        mutableStateOf(false)
    }
    val selectedDate = addViewModel.dateFarsi

    LaunchedEffect(invoiceId) {
        invoiceId?.let { id ->
            addViewModel.loadInvoiceForEdit(id)
        }
    }

    LaunchedEffect(addViewModel) {
        addViewModel.success.collect {
            showSuccessDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.background)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExpenseHeader(
            price = addViewModel.price,
            title = if (addViewModel.isEditMode) {
                "ویرایش هزینه"
            } else {
                "افزودن هزینه"
            },
            onPriceChange = addViewModel::onPriceChange,
            onBackClick = onBackClick,
            onDateClick = {}
        )
        SectionTitle(title = "دسته بندی") {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = colors.primary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(state = rememberScrollState(), reverseScrolling = true)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                CategoryRowItem(
                    category = category,
                    selected = addViewModel.category == category.name,
                    onClick = {
                        addViewModel.onCategorySelected(
                            cat = category.name,
                            sub = ""
                        )
                    }
                )
            }
        }
        SubCategoryItem(
            title = addViewModel.subCategory.ifEmpty {
                "انتخاب زیر دسته‌بندی"
            },
            onClick = {
                if (selectedCategory != null) {
                    showSubCategoryDialog = true
                } else {
                    addViewModel.onSubCategoryRequested()
                }
            }
        )
        SectionTitle(title = "توضیحات") {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = colors.primary
            )
        }
        DescriptionField(
            desc = addViewModel.desc,
            onDescChange = {
                if (it.length <= 200)
                    addViewModel.onDescChange(it)
            }
        )
        SectionTitle(title = "تاریخ و زمان") {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = colors.primary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                DateTimeItem(
                    title = "ساعت",
                    value = addViewModel.time.ifEmpty { "انتخاب ساعت" },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = colors.primary
                        )
                    },
                    onClick = {
                        timePicker = true
                    },
                    modifier = Modifier.weight(1f)
                )
                DateTimeItem(
                    title = "تاریخ",
                    value = NumberFormatter.formatPersianDigits(selectedDate) ,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = colors.primary
                        )
                    },
                    onClick = {
                        datePicker = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (addViewModel.errorMessage.isNotEmpty()) {
            Text(
                text = addViewModel.errorMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
        Button(
            onClick = {
                addViewModel.submit()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primaryDark,
                contentColor = Color.White
            ),
            enabled = !addViewModel.isSaving &&
                    !addViewModel.isLoadingInvoice
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text =
                        when {
                            addViewModel.isSaving ->
                                "در حال ذخیره..."

                            addViewModel.isEditMode ->
                                "ذخیره تغییرات"

                            else ->
                                "ثبت هزینه"
                        },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(
            modifier = Modifier
                .height(20.dp)
                .windowInsetsPadding(
                    WindowInsets.navigationBars
                )
        )
    }
    if (addViewModel.isLoadingInvoice) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    colors.background.copy(alpha = 0.75f)
                ),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = colors.primary
            )
        }
    }

    if (showSubCategoryDialog && selectedCategory != null) {
        AlertDialog(
            onDismissRequest = {
                showSubCategoryDialog = false
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "انتخاب زیر دسته‌بندی",
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSubCategoryDialog = false
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "بستن",
                            color = colors.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(selectedCategory.subset) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = index,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = negare,
                                color = colors.textPrimary,
                                style = TextStyle(textDirection = TextDirection.Rtl),
                                modifier = Modifier.clickable {
                                    addViewModel.onSubCategorySelected(index)
                                    showSubCategoryDialog = false
                                }
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 50.dp),
                            thickness = 1.dp,
                            color = colors.border
                        )
                    }
                }
            },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary
        )
    }

    if (datePicker) {
        PersianDatePickerDialog(
            onDismissRequest = { datePicker = false },
            controller = object : OnDatePickerEvents {
                override fun onConfirmButtonClick(
                    year: Int,
                    month: Int,
                    day: Int
                ) {
                    val formattedMonth = month.toString().padStart(2, '0')
                    val formattedDay = day.toString().padStart(2, '0')

                    val formattedDate = "$year/$formattedMonth/$formattedDay"
                    val formattedNum = "$year$formattedMonth$formattedDay".toInt()
                    addViewModel.onDateChange(formattedDate, formattedNum)
                    datePicker = false
                }

                override fun onClose() {
                    datePicker = false
                }

            }
        )
    }

    if (timePicker) {
        val context = LocalContext.current

        DisposableEffect(context) {
            val dialog = TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    val formattedTime = "%02d:%02d".format(hourOfDay, minute)

                    addViewModel.onTimeChange(formattedTime)
                    timePicker = false
                },
                12,
                0,
                true
            )
            dialog.setOnCancelListener {
                timePicker = false
            }
            dialog.setOnShowListener {
                dialog.getButton(TimePickerDialog.BUTTON_POSITIVE)
                    ?.setTextColor(colors.primary.toArgb())

                dialog.getButton(TimePickerDialog.BUTTON_NEGATIVE)
                    ?.setTextColor(colors.primary.toArgb())
            }
            dialog.show()
            onDispose {
                dialog.dismiss()
            }
        }
    }

    if (showSuccessDialog) {
        Dialog(onDismissRequest = {}) {
            MyConfirmDialog {
                showSuccessDialog = false
                if (addViewModel.isEditMode) {
                    onBackClick()
                }
            }
        }
    }

}

@Composable
private fun ExpenseHeader(
    price: String,
    title: String,
    onPriceChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onDateClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = 32.dp,
                    bottomEnd = 32.dp
                )
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.primary,
                        colors.primaryDark,
                        colors.background
                    )
                )
            )
            .padding(
                top = 24.dp,
                bottom = 28.dp
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "بازگشت",
                tint = colors.onPrimary,
                modifier = Modifier
                    .size(32.dp)
                    .clickable {
                        onBackClick()
                    }
            )

            Text(
                text = title,
                color = colors.onPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "انتخاب تاریخ",
                tint = colors.onPrimary,
                modifier = Modifier
                    .size(30.dp)
                    .clickable {
                        onDateClick()
                    }
            )
        }

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        BasicTextField(
            value = price,
            onValueChange = { newValue ->

                if (
                    newValue.all { it.isDigit() } &&
                    newValue.length <= 12
                ) {
                    onPriceChange(newValue)
                }
            },
            visualTransformation = AddInvoiceScreenVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                color = colors.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 52.sp,
                textAlign = TextAlign.Center
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    if (price.isEmpty()) {
                        Text(
                            text = "۰",
                            color = colors.textSecondary,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    innerTextField()
                }
            }
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = "تومان",
            color = colors.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
private fun SectionTitle(
    title: String,
    icon: @Composable () -> Unit
) {
    val colors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
    }
}


@Composable
private fun SubCategoryItem(
    title: String,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(76.dp)
                .clip(
                    shape = RoundedCornerShape(18.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = colors.border,
                    shape = RoundedCornerShape(18.dp)
                )
                .background(
                    color = colors.surface
                )
                .clickable {
                    onClick()
                }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "زیر دسته بندی",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DescriptionField(
    desc: String,
    onDescChange: (String) -> Unit
) {
    val colors = LocalAppColors.current

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(100.dp)
                .clip(
                    shape = RoundedCornerShape(18.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = colors.border,
                    shape = RoundedCornerShape(18.dp)
                )
                .background(color = colors.surface)
                .padding(16.dp)
        ) {
            BasicTextField(
                value = desc,
                onValueChange = onDescChange,
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (desc.isEmpty()) {
                            Text(
                                text = "برای ناهار امروز...",
                                color = colors.textSecondary,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
            Text(
                text = "${desc.length}/200",
                color = colors.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.align(
                    Alignment.BottomStart
                )
            )
        }
    }
}

@Composable
private fun DateTimeItem(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Row(
        modifier = modifier
            .height(80.dp)
            .clip(
                shape = RoundedCornerShape(18.dp)
            )
            .border(
                width = 1.5.dp,
                color = colors.border,
                shape = RoundedCornerShape(18.dp)
            )
            .background(color = colors.surface)
            .clickable {
                onClick()
            }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                color = colors.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 10.dp, top = 8.dp)
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
                Text(
                    text = value,
                    color = colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


@Composable
private fun CategoryRowItem(
    category: Category,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Column(
            modifier = modifier
                .clip(shape = RoundedCornerShape(18.dp))
                .then(
                    if (selected) {
                        Modifier.border(
                            width = 2.dp,
                            color = colors.primary,
                            shape = RoundedCornerShape(18.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .clickable {
                    onClick()
                }
                .padding(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(
                        shape = RoundedCornerShape(50.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides if (selected) {
                        colors.primary
                    } else {
                        colors.border
                    }
                ) {
                    CategoryIcon(
                        categoryName = category.name
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = category.name,
                fontSize = 13.sp,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = if (selected) {
                    colors.primary
                } else {
                    colors.textSecondary
                },
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}


private class AddInvoiceScreenVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        // افزودن جداکننده هزارگان
        val formattedText = originalText
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()

        val offSetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(
                    0,
                    originalText.length
                )
                val separators = (1..safeOffset).count { index ->
                    (originalText.length - index) % 3 == 0 &&
                            index < originalText.length
                }
                return safeOffset + separators
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(
                    0,
                    formattedText.length
                )
                return formattedText
                    .take(safeOffset)
                    .count(Char::isDigit)
                    .coerceIn(0, originalText.length)
            }
        }
        return TransformedText(
            text = AnnotatedString(formattedText),
            offsetMapping = offSetMapping
        )
    }

}