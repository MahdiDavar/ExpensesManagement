package com.mahdidavar.expensesmanagement.domain.repository

interface LoginRepository {
    suspend fun saveLoginStatus()
}