package com.bekubeku.pimpim.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.bekubeku.pimpim.ui.navigation.Screen
import com.bekubeku.pimpim.ui.theme.IceBluePrimary
import com.bekubeku.pimpim.ui.theme.IceBlueSecondary

@Composable
fun SplashScreen(navController: NavController, viewModel: SplashViewModel) {
    val destination by viewModel.destination.collectAsState()

    LaunchedEffect(destination) {
        destination?.let {
            val route = when (it) {
                SplashDestination.Register -> Screen.Register.route
                SplashDestination.Login -> Screen.Login.route
                SplashDestination.Dashboard -> Screen.Dashboard.route
                SplashDestination.Catalog -> Screen.Catalog.route
            }
            navController.navigate(route) {
                // Hapus semua back stack agar tidak bisa kembali ke splash screen
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(IceBluePrimary, IceBlueSecondary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Kasir", fontSize = 80.sp)
            Text(
                text = "Bekuin",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "Jln. Mulawarman, Bengalon",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}