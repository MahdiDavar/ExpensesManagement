package com.mahdidavar.expensesmanagement.feature.setting.screen


import android.annotation.SuppressLint
import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.data.local.database.entity.Gender
import com.mahdidavar.expensesmanagement.domain.model.CategoryList
import com.mahdidavar.expensesmanagement.feature.exportData.component.ExportOptionsBottomSheet
import com.mahdidavar.expensesmanagement.feature.exportData.model.ExportFilter
import com.mahdidavar.expensesmanagement.feature.exportData.model.ExportFormat
import com.mahdidavar.expensesmanagement.navigation.BottomNavigation
import com.mahdidavar.expensesmanagement.navigation.Routes
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.feature.exportData.presentation.viewModel.ExportViewModel
import com.mahdidavar.expensesmanagement.feature.setting.presentation.viewModel.SettingViewModel
import com.mahdidavar.expensesmanagement.feature.profile.presentation.viewModel.UserViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

@Composable
fun MySettingScreen(
    navController: NavHostController
) {
    val colors = LocalAppColors.current
    Box {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(color = colors.background),
            contentPadding = PaddingValues(bottom = 80.dp) ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SettingProfile(
                    navController = navController
                )
            }
            item {
                SettingMenu()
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

@Composable
private fun SettingProfile(
    viewModel: UserViewModel = hiltViewModel(),
    settingViewModel: SettingViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val user by viewModel.getUser().collectAsStateWithLifecycle(null)
    val language by settingViewModel.languageState.collectAsStateWithLifecycle()

    val colors = LocalAppColors.current

    CompositionLocalProvider(
        LocalLayoutDirection provides
                if (language == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // اطلاعات اصلی پروفایل
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(
                            width = 3.dp,
                            color = colors.primary
                        ) ,
                        modifier = Modifier.size(56.dp)
                    ) {
                        AsyncImage(
                            model = user?.avatar
                                ?.takeIf { it.isNotBlank() }
                                ?.let { File(it) }
                                ?: R.drawable.avatar_profile,
                            contentDescription = "Profile Image",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = user?.username?.ifBlank { "کاربر" } ?: "کاربر",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "اطلاعات حساب کاربری",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            navController.navigate(Routes.EditProfilePage) {
                                popUpTo(Routes.SettingPage) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(
                    color = colors.border.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(8.dp))
                // اطلاعات شخصی کاربر
                SettingProfileInfoRow(
                    title = stringResource(R.string.email_title),
                    value = user?.email.orEmpty(),
                    icon = Icons.Default.Email
                )
                SettingProfileInfoRow(
                    title = stringResource(R.string.phone_title),
                    value = user?.phone.orEmpty(),
                    icon = Icons.Default.Phone
                )
                SettingProfileInfoRow(
                    title = stringResource(R.string.birthday_title),
                    value = user?.birthday.orEmpty(),
                    icon = Icons.Default.CalendarMonth
                )
                SettingProfileInfoRow(
                    title = stringResource(R.string.gender_title),
                    value = when (user?.gender) {
                        Gender.Male -> "مرد"
                        Gender.Female -> "زن"
                        else -> ""
                    },
                    icon = Icons.Default.Person
                )
            }
        }
    }

}

@SuppressLint("ContextCastToActivity")
@Composable
fun SettingMenu(
    viewModel: SettingViewModel = hiltViewModel(),
    exportViewModel: ExportViewModel = hiltViewModel()
) {
    val activity = LocalContext.current as Activity
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportUiState by exportViewModel.uiState.collectAsStateWithLifecycle()

    val saveExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )
    ) { destinationUri ->
        val sourceFile = exportUiState.generatedFile
        if (destinationUri != null && sourceFile != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val outputStream = context.contentResolver
                            .openOutputStream(destinationUri)
                            ?: throw IOException("امکان ذخیره فایل وجود ندارد.")
                        outputStream.use { output ->
                            sourceFile.inputStream().use { input ->
                                input.copyTo(output)
                            }
                        }
                    }
                }
                result.onSuccess {
                    Toast.makeText(
                        context,
                        "فایل Excel با موفقیت ذخیره شد.",
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure { error ->
                    Toast.makeText(
                        context,
                        error.message ?: "خطا در ذخیره فایل",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/pdf"
        )
    ) { destinationUri ->
        val sourceFile = exportUiState.generatedPdfFile
        if (destinationUri != null && sourceFile != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        check(sourceFile.exists() && sourceFile.isFile) {
                            "فایل PDF پیدا نشد."
                        }

                        val outputStream = context.contentResolver
                            .openOutputStream(destinationUri, "w")
                            ?: throw IOException("امکان ذخیره فایل وجود ندارد.")
                        outputStream.use { output ->
                            sourceFile.inputStream().use { input ->
                                input.copyTo(output)
                            }
                        }
                    }
                }
                result.onSuccess {
                    Toast.makeText(
                        context,
                        "فایل PDF با موفقیت ذخیره شد.",
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure { error ->
                    Toast.makeText(
                        context,
                        error.message ?: "خطا در ذخیره فایل",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    val darkTheme by viewModel.themeStatus.collectAsStateWithLifecycle()
    val language by viewModel.languageState.collectAsStateWithLifecycle()

    val colors = LocalAppColors.current

    var languageExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    var themeExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    var showAboutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showExportFormatSheet by rememberSaveable {
        mutableStateOf(false)
    }

    // نمایش پنجره فیلتر خروجی
    var showExportOptionSheet by rememberSaveable {
        mutableStateOf(false)
    }

    // فرمت انتخاب‌شده
    var selectedExportFormat by remember {
        mutableStateOf<ExportFormat?>(null)
    }

    // اطلاعات فیلتر خروجی
    var exportFilter by remember {
        mutableStateOf(ExportFilter())
    }

    // دریافت دسته‌بندی‌های واقعی برنامه
    val exportCategories = remember {
        CategoryList.categoryItems.map { it.name }
    }

    val appVersion = remember(context) {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
        }.getOrNull() ?: "نامشخص"
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides
                if (language == "fa") LayoutDirection.Rtl
                else LayoutDirection.Ltr
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(horizontal = 5.dp, vertical = 10.dp),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SettingsItem(
                    title = stringResource(R.string.language_setting_title),
                    subtitle = if (language == "fa") "انتخاب زبان رابط کاربری"
                    else "Choose application language",
                    icon = Icons.Default.Language,
                    value = if (language == "fa") "فارسی" else "English",
                    onClick = { languageExpanded = !languageExpanded }
                )
                // گزینه‌های انتخاب زبان
                AnimatedVisibility(
                    visible = languageExpanded,
                    enter = fadeIn(tween(250)) +
                            expandVertically(tween(250)),
                    exit = fadeOut(tween(200)) +
                            shrinkVertically(tween(200))
                )
                {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 52.dp,
                                end = 8.dp,
                                bottom = 8.dp
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceVariant)
                    ) {
                        // زبان فارسی
                        LanguageOptionRow(
                            title = "فارسی",
                            selected = language == "fa",
                            textColor = colors.textPrimary,
                            selectedColor = colors.primary,
                            unselectedColor = colors.textSecondary,
                            onClick = {
                                languageExpanded = false
                                if (language != "fa") {
                                    viewModel.chaneLanguage("fa") {
                                        activity.recreate()
                                    }
                                }
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            color = colors.border
                        )
                        // زبان انگلیسی
                        LanguageOptionRow(
                            title = "English",
                            selected = language == "en",
                            textColor = colors.textPrimary,
                            selectedColor = colors.primary,
                            unselectedColor = colors.textSecondary,
                            onClick = {
                                languageExpanded = false
                                if (language != "en") {
                                    viewModel.chaneLanguage("en") {
                                        activity.recreate()
                                    }
                                }
                            }
                        )
                    }
                }
                Spacer(Modifier.height(15.dp))
                SettingsItem(
                    title = stringResource(R.string.theme_setting_title),
                    subtitle = if (darkTheme) "انتخاب حالت نمایش برنامه"
                    else "Choose application theme",
                    icon = Icons.Default.Palette,
                    value = if (darkTheme) stringResource(R.string.theme_dark_title) else stringResource(
                        R.string.theme_light_title
                    ),
                    onClick = { themeExpanded = !themeExpanded }
                )
                // گزینه‌های انتخاب تم
                AnimatedVisibility(
                    visible = themeExpanded,
                    enter = fadeIn(tween(250)) +
                            expandVertically(tween(250)),
                    exit = fadeOut(tween(200)) +
                            shrinkVertically(tween(200))
                )
                {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 52.dp,
                                end = 8.dp,
                                bottom = 8.dp
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceVariant)
                    ) {
                        // Light theme
                        ThemeOptionRow(
                            title = stringResource(R.string.theme_light_title),
                            selected = !darkTheme,
                            textColor = colors.textPrimary,
                            selectedColor = colors.primary,
                            onClick = {
                                themeExpanded = false
                                if (darkTheme)
                                    viewModel.changeTheme(false)
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            color = colors.border.copy(alpha = 0.5f)
                        )
                        // Dark Theme
                        ThemeOptionRow(
                            title = stringResource(R.string.theme_dark_title),
                            selected = darkTheme,
                            textColor = colors.textPrimary,
                            selectedColor = colors.primary,
                            onClick = {
                                themeExpanded = false
                                if (!darkTheme)
                                    viewModel.changeTheme(true)
                            }
                        )
                    }
                }
                Spacer(Modifier.height(15.dp))
                // عنوان بخش مدیریت مالی
                Text(
                    text = "مدیریت اطلاعات",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                SettingsItem(
                    title = "خروجی گرفتن از اطلاعات",
                    subtitle = "دریافت گزارش در فرمت Excel و PDF",
                    icon = Icons.Default.FileDownload,
                    onClick = { showExportFormatSheet = true }
                )
                Spacer(Modifier.height(24.dp))

                // عنوان بخش درباره برنامه
                Text(
                    text = "درباره برنامه",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))

                // اطلاعات برنامه
                SettingsItem(
                    title = "درباره ExpensesManagement",
                    subtitle = "آشنایی با امکانات برنامه",
                    icon = Icons.Default.Info,
                    onClick = {
                        showAboutDialog = true
                    }
                )

                // نمایش نسخه برنامه
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "نسخه برنامه",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = appVersion,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

    if (showExportFormatSheet) {
        ExportFormatBottomSheet(
            onDismiss = {
                showExportFormatSheet = false
            },
            onFormatSelected = { format ->
                selectedExportFormat = format

                // پاک‌سازی نتیجه خروجی قبلی
                exportViewModel.clearResult()

                showExportFormatSheet = false
                showExportOptionSheet = true

                val message = when (format) {
                    ExportFormat.EXCEL -> "Excel"
                    ExportFormat.PDF -> "PDF"
                }
                Toast.makeText(
                    context,
                    "فرمت $message انتخاب شد؛ تولید فایل در مرحله بعد انجام می‌شود.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (showExportOptionSheet) {
        ExportOptionsBottomSheet(
            currentFilter = exportFilter,
            categories = exportCategories,
            isLoading = exportUiState.isLoading,
            errorMessage = exportUiState.error,
            exportData = exportUiState.exportData,
            showExcelAction = selectedExportFormat == ExportFormat.EXCEL,
            showPdfAction = selectedExportFormat == ExportFormat.PDF,
            isGeneratingExcel = exportUiState.isGeneratingExcel,
            isGeneratingPdf = exportUiState.isGeneratingPdf,
            generateFileName = exportUiState.generatedFile?.name,
            generatePdfFileName = exportUiState.generatedPdfFile?.name,

            onGenerateExcel = {
                exportViewModel.generateExcel()
            },
            onGeneratePdf = {
                exportViewModel.generatePdf()
            },
            onSaveExcel = {
                saveExcelLauncher.launch(
                    exportUiState.generatedFile?.name
                        ?: "ExpensesManagement.xlsx"
                )
            },
            onSavePdf = {
                savePdfLauncher.launch(
                    exportUiState.generatedPdfFile?.name ?: "ExpensesManagement.pdf"
                )
            },
            onDismiss = {
                showExportOptionSheet = false
            },
            onFilterChangeClick = { updatedFilter ->
                exportFilter = updatedFilter

                // جلوگیری از نمایش نتیجه فیلتر قبلی
                exportViewModel.clearResult()
            },
            onApply = {
                // showExportOptionSheet =false

                exportViewModel.prepareExport(exportFilter)
            }
        )
    }

    if (showAboutDialog) {
        AboutAppDialog(
            version = appVersion,
            onDismiss = {
                showAboutDialog = false
            }
        )
    }

}


@Composable
private fun SettingProfileInfoRow(
    title: String,
    value: String,
    icon: ImageVector
) {
    val color = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = color.textSecondary
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value.ifBlank { "ثبت نشده" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = color.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    value: String? = null,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // آیکون تنظیمات
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    color = colors.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))

        // عنوان و توضیحات
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        // مقدار فعلی تنظیمات
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Default.ChevronLeft,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }

}

@Composable
private fun LanguageOptionRow(
    title: String,
    selected: Boolean,
    textColor: Color,
    selectedColor: Color,
    unselectedColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = textColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = selectedColor,
                unselectedColor = unselectedColor
            )
        )
    }
}


@Composable
private fun ThemeOptionRow(
    title: String,
    selected: Boolean,
    textColor: Color,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = textColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = selectedColor,
                unselectedColor = textColor.copy(alpha = 0.6f)
            )
        )
    }
}


