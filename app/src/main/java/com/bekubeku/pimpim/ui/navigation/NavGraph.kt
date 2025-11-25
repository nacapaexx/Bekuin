package com.bekubeku.pimpim.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bekubeku.pimpim.ui.screens.auth.*
import com.bekubeku.pimpim.ui.screens.catalog.CatalogScreen
import com.bekubeku.pimpim.ui.screens.catalog.CatalogViewModel
import com.bekubeku.pimpim.ui.screens.checkout.CheckoutScreen
import com.bekubeku.pimpim.ui.screens.checkout.CheckoutViewModel
import com.bekubeku.pimpim.ui.screens.splash.*
import com.bekubeku.pimpim.ui.screens.dashboard.*
import com.bekubeku.pimpim.ui.screens.history.*
import com.bekubeku.pimpim.ui.screens.product.*
import com.bekubeku.pimpim.ui.screens.cashier.*
import com.bekubeku.pimpim.ui.screens.checkout.ReceiptScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Register : Screen("register")
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object Catalog : Screen("catalog")
    object Checkout : Screen("checkout")
    object Receipt : Screen("receipt/{transactionId}")
    object History : Screen("history")
    object ProductManagement : Screen("product_management")
    object ProductForm : Screen("product_form/{productId}")
    object CashierManagement : Screen("cashier_management")
    object CashierForm : Screen("cashier_form/{userId}")
}

@Composable
fun NavGraph(
    modifier: Modifier = Modifier, // Terima Modifier dari luar
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController, 
        startDestination = Screen.Splash.route,
        modifier = modifier // Terapkan Modifier ke NavHost
    ) {

        composable(Screen.Splash.route) {
            SplashScreen(navController = navController, viewModel = hiltViewModel())
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController = navController, viewModel = hiltViewModel())
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController, viewModel = hiltViewModel())
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController, viewModel = hiltViewModel())
        }

        composable(Screen.Catalog.route) {
            CatalogScreen(navController = navController, viewModel = hiltViewModel())
        }

        // INI YANG BENAR — SHARE CART DARI CATALOG KE CHECKOUT!
        composable(Screen.Checkout.route) {
            val catalogEntry = remember { navController.getBackStackEntry(Screen.Catalog.route) }
            val catalogViewModel: CatalogViewModel = hiltViewModel(catalogEntry)
            val checkoutViewModel: CheckoutViewModel = hiltViewModel()

            LaunchedEffect(Unit) {
                checkoutViewModel.loadCartFromCatalog(catalogViewModel.cart.value)
            }

            CheckoutScreen(navController = navController, viewModel = checkoutViewModel)
        }

        composable(Screen.Receipt.route) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId")?.toIntOrNull() ?: 0
            ReceiptScreen(navController = navController, transactionId = transactionId)
        }

        composable(Screen.History.route) {
            HistoryScreen(navController = navController, viewModel = hiltViewModel())
        }

        composable(Screen.ProductManagement.route) {
            ProductManagementScreen(navController = navController, viewModel = hiltViewModel())
        }
        composable(Screen.ProductForm.route) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")?.toIntOrNull() ?: 0
            ProductFormScreen(navController = navController, productId = productId, viewModel = hiltViewModel())
        }

        composable(Screen.CashierManagement.route) {
            CashierManagementScreen(navController = navController, viewModel = hiltViewModel())
        }
        composable(Screen.CashierForm.route) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull() ?: 0
            val viewModel: CashierFormViewModel = hiltViewModel(backStackEntry)
            CashierFormScreen(
                navController = navController,
                userId = userId,
                viewModel = viewModel
            )
        }
    }
}