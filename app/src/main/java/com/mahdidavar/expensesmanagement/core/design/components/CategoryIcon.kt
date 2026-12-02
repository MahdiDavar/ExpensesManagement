package com.mahdidavar.expensesmanagement.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahdidavar.expensesmanagement.domain.model.CategoryList

@Composable
fun CategoryIcon(
    categoryName: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val category = CategoryList.findByName(categoryName)

    val colors = category?.let {
        listOf(
            Color(it.gradientStartColor),
            Color(it.gradientEndColor)
        )
    } ?: listOf(
        Color(0xFF4F6FE8),
        Color(0xFF887AF4)
    )

    Box(
        modifier = modifier
            .size(size)
            .background(
                brush = Brush.linearGradient(colors),
                shape = RoundedCornerShape(13.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (category != null) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.name,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f)
            )
        } else {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = "دسته‌بندی نامشخص",
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}