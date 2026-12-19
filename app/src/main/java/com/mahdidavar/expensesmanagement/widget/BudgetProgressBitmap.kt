package com.mahdidavar.expensesmanagement.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface


fun createBudgetProgressBitmap(
    progress : Float ,
    progressColor : Int ,
    sizePx : Int = 240
): Bitmap{
    val bitmap = Bitmap.createBitmap(
        sizePx,
        sizePx,
        Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)

    val center = sizePx / 2f
    val ringStrokeWidth = 20f
    val radius = center - ringStrokeWidth

    val circleRect = RectF(
        center - radius,
        center - radius,
        center + radius,
        center + radius
    )

    // حلقه پس زمینه
    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(65, 255, 255, 255)
        style = Paint.Style.STROKE
        this.strokeWidth = ringStrokeWidth
    }

    canvas.drawCircle(
        center,
        center,
        radius,
        trackPaint
    )

    // حلقه پیشرفت
    val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = progressColor
        style = Paint.Style.STROKE
        this.strokeWidth = ringStrokeWidth
        strokeCap = Paint.Cap.ROUND
    }

    val safeProgress = progress.coerceIn(0f, 1f)

    canvas.drawArc(
        circleRect,
        -90f,
        360f * safeProgress,
        false,
        progressPaint
    )
/*
    // درصد داخل حلقه
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 46f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(
            Typeface.DEFAULT,
            Typeface.BOLD
        )
    }

    val percentage = "${(safeProgress * 100).toInt()}%"

    canvas.drawText(
        percentage,
        center,
        center - 12f ,
        progressPaint
    )

    // عنوان بودجه ماهانه
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 25f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(
            Typeface.DEFAULT ,
            Typeface.BOLD
        )
    }

    canvas.drawText(
        "بودجه ماهانه",
        center ,
        center + 42f ,
        titlePaint
    )
    */

    return bitmap
}