package com.mahdidavar.expensesmanagement.ui.screens.setting

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.data.local.database.entity.Gender
import com.mahdidavar.expensesmanagement.data.local.database.entity.UserEntity
import com.mahdidavar.expensesmanagement.ui.screens.dialogs.MyConfirmDialog
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.negare
import com.mahdidavar.expensesmanagement.core.design.theme.yekan
import com.mahdidavar.expensesmanagement.viewModel.SettingViewModel
import com.mahdidavar.expensesmanagement.viewModel.UserViewModel
import info.alirezaahmadi.persian_date_picker.controller.OnDatePickerEvents
import info.alirezaahmadi.persian_date_picker.view.PersianDatePickerDialog
import java.io.File

@SuppressLint("UnrememberedMutableState")
@Composable
fun EditProfile(
    viewModel: UserViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val user by viewModel.getUser().collectAsStateWithLifecycle(initialValue = null)
    LaunchedEffect(user?.id) {
        user?.let { currentUser ->
            viewModel.loadUserData(currentUser)
        }
    }

    val colors = LocalAppColors.current
    val context = LocalContext.current

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            user?.let {
                viewModel.saveUserAvatar(
                    uri = uri,
                    userId = it.id
                )
            } ?: Toast.makeText(
                context,
                "اطلاعات کاربر در دسترس نیست",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.avatarUpdateResult.collect { success ->
            Toast.makeText(
                context,
                if (success) "عکس پروفایل با موفقیت ذخیره شد"
                else "ذخیره عکس پروفایل ناموفق بود",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EditProfileHeader(
            user = user,
            isAvatarUpdating = viewModel.isUpdatingAvatar,
            onAvatarClick = {
                if (!viewModel.isUpdatingAvatar) {
                    avatarPicker.launch(
                        arrayOf("image/*")
                    )
                }
            }
        )
        Spacer(Modifier.height(20.dp))
        FormApp(
            viewModel = viewModel,
            username = viewModel.username,
            onUsernameChanged = viewModel::onUsernameChange,
            phone = viewModel.phone,
            onPhoneChanged = viewModel::onPhoneChange,
            email = viewModel.email,
            onEmailChanged = viewModel::onEmailChange,
            birthday = viewModel.birthday,
            onBirthdayChanged = viewModel::onBirthdayChange,
            gender = viewModel.gender,
            onGenderChanged = viewModel::onGenderChange,
            onDismiss = {
                navController.popBackStack()
            }
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun EditProfileHeader(
    user: UserEntity?,
    isAvatarUpdating: Boolean,
    onAvatarClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(
                RoundedCornerShape(
                    bottomEnd = 32.dp,
                    bottomStart = 32.dp
                )
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.primaryDark,
                        colors.primary
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onPrimary,
                fontFamily = yekan
            )
            Spacer(Modifier.height(15.dp))

            // Profile Image
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(
                        width = 3.dp,
                        color = colors.surface,
                        shape = CircleShape
                    )
                    .clickable(
                        enabled = !isAvatarUpdating,
                        onClick = onAvatarClick
                    ),
                contentAlignment = Alignment.Center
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
                if (isAvatarUpdating) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                    }
                }
                // Camera Button
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.primaryDark)
                        .border(
                            2.dp,
                            colors.surface,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Change Profile Image",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = user?.username ?: stringResource(R.string.username_default),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimary,
                fontFamily = negare
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "برای تغییر عکس لمس کنید",
                fontSize = 11.sp,
                color = colors.onPrimary.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun CustomTextField(
    state: String,
    onStateChange: (String) -> Unit,
    error: Boolean = false,
    placeholder: String,
    type: KeyboardType = KeyboardType.Text,
    icon: @Composable (() -> Unit)? = null
) {
    val colors = LocalAppColors.current

    TextField(
        value = state,
        onValueChange = onStateChange,
        singleLine = true,
        isError = error,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .heightIn(min = 56.dp),
        textStyle = TextStyle(
            color = colors.textPrimary,
            fontSize = 14.sp,
            fontFamily = yekan
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            errorContainerColor = colors.surface,

            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,

            focusedPlaceholderColor = colors.textSecondary,
            unfocusedPlaceholderColor = colors.textSecondary,

            cursorColor = colors.primary,
            errorCursorColor = colors.error,

            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,

            errorPlaceholderColor = colors.error,
        ),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.sp,
                fontFamily = yekan,
                modifier = Modifier.fillMaxWidth(),
                color = colors.textSecondary
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = type),
        trailingIcon = icon
    )
}

@SuppressLint("UnrememberedMutableState")
@Composable
fun FormApp(
    viewModel: UserViewModel = hiltViewModel(),
    settingViewModel: SettingViewModel = hiltViewModel(),
    username: String,
    onUsernameChanged: (String) -> Unit,
    email: String,
    onEmailChanged: (String) -> Unit,
    phone: String,
    onPhoneChanged: (String) -> Unit,
    birthday: String,
    onBirthdayChanged: (String) -> Unit,
    gender: Gender,
    onGenderChanged: (Gender) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current

    val language by settingViewModel.languageState.collectAsStateWithLifecycle()
    var showSuccess by remember { mutableStateOf(false) }
    val success = viewModel.success
    var birthdayPicker by remember { mutableStateOf(false) }
    var stateNameError by remember { mutableStateOf(false) }

    CompositionLocalProvider(
        LocalLayoutDirection provides
                if (language == "fa") LayoutDirection.Rtl
                else LayoutDirection.Ltr
    ) {
        ProfileFieldLabel(
            text = stringResource(R.string.username_title),
            textColor = colors.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        CustomTextField(
            state = username,
            onStateChange = { value ->
                onUsernameChanged(value)
                if (value.isNotBlank()) {
                    stateNameError = false
                }
            },
            error = stateNameError,
            placeholder = stringResource(R.string.placeholder_username)
        )
        if (stateNameError) {
            Text(
                text = "نام کاربری نمی‌تواند خالی باشد",
                color = colors.error,
                fontSize = 11.sp,
                fontFamily = yekan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        ProfileFieldLabel(
            text = stringResource(R.string.phone_title),
            textColor = colors.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        CustomTextField(
            state = phone,
            onStateChange = onPhoneChanged,
            placeholder = stringResource(R.string.placeholder_phone_number),
            type = KeyboardType.Number
        )
        Spacer(Modifier.height(18.dp))
        ProfileFieldLabel(
            text = stringResource(R.string.email_title),
            textColor = colors.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        CustomTextField(
            state = email,
            onStateChange = onEmailChanged,
            placeholder = stringResource(R.string.placeholder_email),
            type = KeyboardType.Email
        )
        Spacer(Modifier.height(18.dp))
        ProfileFieldLabel(
            text = stringResource(R.string.birthday_title),
            textColor = colors.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        CustomTextField(
            state = birthday,
            onStateChange = onBirthdayChanged,
            placeholder = stringResource(R.string.placeholder_birthday),
            icon = {
                IconButton({
                    birthdayPicker = true
                }) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = colors.textPrimary
                    )
                }
            })
        Spacer(Modifier.height(18.dp))
        ProfileFieldLabel(
            text = stringResource(R.string.gender_title),
            textColor = colors.textPrimary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileGenderOption(
                title = stringResource(R.string.male_title),
                selected = gender == Gender.Male,
                onClick = {
                    onGenderChanged(Gender.Male)
                },
                modifier = Modifier.weight(1f)
            )
            ProfileGenderOption(
                title = stringResource(R.string.female_title),
                selected = gender == Gender.Female,
                onClick = {
                    onGenderChanged(Gender.Female)
                },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(18.dp))
        ProfileSaveButton(
            text = stringResource(R.string.save_button),
            isLoading = viewModel.isUpdating
        ) {
            if (username.isBlank()) {
                stateNameError = true
            } else {
                viewModel.submitUpdate()
                onDismiss()
            }
        }

        LaunchedEffect(Unit) {
            success.collect {
                showSuccess = it
            }
        }

        LaunchedEffect(viewModel) {
            viewModel.updateError.collect { error ->
                Toast.makeText(
                    context,
                    error,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        if (birthdayPicker) PersianDatePickerDialog(
            onDismissRequest = { birthdayPicker = false },
            controller = object : OnDatePickerEvents {
                override fun onConfirmButtonClick(
                    year: Int, month: Int, day: Int
                ) {
                    val formattedMonth = month.toString().padStart(2, '0')
                    val formattedDay = day.toString().padStart(2, '0')

                    val picked = "$year/$formattedMonth/$formattedDay"
                    onBirthdayChanged(picked)
                    birthdayPicker = false
                }

                override fun onClose() {
                    birthdayPicker = false
                }
            })
        if (showSuccess) {
            Dialog(onDismissRequest = {}) {
                MyConfirmDialog { showSuccess = false }
            }
        }
    }
}

@Composable
private fun ProfileFieldLabel(
    text: String,
    textColor: Color
) {
    Text(
        text = "$text :",
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = yekan,
        color = textColor
    )
}


@Composable
private fun ProfileGenderOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) colors.primaryDark
                else colors.surface
            )
            .border(
                width = 1.dp,
                color = if (selected) colors.primaryDark else colors.border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .border(
                    width = 2.dp,
                    color = if (selected) colors.onPrimary else colors.textSecondary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(
                            colors.onPrimary,
                            CircleShape
                        )
                )
            }
        }
        Spacer(Modifier.width(9.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = yekan,
            color = if (selected) colors.onPrimary
            else colors.textPrimary
        )
    }
}

@Composable
private fun ProfileSaveButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.primary.copy(alpha = 0.7f),
            disabledContentColor = colors.onPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = colors.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 15.sp,
                fontFamily = yekan,
                fontWeight = FontWeight.Bold
            )
        }
    }

}