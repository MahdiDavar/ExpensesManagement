package com.mahdidavar.expensesmanagement.repository

import com.mahdidavar.expensesmanagement.data.datastore.DataStoreKey
import com.mahdidavar.expensesmanagement.data.datastore.DataStoreManager
import javax.inject.Inject

class SplashRepository @Inject constructor(
    private val dataStoreManager: DataStoreManager
) {
    suspend fun getLoginData(): Boolean {
        return dataStoreManager.getData(DataStoreKey.isUserLoggedIn) ?: false
    }
}