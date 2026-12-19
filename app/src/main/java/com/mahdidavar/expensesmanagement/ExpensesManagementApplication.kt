package com.mahdidavar.expensesmanagement

import android.app.Application
import com.mahdidavar.expensesmanagement.widget.WidgetRefreshObserver
import com.mahdidavar.expensesmanagement.widget.worker.WidgetWorkScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class ExpensesManagementApplication : Application(){

    @Inject
    lateinit var widgetRefreshObserver: WidgetRefreshObserver
    override fun onCreate() {
        super.onCreate()

        // زمان‌بندی اولین به‌روزرسانی خودکار ویجت
        WidgetWorkScheduler.scheduleNextMidnight(this)

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            widgetRefreshObserver.observe()
        }
    }
}