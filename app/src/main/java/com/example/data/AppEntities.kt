package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val role: String // "Admin" or "Employee"
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val address: String,
    val notes: String = "",
    val totalSpent: Double = 0.0,
    val totalBudget: Double = 0.0,
    val usedBudget: Double = 0.0,
    val remainingBudget: Double = 0.0,
    val currentDebt: Double = 0.0,
    val ice: String = "",
    val rc: String = "",
    val iff: String = "",
    val patente: String = ""
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val barcode: String,
    val category: String,
    val purchasePrice: Double,
    val sellingPrice: Double,
    val stockQuantity: Int,
    val minimumStockAlert: Int,
    val supplier: String,
    val notes: String = ""
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: Int?,
    val clientName: String?,
    val employeeName: String,
    val total: Double,
    val discount: Double,
    val date: Long,
    val invoiceStatus: String // "Paid", "Unpaid", "Partial"
)

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val saleId: Int,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val purchasePrice: Double,
    val sellingPrice: Double
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personName: String, // Client or Supplier Name
    val clientId: Int?,     // Client ID if client debt, null if supplier
    val amount: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val dueDate: Long,
    val status: String,    // "Pending", "Partially Paid", "Paid", "Overdue"
    val type: String,      // "Client" (money they owe us) or "Supplier" (money we owe them)
    val notes: String = ""
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val amount: Double,
    val category: String, // "Rent", "Salaries", "Transport", "Utilities", "Product Purchase", "Miscellaneous", "Sales Revenue"
    val type: String,     // "Income" or "Expense"
    val paymentMethod: String, // "Cash", "Card", "Transfer"
    val date: Long,
    val createdBy: String
)

@Entity(tableName = "inventory_history")
data class InventoryHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val quantityAdded: Int,
    val purchasePrice: Double,
    val supplier: String,
    val date: Long
)
