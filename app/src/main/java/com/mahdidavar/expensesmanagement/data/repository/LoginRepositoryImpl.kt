package com.mahdidavar.expensesmanagement.data.repository

import com.mahdidavar.expensesmanagement.data.local.datastore.DataStoreKey
import com.mahdidavar.expensesmanagement.data.local.datastore.DataStoreManager
import com.mahdidavar.expensesmanagement.domain.repository.LoginRepository
import javax.inject.Inject

class LoginRepositoryImpl @Inject constructor(
    private val dataStoreManager: DataStoreManager
) : LoginRepository{
    override suspend fun saveLoginStatus() {
        dataStoreManager.saveData {
            it[DataStoreKey.isUserLoggedIn] = true
        }
    }
}