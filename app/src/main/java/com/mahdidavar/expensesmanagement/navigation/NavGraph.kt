package com.mahdidavar.expensesmanagement.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mahdidavar.expensesmanagement.ui.screens.LoginScreen
import com.mahdidavar.expensesmanagement.ui.screens.SplashScreen
import com.mahdidavar.expensesmanagement.ui.screens.addInvoice.AddInvoiceScreen
import com.mahdidavar.expensesmanagement.ui.screens.budgetScreen.BudgetSection
import com.mahdidavar.expensesmanagement.ui.screens.home.HomeScreenContent
import com.mahdidavar.expensesmanagement.ui.screens.report.ReportScreen
import com.mahdidavar.expensesmanagement.ui.screens.setting.EditProfile
import com.mahdidavar.expensesmanagement.ui.screens.setting.MySettingScreen
import com.mahdidavar.expensesmanagement.ui.screens.showExpenses.ShowInvoiceScreen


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
                onProfileClick = { navControlling.navigate(Routes.SettingPage) },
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