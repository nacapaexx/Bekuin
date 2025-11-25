package com.bekubeku.pimpim.ui.screens.product

import android.net.Uri // ✅ Import Uri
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
import androidx.compose.ui.draw.clip // ✅ Import for rounding image corners
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale // ✅ Import for image scaling
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage // ✅ Import Coil
import com.bekubeku.pimpim.ui.theme.*
import com.bekubeku.pimpim.utils.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductManagementScreen(navController: NavController, viewModel: ProductViewModel) {
    val products by viewModel.products.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Produk") },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("product_form/0") },
                containerColor = OrangeAccent
            ) {
                Icon(Icons.Default.Add, "Tambah Produk")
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
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(products) { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // ✅ 1. IMAGE SECTION
                            if (product.imagePath != null) {
                                AsyncImage(
                                    model = Uri.parse(product.imagePath),
                                    contentDescription = "Product Image",
                                    modifier = Modifier
                                        .size(64.dp) // Thumbnail size
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Default Icon if no image
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(IceBlueSecondary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Fastfood, null, tint = IceBluePrimary)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // 2. TEXT SECTION
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(CurrencyFormatter.format(product.price), fontSize = 15.sp, color = IceBluePrimary, fontWeight = FontWeight.SemiBold)
                                Text("Stok: ${product.stock}", fontSize = 13.sp, color = GrayText)
                            }

                            // 3. BUTTON SECTION
                            Row {
                                IconButton(onClick = { navController.navigate("product_form/${product.id}") }) {
                                    Icon(Icons.Default.Edit, null, tint = IceBluePrimary)
                                }
                                IconButton(onClick = { viewModel.deleteProduct(product) }) {
                                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}