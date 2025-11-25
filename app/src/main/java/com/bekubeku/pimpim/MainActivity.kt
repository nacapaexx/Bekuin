package com.bekubeku.pimpim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.bekubeku.pimpim.ui.navigation.NavGraph
import com.bekubeku.pimpim.ui.theme.BekuBekuTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BekuBekuTheme {
                // Scaffold membungkus seluruh aplikasi
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                   // Terapkan padding dari Scaffold DAN padding untuk keyboard
                   NavGraph(
                       modifier = Modifier
                           .padding(innerPadding)
                           .imePadding()
                   )
                }
            }
        }
    }
}