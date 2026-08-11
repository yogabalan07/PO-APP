package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    indices = [Index(value = ["barcode"], unique = true)]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val barcode: String,
    val name: String,
    val category: String,
    val price: Double,
    val costPrice: Double,
    val unit: String = "pcs", // "kg", "pcs", "pack", "liter", "gm"
    val currentStock: Double,
    val lowStockThreshold: Double = 10.0,
    val expiryDate: String = "", // YYYY-MM-DD
    val isWeightBased: Boolean = false,
    val gstTaxRate: Double = 5.0, // Percentage, e.g. 0.0, 5.0, 12.0
    val imageUrl: String? = null
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNo: String,
    val timestamp: Long = System.currentTimeMillis(),
    val subTotal: Double,
    val taxAmount: Double,
    val discountAmount: Double,
    val discountType: String = "FIXED", // "PERCENT", "FIXED"
    val discountValue: Double = 0.0,
    val grandTotal: Double,
    val paymentMethod: String = "CASH", // "CASH", "UPI", "CARD"
    val amountPaid: Double = 0.0,
    val changeGiven: Double = 0.0,
    val cashierName: String = "Cashier John",
    val customerName: String = "Walk-in Customer",
    val customerPhone: String = "",
    val status: String = "COMPLETED", // "COMPLETED", "RETURNED"
    val itemsJson: String = "" // JSON summary of items
)

@Entity(tableName = "bill_items")
data class BillItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val billInvoiceNo: String,
    val productId: Int,
    val productName: String,
    val barcode: String,
    val unitPrice: Double,
    val quantity: Double,
    val unit: String,
    val taxRate: Double,
    val itemTotal: Double
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val company: String,
    val phone: String,
    val email: String,
    val address: String,
    val pendingBalance: Double = 0.0
)

@Entity(tableName = "purchase_orders")
data class PurchaseOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val supplierId: Int,
    val supplierName: String,
    val orderDate: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val status: String = "RECEIVED", // "PENDING", "RECEIVED"
    val itemsSummary: String
)

@Entity(
    tableName = "customers",
    indices = [Index(value = ["phone"], unique = true)]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val loyaltyPoints: Int = 0,
    val totalSpent: Double = 0.0
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userRole: String,
    val userName: String,
    val action: String,
    val details: String
)

@Entity(tableName = "inventory_logs")
data class InventoryLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val barcode: String,
    val changeType: String, // "RESTOCK", "SALE_DEDUCT", "ADJUSTMENT", "RETURN"
    val quantityChange: Double,
    val resultingStock: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
