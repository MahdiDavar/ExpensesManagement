package com.mahdidavar.expensesmanagement.widget.data

import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object ExpensesWidgetKeys {
    val USERNAME = stringPreferencesKey("username")
    val CURRENT_DATE = stringPreferencesKey("current_date")
    val CURRENT_WEEK_DAY = stringPreferencesKey("current_week_day")
    val TOTAL_BUDGET = longPreferencesKey("total_budget")
    val SPENT_AMOUNT = longPreferencesKey("spent_amount")
    val REMAINING_AMOUNT = longPreferencesKey("remaining_amount")
    val PROGRESS = floatPreferencesKey("progress")
    val LAST_TITLE = stringPreferencesKey("last_title")
    val LAST_PRICE = longPreferencesKey("last_price")
    val LAST_INVOICE_ID = intPreferencesKey("last_invoice_id")
    val WARNING_TYPE = stringPreferencesKey("warning_type")
}