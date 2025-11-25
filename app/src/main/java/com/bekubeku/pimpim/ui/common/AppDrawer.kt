package com.bekubeku.pimpim.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bekubeku.pimpim.ui.theme.GrayText

@Composable
fun AppDrawer(
    userName: String,
    userRole: String,
    onDashboardClick: () -> Unit,
    onCatalogClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onProductManagementClick: () -> Unit,
    onCashierManagementClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalDrawerSheet {
        // ✅ FIX: Added .fillMaxSize()
        // This ensures the column takes up the full height so the Spacer works
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = userName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = userRole,
                fontSize = 14.sp,
                color = GrayText
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            if (userRole == "ADMIN") {
                NavigationDrawerItem(
                    label = { Text("Dashboard") },
                    selected = false,
                    onClick = { onDashboardClick(); onDismiss() },
                    icon = { Icon(Icons.Default.Dashboard, null) }
                )
            }

            NavigationDrawerItem(
                label = { Text("Katalog Produk") },
                selected = false,
                onClick = { onCatalogClick(); onDismiss() },
                icon = { Icon(Icons.Default.Store, null) }
            )

            NavigationDrawerItem(
                label = { Text("Riwayat Transaksi") },
                selected = false,
                onClick = { onHistoryClick(); onDismiss() },
                icon = { Icon(Icons.Default.History, null) }
            )

            if (userRole == "ADMIN") {
                NavigationDrawerItem(
                    label = { Text("Manajemen Produk") },
                    selected = false,
                    onClick = { onProductManagementClick(); onDismiss() },
                    icon = { Icon(Icons.Default.Inventory, null) }
                )

                NavigationDrawerItem(
                    label = { Text("Manajemen Kasir") },
                    selected = false,
                    onClick = { onCashierManagementClick(); onDismiss() },
                    icon = { Icon(Icons.Default.People, null) }
                )
            }

            // This spacer pushes the logout button to the bottom
            Spacer(modifier = Modifier.weight(1f))

            NavigationDrawerItem(
                label = { Text("Logout") },
                selected = false,
                onClick = onLogoutClick,
                icon = { Icon(Icons.Default.Logout, null) },
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = MaterialTheme.colorScheme.errorContainer
                )
            )
        }
    }
}