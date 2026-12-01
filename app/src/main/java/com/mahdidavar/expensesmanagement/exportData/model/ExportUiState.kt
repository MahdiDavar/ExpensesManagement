package com.mahdidavar.expensesmanagement.exportData.model

import com.mahdidavar.expensesmanagement.exportData.domain.ExportData
import java.io.File

data class ExportUiState(
    val isLoading : Boolean = false ,
    val isGeneratingExcel : Boolean = false ,
    val isGeneratingPdf : Boolean = false ,

    val exportData: ExportData? = null ,

    val generatedFile : File? =null ,
    val generatedPdfFile : File? =null ,

    val error : String? = null
)