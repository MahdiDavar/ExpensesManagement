package com.mahdidavar.expensesmanagement.widget.worker

import android.content.Context
import com.mahdidavar.expensesmanagement.widget.data.ExpenseWidgetUpdater
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.android.EntryPointAccessors
import kotlin.jvm.java

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetWorkerEntryPoint{
    fun expenseWidgetUpdater(): ExpenseWidgetUpdater
}

class ExpenseWidgetWorker(
    context: Context ,
    params : WorkerParameters
) : CoroutineWorker(context , params){
    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext ,
                WidgetWorkerEntryPoint::class.java
            )
            val updater = entryPoint.expenseWidgetUpdater()

            updater.refresh()

            // زمان‌بندی به‌روزرسانی روز بعد
            WidgetWorkScheduler.scheduleNextMidnight(applicationContext)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}