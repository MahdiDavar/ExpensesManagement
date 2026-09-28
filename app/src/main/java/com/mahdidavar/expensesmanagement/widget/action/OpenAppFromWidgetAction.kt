package com.mahdidavar.expensesmanagement.widget.action

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.mahdidavar.expensesmanagement.MainActivity

class OpenAppFromWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val invoiceId = parameters[WidgetInvoiceIdKey] ?:0
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("FROM_WIDGET", true)
            putExtra("WIDGET_DESTINATION" , "LAST_INVOICE")
            putExtra("WIDGET_INVOICE_ID" , invoiceId )
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        context.startActivity(intent)
    }
}