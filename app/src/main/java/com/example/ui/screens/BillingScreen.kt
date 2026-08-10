package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.ui.theme.HighDensityAccentAmber
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityBorderDark
import com.example.ui.theme.HighDensityContainer
import com.example.ui.theme.HighDensityLowStock
import com.example.ui.theme.HighDensityOnContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryDark
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.viewmodel.CartItem
import com.example.ui.viewmodel.PosViewModel

@Composable
fun BillingScreen(
    viewModel: PosViewModel
) {
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()
    val discountType by viewModel.discountType.collectAsState()
    val discountValue by viewModel.discountValue.collectAsState()
    val amountPaidInput by viewModel.amountPaidInput.collectAsState()
    val customerPhoneInput by viewModel.customerPhoneInput.collectAsState()
    val customerNameInput by viewModel.customerNameInput.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()

    var showCartDrawer by remember { mutableStateOf(false) }

    val categoriesList = listOf("All", "Dairy & Eggs", "Fresh Vegetables", "Fresh Fruits", "Staples & Rice", "Snacks & Beverages", "Bakery & Sweets", "Household")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HighDensityBackground)
    ) {
        // High Density Compact Header
        Surface(
            color = HighDensitySurface,
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(HighDensityPrimary, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Store,
                            contentDescription = "Store",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "FreshMart POS",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityTextPrimary,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "Register #04 • Terminal 01",
                            fontSize = 10.sp,
                            color = HighDensityTextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Rahul K.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = HighDensityTextPrimary
                            )
                            Surface(
                                color = HighDensitySurfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "CASHIER",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityTextSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(HighDensityPrimary.copy(alpha = 0.10f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "User Profile",
                                tint = HighDensityPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Cart Toggle Badge
                    BadgedBox(
                        badge = {
                            if (cartItems.isNotEmpty()) {
                                Badge(containerColor = HighDensityPrimary) {
                                    Text("${cartItems.sumOf { it.quantity.toInt().coerceAtLeast(1) }}")
                                }
                            }
                        }
                    ) {
                        Button(
                            onClick = { showCartDrawer = !showCartDrawer },
                            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.padding(end = 4.dp).size(18.dp))
                            Text("Cart (₹${String.format("%.0f", viewModel.getGrandTotal())})", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = HighDensityBorder)

        // Search Bar & Scan Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search item or barcode...", fontSize = 13.sp, color = HighDensityTextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HighDensityTextSecondary, modifier = Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )

            // Voice Billing Button
            IconButton(
                onClick = { viewModel.openVoiceBillingModal() },
                modifier = Modifier
                    .size(44.dp)
                    .background(HighDensityPrimary.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Billing", tint = HighDensityPrimary)
            }

            // Camera / Barcode Scanner Button
            IconButton(
                onClick = { viewModel.openBarcodeScannerModal() },
                modifier = Modifier
                    .size(44.dp)
                    .background(HighDensityPrimary, shape = RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Barcode Scan", tint = Color.White)
            }
        }

        // Category Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categoriesList) { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectCategory(cat) },
                    label = { Text(cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HighDensityPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = HighDensitySurface,
                        labelColor = HighDensityTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = if (isSelected) HighDensityPrimary else HighDensityBorder,
                        selectedBorderColor = HighDensityPrimary,
                        enabled = true,
                        selected = isSelected
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxSize()) {
            // Product Catalog Grid
            Box(
                modifier = Modifier
                    .weight(if (showCartDrawer) 0.55f else 1f)
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp)
            ) {
                if (filteredProducts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No items found. Scan barcode or try another category.", color = Color.Gray)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 140.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredProducts) { product ->
                            ProductCard(
                                product = product,
                                onAddToCart = {
                                    if (product.isWeightBased) {
                                        viewModel.openWeightCalculator(product)
                                    } else {
                                        viewModel.addToCart(product, 1.0)
                                    }
                                },
                                onWeightScale = {
                                    viewModel.openWeightCalculator(product)
                                }
                            )
                        }
                    }
                }
            }

            // Live Cart Panel / Drawer
            AnimatedVisibility(
                visible = showCartDrawer || cartItems.isNotEmpty(),
                modifier = Modifier
                    .width(360.dp)
                    .fillMaxHeight()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 12.dp, bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = HighDensityPrimary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Current Cart", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HighDensityTextPrimary)
                            }
                            if (cartItems.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { viewModel.clearCart() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HighDensityLowStock),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Clear", fontSize = 11.sp)
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = HighDensityBorder)

                        // Customer Phone Quick Attach
                        OutlinedTextField(
                            value = customerPhoneInput,
                            onValueChange = { viewModel.selectCustomerByPhone(it) },
                            placeholder = { Text("Customer Phone", fontSize = 12.sp, color = HighDensityTextSecondary) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = HighDensityTextSecondary, modifier = Modifier.size(16.dp)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (selectedCustomer != null) {
                            Text(
                                text = "👤 ${selectedCustomer!!.name} • Points: ${selectedCustomer!!.loyaltyPoints}",
                                fontSize = 11.sp,
                                color = HighDensityPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Table Header for Cart Items
                        Surface(
                            color = HighDensityBackground,
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ITEM NAME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HighDensityTextSecondary, modifier = Modifier.weight(1f))
                                Text("QTY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HighDensityTextSecondary, modifier = Modifier.width(80.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                Text("PRICE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HighDensityTextSecondary, modifier = Modifier.width(60.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                            }
                        }

                        // Cart Items List
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(cartItems) { item ->
                                CartItemRow(
                                    item = item,
                                    onQtyChange = { newQty -> viewModel.updateCartQuantity(item.product.id, newQty) },
                                    onRemove = { viewModel.removeFromCart(item.product.id) }
                                )
                                HorizontalDivider(color = HighDensityBackground)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // High Density Deep Dark Teal Total Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = HighDensityContainer)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Subtotal (${cartItems.size} Items)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                    Text("₹${String.format("%.2f", viewModel.getSubTotal())}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("GST (Tax)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                    Text("₹${String.format("%.2f", viewModel.getTaxAmount())}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                }

                                if (selectedCustomer != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Loyalty Discount", fontSize = 11.sp, color = HighDensityAccentAmber)
                                        Text("-₹15.00", fontSize = 11.sp, color = HighDensityAccentAmber, fontWeight = FontWeight.Bold)
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = Color.White.copy(alpha = 0.2f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Text(
                                        "AMOUNT DUE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        "₹${String.format("%.2f", viewModel.getGrandTotal())}",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Payment Method Selector
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf("CASH", "UPI", "CARD").forEachIndexed { idx, mode ->
                                SegmentedButton(
                                    selected = paymentMethod == mode,
                                    onClick = { viewModel.setPaymentMethod(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                                ) {
                                    Text(mode, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (paymentMethod == "CASH") {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = amountPaidInput,
                                onValueChange = { viewModel.setAmountPaidInput(it) },
                                label = { Text("Cash Tendered (₹)", fontSize = 11.sp) },
                                placeholder = { Text("e.g. 500") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (viewModel.getChangeGiven() > 0) {
                                Text(
                                    text = "Change Return: ₹${String.format("%.2f", viewModel.getChangeGiven())}",
                                    color = HighDensityPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.clearCart() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                border = androidx.compose.foundation.BorderStroke(2.dp, HighDensityPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = "Hold Bill", tint = HighDensityPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hold Bill", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HighDensityPrimary)
                            }

                            Button(
                                onClick = { viewModel.completeCheckout() },
                                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
                                enabled = cartItems.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text("Checkout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    onAddToCart: () -> Unit,
    onWeightScale: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAddToCart() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = HighDensitySurface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Label
                Text(
                    text = product.category,
                    fontSize = 9.sp,
                    color = HighDensityPrimary,
                    fontWeight = FontWeight.Bold
                )

                // Stock Badge
                val isLowStock = product.currentStock <= product.lowStockThreshold
                Surface(
                    color = if (isLowStock) HighDensityLowStock.copy(alpha = 0.12f) else HighDensityPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isLowStock) "Low: ${product.currentStock}" else "${product.currentStock} ${product.unit}",
                        fontSize = 9.sp,
                        color = if (isLowStock) HighDensityLowStock else HighDensityPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = HighDensityTextPrimary,
                maxLines = 2
            )

            Text(
                text = "Barcode: ${product.barcode}",
                fontSize = 10.sp,
                color = HighDensityTextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${product.price}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = HighDensityPrimary
                )

                if (product.isWeightBased) {
                    IconButton(
                        onClick = onWeightScale,
                        modifier = Modifier
                            .size(30.dp)
                            .background(HighDensityPrimary.copy(alpha = 0.12f), shape = CircleShape)
                    ) {
                        Icon(Icons.Default.Scale, contentDescription = "Weigh Item", tint = HighDensityPrimary, modifier = Modifier.size(16.dp))
                    }
                } else {
                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier
                            .size(30.dp)
                            .background(HighDensityPrimary, shape = CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add to Cart", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onQtyChange: (Double) -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = HighDensityTextPrimary)
            Text(
                text = "₹${item.product.price} / ${item.product.unit} • GST ${item.product.gstTaxRate}%",
                fontSize = 10.sp,
                color = HighDensityTextSecondary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = { onQtyChange(item.quantity - 1.0) },
                modifier = Modifier.size(22.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = null, tint = HighDensityTextSecondary, modifier = Modifier.size(14.dp))
            }

            Text(
                text = if (item.product.isWeightBased) String.format("%.2f", item.quantity) else "${item.quantity.toInt()}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = HighDensityTextPrimary
            )

            IconButton(
                onClick = { onQtyChange(item.quantity + 1.0) },
                modifier = Modifier.size(22.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = HighDensityTextSecondary, modifier = Modifier.size(14.dp))
            }

            Text(
                text = "₹${String.format("%.1f", item.total)}",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = HighDensityPrimary,
                modifier = Modifier.padding(start = 4.dp)
            )

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(22.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = HighDensityLowStock, modifier = Modifier.size(14.dp))
            }
        }
    }
}
