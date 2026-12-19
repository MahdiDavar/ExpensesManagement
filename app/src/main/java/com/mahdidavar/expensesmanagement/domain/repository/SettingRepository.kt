package com.mahdidavar.expensesmanagement.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingRepository {
    val themeFlow : Flow<Boolean>
    val languageFlow : Flow<String>

    suspend fun saveLanguage(language : String)

    suspend fun saveTheme(isDark : Boolean)
}