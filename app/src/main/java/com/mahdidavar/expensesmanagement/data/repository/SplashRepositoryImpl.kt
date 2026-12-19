package com.mahdidavar.expensesmanagement.data.repository

import com.mahdidavar.expensesmanagement.data.local.datastore.DataStoreKey
import com.mahdidavar.expensesmanagement.data.local.datastore.DataStoreManager
import com.mahdidavar.expensesmanagement.domain.repository.SplashRepository
import javax.inject.Inject

class SplashRepositoryImpl @Inject constructor(
    private val dataStoreManager: DataStoreManager
): SplashRepository {
    override suspend fun getLoginData(): Boolean {
        return dataStoreManager.getData(DataStoreKey.isUserLoggedIn) ?: false
    }
}