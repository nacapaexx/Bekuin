package com.bekubeku.pimpim.ui.screens.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bekubeku.pimpim.ui.common.DeleteConfirmationDialog
import com.bekubeku.pimpim.ui.screens.product.FormState
import com.bekubeku.pimpim.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierFormScreen(
    navController: NavController,
    userId: Int,
    viewModel: CashierFormViewModel = hiltViewModel()
) {
    val formState by viewModel.formState.collectAsState()
    val user by viewModel.user.collectAsState()

    // ✅ Added Snackbar Host State
    val snackbarHostState = remember { SnackbarHostState() }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("CASHIER") }
    var phoneNumber by remember { mutableStateOf("") }

    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onConfirm = {
                viewModel.deleteUser()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false },
            itemName = username
        )
    }

    // ----------------------------------------------------------------
    // ✅ FIX 1: Load User Data (If Editing)
    // ----------------------------------------------------------------
    LaunchedEffect(userId) {
        if (userId != 0) {
            viewModel.loadUser(userId)
        }
    }

    LaunchedEffect(user) {
        val u = user ?: return@LaunchedEffect  // jika null, stop, JANGAN crash
        username = u.fullName ?: ""
        role = u.role ?: "CASHIER"
        phoneNumber = u.phoneNumber ?: ""
    }

    // ----------------------------------------------------------------
    // ✅ FIX 2: Listen for Save/Delete Success
    // ----------------------------------------------------------------
    LaunchedEffect(formState) {
        when (val state = formState) {
            is FormState.Success -> {
                snackbarHostState.showSnackbar("Berhasil disimpan!")
                navController.popBackStack()
                viewModel.resetFormState()
            }
            is FormState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetFormState()
            }
            else -> {}
        }
    }

    Scaffold(
        // ✅ FIX 3: Add SnackbarHost to Scaffold
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },

        topBar = {
            TopAppBar(
                title = { Text(if (userId == 0) "Tambah Kasir" else "Edit Kasir") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    if (userId != 0) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, "Hapus Kasir", tint = Color.White)
                        }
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
                .background(Brush.verticalGradient(listOf(WhiteBackground, IceBlueSecondary.copy(alpha = 0.3f))))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username (Nama Lengkap)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Nomor HP") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Phone, null) }
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (userId == 0) "Password" else "Password Baru (opsional)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Lock, null) }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Role: ", modifier = Modifier.padding(end = 8.dp))
                RadioButton(selected = role == "CASHIER", onClick = { role = "CASHIER" })
                Text("Kasir")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = role == "ADMIN", onClick = { role = "ADMIN" })
                Text("Admin")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.saveUser(userId, username, password, role, phoneNumber)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                enabled = formState !is FormState.Loading
            ) {
                if (formState is FormState.Loading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text("Simpan", fontSize = 18.sp)
                }
            }
        }
    }
}