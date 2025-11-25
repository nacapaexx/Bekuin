package com.bekubeku.pimpim.ui.screens.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.bekubeku.pimpim.ui.navigation.Screen
import com.bekubeku.pimpim.ui.theme.*
import com.bekubeku.pimpim.utils.CurrencyFormatter
import androidx.compose.ui.draw.clip


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(navController: NavController, viewModel: CheckoutViewModel) {
    val cart by viewModel.cart.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()
    val amountPaid by viewModel.amountPaid.collectAsState()
    val transactionCompleted by viewModel.transactionCompleted.collectAsState()

    var showSuccessAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(transactionCompleted) {
        transactionCompleted?.let { txId ->
            showSuccessAnimation = true
            kotlinx.coroutines.delay(2000)
            navController.navigate("receipt/$txId") {
                popUpTo(Screen.Catalog.route)
            }
        }
    }

    if (showSuccessAnimation) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "check", fontSize = 80.sp)
                Text(
                    text = "Transaksi Berhasil!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceBluePrimary
                )
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null)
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cart) { item ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(top = 6.dp)
                                ) {
                                    // Harga per unit
                                    Text(
                                        text = CurrencyFormatter.format(item.price),
                                        fontSize = 14.sp,
                                        color = GrayText
                                    )

                                    // Kontrol quantity: [-]  QTY  [+]
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Transparent)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                viewModel.updateQuantity(item, item.quantity - 1)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Kurangi jumlah")
                                        }

                                        Text(
                                            text = item.quantity.toString(),
                                            fontSize = 16.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                viewModel.updateQuantity(item, item.quantity + 1)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Tambah jumlah")
                                        }
                                    }
                                }
                            }

// subtotal item
                            Text(
                                text = CurrencyFormatter.format(item.subtotal),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = IceBluePrimary
                            ) }}}

                item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

                item {
                    Text(text = "Metode Pembayaran", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = paymentMethod == "TUNAI",
                            onClick = { viewModel.setPaymentMethod("TUNAI") },
                            label = { Text("Tunai") },
                            modifier = Modifier.weight(1f),
                            leadingIcon = { Icon(Icons.Default.Money, null) }
                        )
                        FilterChip(
                            selected = paymentMethod == "QRIS",
                            onClick = { viewModel.setPaymentMethod("QRIS") },
                            label = { Text("QRIS") },
                            modifier = Modifier.weight(1f),
                            leadingIcon = { Icon(Icons.Default.QrCode, null) }
                        )
                    }
                }

                item {
                    AnimatedVisibility(visible = paymentMethod == "TUNAI") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = amountPaid,
                                onValueChange = { viewModel.setAmountPaid(it) },
                                label = { Text("Jumlah Dibayar") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (amountPaid.toDoubleOrNull() != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = IceBlueSecondary)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Kembalian:", fontSize = 16.sp)
                                        Text(
                                            text = CurrencyFormatter.format(viewModel.getChangeAmount()),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OrangeAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = paymentMethod == "QRIS") {
                        Card(
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.QrCode,
                                        null,
                                        modifier = Modifier.size(200.dp),
                                        tint = IceBluePrimary
                                    )
                                    Text(
                                        text = "Scan QRIS untuk bayar",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Total Pembayaran", fontSize = 16.sp, color = GrayText)
                        val total by viewModel.totalAmount.collectAsState()
                            Text(
                                CurrencyFormatter.format(total),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                    }

                    Button(
                        onClick = {
                            if (paymentMethod == "QRIS" || (amountPaid.toDoubleOrNull() ?: 0.0) >= viewModel.getTotalAmount()) {
                                viewModel.processPayment()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                        enabled = paymentMethod == "QRIS" || (amountPaid.toDoubleOrNull() ?: 0.0) >= viewModel.getTotalAmount()
                    ) {
                        Text(text = "Bayar Sekarang", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}