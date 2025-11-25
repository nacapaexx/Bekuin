package com.bekubeku.pimpim.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.bekubeku.pimpim.ui.common.AppDrawer
import com.bekubeku.pimpim.ui.navigation.Screen
import com.bekubeku.pimpim.ui.theme.*
import com.bekubeku.pimpim.utils.CurrencyFormatter
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.bekubeku.pimpim.ui.common.BarChartView
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val todaySales by viewModel.todaySales.collectAsState()
    val todayTransactionCount by viewModel.todayTransactionCount.collectAsState()
    val weeklySalesData by viewModel.weeklySalesData.collectAsState()
    val topSellingProducts by viewModel.topSellingProducts.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                userName = viewModel.userName,
                userRole = "ADMIN",
                onDashboardClick = { scope.launch { drawerState.close() } },
                onCatalogClick = { navController.navigate(Screen.Catalog.route) },
                onHistoryClick = { navController.navigate(Screen.History.route) },
                onProductManagementClick = { navController.navigate(Screen.ProductManagement.route) },
                onCashierManagementClick = { navController.navigate(Screen.CashierManagement.route) },
                onLogoutClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onDismiss = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Dashboard Admin") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = IceBluePrimary,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(WhiteBackground, IceBlueSecondary.copy(alpha = 0.3f))
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // --- Sales Info ---
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = IceBluePrimary)) {
                    Column(Modifier.padding(24.dp)) {
                        Text("Penjualan Hari Ini", fontSize = 16.sp, color = Color.White.copy(0.9f))
                        Text(CurrencyFormatter.format(todaySales), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = OrangeAccent)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("$todayTransactionCount Transaksi", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // --- Chart ---
                Card(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                     Column(Modifier.padding(16.dp)) {
                        Text("Penjualan 7 Hari Terakhir", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        BarChartView(barEntries = weeklySalesData)
                    }
                }

                // --- Top Selling Products ---
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                         Text("Produk Terlaris (7 Hari)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                         topSellingProducts.forEachIndexed { index, pair ->
                             Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                 Text("${index + 1}. ${pair.first}")
                                 Text("${pair.second} terjual", fontWeight = FontWeight.SemiBold)
                             }
                             if(index < topSellingProducts.lastIndex) Divider(modifier = Modifier.padding(vertical = 4.dp))
                         }
                    }
                }
            }
        }
    }
}