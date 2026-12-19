package com.mahdidavar.expensesmanagement.core.design.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.core.design.components.SectionTitle

@Composable
fun ChartCard(
    title: String,
    modifier: Modifier = Modifier.Companion,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = LocalAppColors.current

    AppCard(
        modifier = modifier,
        background = colors.surface
    ) {
        SectionTitle(
            title = title,
            color = colors.textPrimary,
            action = action
        )
        Spacer(Modifier.height(AppSpacing.MD))
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun ChartCardPreview() {
    ChartCard(
        title = "گزارشات"
    ) {
    }
}