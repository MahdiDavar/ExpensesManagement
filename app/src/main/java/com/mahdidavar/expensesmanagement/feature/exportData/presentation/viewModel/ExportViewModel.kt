package com.mahdidavar.expensesmanagement.feature.exportData.presentation.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.feature.exportData.domain.ExportExcelGenerator
import com.mahdidavar.expensesmanagement.feature.exportData.domain.ExportPdfGenerator
import com.mahdidavar.expensesmanagement.feature.exportData.domain.GetExportDataUseCase
import com.mahdidavar.expensesmanagement.feature.exportData.model.ExportFilter
import com.mahdidavar.expensesmanagement.feature.exportData.model.ExportUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val getExportDataUseCase: GetExportDataUseCase,
    private val excelGenerator: ExportExcelGenerator,
    private val pdfGenerator : ExportPdfGenerator,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExportUiState())
    val uiState = _uiState.asStateFlow()

    // آماده‌سازی اطلاعات براساس فیلتر انتخاب‌شده
    fun prepareExport(filter: ExportFilter) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isGeneratingExcel = false ,
                    exportData = null,
                    generatedFile = null,
                    error = null
                )
            }
            try {
                // دریافت اطلاعات فیلترشده
                val result = getExportDataUseCase(filter)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        exportData = result,
                        error = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        exportData = null,
                        error = e.message ?: "خطا در آماده‌سازی اطلاعات خروجی"
                    )
                }
            }
        }
    }

    fun generateExcel(){
        // اطلاعات باید قبلاً آماده شده باشند
        val data = _uiState.value.exportData ?: return

        // جلوگیری از اجرای هم‌زمان چند درخواست
        if (
            _uiState.value.isLoading ||
            _uiState.value.isGeneratingExcel ||
            _uiState.value.isGeneratingPdf
        )return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingExcel = true,
                    generatedFile = null,
                    generatedPdfFile = null ,
                    error = null
                )
            }
            try {
                // مسیر پوشه موقت برنامه
                val exportDirectory = File(
                    context.cacheDir,
                    "exports"
                )
                // تولید فایل در پس‌زمینه
                val file = withContext(Dispatchers.IO) {
                    excelGenerator.generate(
                        data = data,
                        outputDirectory = exportDirectory
                    )
                }
                // بررسی فایل تولیدشده
                check(file.exists() && file.isFile && file.length() > 0L ){
                    "فایل Excel به‌درستی تولید نشد."
                }
                _uiState.update {
                    it.copy(
                        isGeneratingExcel = false,
                        generatedFile = file,
                        error = null
                    )
                }
            }catch (e: CancellationException){
                throw e
            }catch (e: Exception){
                _uiState.update {
                    it.copy(
                        isGeneratingExcel = false,
                        generatedFile = null,
                        error = e.message
                            ?: "خطا در ساخت فایل Excel"
                    )
                }
            }
        }
    }

    fun generatePdf(){
        val data = _uiState.value.exportData ?: return

        // جلوگیری از اجرای هم‌زمان عملیات خروجی
        if (
            _uiState.value.isLoading ||
            _uiState.value.isGeneratingExcel ||
            _uiState.value.isGeneratingPdf
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingPdf = true,
                    generatedPdfFile = null,
                    error = null
                )
            }
            try {
                val exportDirectory = File(
                    context.cacheDir,
                    "exports"
                )
                // تولید PDF در پس‌زمینه
                val file = withContext(Dispatchers.IO) {
                    pdfGenerator.generate(
                        data = data,
                        outputDirectory = exportDirectory
                    )
                }
                check(
                    file.exists() && file.isFile && file.length() > 0L
                ){
                    "فایل PDF به‌درستی تولید نشد."
                }
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        generatedPdfFile = file,
                        error = null
                    )
                }
            }catch (e : CancellationException){
                throw e
            } catch (e : Exception){
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        generatedPdfFile = null,
                        error = e.message
                            ?: "خطا در ساخت فایل PDF"
                    )
                }
            }
        }
    }

    // پاک‌سازی نتیجه قبلی
    fun clearResult() {
        _uiState.value = ExportUiState()
    }
}