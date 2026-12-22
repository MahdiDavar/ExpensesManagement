package com.mahdidavar.expensesmanagement.feature.auth.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.yekan
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.feature.auth.presentation.viewModel.LoginUiState
import com.mahdidavar.expensesmanagement.feature.auth.presentation.viewModel.LoginViewModel
import com.mahdidavar.expensesmanagement.navigation.Routes
import com.mahdidavar.expensesmanagement.core.design.components.AppLogo

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val colors = LocalAppColors.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val isLoading = loginState == LoginUiState.Loading

    val context = LocalContext.current
    val username = remember { mutableStateOf("") }

    Column(
        modifier = Modifier.Companion
            .fillMaxSize()
            .background(color = colors.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Companion.CenterHorizontally
    ) {
        AppLogo(
            modifier = Modifier.Companion.size(175.dp)
        )
        Spacer(Modifier.Companion.height(22.dp))
        Text(
            text = "به برنامه مدیریت هزینه‌ها خوش آمدید",
            fontWeight = FontWeight.Companion.ExtraBold,
            fontSize = 20.sp,
            color = colors.textPrimary,
            fontFamily = yekan,
            textAlign = TextAlign.Companion.Center
        )
        Spacer(Modifier.Companion.height(8.dp))
        Text(
            text = "برای شروع، نام کاربری خود را وارد کنید",
            fontSize = 13.sp,
            color = colors.textSecondary,
            style = TextStyle(textDirection = TextDirection.Companion.Rtl),
            fontFamily = yekan
        )
        Spacer(Modifier.Companion.height(30.dp))
        CustomLoginTextField(
            state = username,
            placeholder = "نام کاربری خود را وارد کنید",
            onImeAction = {
                if (username.value.isNotBlank() && !isLoading) {
                    keyboardController?.hide()
                    viewModel.login(username.value)
                }
            }
        )
        Spacer(Modifier.Companion.height(40.dp))
        Button(
            onClick = {
                viewModel.login(username.value)
            },
            modifier = Modifier.Companion
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(56.dp),
            enabled = username.value.isNotBlank() && !isLoading,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                disabledContainerColor = colors.primary.copy(alpha = 0.65f),
                disabledContentColor = colors.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 0.dp
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.Companion.size(24.dp),
                    color = colors.onPrimary,
                    strokeWidth = 2.5.dp
                )
            } else {
                Text(
                    text = "ثبت نام",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Companion.Bold,
                    fontFamily = yekan
                )
            }
        }
    }
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            LoginUiState.Idle,
            LoginUiState.Loading -> Unit

            LoginUiState.Success -> {
                try {
                    viewModel.saveData()
                    navController.navigate(Routes.HomePage) {
                        popUpTo(Routes.LoginPage) {
                            inclusive = true
                        }
                    }
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        "ذخیره وضعیت ورود ناموفق بود",
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.resetLoginState()
                }
            }

            is LoginUiState.Error -> {
                Toast.makeText(
                    context,
                    state.message,
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetLoginState()
            }
        }
    }
}


@Composable
private fun CustomLoginTextField(
    state: MutableState<String>,
    error: Boolean = false,
    direction: TextDirection = TextDirection.Companion.Ltr,
    placeholder: String,
    onImeAction: () -> Unit,
    icon: @Composable (() -> Unit)? = null
) {
    val colors = LocalAppColors.current

    TextField(
        value = state.value,
        onValueChange = { input ->
            state.value = input
        },
        singleLine = true,
        isError = error,
        shape = AppShapes.Medium,

        modifier = Modifier.Companion
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .heightIn(56.dp),

        textStyle = TextStyle(
            color = colors.textPrimary,
            fontSize = 14.sp,
            fontFamily = yekan,
            textDirection = direction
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

            focusedIndicatorColor = Color.Companion.Transparent,
            unfocusedIndicatorColor = Color.Companion.Transparent,
            disabledIndicatorColor = Color.Companion.Transparent,
            errorIndicatorColor = Color.Companion.Transparent,

            errorPlaceholderColor = colors.error
        ),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.sp,
                fontFamily = yekan,
                color = colors.textSecondary,
                modifier = Modifier.Companion.fillMaxWidth(),
                style = TextStyle(textDirection = TextDirection.Companion.Rtl)
            )
        },
        trailingIcon = icon,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Companion.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                onImeAction()
            }
        )
    )
}