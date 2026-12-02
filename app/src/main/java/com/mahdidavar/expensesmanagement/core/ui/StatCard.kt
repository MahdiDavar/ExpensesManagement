package com.mahdidavar.expensesmanagement.core.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.presentation.model.StatCardModel
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors

@Composable
fun StatCard(
    model: StatCardModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    AppCard(
        modifier = modifier,
        background = colors.surface
    ) {
        Icon(
            imageVector = model.icon,
            contentDescription = null,
            tint = model.iconColor,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(AppSpacing.SM))
        Text(
            text = model.value ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )
        Spacer(Modifier.height(AppSpacing.XS))
        Text(
            text = model.title,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}