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
import com.mahdidavar.expensesmanagement.feature.auth.screen.LoginScreen
import com.mahdidavar.expensesmanagement.feature.auth.screen.SplashScreen
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.screen.AddInvoiceScreen
import com.mahdidavar.expensesmanagement.feature.budget.screen.BudgetSection
import com.mahdidavar.expensesmanagement.feature.home.presentation.screen.HomeScreenContent
import com.mahdidavar.expensesmanagement.feature.statistics.screen.ChartScreen
import com.mahdidavar.expensesmanagement.feature.profile.screen.EditProfile
import com.mahdidavar.expensesmanagement.feature.setting.screen.MySettingScreen
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.screen.ShowInvoiceScreen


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
            ChartScreen(navControlling)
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