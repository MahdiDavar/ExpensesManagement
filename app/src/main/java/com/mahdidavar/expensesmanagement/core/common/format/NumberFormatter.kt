package com.mahdidavar.expensesmanagement.core.common.format

import android.icu.text.DecimalFormat

object NumberFormatter {
    fun formatPrice(price : Long): String{
        val formatter = DecimalFormat("#,###")
        return formatter.format(price)
    }

    fun formatPersianDigits(value: String): String {
        val persianDigits = charArrayOf(
            '۰', '۱', '۲', '۳', '۴',
            '۵', '۶', '۷', '۸', '۹'
        )

        return value.map { char ->
            if (char in '0'..'9') {
                persianDigits[char - '0']
            } else {
                char
            }
        }.joinToString("")
    }

    fun formatPersianPrice(price: Long): String {
        return formatPersianDigits(formatPrice(price))
    }

    fun formatPersianPrice(value: String): String {
        val normalizedValue = value.replace(",", "")
        val price = normalizedValue.toLongOrNull()
            ?: return formatPersianDigits(value)

        return formatPersianPrice(price)
    }
}