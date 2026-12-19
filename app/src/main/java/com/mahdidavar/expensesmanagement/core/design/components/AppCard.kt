package com.mahdidavar.expensesmanagement.core.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.mahdidavar.expensesmanagement.core.design.tokens.AppElevation
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing

@Composable
fun AppCard (
    modifier: Modifier = Modifier.Companion,
    background : Color = MaterialTheme.colorScheme.surface,
    contentPadding : PaddingValues = PaddingValues(AppSpacing.MD),
    content : @Composable ColumnScope.()-> Unit
) {
    ElevatedCard(
        modifier = modifier,
        shape = AppShapes.Medium,
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = AppElevation.Small
        ),
        colors = CardDefaults.elevatedCardColors(
            containerColor = background
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppCardPreview() {
AppCard {
    Text("Preview")
}
}