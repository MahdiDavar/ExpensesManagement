package com.mahdidavar.expensesmanagement.feature.exportData.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.feature.exportData.domain.ExportData
import com.mahdidavar.expensesmanagement.feature.exportData.model.ExportFilter
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.common.date.PersianDateUtils
import info.alirezaahmadi.persian_date_picker.controller.OnDatePickerEvents
import info.alirezaahmadi.persian_date_picker.view.PersianDatePickerDialog
import java.util.Locale

private enum class ExportDateTarget{
    START ,
    END
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportOptionsBottomSheet(
    currentFilter : ExportFilter,
    categories : List<String>,
    isLoading : Boolean =false ,
    errorMessage : String?=null ,
    exportData: ExportData?=null ,
    showExcelAction : Boolean = false ,
    showPdfAction: Boolean =false ,
    isGeneratingExcel : Boolean = false ,
    isGeneratingPdf : Boolean =false ,
    generateFileName : String? = null ,
    generatePdfFileName : String? = null ,
    onGenerateExcel :()-> Unit = {},
    onGeneratePdf :()-> Unit ={},
    onSaveExcel : ()-> Unit ={} ,
    onSavePdf : ()-> Unit ={} ,
    onDismiss :() -> Unit,
    onFilterChangeClick :(ExportFilter)-> Unit,
    onApply : ()-> Unit
){
    val colors = LocalAppColors.current

    var datePickerTarget by remember {
        mutableStateOf<ExportDateTarget?>(null)
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    val isDateValid = currentFilter.isDateRangeValid()
    val hasSelectedData = currentFilter.hasSelectedData()

    ModalBottomSheet(
        onDismissRequest = onDismiss ,
        containerColor = colors.surface ,
        shape = RoundedCornerShape(
            topStart = 26.dp ,
            topEnd = 26.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = AppSpacing.MD,
                    vertical = AppSpacing.SM
                )
        ) {
            // عنوان
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "تنظیمات خروجی اطلاعات" ,
                    style = MaterialTheme.typography.titleLarge ,
                    fontWeight = FontWeight.Bold ,
                    color = colors.textPrimary
                )
            }
            Spacer(Modifier.height(AppSpacing.XS))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ){
                Text(
                    text = "اطلاعات موردنظر برای گزارش را انتخاب کنید." ,
                    style = MaterialTheme.typography.bodySmall ,
                    color = colors.textSecondary
                )
            }
            Spacer(Modifier.height(AppSpacing.LG))

