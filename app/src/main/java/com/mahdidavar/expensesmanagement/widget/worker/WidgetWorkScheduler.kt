package com.mahdidavar.expensesmanagement.widget.worker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object WidgetWorkScheduler {
    private const val WORK_NAME = "expense_widget_daily_refresh"

    fun scheduleNextMidnight (context: Context){

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY , 0)
            set(Calendar.MINUTE , 0)
            set(Calendar.SECOND , 0)
            set(Calendar.MILLISECOND , 0)
            add(Calendar.DAY_OF_MONTH , 1)
        }
        val delay = calendar.timeInMillis - System.currentTimeMillis()

        val workRequest = OneTimeWorkRequestBuilder<ExpenseWidgetWorker>()
            .setInitialDelay(delay , TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME ,
            ExistingWorkPolicy.REPLACE ,
            workRequest
        )
    }

}