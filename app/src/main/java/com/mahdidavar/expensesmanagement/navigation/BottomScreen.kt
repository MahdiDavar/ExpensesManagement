package com.mahdidavar.expensesmanagement.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.design.icons.AppIcons
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.negare

@Composable
fun BottomNavigation(navController: NavController) {
    val colors = LocalAppColors.current

    Card(
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(0.75f)
            .height(58.dp),
        colors = CardDefaults.cardColors(containerColor = colors.navigationBar),
        elevation = CardDefaults.cardElevation(8.dp),
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavigationItem(
                text = stringResource(R.string.chart_nav_title),
                icon = AppIcons.Chart
            ) {
                navController.navigate(Routes.ChartPage) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
            BottomNavigationItem(
                text = stringResource(R.string.budget_nav_title),
                icon = AppIcons.Budget
            ) {
                navController.navigate(Routes.BudgetSection) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(
                        color = colors.primaryDark
                    )
                    .clickable {
                        navController.navigate(Routes.AddInvoicesPage()) {
                            popUpTo(Routes.HomePage) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(45.dp)
                )
            }
            BottomNavigationItem(
                text = stringResource(R.string.invoices_nav_title),
                icon = AppIcons.Lists
            ) {
                navController.navigate(Routes.ShowInvoicesPage) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
            BottomNavigationItem(
                text = stringResource(R.string.home_nav_title),
                icon = AppIcons.Home
            ) {
                navController.navigate(Routes.HomePage) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
        }
    }
}

@Composable
private fun BottomNavigationItem(
    text: String,
    icon: ImageVector,
    onClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClicked)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = negare,
            color = Color.White
        )
    }
}