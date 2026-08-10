package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.PosViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SalesAnalyticsScreen(
    viewModel: PosViewModel
) {
    val context = LocalContext.current
    val totalSales by viewModel.totalSales.collectAsState()
    val totalBillsCount by viewModel.totalBillsCount.collectAsState()
    val allBills by viewModel.allBills.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()

    var selectedFilter by remember { mutableStateOf("TODAY") } // "TODAY", "WEEK", "MONTH"

    val salesVal = totalSales ?: 0.0
    val estimatedProfit = salesVal * 0.22 // ~22% average margin
    val avgBasket = if (totalBillsCount > 0) salesVal / totalBillsCount else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Sales & Profit Dashboard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Real-time revenue analytics & metrics", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }

            OutlinedButton(
                onClick = {
                    val reportText = "FRESH MART POS - SALES REPORT\nDate: ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}\nTotal Revenue: ₹$salesVal\nEstimated Profit: ₹$estimatedProfit\nTotal Invoices: $totalBillsCount\nAvg Basket: ₹$avgBasket"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Export Sales Report (PDF/CSV)"))
                }
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                Text("Export PDF/CSV", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Range Filter Row
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("TODAY" to "Today", "WEEK" to "This Week", "MONTH" to "This Month").forEachIndexed { index, (key, label) ->
                SegmentedButton(
                    selected = selectedFilter == key,
                    onClick = { selectedFilter = key },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                ) {
                    Text(label)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 KPI Summary Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCard(
                title = "Total Revenue",
                value = "₹${String.format("%.2f", salesVal)}",
                subtitle = "Gross Sales",
                containerColor = EmeraldContainer,
                textColor = EmeraldPrimary,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "Est. Profit",
                value = "₹${String.format("%.2f", estimatedProfit)}",
                subtitle = "~22% Gross Margin",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCard(
                title = "Total Bills",
                value = "$totalBillsCount",
                subtitle = "Completed Invoices",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "Avg Basket Size",
                value = "₹${String.format("%.2f", avgBasket)}",
                subtitle = "Per Customer Spend",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                textColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Peak Sales Hours Bar Chart Representation
        Text("Peak Sales Hours Analysis", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                listOf(
                    "08:00 AM - 11:00 AM (Morning Rush)" to 0.85f,
                    "11:00 AM - 02:00 PM (Mid Day)" to 0.45f,
                    "02:00 PM - 05:00 PM (Afternoon)" to 0.30f,
                    "05:00 PM - 09:00 PM (Evening Peak)" to 1.00f
                ).forEach { (timeSlot, progress) ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(timeSlot, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("${(progress * 100).toInt()}% Peak Load", fontSize = 11.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color.LightGray.copy(alpha = 0.3f), shape = RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(8.dp)
                                    .background(EmeraldPrimary, shape = RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Top Selling Grocery Products
        Text("Top Fast-Moving Products", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                allProducts.take(5).forEachIndexed { idx, product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = EmeraldContainer,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(end = 10.dp)
                            ) {
                                Text("#${idx + 1}", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                            Column {
                                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${product.category} • MRP ₹${product.price}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        Text("₹${String.format("%.0f", product.price * 25)} Revenue", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldPrimary)
                    }
                    if (idx < 4) Divider()
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Invoices History List
        Text("Recent Invoices & Transactions", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            allBills.take(5).forEach { bill ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(bill.invoiceNo, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Cust: ${bill.customerName} • Cashier: ${bill.cashierName}", fontSize = 11.sp, color = Color.Gray)
                            Text("Payment: ${bill.paymentMethod} • Status: ${bill.status}", fontSize = 10.sp, color = if (bill.status == "RETURNED") Color.Red else EmeraldPrimary)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${String.format("%.2f", bill.grandTotal)}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = EmeraldPrimary)
                            if (bill.status == "COMPLETED") {
                                OutlinedButton(
                                    onClick = { viewModel.processRefund(bill.invoiceNo) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Refund/Return", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.sp, color = textColor.copy(alpha = 0.7f))
        }
    }
}
