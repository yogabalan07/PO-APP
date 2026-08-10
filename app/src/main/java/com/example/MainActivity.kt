package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.ThermalReceiptDialog
import com.example.ui.components.WeightCalculatorDialog
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.SalesAnalyticsScreen
import com.example.ui.screens.SettingsAndRoleScreen
import com.example.ui.screens.SmartAiScreen
import com.example.ui.screens.SuppliersScreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GroceryPosTheme
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.viewmodel.PosViewModel
import com.example.ui.viewmodel.UserRole

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Billing : Screen("billing", "Billing", Icons.Default.PointOfSale)
    object Inventory : Screen("inventory", "Inventory", Icons.Default.Inventory)
    object Sales : Screen("sales", "Reports", Icons.Default.BarChart)
    object Suppliers : Screen("suppliers", "Suppliers", Icons.Default.LocalShipping)
    object Customers : Screen("customers", "Customers", Icons.Default.People)
    object SmartAi : Screen("smart_ai", "Smart AI", Icons.Default.AutoAwesome)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: PosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GroceryPosTheme {
                MainApp(viewModel)
            }
        }
    }
}

@Composable
fun MainApp(viewModel: PosViewModel) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Billing) }
    val currentUserRole by viewModel.currentUserRole.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val showReceiptDialog by viewModel.showReceiptDialog.collectAsState()
    val lastGeneratedInvoice by viewModel.lastGeneratedInvoice.collectAsState()

    val showBarcodeScannerModal by viewModel.showBarcodeScannerModal.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()

    val showWeightCalcModal by viewModel.showWeightCalcModal.collectAsState()
    val productForWeightCalc by viewModel.productForWeightCalc.collectAsState()

    // Handle Toast messages
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val screensList = listOf(
        Screen.Billing,
        Screen.Inventory,
        Screen.Sales,
        Screen.Suppliers,
        Screen.Customers,
        Screen.SmartAi,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp,
                modifier = Modifier.border(1.dp, Color(0xFFDDE3EA))
            ) {
                screensList.forEach { screen ->
                    val isSelected = currentScreen.route == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = screen },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = {
                            Text(
                                screen.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HighDensityPrimary,
                            selectedTextColor = HighDensityPrimary,
                            unselectedIconColor = HighDensityTextSecondary,
                            unselectedTextColor = HighDensityTextSecondary,
                            indicatorColor = Color(0xFF006A6A).copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.Billing -> BillingScreen(viewModel)
                Screen.Inventory -> InventoryScreen(viewModel)
                Screen.Sales -> SalesAnalyticsScreen(viewModel)
                Screen.Suppliers -> SuppliersScreen(viewModel)
                Screen.Customers -> CustomersScreen(viewModel)
                Screen.SmartAi -> SmartAiScreen(viewModel)
                Screen.Settings -> SettingsAndRoleScreen(viewModel)
            }
        }

        // Global Modal Dialogs
        if (showReceiptDialog && lastGeneratedInvoice != null) {
            ThermalReceiptDialog(
                bill = lastGeneratedInvoice!!,
                onDismiss = { viewModel.closeReceiptDialog() }
            )
        }

        if (showBarcodeScannerModal) {
            BarcodeScannerDialog(
                allProducts = allProducts,
                onBarcodeScanned = { barcode -> viewModel.onBarcodeScanned(barcode) },
                onDismiss = { viewModel.closeBarcodeScannerModal() }
            )
        }

        if (showWeightCalcModal && productForWeightCalc != null) {
            WeightCalculatorDialog(
                product = productForWeightCalc!!,
                onConfirmWeight = { weight -> viewModel.addToCart(productForWeightCalc!!, weight) },
                onDismiss = { viewModel.closeWeightCalculator() }
            )
        }
    }
}
