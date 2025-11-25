package com.bekubeku.pimpim.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ChevronRight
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
// ✅ IMPORT THE ENTITY
import com.bekubeku.pimpim.data.local.entity.Transaction
import com.bekubeku.pimpim.ui.theme.*
import com.bekubeku.pimpim.utils.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController, viewModel: HistoryViewModel) {

    // ✅ WE EXPLICITLY TELL IT THIS IS A LIST OF TRANSACTIONS
    val transactionsState = viewModel.transactions.collectAsState(initial = emptyList<Transaction>())
    val transactions = transactionsState.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Transaksi") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IceBluePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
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
            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, modifier = Modifier.size(80.dp), tint = GrayText)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Belum ada transaksi", fontSize = 18.sp, color = GrayText)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ✅ transaction is a Transaction Entity
                    items(transactions) { transaction ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // ✅ Uses transactionId from Entity
                                    navController.navigate("receipt/${transaction.transactionId}")
                                },
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                                    val date = dateFormat.format(Date(transaction.transactionDate))

                                    Text("#${transaction.transactionId.toString().padStart(6, '0')}", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                                    Text(date, fontSize = 13.sp, color = GrayText)
                                    Text("Kasir: ${transaction.cashierName}", fontSize = 13.sp, color = GrayText)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(CurrencyFormatter.format(transaction.totalAmount), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = IceBluePrimary)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (transaction.paymentMethod == "TUNAI") OrangeAccent.copy(alpha = 0.2f)
                                        else IceBluePrimary.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = transaction.paymentMethod,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = if (transaction.paymentMethod == "TUNAI") OrangeAccent else IceBluePrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Icon(Icons.Default.ChevronRight, null, tint = GrayText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}