@Composable
private fun AboutAppDialog(
    version: String,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(38.dp)
            )
        },
        title = {
            Text(
                text = "ExpensesManagement",
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "مدیریت هوشمند هزینه‌های روزانه و بودجه ماهانه",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(
                    color = colors.border.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "نسخه $version",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "متوجه شدم",
                        color = colors.primary
                    )
                }
            }
        },
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportFormatBottomSheet(
    onDismiss: () -> Unit,
    onFormatSelected: (ExportFormat) -> Unit
) {
    val colors = LocalAppColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 26.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppSpacing.MD,
                    vertical = AppSpacing.SM
                )
        ) {
            Text(
                text = "خروجی گرفتن از اطلاعات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(AppSpacing.XS))
            Text(
                text = "فرمت موردنظر برای تهیه گزارش را انتخاب کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(AppSpacing.LG))

            // خروجی Excel
            SettingsItem(
                title = "Excel",
                subtitle = "فایل قابل ویرایش و مناسب تحلیل اطلاعات",
                icon = Icons.Default.TableChart,
                onClick = {
                    onFormatSelected(ExportFormat.EXCEL)
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp),
                color = colors.border.copy(alpha = 0.5f)
            )


            // خروجی PDF
            SettingsItem(
                title = "PDF",
                subtitle = "گزارش مرتب و مناسب چاپ و اشتراک‌گذاری",
                icon = Icons.Default.PictureAsPdf,
                onClick = {
                    onFormatSelected(ExportFormat.PDF)
                }
            )

            Spacer(Modifier.height(AppSpacing.XL))

        }
    }

}