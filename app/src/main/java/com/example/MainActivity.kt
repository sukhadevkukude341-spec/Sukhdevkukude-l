package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MemberViewModel
import com.example.ui.viewmodel.Screen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.IDCardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ReportsScreen

class MainActivity : ComponentActivity() {
    private val viewModel: MemberViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding)
                    
                    when (currentScreen) {
                        Screen.HOME -> HomeScreen(viewModel = viewModel)
                        Screen.REGISTER -> RegisterScreen(viewModel = viewModel)
                        Screen.ID_CARD -> IDCardScreen(viewModel = viewModel)
                        Screen.ADMIN_LOGIN -> AdminLoginScreen(viewModel = viewModel)
                        Screen.ADMIN_DASHBOARD -> AdminDashboardScreen(viewModel = viewModel)
                        Screen.REPORTS -> ReportsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
