package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ProductEntity
import com.example.ui.components.ProductEditDialog
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.LowStockAlert
import com.example.ui.viewmodel.PosViewModel

@Composable
fun InventoryScreen(
    viewModel: PosViewModel
) {
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val lowStockProducts by viewModel.lowStockProducts.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var productForBarcodeLabel by remember { mutableStateOf<ProductEntity?>(null) }

    val categoriesList = listOf("All", "Dairy & Eggs", "Fresh Vegetables", "Fresh Fruits", "Staples & Rice", "Snacks & Beverages", "Bakery & Sweets", "Household")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Inventory & Stock Control", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${filteredProducts.size} Products listed • Real-time Room DB sync", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tab Selector: Products vs Stock Movements Log
            var selectedTab by remember { mutableStateOf(0) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedTab == 0) HighDensityPrimary else Color.Transparent
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Products & Stock (${filteredProducts.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) Color.White else Color.DarkGray
                        )
                    }
                }

                Surface(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedTab == 1) HighDensityPrimary else Color.Transparent
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Stock History Logs",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) Color.White else Color.DarkGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                // Low Stock Alert Banner
                if (lowStockProducts.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LowStockAlert.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = LowStockAlert)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Low Stock Warning (${lowStockProducts.size} Items)", fontWeight = FontWeight.Bold, color = LowStockAlert, fontSize = 13.sp)
                                Text(lowStockProducts.joinToString { "${it.name} (${it.currentStock} left)" }, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search product name, barcode, category...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Category Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categoriesList) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Product List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts) { product ->
                        InventoryItemCard(
                            product = product,
                            onEdit = {
                                productToEdit = product
                                showProductDialog = true
                            },
                            onDelete = { viewModel.deleteProduct(product) },
                            onPrintBarcode = { productForBarcodeLabel = product }
                        )
                    }
                }
            } else {
                // Stock Movements History Tab
                val inventoryLogs by viewModel.inventoryLogs.collectAsState()
                if (inventoryLogs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No stock movement logs recorded yet.", color = Color.Gray, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(inventoryLogs) { log ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(log.productName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${log.changeType} • ${log.note}", fontSize = 11.sp, color = Color.Gray)
                                        Text(
                                            java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp)),
                                            fontSize = 10.sp,
                                            color = Color.LightGray
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        val isPositive = log.quantityChange > 0
                                        Text(
                                            text = if (isPositive) "+${log.quantityChange}" else "${log.quantityChange}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = if (isPositive) EmeraldPrimary else LowStockAlert
                                        )
                                        Text(
                                            text = "Stock: ${log.resultingStock}",
                                            fontSize = 10.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Product FAB
        FloatingActionButton(
            onClick = {
                productToEdit = null
                showProductDialog = true
            },
            containerColor = EmeraldPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Product")
        }
    }

    // Add / Edit Product Dialog
    if (showProductDialog) {
        ProductEditDialog(
            productToEdit = productToEdit,
            onSave = { updatedProduct -> viewModel.saveProduct(updatedProduct) },
            onDismiss = { showProductDialog = false }
        )
    }

    // Barcode Label Generator Modal
    if (productForBarcodeLabel != null) {
        BarcodeLabelDialog(
            product = productForBarcodeLabel!!,
            onDismiss = { productForBarcodeLabel = null }
        )
    }
}

@Composable
fun InventoryItemCard(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPrintBarcode: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(product.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(product.category, fontSize = 10.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Text("Barcode: ${product.barcode} • Expiry: ${product.expiryDate.ifBlank { "N/A" }}", fontSize = 11.sp, color = Color.Gray)
                }

                Row {
                    IconButton(onClick = onPrintBarcode) {
                        Icon(Icons.Default.QrCode, contentDescription = "Barcode Label", tint = EmeraldPrimary)
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Item")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Price: ₹${product.price} / ${product.unit}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldPrimary)
                Text("Cost: ₹${product.costPrice}", fontSize = 12.sp, color = Color.Gray)
                val isLow = product.currentStock <= product.lowStockThreshold
                Text(
                    text = "Stock: ${product.currentStock} ${product.unit}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isLow) LowStockAlert else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun BarcodeLabelDialog(
    product: ProductEntity,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Product Barcode Label", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .border(1.dp, Color.Black)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("FRESH MART", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color.Black)
                        Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                        Text("MRP: ₹${product.price} (Incl. GST)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "||| | ||||| || |||||| ||||\n${product.barcode}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                IconButton(onClick = onDismiss) {
                    Text("Close", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
