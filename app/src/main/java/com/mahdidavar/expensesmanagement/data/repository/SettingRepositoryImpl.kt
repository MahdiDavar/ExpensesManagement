package com.mahdidavar.expensesmanagement.data.repository

import com.mahdidavar.expensesmanagement.data.local.datastore.DataStoreManager
import com.mahdidavar.expensesmanagement.domain.repository.SettingRepository
import javax.inject.Inject

class SettingRepositoryImpl @Inject constructor(
    private val dataStoreManager: DataStoreManager
) : SettingRepository {
    override val themeFlow = dataStoreManager.themeFlow
    override val languageFlow = dataStoreManager.languageFlow

    override suspend fun saveLanguage(language: String) {
        dataStoreManager.saveLanguage(language)
    }

    override suspend fun saveTheme(isDark: Boolean) {
        dataStoreManager.saveTheme(isDark)
    }
}