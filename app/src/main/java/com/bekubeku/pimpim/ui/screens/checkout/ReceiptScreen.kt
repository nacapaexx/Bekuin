package com.bekubeku.pimpim.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bekubeku.pimpim.ui.navigation.Screen
import com.bekubeku.pimpim.ui.theme.*
import com.bekubeku.pimpim.utils.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReceiptScreen(
    navController: NavController,
    transactionId: Int
) {
    val viewModel: ReceiptViewModel = hiltViewModel()
    val transaction by viewModel.transaction.collectAsState()
    val items by viewModel.items.collectAsState()

    LaunchedEffect(transactionId) {
        viewModel.loadTransaction(transactionId.toLong())
    }

    transaction?.let { tx ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(80.dp), tint = IceBluePrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Pembayaran Berhasil!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WhiteBackground)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = "Bekuin",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Jln. Mulawarman, Bengalon",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = GrayText
                    )

                    Divider(modifier = Modifier.padding(vertical = 16.dp))

                    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    val date = dateFormat.format(Date(tx.transactionDate))

                    ReceiptRow("Tanggal", date)
                    ReceiptRow("Kasir", tx.cashierName)
                    ReceiptRow("No. Transaksi", "#${tx.transactionId.toString().padStart(6, '0')}")

                    Divider(modifier = Modifier.padding(vertical = 16.dp))

                    items.forEach { item ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(item.productName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${item.quantity} × ${CurrencyFormatter.format(item.price)}", fontSize = 13.sp, color = GrayText)
                                Text(CurrencyFormatter.format(item.subtotal), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp))

                    ReceiptRow("Total", CurrencyFormatter.format(tx.totalAmount), bold = true)
                    ReceiptRow("Metode", tx.paymentMethod)
                    ReceiptRow("Dibayar", CurrencyFormatter.format(tx.amountPaid))
                    if (tx.changeAmount > 0) {
                        ReceiptRow("Kembalian", CurrencyFormatter.format(tx.changeAmount), bold = true)
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp))

                    Text(
                        text = "Terima kasih atas kunjungan Anda!",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "| | || ||| || | || ||| | | ||",
                            fontSize = 20.sp,
                            color = Color.White,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ------------------------------------------------------
            // ✅ FIXED NAVIGATION LOGIC
            // ------------------------------------------------------
            Button(
                onClick = {
                    navController.navigate(Screen.Catalog.route) {
                        // Pop up to Dashboard (removing Receipt & Checkout from history)
                        popUpTo(Screen.Dashboard.route) {
                            inclusive = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
            ) {
                Text("Selesai", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = 14.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}