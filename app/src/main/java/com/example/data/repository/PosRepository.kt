package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AuditLogEntity
import com.example.data.local.BillEntity
import com.example.data.local.BillItemEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.InventoryLogEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity
import kotlinx.coroutines.flow.Flow

class PosRepository(private val db: AppDatabase) {

    val allProducts: Flow<List<ProductEntity>> = db.productDao().getAllProducts()
    val lowStockProducts: Flow<List<ProductEntity>> = db.productDao().getLowStockProducts()
    val allBills: Flow<List<BillEntity>> = db.billDao().getAllBills()
    val totalSalesAmount: Flow<Double?> = db.billDao().getTotalSalesAmount()
    val totalBillsCount: Flow<Int> = db.billDao().getTotalBillsCount()
    val allSuppliers: Flow<List<SupplierEntity>> = db.supplierDao().getAllSuppliers()
    val allPurchaseOrders: Flow<List<PurchaseOrderEntity>> = db.purchaseOrderDao().getAllPurchaseOrders()
    val allCustomers: Flow<List<CustomerEntity>> = db.customerDao().getAllCustomers()
    val auditLogs: Flow<List<AuditLogEntity>> = db.auditLogDao().getAllLogs()
    val inventoryLogs: Flow<List<InventoryLogEntity>> = db.inventoryLogDao().getAllInventoryLogs()

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return db.productDao().searchProducts(query)
    }

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return if (category == "All") allProducts else db.productDao().getProductsByCategory(category)
    }

    suspend fun getProductByBarcode(barcode: String): ProductEntity? {
        return db.productDao().getProductByBarcode(barcode)
    }

    suspend fun addOrUpdateProduct(product: ProductEntity) {
        if (product.id == 0) {
            db.productDao().insertProduct(product)
            db.auditLogDao().insertLog(
                AuditLogEntity(
                    userRole = "ADMIN",
                    userName = "Admin Manager",
                    action = "ADD_PRODUCT",
                    details = "Added new product: ${product.name} (Barcode: ${product.barcode})"
                )
            )
        } else {
            db.productDao().updateProduct(product)
            db.auditLogDao().insertLog(
                AuditLogEntity(
                    userRole = "ADMIN",
                    userName = "Admin Manager",
                    action = "UPDATE_PRODUCT",
                    details = "Updated product: ${product.name} (Stock: ${product.currentStock})"
                )
            )
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        db.productDao().deleteProduct(product)
        db.auditLogDao().insertLog(
            AuditLogEntity(
                userRole = "ADMIN",
                userName = "Admin Manager",
                action = "DELETE_PRODUCT",
                details = "Deleted product: ${product.name}"
            )
        )
    }

    suspend fun processBillCheckout(
        invoiceNo: String,
        items: List<Pair<ProductEntity, Double>>, // Pair(Product, Quantity)
        subTotal: Double,
        taxAmount: Double,
        discountAmount: Double,
        discountType: String,
        discountValue: Double,
        grandTotal: Double,
        paymentMethod: String,
        amountPaid: Double,
        changeGiven: Double,
        cashierName: String,
        customerName: String,
        customerPhone: String
    ): String {
        val itemsSummaryList = mutableListOf<String>()

        // 1. Create bill item entities & update product stocks
        val billItems = items.map { (product, qty) ->
            // Deduct stock from room database
            db.productDao().updateStock(product.id, -qty)

            // Log inventory level movement transaction
            val newStock = (product.currentStock - qty).coerceAtLeast(0.0)
            db.inventoryLogDao().insertLog(
                InventoryLogEntity(
                    productId = product.id,
                    productName = product.name,
                    barcode = product.barcode,
                    changeType = "SALE_DEDUCT",
                    quantityChange = -qty,
                    resultingStock = newStock,
                    note = "Deducted via Invoice $invoiceNo"
                )
            )

            val itemTotal = (product.price * qty)
            itemsSummaryList.add("{\"name\":\"${product.name}\",\"qty\":$qty,\"price\":${product.price}}")

            BillItemEntity(
                billInvoiceNo = invoiceNo,
                productId = product.id,
                productName = product.name,
                barcode = product.barcode,
                unitPrice = product.price,
                quantity = qty,
                unit = product.unit,
                taxRate = product.gstTaxRate,
                itemTotal = itemTotal
            )
        }

        // 2. Save bill entity
        val billEntity = BillEntity(
            invoiceNo = invoiceNo,
            timestamp = System.currentTimeMillis(),
            subTotal = subTotal,
            taxAmount = taxAmount,
            discountAmount = discountAmount,
            discountType = discountType,
            discountValue = discountValue,
            grandTotal = grandTotal,
            paymentMethod = paymentMethod,
            amountPaid = amountPaid,
            changeGiven = changeGiven,
            cashierName = cashierName,
            customerName = customerName,
            customerPhone = customerPhone,
            status = "COMPLETED",
            itemsJson = "[${itemsSummaryList.joinToString(",")}]"
        )

        db.billDao().insertBill(billEntity)
        db.billDao().insertBillItems(billItems)

        // 3. Update customer loyalty if registered phone
        if (customerPhone.isNotBlank()) {
            val existingCustomer = db.customerDao().getCustomerByPhone(customerPhone)
            val pointsEarned = (grandTotal / 10).toInt() // 1 point per 10 currency spent
            if (existingCustomer != null) {
                db.customerDao().updateCustomerLoyaltyAndSpent(existingCustomer.id, pointsEarned, grandTotal)
            } else {
                db.customerDao().insertCustomer(
                    CustomerEntity(
                        name = customerName,
                        phone = customerPhone,
                        loyaltyPoints = pointsEarned,
                        totalSpent = grandTotal
                    )
                )
            }
        }

        // 4. Record audit log
        db.auditLogDao().insertLog(
            AuditLogEntity(
                userRole = "CASHIER",
                userName = cashierName,
                action = "CREATE_BILL",
                details = "Generated Invoice $invoiceNo total ₹/$$grandTotal via $paymentMethod"
            )
        )

        return invoiceNo
    }

    suspend fun returnBill(invoiceNo: String, cashierName: String) {
        val bill = db.billDao().getBillByInvoiceNo(invoiceNo) ?: return
        if (bill.status == "RETURNED") return

        // Restore stock
        val billItems = db.billDao().getBillItems(invoiceNo)
        billItems.forEach { item ->
            db.productDao().updateStock(item.productId, item.quantity)
        }

        db.billDao().markBillAsReturned(invoiceNo)

        db.auditLogDao().insertLog(
            AuditLogEntity(
                userRole = "CASHIER",
                userName = cashierName,
                action = "RETURN_BILL",
                details = "Refunded/Returned Invoice $invoiceNo (Amount: ${bill.grandTotal})"
            )
        )
    }

    suspend fun addSupplier(supplier: SupplierEntity) {
        db.supplierDao().insertSupplier(supplier)
    }

    suspend fun createPurchaseOrder(supplierId: Int, supplierName: String, totalAmount: Double, itemsSummary: String) {
        db.purchaseOrderDao().insertPurchaseOrder(
            PurchaseOrderEntity(
                supplierId = supplierId,
                supplierName = supplierName,
                totalAmount = totalAmount,
                status = "RECEIVED",
                itemsSummary = itemsSummary
            )
        )
        db.auditLogDao().insertLog(
            AuditLogEntity(
                userRole = "ADMIN",
                userName = "Admin Manager",
                action = "PURCHASE_ORDER",
                details = "Created Purchase Order from $supplierName for total amount $totalAmount"
            )
        )
    }

    suspend fun addCustomer(customer: CustomerEntity) {
        db.customerDao().insertCustomer(customer)
    }

    suspend fun logAudit(userRole: String, userName: String, action: String, details: String) {
        db.auditLogDao().insertLog(
            AuditLogEntity(
                userRole = userRole,
                userName = userName,
                action = action,
                details = details
            )
        )
    }
}
