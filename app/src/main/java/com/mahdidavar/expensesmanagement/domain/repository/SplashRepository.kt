package com.mahdidavar.expensesmanagement.domain.repository

interface SplashRepository {
    suspend fun getLoginData(): Boolean
}