package com.mahdidavar.expensesmanagement.feature.auth.presentation.viewModel

import androidx.lifecycle.ViewModel
import com.mahdidavar.expensesmanagement.data.repository.SplashRepositoryImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val repository: SplashRepositoryImpl
) : ViewModel() {

    suspend fun userIsLoggedIn(): Boolean {
        return repository.getLoginData()
    }
}