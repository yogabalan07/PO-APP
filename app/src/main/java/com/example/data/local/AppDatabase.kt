package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        BillEntity::class,
        BillItemEntity::class,
        SupplierEntity::class,
        PurchaseOrderEntity::class,
        CustomerEntity::class,
        AuditLogEntity::class,
        InventoryLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun billDao(): BillDao
    abstract fun supplierDao(): SupplierDao
    abstract fun purchaseOrderDao(): PurchaseOrderDao
    abstract fun customerDao(): CustomerDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun inventoryLogDao(): InventoryLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grocery_pos_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Seed initial database in background
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { database ->
                                    seedDatabase(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedDatabase(db: AppDatabase) {
            val productDao = db.productDao()
            val supplierDao = db.supplierDao()
            val customerDao = db.customerDao()
            val auditLogDao = db.auditLogDao()
            val billDao = db.billDao()

            // Seed initial products
            val initialProducts = listOf(
                ProductEntity(barcode = "8901001001", name = "Amul Fresh Milk 1L", category = "Dairy & Eggs", price = 66.0, costPrice = 58.0, unit = "liter", currentStock = 45.0, lowStockThreshold = 10.0, expiryDate = "2026-08-15", isWeightBased = false, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001002", name = "Organic Red Tomatoes", category = "Fresh Vegetables", price = 40.0, costPrice = 28.0, unit = "kg", currentStock = 25.0, lowStockThreshold = 5.0, expiryDate = "2026-08-14", isWeightBased = true, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001003", name = "Fresh Washington Apples", category = "Fresh Fruits", price = 180.0, costPrice = 140.0, unit = "kg", currentStock = 18.5, lowStockThreshold = 5.0, expiryDate = "2026-08-22", isWeightBased = true, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001004", name = "Royal Basmati Rice 5kg", category = "Staples & Rice", price = 480.0, costPrice = 410.0, unit = "pack", currentStock = 30.0, lowStockThreshold = 8.0, expiryDate = "2027-01-01", isWeightBased = false, gstTaxRate = 5.0),
                ProductEntity(barcode = "8901001005", name = "Britannia Brown Bread 400g", category = "Bakery & Sweets", price = 50.0, costPrice = 40.0, unit = "pack", currentStock = 8.0, lowStockThreshold = 10.0, expiryDate = "2026-08-12", isWeightBased = false, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001006", name = "Tata Salt Iodized 1kg", category = "Staples & Rice", price = 28.0, costPrice = 22.0, unit = "pack", currentStock = 60.0, lowStockThreshold = 15.0, expiryDate = "2028-05-10", isWeightBased = false, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001007", name = "Lays Classic Salted Chips 50g", category = "Snacks & Beverages", price = 20.0, costPrice = 15.0, unit = "pack", currentStock = 80.0, lowStockThreshold = 20.0, expiryDate = "2026-11-30", isWeightBased = false, gstTaxRate = 12.0),
                ProductEntity(barcode = "8901001008", name = "Cadbury Dairy Milk Silk 150g", category = "Bakery & Sweets", price = 175.0, costPrice = 140.0, unit = "pcs", currentStock = 35.0, lowStockThreshold = 10.0, expiryDate = "2026-12-15", isWeightBased = false, gstTaxRate = 18.0),
                ProductEntity(barcode = "8901001009", name = "Fortune Sunflower Oil 1L", category = "Staples & Rice", price = 155.0, costPrice = 130.0, unit = "liter", currentStock = 28.0, lowStockThreshold = 10.0, expiryDate = "2027-04-10", isWeightBased = false, gstTaxRate = 5.0),
                ProductEntity(barcode = "8901001010", name = "Farm Fresh Organic Eggs 12pk", category = "Dairy & Eggs", price = 90.0, costPrice = 72.0, unit = "pack", currentStock = 15.0, lowStockThreshold = 5.0, expiryDate = "2026-08-18", isWeightBased = false, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001011", name = "Onions Premium Fresh", category = "Fresh Vegetables", price = 35.0, costPrice = 24.0, unit = "kg", currentStock = 40.0, lowStockThreshold = 10.0, expiryDate = "2026-08-25", isWeightBased = true, gstTaxRate = 0.0),
                ProductEntity(barcode = "8901001012", name = "Colgate Total Toothpaste 150g", category = "Household", price = 120.0, costPrice = 95.0, unit = "pcs", currentStock = 22.0, lowStockThreshold = 5.0, expiryDate = "2027-08-01", isWeightBased = false, gstTaxRate = 18.0)
            )
            productDao.insertAllProducts(initialProducts)

            // Seed Suppliers
            supplierDao.insertSupplier(SupplierEntity(name = "Rajesh Sharma", company = "Metro Wholesale Dairy & Foods", phone = "+91 98765 43210", email = "orders@metrodairy.com", address = "Industrial Area Phase 2", pendingBalance = 4500.0))
            supplierDao.insertSupplier(SupplierEntity(name = "Suresh Patel", company = "GreenField Organic Produce Ltd", phone = "+91 98123 45678", email = "supply@greenfieldorganic.in", address = "Wholesale Vegetable Market Yard", pendingBalance = 2200.0))
            supplierDao.insertSupplier(SupplierEntity(name = "Anand FMCG Distributors", company = "Anand Consumer Products", phone = "+91 99887 76655", email = "contact@anandfmcg.com", address = "Sector 14 Logistics Hub", pendingBalance = 0.0))

            // Seed Customers
            customerDao.insertCustomer(CustomerEntity(name = "Rahul Sharma", phone = "9876543210", email = "rahul@gmail.com", loyaltyPoints = 140, totalSpent = 14200.0))
            customerDao.insertCustomer(CustomerEntity(name = "Priya Verma", phone = "9123456789", email = "priya@yahoo.com", loyaltyPoints = 85, totalSpent = 8500.0))
            customerDao.insertCustomer(CustomerEntity(name = "Amit Kumar", phone = "9988001122", email = "amit.k@hotmail.com", loyaltyPoints = 42, totalSpent = 4200.0))

            // Seed initial Bills
            val bill1 = BillEntity(
                invoiceNo = "INV-2026-1001",
                timestamp = System.currentTimeMillis() - 86400000, // yesterday
                subTotal = 310.0,
                taxAmount = 15.5,
                discountAmount = 10.0,
                discountType = "FIXED",
                discountValue = 10.0,
                grandTotal = 315.5,
                paymentMethod = "UPI",
                amountPaid = 315.5,
                changeGiven = 0.0,
                cashierName = "Cashier John",
                customerName = "Rahul Sharma",
                customerPhone = "9876543210",
                status = "COMPLETED",
                itemsJson = "[{\"name\":\"Amul Fresh Milk 1L\",\"qty\":2,\"price\":66},{\"name\":\"Fresh Washington Apples\",\"qty\":1.0,\"price\":180}]"
            )
            billDao.insertBill(bill1)

            val bill2 = BillEntity(
                invoiceNo = "INV-2026-1002",
                timestamp = System.currentTimeMillis() - 3600000 * 3, // 3 hrs ago
                subTotal = 670.0,
                taxAmount = 33.5,
                discountAmount = 0.0,
                discountType = "FIXED",
                discountValue = 0.0,
                grandTotal = 703.5,
                paymentMethod = "CASH",
                amountPaid = 800.0,
                changeGiven = 96.5,
                cashierName = "Cashier John",
                customerName = "Walk-in Customer",
                customerPhone = "",
                status = "COMPLETED",
                itemsJson = "[{\"name\":\"Royal Basmati Rice 5kg\",\"qty\":1,\"price\":480},{\"name\":\"Farm Fresh Organic Eggs 12pk\",\"qty\":1,\"price\":90},{\"name\":\"Lays Classic Salted Chips 50g\",\"qty\":5,\"price\":20}]"
            )
            billDao.insertBill(bill2)

            // Seed initial Audit log
            auditLogDao.insertLog(AuditLogEntity(timestamp = System.currentTimeMillis() - 10000, userRole = "ADMIN", userName = "Admin Manager", action = "SYSTEM_INITIALIZED", details = "Initial store inventory and parameters loaded successfully."))
        }
    }
}
