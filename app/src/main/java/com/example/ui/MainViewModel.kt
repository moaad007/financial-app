package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.ClientEntity
import com.example.data.DebtEntity
import com.example.data.InventoryHistoryEntity
import com.example.data.ProductEntity
import com.example.data.SaleEntity
import com.example.data.SaleItemEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BusinessSettings(
    val companyName: String = "BizLedger Morocco",
    val address: String = "Avenue des FAR, Casablanca",
    val phone: String = "+212 522-456789",
    val ice: String = "",
    val rc: String = "",
    val iff: String = "",
    val patente: String = "",
    val cnss: String = "",
    val logoText: String = "OS"
)

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    // --- SESSION STATE (Module 1 — Auth) ---
    private val _currentUser = MutableStateFlow<UserEntity?>(UserEntity(1, "Sarah", "Admin"))
    val currentUser = _currentUser.asStateFlow()

    // --- MOROCCO COMPLIANCE BUSINESS SETTINGS ---
    private val _businessSettings = MutableStateFlow<BusinessSettings?>(null)
    val businessSettings: StateFlow<BusinessSettings?> = _businessSettings.asStateFlow()

    // --- THEME MODE (0 = System, 1 = Light, 2 = Dark) ---
    private val _themeMode = MutableStateFlow<Int>(0)
    val themeMode: StateFlow<Int> = _themeMode.asStateFlow()

    fun loadBusinessSettings(context: android.content.Context) {
        val prefs = context.getSharedPreferences("biz_settings", android.content.Context.MODE_PRIVATE)
        _themeMode.value = prefs.getInt("themeMode", 0)
        val adminName = prefs.getString("adminName", "Sarah") ?: "Sarah"
        _currentUser.value = UserEntity(1, adminName, "Admin")
        _businessSettings.value = BusinessSettings(
            companyName = prefs.getString("companyName", "BizLedger Morocco") ?: "BizLedger Morocco",
            address = prefs.getString("address", "Avenue des FAR, Casablanca") ?: "Avenue des FAR, Casablanca",
            phone = prefs.getString("phone", "+212 522-456789") ?: "+212 522-456789",
            ice = prefs.getString("ice", "154321987000123") ?: "154321987000123", // Example defaults
            rc = prefs.getString("rc", "45678") ?: "45678",
            iff = prefs.getString("iff", "9876543") ?: "9876543",
            patente = prefs.getString("patente", "12345678") ?: "12345678",
            cnss = prefs.getString("cnss", "5544332") ?: "5544332",
            logoText = prefs.getString("logoText", "OM") ?: "OM"
        )
    }

    fun saveThemeMode(context: android.content.Context, mode: Int) {
        val prefs = context.getSharedPreferences("biz_settings", android.content.Context.MODE_PRIVATE).edit()
        prefs.putInt("themeMode", mode)
        prefs.apply()
        _themeMode.value = mode
    }

    fun saveBusinessSettings(context: android.content.Context, settings: BusinessSettings, adminName: String) {
        val prefs = context.getSharedPreferences("biz_settings", android.content.Context.MODE_PRIVATE).edit()
        prefs.putString("companyName", settings.companyName)
        prefs.putString("address", settings.address)
        prefs.putString("phone", settings.phone)
        prefs.putString("ice", settings.ice)
        prefs.putString("rc", settings.rc)
        prefs.putString("iff", settings.iff)
        prefs.putString("patente", settings.patente)
        prefs.putString("cnss", settings.cnss)
        prefs.putString("logoText", settings.logoText)
        prefs.putString("adminName", adminName)
        prefs.apply()
        _businessSettings.value = settings
        _currentUser.value = UserEntity(1, adminName, "Admin")
    }

    // Preseeded single profile for Admin
    val demoUsers = listOf(
        UserEntity(1, "Sarah", "Admin")
    )

    fun login(user: UserEntity) {
        _currentUser.value = user
    }

    fun logout() {
        // Enforce-single-user: logout is disabled in monouser application
    }

    // --- CORES DATA FLOWS ---
    val clients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<SaleEntity>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val debts: StateFlow<List<DebtEntity>> = repository.allDebts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryHistory: StateFlow<List<InventoryHistoryEntity>> = repository.allInventoryHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ACTIVE CART STATE (Sales checkout) ---
    private val _cart = MutableStateFlow<Map<Int, Int>>(emptyMap()) // productId to quantity
    val cart = _cart.asStateFlow()

    fun addToCart(product: ProductEntity) {
        val current = _cart.value.toMutableMap()
        val count = current.getOrDefault(product.id, 0)
        if (count < product.stockQuantity) {
            current[product.id] = count + 1
            _cart.value = current
        }
    }

    fun removeFromCart(product: ProductEntity) {
        val current = _cart.value.toMutableMap()
        val count = current.getOrDefault(product.id, 0)
        if (count > 1) {
            current[product.id] = count - 1
        } else {
            current.remove(product.id)
        }
        _cart.value = current
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    // --- GLOBAL SEARCH & FILTER STATE ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus = _selectedStatus.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategory.value = category
    }

    fun setStatusFilter(status: String?) {
        _selectedStatus.value = status
    }

    // Filtered Client state
    val filteredClients = combine(clients, searchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.phone.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Products state
    val filteredProducts = combine(products, searchQuery, selectedCategory) { list, query, cat ->
        var res = list
        if (query.isNotBlank()) {
            res = res.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.barcode.contains(query, ignoreCase = true) ||
                it.supplier.contains(query, ignoreCase = true)
            }
        }
        if (cat != null) {
            res = res.filter { it.category == cat }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Debts state
    val filteredDebts = combine(debts, searchQuery, selectedStatus) { list, query, status ->
        var res = list
        if (query.isNotBlank()) {
            res = res.filter { it.personName.contains(query, ignoreCase = true) }
        }
        if (status != null) {
            res = res.filter { it.status == status }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Sales state
    val filteredSales = combine(sales, searchQuery, selectedStatus) { list, query, status ->
        var res = list
        if (query.isNotBlank()) {
            res = res.filter {
                it.id.toString() == query ||
                (it.clientName?.contains(query, ignoreCase = true) ?: false)
            }
        }
        if (status != null) {
            res = res.filter { it.invoiceStatus == status }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Transactions
    val filteredTransactions = combine(transactions, searchQuery, selectedCategory) { list, query, cat ->
        var res = list
        if (query.isNotBlank()) {
            res = res.filter { it.title.contains(query, ignoreCase = true) }
        }
        if (cat != null) {
            res = res.filter { it.category == cat }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- ACTION EXECUTORS & PERMISSION GUARD ---
    fun isAdmin(): Boolean = true

    // CLIENT ACTIONS
    fun saveClient(client: ClientEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Employees CAN create/edit clients
        viewModelScope.launch {
            try {
                repository.insertClient(client)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to save client: ${e.localizedMessage}")
            }
        }
    }

    fun deleteClient(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isAdmin()) {
            onError("Permission Denied: Only Admins can delete client profiles.")
            return
        }
        viewModelScope.launch {
            try {
                repository.deleteClient(id)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to delete client: ${e.localizedMessage}")
            }
        }
    }

    // PRODUCT/STOCK ACTIONS
    fun saveProduct(product: ProductEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isAdmin()) {
            onError("Permission Denied: Employees can view stock but cannot create/edit product items.")
            return
        }
        viewModelScope.launch {
            try {
                repository.insertProduct(product)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to save product: ${e.localizedMessage}")
            }
        }
    }

    fun deleteProduct(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isAdmin()) {
            onError("Permission Denied: Only Admins can delete products from the inventory.")
            return
        }
        viewModelScope.launch {
            try {
                repository.deleteProduct(id)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to delete product: ${e.localizedMessage}")
            }
        }
    }

    fun addStockQuantity(
        productId: Int,
        quantity: Int,
        purchasePrice: Double,
        supplier: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isAdmin()) {
            onError("Permission Denied: Stock intake (Sel3a In) must be authorized by an Admin.")
            return
        }
        viewModelScope.launch {
            try {
                repository.addStock(
                    productId = productId,
                    quantityAdded = quantity,
                    purchasePrice = purchasePrice,
                    supplier = supplier,
                    date = System.currentTimeMillis(),
                    employeeName = _currentUser.value?.username ?: "Admin"
                )
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to update stock: ${e.localizedMessage}")
            }
        }
    }

    // FINANCE / DEBT ACTIONS
    fun saveTransaction(tx: TransactionEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isAdmin() && tx.type == "Expense") {
            onError("Permission Denied: Only Admin users can authorize company expense logs.")
            return
        }
        viewModelScope.launch {
            try {
                repository.insertTransaction(tx)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to record cash transaction: ${e.localizedMessage}")
            }
        }
    }

    fun deleteTransaction(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isAdmin()) {
            onError("Permission Denied: Only Admin users are authorized to delete financial records.")
            return
        }
        viewModelScope.launch {
            try {
                repository.deleteTransaction(id)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to delete cash transaction: ${e.localizedMessage}")
            }
        }
    }

    fun recordDebtPayment(debtId: Int, amt: Double, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.recordDebtPayment(
                    debtId = debtId,
                    paymentAmount = amt,
                    employeeName = _currentUser.value?.username ?: "User",
                    date = System.currentTimeMillis()
                )
                onSuccess()
            } catch (e: Exception) {
                onError("Payment failed: ${e.localizedMessage}")
            }
        }
    }

    fun saveDebt(debt: DebtEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.insertDebt(debt)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to save debt: ${e.localizedMessage}")
            }
        }
    }

    fun getSaleItemsForSale(saleId: Int): kotlinx.coroutines.flow.Flow<List<SaleItemEntity>> {
        return repository.getSaleItemsForSale(saleId)
    }

    fun deleteDebt(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isAdmin()) {
            onError("Permission Denied: Only Admin users can delete debt entries.")
            return
        }
        viewModelScope.launch {
            try {
                repository.deleteDebt(id)
                onSuccess()
            } catch (e: Exception) {
                onError("Failed to delete debt: ${e.localizedMessage}")
            }
        }
    }

    // SALES CHECKOUT (Sel3a Out)
    fun processCheckout(
        clientId: Int?,
        discount: Double,
        invoiceStatus: String, // "Paid", "Unpaid", "Partial"
        amountPaid: Double,     // For Cash Flow and partial status
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        val cartMap = _cart.value
        if (cartMap.isEmpty()) {
            onError("Checkout failed: Cart is currently empty.")
            return
        }

        viewModelScope.launch {
            try {
                // Gather list of product entities to check stock and pricing
                val pList = products.value
                val itemsToSell = mutableListOf<Pair<ProductEntity, Int>>()

                for ((pId, qty) in cartMap) {
                    val prod = pList.find { it.id == pId }
                    if (prod == null) {
                        onError("Checkout failed: Product with ID $pId not found.")
                        return@launch
                    }
                    if (prod.stockQuantity < qty) {
                        onError("Checkout failed: Only ${prod.stockQuantity} elements left of '${prod.name}'. Please adjustment sale quantity.")
                        return@launch
                    }
                    itemsToSell.add(prod to qty)
                }

                val saleId = repository.createSale(
                    clientId = clientId,
                    employeeName = _currentUser.value?.username ?: "Staff",
                    items = itemsToSell,
                    discount = discount,
                    invoiceStatus = invoiceStatus,
                    amountPaid = amountPaid,
                    date = System.currentTimeMillis()
                )

                // Empty the cart
                clearCart()
                onSuccess(saleId)

            } catch (e: Exception) {
                onError("Sale process error: ${e.localizedMessage}")
            }
        }
    }
}

class MainViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