            // بازه زمانی
            Text(
                text = "بازه زمانی"  ,
                style = MaterialTheme.typography.titleMedium ,
                fontWeight = FontWeight.Bold ,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(AppSpacing.SM))
            Row (
                modifier = Modifier .fillMaxWidth() ,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // تاریخ شروع
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        datePickerTarget = ExportDateTarget.START
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "از تاریخ",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatExportDate(
                                currentFilter.startDate
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // تاریخ پایان
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        datePickerTarget = ExportDateTarget.END
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "تا تاریخ",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatExportDate(
                                currentFilter.endDate
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

                if (isDateValid){
                    Spacer(Modifier.height(AppSpacing.XS))
                    Text(
                        text = "تاریخ شروع نباید بعد از تاریخ پایان باشد." ,
                        color = colors.error ,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(AppSpacing.LG))

                // انتخاب دسته‌بندی
                Text(
                    text =  "دسته‌بندی",
                    style = MaterialTheme.typography.titleMedium ,
                    fontWeight = FontWeight.Bold ,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(AppSpacing.SM))
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded ,
                    onExpandedChange = {
                        categoryExpanded = !categoryExpanded
                    }
                ) {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable) ,
                        value = currentFilter.category ?:  "همه دسته‌بندی‌ها",
                        onValueChange = {} ,
                        readOnly = true ,
                        singleLine = true ,
                        label = {
                            Text(text = "انتخاب دسته‌بندی")
                        } ,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = categoryExpanded
                            )
                        } ,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary ,
                            unfocusedTextColor = colors.textPrimary ,
                            focusedBorderColor = colors.primary ,
                            unfocusedBorderColor = colors.border
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded ,
                        onDismissRequest = {
                            categoryExpanded = false
                        } ,
                        containerColor = colors.surface
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(text = "همه دسته‌بندی‌ها")
                            } ,
                            onClick = {
                                onFilterChangeClick(
                                    currentFilter.copy(category = null)
                                )
                                categoryExpanded =false
                            }
                        )

                        categories.distinct().forEach { category ->
                            DropdownMenuItem(
                                text = {
                                    Text(text = category)
                                } ,
                                onClick = {
                                    onFilterChangeClick(
                                        currentFilter.copy(
                                            category = category
                                        )
                                    )
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(AppSpacing.LG))
                // نوع اطلاعات خروجی
                Text(
                    text = "اطلاعات موردنظر" ,
                    style = MaterialTheme.typography.titleMedium ,
                    fontWeight = FontWeight.Bold ,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(AppSpacing.SM))

                // انتخاب فاکتورها
                ExportOptionSwitch(
                    title =  "فاکتورها",
                    subtitle =  "اطلاعات هزینه‌ها و تراکنش‌ها",
                    checked = currentFilter.includeInvoice ,
                    onCheckedChange = {
                        onFilterChangeClick(
                            currentFilter.copy(
                                includeInvoice = it
                            )
                        )
                    }
                )

                HorizontalDivider(
                    color = colors.border.copy(alpha = 0.5f)
                )

                // انتخاب بودجه‌ها
                ExportOptionSwitch(
                  title =  "بودجه‌ها",
                    subtitle = "سوابق بودجه‌های ماهانه",
                    checked = currentFilter.includeBudget ,
                    onCheckedChange = {
                        onFilterChangeClick(
                            currentFilter.copy(
                                includeBudget = it
                            )
                        )
                    }
                )
                Spacer(Modifier.height(AppSpacing.MD))

                if (!hasSelectedData){
                    Text(
                        text = "حداقل یکی از انواع اطلاعات را انتخاب کنید.",
                        color = colors.error ,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(AppSpacing.LG))

            // نمایش خطا
            if (errorMessage != null){
                Surface(
                    modifier = Modifier.fillMaxWidth() ,
                    shape = RoundedCornerShape(14.dp) ,
                    color = colors.error.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = errorMessage  ,
                        style = MaterialTheme.typography.bodySmall ,
                        color = colors.error ,
                        modifier = Modifier.padding(12.dp)
                    )
                    Spacer(Modifier.height(AppSpacing.MD))
                }
            }
            // نمایش نتیجه آماده‌سازی
            if (exportData != null){
                val hasData = exportData.invoices.isNotEmpty() ||
                        exportData.budget.isNotEmpty()

                Surface(
                    modifier = Modifier.fillMaxWidth() ,
                    shape = RoundedCornerShape(16.dp) ,
                    color = colors.primary.copy(alpha = 0.08f)
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.MD) ,
                        verticalArrangement = Arrangement.spacedBy(8.dp) ,
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically ,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (hasData)  "اطلاعات با موفقیت آماده شد"
                                else  "اطلاعاتی مطابق فیلترها پیدا نشد",
                                color = colors.textPrimary ,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = if (hasData) Icons.Default.CheckCircle
                                else Icons.Default.Info ,
                                contentDescription = null ,
                                tint = colors.primary
                            )
                        }
                        Text(
                            text =  "تعداد فاکتورها: ${exportData.invoices.size}",
                            style = MaterialTheme.typography.bodySmall ,
                            color = colors.textSecondary
                        )
                        Text(
                            text =  "تعداد بودجه‌ها: ${exportData.budget.size}",
                            style = MaterialTheme.typography.bodySmall ,
                            color = colors.textSecondary
                        )
                    }
                }
                Spacer(Modifier.height(AppSpacing.MD))
            }

            if (showExcelAction && exportData != null){
                Spacer(Modifier.height(AppSpacing.SM))
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !isLoading && !isGeneratingExcel,
                    onClick = onGenerateExcel,
                    shape = AppShapes.Large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary
                    )
                ) {
                    if (isGeneratingExcel){
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("در حال ساخت فایل Excel...")
                    } else{
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "ساخت فایل Excel",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (generateFileName != null){
                    Spacer(Modifier.height(AppSpacing.SM))
                    Text(
                        text = "فایل با موفقیت ساخته شد:",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = generateFileName,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(AppSpacing.SM))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth() ,
                        onClick =onSaveExcel ,
                        shape = AppShapes.Large
                    ) {
                        Icon(
                            imageVector = Icons.Default.SaveAlt ,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))

                        Text(text = "ذخیره فایل در دستگاه")
                    }
                }
            }

            if (showPdfAction && exportData != null){
                Spacer(Modifier.height(AppSpacing.SM))
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !isLoading && !isGeneratingExcel && !isGeneratingPdf,
                    onClick = onGeneratePdf,
                    shape = AppShapes.Large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor =Color(0xFFE85D5D)
                    )
                ) {
                    if (isGeneratingPdf){
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("در حال ساخت فایل PDF...")
                    } else{
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "ساخت فایل PDF",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (generatePdfFileName != null){
                    Spacer(Modifier.height(AppSpacing.SM))
                    Text    (
                        text = "فایل با موفقیت ساخته شد:",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = generatePdfFileName,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(AppSpacing.SM))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth() ,
                        onClick = onSavePdf ,
                        shape = AppShapes.Large
                    ) {
                        Icon(
                            imageVector = Icons.Default.SaveAlt ,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))

                        Text(text = "ذخیره فایل در دستگاه")
                    }
                }
            }

                // دکمه ادامه
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = isDateValid && hasSelectedData && !isLoading ,
                    shape = AppShapes.Large ,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary
                    ),
                    onClick = onApply
                ) {
                    if(isLoading){
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White ,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "در حال آماده‌سازی..."
                        )
                    }
                    else {
                        Text(
                            text = "ادامه",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(AppSpacing.MD))
            }
        }
        val activeDateTarget = datePickerTarget
        if (activeDateTarget != null){
            PersianDatePickerDialog(
                onDismissRequest = {
                    datePickerTarget = null
                } ,
                controller = object : OnDatePickerEvents{
                    override fun onConfirmButtonClick(
                        year: Int,
                        month: Int,
                        day: Int
                    ) {
                        // تبدیل تاریخ شمسی به عدد yyyyMMdd
                        val selectedDate = PersianDateUtils.toDateNumber(
                            year = year ,
                            month = month ,
                            day = day
                        )

                        // تعیین تاریخ شروع یا پایان
                        val updatedFilter = when(activeDateTarget){
                            ExportDateTarget.START -> {
                                currentFilter.copy(
                                    startDate = selectedDate
                                )
                            }
                            ExportDateTarget.END -> {
                                currentFilter.copy(
                                    endDate = selectedDate
                                )
                            }
                        }
                        onFilterChangeClick(updatedFilter)
                        datePickerTarget = null
                    }

                    override fun onClose() {
                        datePickerTarget = null
                    }

                }
            )
        }
    }


@Composable
fun ExportOptionSwitch(
    title : String ,
    subtitle : String ,
    checked : Boolean ,
    onCheckedChange : (Boolean)-> Unit
) {
    val colors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onCheckedChange(!checked)
            }
            .padding(vertical = AppSpacing.SM) ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title ,
                style = MaterialTheme.typography.bodyMedium ,
                fontWeight = FontWeight.SemiBold ,
                color = colors.textPrimary
            )
            Text(
                text = subtitle ,
                style = MaterialTheme.typography.bodySmall ,
                color = colors.textSecondary
            )
        }
        Switch(
            checked = checked ,
            onCheckedChange = onCheckedChange
        )
    }
}


private fun formatExportDate(date : Int?): String{
    if (date == null) {
        return "بدون محدودیت"
    }
    val year = date / 10000
    val month = (date / 100) % 100
    val day = date % 100

    return "%04d/%02d/%02d".format(
        Locale.US,
        year,
        month,
        day
    )
}