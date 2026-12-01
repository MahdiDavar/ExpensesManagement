package com.mahdidavar.expensesmanagement.navigation

import android.annotation.SuppressLint
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.ui.screens.setting.EditProfile
import com.mahdidavar.expensesmanagement.ui.screens.LoginScreen
import com.mahdidavar.expensesmanagement.ui.screens.report.ReportScreen
import com.mahdidavar.expensesmanagement.ui.screens.SplashScreen
import com.mahdidavar.expensesmanagement.ui.screens.addInvoice.AddInvoiceScreen
import com.mahdidavar.expensesmanagement.ui.screens.budgetScreen.BudgetSection
import com.mahdidavar.expensesmanagement.ui.screens.home.HomeScreenContent
import com.mahdidavar.expensesmanagement.ui.screens.setting.MySettingScreen
import com.mahdidavar.expensesmanagement.ui.screens.showExpenses.ShowInvoiceScreen
import com.mahdidavar.expensesmanagement.ui.theme.DarkBlue
import com.mahdidavar.expensesmanagement.ui.theme.negare


@Composable
fun SetUpNavigation(
    fromWidget: Boolean = false,
    widgetDestination: String? = null,
    widgetInvoiceId: Int = 0
) {
    val navControlling = rememberNavController()
    NavHost(
        navController = navControlling,
        startDestination =
            if (
                fromWidget &&
                (
                        widgetDestination == "INVOICES" ||
                                widgetDestination == "LAST_INVOICE")
            ) {
                Routes.ShowInvoicesPage
            } else {
                Routes.SplashPage
            },
        enterTransition = {
            slideInHorizontally(tween(500)) { fullWidth ->
                -fullWidth
            }
        },
        exitTransition = {
            slideOutHorizontally(tween(500)) { fullWidth ->
                fullWidth
            }
        }
    ) {
        composable<Routes.HomePage> {
            HomeScreenContent(navControlling)
        }
        composable<Routes.ShowInvoicesPage> {
            ShowInvoiceScreen(
                navController = navControlling,
                widgetInvoiceId = widgetInvoiceId,
                onProfileClick = { navControlling.navigate(Routes.EditProfilePage) },
                onEditInvoiceClick = { invoiceId ->
                    navControlling.navigate(
                        Routes.AddInvoicesPage(
                            invoiceId = invoiceId
                        )
                    )
                }
            )
        }
        composable<Routes.SettingPage> {
            MySettingScreen(navControlling)
        }
        composable<Routes.ChartPage> {
            ReportScreen(navControlling)
        }
        composable<Routes.AddInvoicesPage>(
            enterTransition = {
                slideInVertically(tween(500)) { fullHeight ->
                    -fullHeight
                }
            },
            exitTransition = {
                slideOutVertically(
                    tween(500)
                ) { fullHeight ->
                    fullHeight
                }
            }
        )
        { backStackEntry ->
            val route = backStackEntry.toRoute<Routes.AddInvoicesPage>()
            AddInvoiceScreen(
                invoiceId = route.invoiceId,
                onBackClick = { navControlling.popBackStack() }
            )
        }
        composable<Routes.SplashPage> {
            SplashScreen(navControlling)
        }
        composable<Routes.LoginPage> {
            LoginScreen(navController = navControlling)
        }
        composable<Routes.EditProfilePage>(
            enterTransition = {
                slideInVertically(tween(500)) { fullHeight ->
                    -fullHeight
                }
            },
            exitTransition = {
                slideOutVertically(
                    tween(500)
                ) { fullHeight ->
                    fullHeight
                }
            }
        )
        {
            EditProfile(navController = navControlling)
        }
        composable<Routes.BudgetSection> {
            BudgetSection(
                navControlling
            )
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun BottomNavigation(navController: NavController) {

    Card(
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(0.75f)
            .height(58.dp),
        colors = CardDefaults.cardColors(containerColor = DarkBlue),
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
                icon = Icons.Filled.BarChart
            ) {
                navController.navigate(Routes.ChartPage) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
            BottomNavigationItem(
                text = stringResource(R.string.budget_nav_title),
                icon = Icons.Filled.BusinessCenter
            ) {
                navController.navigate(Routes.BudgetSection) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
            Button(
                onClick = {
                    navController.navigate(Routes.AddInvoicesPage()) {
                        popUpTo(Routes.HomePage) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier
                    .size(56.dp)
                    .padding(2.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = DarkBlue
                )
            }
            BottomNavigationItem(
                text = stringResource(R.string.invoices_nav_title),
                icon = Icons.AutoMirrored.Filled.List
            ) {
                navController.navigate(Routes.ShowInvoicesPage) {
                    popUpTo(Routes.HomePage) { inclusive = false }
                    launchSingleTop = true
                }
            }
            BottomNavigationItem(
                text = stringResource(R.string.home_nav_title),
                icon = Icons.Filled.Home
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
private fun BottomNavigationItem(text: String, icon: ImageVector, onClicked: () -> Unit) {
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