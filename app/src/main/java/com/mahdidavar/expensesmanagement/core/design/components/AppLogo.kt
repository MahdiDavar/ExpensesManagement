package com.mahdidavar.expensesmanagement.core.design.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.mahdidavar.expensesmanagement.R

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    contentDescription: String = "لوگوی ExpensesManagement"
) {
    Image(
        painter = painterResource(R.drawable.expenses_logo),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}