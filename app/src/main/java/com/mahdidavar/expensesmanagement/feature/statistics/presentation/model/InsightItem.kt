package com.mahdidavar.expensesmanagement.feature.statistics.presentation.model

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing

@Composable
fun InsightItem(
    insight: StatisticsInsight
) {
    val colors = LocalAppColors.current

    ElevatedCard(
        modifier = Modifier.Companion.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colors.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.Companion
                .fillMaxWidth()
                .padding(AppSpacing.MD),
            verticalAlignment = Alignment.Companion.CenterVertically
        ) {
            Text(
                text = insight.icon,
                fontSize = 28.sp,
                color = colors.textPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.Companion.width(AppSpacing.MD))
            Column(
                modifier = Modifier.Companion.weight(1f),
                horizontalAlignment = Alignment.Companion.CenterHorizontally
            ) {
                Text(
                    text = insight.title,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.Companion.height(AppSpacing.XS))
                Text(
                    text = insight.description,
                    color = colors.textSecondary
                )
            }
        }
    }
}