package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AuditLogEntity
import com.example.data.local.BillEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.InventoryLogEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity
import com.example.data.remote.GeminiService
import com.example.data.repository.PosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CartItem(
    val product: ProductEntity,
    var quantity: Double = 1.0
) {
    val total: Double get() = product.price * quantity
    val tax: Double get() = (total * product.gstTaxRate) / 100.0
}

enum class UserRole {
    ADMIN, CASHIER
}

class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = PosRepository(db)
    private val geminiService = GeminiService()

    // Role & Login State
    private val _currentUserRole = MutableStateFlow(UserRole.CASHIER)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _cashierName = MutableStateFlow("Cashier John")
    val cashierName: StateFlow<String> = _cashierName.asStateFlow()

    // Billing / Cart State
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _discountType = MutableStateFlow("FIXED") // "FIXED" or "PERCENT"
    val discountType: StateFlow<String> = _discountType.asStateFlow()

    private val _discountValue = MutableStateFlow(0.0)
    val discountValue: StateFlow<Double> = _discountValue.asStateFlow()

    private val _paymentMethod = MutableStateFlow("CASH") // "CASH", "UPI", "CARD"
    val paymentMethod: StateFlow<String> = _paymentMethod.asStateFlow()

    private val _amountPaidInput = MutableStateFlow("")
    val amountPaidInput: StateFlow<String> = _amountPaidInput.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<CustomerEntity?>(null)
    val selectedCustomer: StateFlow<CustomerEntity?> = _selectedCustomer.asStateFlow()

    private val _customerPhoneInput = MutableStateFlow("")
    val customerPhoneInput: StateFlow<String> = _customerPhoneInput.asStateFlow()

    private val _customerNameInput = MutableStateFlow("Walk-in Customer")
    val customerNameInput: StateFlow<String> = _customerNameInput.asStateFlow()

    // Dialog & Screen UI States
    private val _lastGeneratedInvoice = MutableStateFlow<BillEntity?>(null)
    val lastGeneratedInvoice: StateFlow<BillEntity?> = _lastGeneratedInvoice.asStateFlow()

    private val _showReceiptDialog = MutableStateFlow(false)
    val showReceiptDialog: StateFlow<Boolean> = _showReceiptDialog.asStateFlow()

    private val _showBarcodeScannerModal = MutableStateFlow(false)
    val showBarcodeScannerModal: StateFlow<Boolean> = _showBarcodeScannerModal.asStateFlow()

    private val _showWeightCalcModal = MutableStateFlow(false)
    val showWeightCalcModal: StateFlow<Boolean> = _showWeightCalcModal.asStateFlow()
    private val _productForWeightCalc = MutableStateFlow<ProductEntity?>(null)
    val productForWeightCalc: StateFlow<ProductEntity?> = _productForWeightCalc.asStateFlow()

    private val _showVoiceBillingModal = MutableStateFlow(false)
    val showVoiceBillingModal: StateFlow<Boolean> = _showVoiceBillingModal.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // AI State
    private val _aiReport = MutableStateFlow<String>("")
    val aiReport: StateFlow<String> = _aiReport.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Offline / Sync Status
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("Just now (Offline Ready)")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    // Products Stream filtered by search & category
    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _selectedCategory,
        _searchQuery
    ) { products, category, query ->
        products.filter { product ->
            val matchesCategory = (category == "All" || product.category == category)
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.barcode.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts: StateFlow<List<ProductEntity>> = repository.lowStockProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBills: StateFlow<List<BillEntity>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSales: StateFlow<Double?> = repository.totalSalesAmount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalBillsCount: StateFlow<Int> = repository.totalBillsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val suppliers: StateFlow<List<SupplierEntity>> = repository.allSuppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchaseOrders: StateFlow<List<PurchaseOrderEntity>> = repository.allPurchaseOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<CustomerEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryLogs: StateFlow<List<InventoryLogEntity>> = repository.inventoryLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearToast() { _toastMessage.value = null }

    // User Role Actions
    fun switchRole(newRole: UserRole, pin: String): Boolean {
        if (newRole == UserRole.ADMIN) {
            if (pin == "1234" || pin == "0000") { // Admin PIN
                _currentUserRole.value = UserRole.ADMIN
                _toastMessage.value = "Switched to Administrator Mode"
                return true
            } else {
                _toastMessage.value = "Invalid Admin PIN (Default: 1234)"
                return false
            }
        } else {
            _currentUserRole.value = UserRole.CASHIER
            _toastMessage.value = "Switched to Cashier Mode"
            return true
        }
    }

    // Category & Search
    fun selectCategory(category: String) { _selectedCategory.value = category }
    fun updateSearchQuery(query: String) { _searchQuery.value = query }

    // Cart Actions
    fun addToCart(product: ProductEntity, quantity: Double = 1.0) {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.product.id == product.id }

        if (existingIndex >= 0) {
            val existingItem = currentList[existingIndex]
            val newQty = existingItem.quantity + quantity
            if (newQty <= product.currentStock) {
                currentList[existingIndex] = existingItem.copy(quantity = newQty)
            } else {
                _toastMessage.value = "Only ${product.currentStock} ${product.unit} available in stock!"
                return
            }
        } else {
            if (quantity <= product.currentStock) {
                currentList.add(CartItem(product, quantity))
            } else {
                _toastMessage.value = "Only ${product.currentStock} ${product.unit} available in stock!"
                return
            }
        }
        _cartItems.value = currentList
    }

    fun updateCartQuantity(productId: Int, newQuantity: Double) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
            return
        }
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val product = currentList[index].product
            if (newQuantity <= product.currentStock) {
                currentList[index] = currentList[index].copy(quantity = newQuantity)
                _cartItems.value = currentList
            } else {
                _toastMessage.value = "Cannot exceed stock level (${product.currentStock} ${product.unit})"
            }
        }
    }

    fun removeFromCart(productId: Int) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _discountValue.value = 0.0
        _amountPaidInput.value = ""
        _selectedCustomer.value = null
        _customerPhoneInput.value = ""
        _customerNameInput.value = "Walk-in Customer"
    }

    // Barcode Scanner Action
    fun onBarcodeScanned(barcode: String) {
        viewModelScope.launch {
            val product = repository.getProductByBarcode(barcode)
            if (product != null) {
                addToCart(product, 1.0)
                _toastMessage.value = "Added: ${product.name}"
                _showBarcodeScannerModal.value = false
            } else {
                _toastMessage.value = "No product found with barcode $barcode"
            }
        }
    }

    // Weight Calculator Modal
    fun openWeightCalculator(product: ProductEntity) {
        _productForWeightCalc.value = product
        _showWeightCalcModal.value = true
    }

    fun closeWeightCalculator() {
        _showWeightCalcModal.value = false
        _productForWeightCalc.value = null
    }

    fun openBarcodeScannerModal() { _showBarcodeScannerModal.value = true }
    fun closeBarcodeScannerModal() { _showBarcodeScannerModal.value = false }

    fun openVoiceBillingModal() { _showVoiceBillingModal.value = true }
    fun closeVoiceBillingModal() { _showVoiceBillingModal.value = false }

    fun processVoiceInput(voiceText: String) {
        viewModelScope.launch {
            val matches = geminiService.parseVoiceBillingCommand(voiceText, allProducts.value)
            if (matches.isNotEmpty()) {
                matches.forEach { (product, qty) ->
                    addToCart(product, qty)
                }
                _toastMessage.value = "Voice parsed: Added ${matches.size} items to cart"
                closeVoiceBillingModal()
            } else {
                _toastMessage.value = "Could not identify items from speech: '$voiceText'"
            }
        }
    }

    // Discounts & Payments
    fun setDiscount(type: String, value: Double) {
        _discountType.value = type
        _discountValue.value = value
    }

    fun setPaymentMethod(method: String) { _paymentMethod.value = method }
    fun setAmountPaidInput(input: String) { _amountPaidInput.value = input }

    fun selectCustomerByPhone(phone: String) {
        _customerPhoneInput.value = phone
        viewModelScope.launch {
            val customer = customers.value.find { it.phone == phone }
            if (customer != null) {
                _selectedCustomer.value = customer
                _customerNameInput.value = customer.name
                _toastMessage.value = "Customer linked: ${customer.name} (${customer.loyaltyPoints} pts)"
            } else {
                _selectedCustomer.value = null
                if (_customerNameInput.value.isBlank()) _customerNameInput.value = "Walk-in Customer"
            }
        }
    }

    fun setCustomerNameInput(name: String) { _customerNameInput.value = name }

    // Checkout Calculations
    fun getSubTotal(): Double = _cartItems.value.sumOf { it.total }
    fun getTaxAmount(): Double = _cartItems.value.sumOf { it.tax }

    fun getDiscountAmount(): Double {
        val sub = getSubTotal()
        return if (_discountType.value == "PERCENT") {
            (sub * _discountValue.value) / 100.0
        } else {
            _discountValue.value.coerceAtMost(sub)
        }
    }

    fun getGrandTotal(): Double {
        val total = getSubTotal() + getTaxAmount() - getDiscountAmount()
        return total.coerceAtLeast(0.0)
    }

    fun getChangeGiven(): Double {
        val paid = _amountPaidInput.value.toDoubleOrNull() ?: 0.0
        return (paid - getGrandTotal()).coerceAtLeast(0.0)
    }

    // Complete Checkout
    fun completeCheckout() {
        val items = _cartItems.value
        if (items.isEmpty()) {
            _toastMessage.value = "Cart is empty!"
            return
        }

        val grandTotal = getGrandTotal()
        val paid = if (_paymentMethod.value == "CASH") {
            _amountPaidInput.value.toDoubleOrNull() ?: grandTotal
        } else grandTotal

        if (_paymentMethod.value == "CASH" && paid < grandTotal) {
            _toastMessage.value = "Paid amount is less than grand total!"
            return
        }

        val timeStamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        val invoiceNo = "INV-$timeStamp"

        viewModelScope.launch {
            val finalInvoiceNo = repository.processBillCheckout(
                invoiceNo = invoiceNo,
                items = items.map { Pair(it.product, it.quantity) },
                subTotal = getSubTotal(),
                taxAmount = getTaxAmount(),
                discountAmount = getDiscountAmount(),
                discountType = _discountType.value,
                discountValue = _discountValue.value,
                grandTotal = grandTotal,
                paymentMethod = _paymentMethod.value,
                amountPaid = paid,
                changeGiven = (paid - grandTotal).coerceAtLeast(0.0),
                cashierName = _cashierName.value,
                customerName = _customerNameInput.value,
                customerPhone = _customerPhoneInput.value
            )

            // Prepare receipt dialog object
            _lastGeneratedInvoice.value = BillEntity(
                invoiceNo = finalInvoiceNo,
                timestamp = System.currentTimeMillis(),
                subTotal = getSubTotal(),
                taxAmount = getTaxAmount(),
                discountAmount = getDiscountAmount(),
                discountType = _discountType.value,
                discountValue = _discountValue.value,
                grandTotal = grandTotal,
                paymentMethod = _paymentMethod.value,
                amountPaid = paid,
                changeGiven = (paid - grandTotal).coerceAtLeast(0.0),
                cashierName = _cashierName.value,
                customerName = _customerNameInput.value,
                customerPhone = _customerPhoneInput.value,
                status = "COMPLETED",
                itemsJson = items.joinToString { "${it.product.name} x${it.quantity}" }
            )

            _showReceiptDialog.value = true
            _toastMessage.value = "Bill created successfully! Invoice: $finalInvoiceNo"
            clearCart()
        }
    }

    fun closeReceiptDialog() { _showReceiptDialog.value = false }

    fun processRefund(invoiceNo: String) {
        viewModelScope.launch {
            repository.returnBill(invoiceNo, _cashierName.value)
            _toastMessage.value = "Invoice $invoiceNo has been refunded & stock restored."
        }
    }

    // Inventory Product CRUD
    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.addOrUpdateProduct(product)
            _toastMessage.value = "Product saved successfully"
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            _toastMessage.value = "Product deleted"
        }
    }

    // AI Inventory Reorder Analysis
    fun fetchAiDemandReport() {
        viewModelScope.launch {
            _isAiLoading.value = true
            val report = geminiService.getDemandPredictionsAndReorderSuggestions(allProducts.value)
            _aiReport.value = report
            _isAiLoading.value = false
        }
    }

    // Suppliers & Purchase Orders
    fun addSupplier(supplier: SupplierEntity) {
        viewModelScope.launch {
            repository.addSupplier(supplier)
            _toastMessage.value = "Supplier added: ${supplier.company}"
        }
    }

    fun createPurchaseOrder(supplierId: Int, supplierName: String, totalAmount: Double, summary: String) {
        viewModelScope.launch {
            repository.createPurchaseOrder(supplierId, supplierName, totalAmount, summary)
            _toastMessage.value = "Purchase Order created for $supplierName"
        }
    }

    // Customer CRUD
    fun addCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.addCustomer(customer)
            _toastMessage.value = "Customer added: ${customer.name}"
        }
    }

    // Sync Action
    fun syncCloudData() {
        viewModelScope.launch {
            _isSyncing.value = true
            kotlinx.coroutines.delay(1200) // Simulate cloud sync
            _isSyncing.value = false
            _lastSyncTime.value = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()) + " (Cloud Synced)"
            _toastMessage.value = "Offline data successfully synced to cloud!"
        }
    }
}
