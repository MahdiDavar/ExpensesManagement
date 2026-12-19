package com.mahdidavar.expensesmanagement.feature.statistics.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.ChartPeriod
import com.mahdidavar.expensesmanagement.feature.statistics.presentation.model.toPersianName

@Composable
fun PeriodMenu(
    selected: ChartPeriod,
    onSelected: (ChartPeriod) -> Unit ,
    textColor: Color
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box{
        OutlinedButton(
            onClick = {
            expanded = true
        }) {
            Text(
                text = selected.toPersianName() ,
                color = textColor
                )
            Spacer(Modifier.width(AppSpacing.XS))
            Icon(
                imageVector = Icons.Default.ArrowDropDown ,
                contentDescription = null ,
                tint = textColor
            )
        }
        DropdownMenu(
            expanded = expanded ,
            onDismissRequest = {
                expanded = false
            }
        ) {
            ChartPeriod.entries.forEach {period ->
                DropdownMenuItem(
                    text = {
                        Text(text = period.toPersianName())
                    } ,
                    onClick = {
                        onSelected(period)
                        expanded = false
                    }
                )
            }
        }
    }
}