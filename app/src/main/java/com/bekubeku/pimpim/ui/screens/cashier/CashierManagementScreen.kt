package com.bekubeku.pimpim.ui.screens.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bekubeku.pimpim.ui.navigation.Screen
import com.bekubeku.pimpim.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierManagementScreen(navController: NavController, viewModel: CashierManagementViewModel = hiltViewModel()) {
    val cashiers by viewModel.cashiers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Kasir") },
                // navigationIcon should be back arrow only
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IceBluePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("cashier_form/0") },
                containerColor = OrangeAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kasir")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WhiteBackground, IceBlueSecondary.copy(alpha = 0.3f))
                    )
                )
        ) {
            if (cashiers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = GrayText
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Belum ada kasir", fontSize = 18.sp, color = GrayText)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cashiers) { cashier ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = IceBluePrimary)
                                    Column {
                                        Text(cashier.fullName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text(cashier.phoneNumber, fontSize = 14.sp, color = GrayText)
                                    }
                                }

                                // EDIT BUTTON: berada di dalam lambda → 'cashier.id' valid
                                IconButton(onClick = {
                                    val route = Screen.CashierForm.route.replace("{userId}", cashier.id.toString())
                                    navController.navigate(route)
                                }) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit Kasir",
                                        tint = IceBluePrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
