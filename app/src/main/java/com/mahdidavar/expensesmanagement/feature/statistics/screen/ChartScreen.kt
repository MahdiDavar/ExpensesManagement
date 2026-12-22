package com.mahdidavar.expensesmanagement.feature.statistics.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.mahdidavar.expensesmanagement.navigation.BottomNavigation

@Composable
fun ChartScreen(
    navController: NavHostController
) {
    Box {
        Column(
            modifier = Modifier.Companion.fillMaxSize(),
            horizontalAlignment = Alignment.Companion.CenterHorizontally
        ) {
            StatisticScreen()
        }
    }
    Box(
        modifier = Modifier.Companion
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.Companion.navigationBars),
        contentAlignment = Alignment.Companion.BottomCenter
    ) {
        BottomNavigation(navController)
    }
}