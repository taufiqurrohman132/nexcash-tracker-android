package com.monic.app.core.navigations

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.monic.app.feature.account.presentation.addedit.form.AddEditInfoAccountScreen
import com.monic.app.feature.account.presentation.addedit.typeoption.AddEditTypeAccountScreen
import com.monic.app.feature.account.presentation.detail.DetailAccountScreen
import com.monic.app.feature.account.presentation.main.AccountAssetScreen
import com.monic.app.feature.budgets.presentation.addedit.AddEditBudgetScreen
import com.monic.app.feature.budgets.presentation.editmultiple.EditPresentageBudgetScreen
import com.monic.app.feature.category.presentation.addnew.AddCategoryScreen
import com.monic.app.feature.category.presentation.delete.DeleteCategoryScreen
import com.monic.app.feature.category.presentation.detail.DetailCategoryScreen
import com.monic.app.feature.category.presentation.main.CategoryScreen
import com.monic.app.feature.category.presentation.subcategorylist.SubCategoryListScreen
import com.monic.app.feature.dashboard.presentation.ui.DashboardScreen
import com.monic.app.feature.notification.presentation.edit.NotificationEditScreen
import com.monic.app.feature.notification.presentation.main.NotificationScreen
import com.monic.app.feature.settings.presentation.currency.CurrencySettingsScreen
import com.monic.app.feature.settings.presentation.language.LanguageSettingsScreen
import com.monic.app.feature.settings.presentation.main.SettingsScreen
import com.monic.app.feature.statistics.presentation.main.StatistikScreen
import com.monic.app.feature.transaction.presentation.addnew.AddEditTransactionScreen
import com.monic.app.feature.transaction.presentation.alltransactions.AllTransactionsScreen
import com.monic.app.feature.transaction.presentation.detail.DetailTransactionScreen
import com.monic.app.feature.transaction.presentation.main.TransactionScreen

@Composable
fun NavigationStack(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {

    NavHost(
        navController = navController,
        startDestination = Route.HomeRoute.Main,
        modifier = modifier,
    ) {
        composable<Route.HomeRoute.Main> {
            DashboardScreen(
                navController = navController,
            )
        }

        composable<Route.TransactionRoute.Detail> {
            DetailTransactionScreen(
                navController = navController,
            )
        }

        composable<Route.TransactionRoute.AddEdit> {
            AddEditTransactionScreen(
                navController = navController,
            )
        }

        composable<Route.TransactionRoute.Main> {
            TransactionScreen(
                navController = navController,
            )
        }

        // Satu layar untuk semua titik "Lihat Semua" (by kategori/akun/tanpa filter)
        composable<Route.TransactionRoute.All> {
            AllTransactionsScreen(
                navController = navController,
            )
        }


        //CATEGORY

        composable<Route.CategoryRoute.Main> {
            CategoryScreen(
                navController = navController,
            )
        }

        composable<Route.CategoryRoute.Detail> {
            DetailCategoryScreen(
                navController = navController,
            )
        }

        composable<Route.CategoryRoute.AddNew> {
            AddCategoryScreen(
                navController = navController,
            )
        }
        composable<Route.CategoryRoute.Delete> {
            DeleteCategoryScreen(
                navController = navController,
            )
        }
        composable<Route.CategoryRoute.SubCategoryList> {
            SubCategoryListScreen(
                navHostController = navController,
            )
        }



        composable<Route.BudgetRoute.AddEdit> {
            AddEditBudgetScreen(
                navController = navController,
            )
        }

        composable<Route.BudgetRoute.EditMultiple> {
            EditPresentageBudgetScreen(
                navController = navController,
            )
        }


        composable<Route.StatisticRoute.Main> {
            StatistikScreen(
                navController = navController,
            )
        }





        composable<Route.AccountRoute.Main> {
            AccountAssetScreen(navController = navController)
        }
        composable<Route.AccountRoute.Detail> {
            DetailAccountScreen(navController = navController)
        }
        composable<Route.AccountRoute.AddEditInfo> {
            AddEditInfoAccountScreen(navController = navController)
        }
        composable<Route.AccountRoute.AddEditTypeAccount> {
            AddEditTypeAccountScreen(navController = navController)
        }

        composable<Route.InsightRoute.Main> {
            // InsightScreen()
            StatistikScreen(
                navController = navController,
            )
        }


        // SETTINGS
        composable<Route.SettingsRoute.Main> {
            // SettingsScreen()
            SettingsScreen(
                navController = navController,
            )
        }
        composable<Route.SettingsRoute.Bahasa> {
            // SettingsScreen()
            LanguageSettingsScreen(
                navController = navController,
            )
        }

        composable<Route.SettingsRoute.MataUang> {
            CurrencySettingsScreen(
                navController = navController,
            )
        }

        // NOTIFICATION
        composable<Route.NotificationRoute.Main> {
            NotificationScreen(
                navController = navController
            )
        }

        composable<Route.NotificationRoute.Edit> {
            NotificationEditScreen(
                navController = navController
            )
        }

    }
}