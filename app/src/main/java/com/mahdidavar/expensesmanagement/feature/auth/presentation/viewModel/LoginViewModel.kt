package com.mahdidavar.expensesmanagement.feature.auth.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.data.local.database.entity.UserEntity
import com.mahdidavar.expensesmanagement.domain.repository.LoginRepository
import com.mahdidavar.expensesmanagement.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _loginState =
        MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState = _loginState.asStateFlow()

    fun login(userName: String) {

        val normalizedUsername = userName.trim()

        if (normalizedUsername.isBlank()) {
            _loginState.value = LoginUiState.Error(
                message = "نام کاربری را وارد کنید"
            )
            return
        }

        if (_loginState.value == LoginUiState.Loading) return

        viewModelScope.launch {

            _loginState.value = LoginUiState.Loading

            try {
                val result = withContext(Dispatchers.IO) {

                    val existingUser = userRepository.getUser().first()

                    when {

                        // هنوز کاربری ثبت نشده است
                        existingUser == null -> {
                            if (userRepository.addUser(
                                    UserEntity(username = normalizedUsername)
                                )
                            ) {
                                LoginUiState.Success
                            } else {
                                LoginUiState.Error("ثبت نام ناموفق بود")
                            }
                        }

                        // نام کاربری با پروفایل موجود مطابقت دارد
                        existingUser.username.equals(
                            normalizedUsername,
                            ignoreCase = true
                        ) -> {
                            LoginUiState.Success
                        }

                        // نام کاربری متفاوت است
                        else -> {
                            LoginUiState.Error(
                                message = "نام کاربری با پروفایل ثبت‌شده مطابقت ندارد"
                            )
                        }
                    }
                }

                _loginState.value = result

            }
            catch (e : CancellationException){
                throw e
            }
            catch (_ : Exception) {
                _loginState.value = LoginUiState.Error(
                    message = "هنگام ورود خطایی رخ داد"
                )
            }
        }
    }

    suspend fun saveData() {
        loginRepository.saveLoginStatus()
    }

    fun resetLoginState() {
        _loginState.value = LoginUiState.Idle
    }
}


sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    object Success : LoginUiState()

    data class Error(
        val message: String
    ) : LoginUiState()
}