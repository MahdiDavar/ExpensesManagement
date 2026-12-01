package com.mahdidavar.expensesmanagement.repository

import com.mahdidavar.expensesmanagement.data.datastore.DataStoreManager
import com.mahdidavar.expensesmanagement.data.datastore.DataStoreKey
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val dataStoreManager: DataStoreManager
) {
    suspend fun saveLoginStatus() {
        dataStoreManager.saveData {
            it[DataStoreKey.isUserLoggedIn] = true
        }
    }
}