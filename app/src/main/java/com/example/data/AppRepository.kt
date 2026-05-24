package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val clientDao = db.clientDao()
    private val productDao = db.productDao()
    private val saleDao = db.saleDao()
    private val saleItemDao = db.saleItemDao()
    private val debtDao = db.debtDao()
    private val transactionDao = db.transactionDao()
    private val inventoryHistoryDao = db.inventoryHistoryDao()

    // --- USERS SECTION ---
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun deleteUser(id: Int) = userDao.deleteUser(id)

    // --- CLIENTS SECTION ---
    val allClients: Flow<List<ClientEntity>> = clientDao.getAllClients()
    suspend fun getClientById(id: Int): ClientEntity? = clientDao.getClientById(id)
    suspend fun insertClient(client: ClientEntity) = clientDao.insertClient(client)
    suspend fun deleteClient(id: Int) = clientDao.deleteClient(id)

    // --- PRODUCTS SECTION ---
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    suspend fun getProductById(id: Int): ProductEntity? = productDao.getProductById(id)
    suspend fun getProductByBarcode(barcode: String): ProductEntity? = productDao.getProductByBarcode(barcode)
    suspend fun insertProduct(product: ProductEntity) = productDao.insertProduct(product)
    suspend fun deleteProduct(id: Int) = productDao.deleteProduct(id)

    // --- DEBTS SECTION ---
    val allDebts: Flow<List<DebtEntity>> = debtDao.getAllDebts()
    suspend fun insertDebt(debt: DebtEntity) = debtDao.insertDebt(debt)
    suspend fun deleteDebt(id: Int) = debtDao.deleteDebt(id)

    // --- TRANSACTIONS SECTION ---
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    suspend fun insertTransaction(transaction: TransactionEntity) = transactionDao.insertTransaction(transaction)
    suspend fun deleteTransaction(id: Int) = transactionDao.deleteTransaction(id)

    // --- INVENTORY HISTORY SECTION ---
    val allInventoryHistory: Flow<List<InventoryHistoryEntity>> = inventoryHistoryDao.getAllInventoryHistory()

    suspend fun addStock(
        productId: Int,
        quantityAdded: Int,
        purchasePrice: Double,
        supplier: String,
        date: Long,
        employeeName: String
    ) {
        val p = productDao.getProductById(productId) ?: return
        
        // Update product stock and purchase price
        val updatedProduct = p.copy(
            stockQuantity = p.stockQuantity + quantityAdded,
            purchasePrice = purchasePrice,
            supplier = supplier
        )
        productDao.insertProduct(updatedProduct)

        // Add history record
        val historyEntry = InventoryHistoryEntity(
            productId = productId,
            productName = p.name,
            quantityAdded = quantityAdded,
            purchasePrice = purchasePrice,
            supplier = supplier,
            date = date
        )
        inventoryHistoryDao.insertInventoryHistory(historyEntry)

        // Log transaction as an expense
        val expenseTotal = quantityAdded * purchasePrice
        val transaction = TransactionEntity(
            title = "Stock Purchase: ${p.name} (x$quantityAdded)",
            description = "Purchased stock from supplier $supplier",
            amount = expenseTotal,
            category = "Product Purchase",
            type = "Expense",
            paymentMethod = "Cash",
            date = date,
            createdBy = employeeName
        )
        transactionDao.insertTransaction(transaction)
    }

    // --- SALES / checkout BUSINESS FLOW ---
    val allSales: Flow<List<SaleEntity>> = saleDao.getAllSales()
    fun getSaleItemsForSale(saleId: Int): Flow<List<SaleItemEntity>> = saleItemDao.getSaleItemsForSale(saleId)

    suspend fun createSale(
        clientId: Int?,
        employeeName: String,
        items: List<Pair<ProductEntity, Int>>, // Product to Quantity
        discount: Double,
        invoiceStatus: String, // "Paid", "Unpaid", "Partial"
        amountPaid: Double,     // For Cash Flow and partial status
        date: Long
    ): Long {
        var totalCost = 0.0
        for ((prod, qty) in items) {
            totalCost += prod.sellingPrice * qty
        }
        val finalTotal = totalCost - discount

        // 1. Insert Sale header
        val client = clientId?.let { clientDao.getClientById(it) }
        val sale = SaleEntity(
            clientId = clientId,
            clientName = client?.name,
            employeeName = employeeName,
            total = finalTotal,
            discount = discount,
            date = date,
            invoiceStatus = invoiceStatus
        )
        val saleId = saleDao.insertSale(sale).toInt()

        // 2. Insert items and update inventory quantities
        for ((prod, qty) in items) {
            val itemEntity = SaleItemEntity(
                saleId = saleId,
                productId = prod.id,
                productName = prod.name,
                quantity = qty,
                purchasePrice = prod.purchasePrice,
                sellingPrice = prod.sellingPrice
            )
            saleItemDao.insertSaleItem(itemEntity)

            // Reduce inventory quantity
            val updatedProd = prod.copy(
                stockQuantity = (prod.stockQuantity - qty).coerceAtLeast(0)
            )
            productDao.insertProduct(updatedProd)
        }

        // 3. Update Client's spent counters and optional budget limit
        if (client != null) {
            val updatedSpent = client.totalSpent + finalTotal
            val updatedUsedBudget = client.usedBudget + finalTotal
            val newRemainingBudget = (client.totalBudget - updatedUsedBudget).coerceAtLeast(0.0)

            // Calculate rest due if partial/unpaid
            val outstandingAmount = (finalTotal - amountPaid).coerceAtLeast(0.0)
            val updatedDebt = client.currentDebt + outstandingAmount

            val updatedClient = client.copy(
                totalSpent = updatedSpent,
                usedBudget = updatedUsedBudget,
                remainingBudget = newRemainingBudget,
                currentDebt = updatedDebt
            )
            clientDao.insertClient(updatedClient)

            // 4. Create debt if partial/unpaid
            if (outstandingAmount > 0.0) {
                val newDebt = DebtEntity(
                    personName = client.name,
                    clientId = client.id,
                    amount = outstandingAmount,
                    paidAmount = 0.0,
                    remainingAmount = outstandingAmount,
                    dueDate = date + (7 * 24 * 60 * 60 * 1000), // Due in 7 days by default
                    status = if (amountPaid > 0.0) "Partially Paid" else "Pending",
                    type = "Client",
                    notes = "Merged from Invoice #${saleId}"
                )
                debtDao.insertDebt(newDebt)
            }
        }

        // 5. Create cash-flow transaction for key-value entry (Income)
        if (amountPaid > 0.0) {
            val transaction = TransactionEntity(
                title = "Sale Income: Invoice #${saleId}",
                description = "Sold items to ${client?.name ?: "Walk-in Client"}",
                amount = amountPaid,
                category = "Sales Revenue",
                type = "Income",
                paymentMethod = "Cash",
                date = date,
                createdBy = employeeName
            )
            transactionDao.insertTransaction(transaction)
        }

        return saleId.toLong()
    }

    suspend fun recordDebtPayment(debtId: Int, paymentAmount: Double, employeeName: String, date: Long) {
        // Query current debts
        val list = allDebts.firstOrNull() ?: return
        val debt = list.find { it.id == debtId } ?: return

        val newPaid = debt.paidAmount + paymentAmount
        val newRemaining = (debt.amount - newPaid).coerceAtLeast(0.0)
        val newStatus = if (newRemaining <= 0.0) "Paid" else "Partially Paid"

        val updatedDebt = debt.copy(
            paidAmount = newPaid,
            remainingAmount = newRemaining,
            status = newStatus
        )
        debtDao.insertDebt(updatedDebt)

        // Update Client's current debt as well
        if (debt.type == "Client" && debt.clientId != null) {
            val client = clientDao.getClientById(debt.clientId)
            if (client != null) {
                val updatedClient = client.copy(
                    currentDebt = (client.currentDebt - paymentAmount).coerceAtLeast(0.0)
                )
                clientDao.insertClient(updatedClient)
            }
        }

        // Log transaction
        val isIncome = debt.type == "Client"
        val category = if (isIncome) "Sales Revenue" else "Product Purchase"
        val transaction = TransactionEntity(
            title = "Debt Payment: ${debt.personName}",
            description = "Recorded payment against debt of ${debt.amount}. Outstanding: $newRemaining",
            amount = paymentAmount,
            category = category,
            type = if (isIncome) "Income" else "Expense",
            paymentMethod = "Cash",
            date = date,
            createdBy = employeeName
        )
        transactionDao.insertTransaction(transaction)
    }
}
