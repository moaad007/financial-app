package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ProductEntity
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InventoryScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(0) } // 0 = Products index, 1 = Stock history

    val products by viewModel.filteredProducts.collectAsState()
    val history by viewModel.inventoryHistory.collectAsState()

    var showAddProductDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var productToRestock by remember { mutableStateOf<ProductEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("inventory_screen")
    ) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Product Directory", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Inventory, "Products") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Restock History (Sel3a In)", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.History, "History") }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (activeTab == 0) {
                // --- CATEGORIES LIST & PRODUCT INDEX ---
                if (products.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No stock items defined.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Define your products to establish pricing parameters.",
                            fontSize = 11.sp,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(products) { prod ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "SKU Code: ${prod.barcode} • Cat: ${prod.category}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Buying Cost", fontSize = 10.sp, color = Color.Gray)
                                                Text("$${String.format(Locale.getDefault(), "%.1f", prod.purchasePrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                            }
                                            Column {
                                                Text("Selling margin", fontSize = 10.sp, color = Color.Gray)
                                                Text("$${String.format(Locale.getDefault(), "%.1f", prod.sellingPrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Column {
                                                Text("Restock alert limit", fontSize = 10.sp, color = Color.Gray)
                                                Text("< ${prod.minimumStockAlert} unit", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            val isLow = prod.stockQuantity <= prod.minimumStockAlert
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isLow) Color(0xFFFFEBEE) else Color(0xFFE8F5E9))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "${prod.stockQuantity} elements in storage",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isLow) Color(0xFFC62828) else Color(0xFF2E7D32)
                                                )
                                            }

                                            Text(
                                                text = "From ${prod.supplier}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    // Action buttons (restricted for Employees)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // Restock intake (Sel3a In)
                                        IconButton(
                                            onClick = {
                                                if (viewModel.isAdmin()) {
                                                    productToRestock = prod
                                                } else {
                                                    Toast.makeText(context, "Permission Blocked: Restock intake is limited to Admin.", Toast.LENGTH_LONG).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                                .size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Input,
                                                contentDescription = "Restock",
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        // Edit
                                        IconButton(
                                            onClick = {
                                                if (viewModel.isAdmin()) {
                                                    productToEdit = prod
                                                } else {
                                                    Toast.makeText(context, "Permission Blocked: Only Admin can modify products details.", Toast.LENGTH_LONG).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .background(Color.Gray.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                                .size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit product",
                                                tint = Color.DarkGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        // Delete
                                        IconButton(
                                            onClick = {
                                                viewModel.deleteProduct(
                                                    id = prod.id,
                                                    onSuccess = { Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show() },
                                                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                                )
                                            },
                                            modifier = Modifier
                                                .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                                                .size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete product",
                                                tint = Color(0xFFC62828),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Add Floating action button
                FloatingActionButton(
                    onClick = {
                        if (viewModel.isAdmin()) {
                            showAddProductDialog = true
                        } else {
                            Toast.makeText(context, "Permission Blocked: Only Admin can register new product catalogs.", Toast.LENGTH_LONG).show()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("add_product_fab")
                ) {
                    Icon(Icons.Default.Add, "Add product", tint = Color.White)
                }

            } else {
                // --- RESTOCK HISTORY LOGS ---
                if (history.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No storage historical restocks yet.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Historical additions appear whenever restocks are triggered by Admin.",
                            fontSize = 11.sp,
                            color = Color.Gray.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history) { record ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = record.productName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Supplier: ${record.supplier}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(
                                                Date(record.date)
                                            ),
                                            fontSize = 10.sp,
                                            color = Color.LightGray
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "+${record.quantityAdded} element(s)",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "@ $${String.format(Locale.getDefault(), "%.2f", record.purchasePrice)} cost",
                                            fontSize = 11.sp,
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
    }

    // --- DIALOG: ADD PRODUCT ---
    if (showAddProductDialog) {
        ProductFormDialog(
            title = "Establish New Asset Product",
            onDismiss = { showAddProductDialog = false },
            onSave = { entity ->
                viewModel.saveProduct(
                    product = entity,
                    onSuccess = {
                        showAddProductDialog = false
                        Toast.makeText(context, "Product saved successfully", Toast.LENGTH_SHORT).show()
                    },
                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                )
            }
        )
    }

    // --- DIALOG: EDIT PRODUCT ---
    productToEdit?.let { existing ->
        ProductFormDialog(
            title = "Edit Product Parameters",
            existingProduct = existing,
            onDismiss = { productToEdit = null },
            onSave = { entity ->
                viewModel.saveProduct(
                    product = entity,
                    onSuccess = {
                        productToEdit = null
                        Toast.makeText(context, "Product changed successfully", Toast.LENGTH_SHORT).show()
                    },
                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                )
            }
        )
    }

    // --- DIALOG: PROCESS INTAKE (RESTOCK - Sel3a In) ---
    productToRestock?.let { prod ->
        var quantityRestockStr by remember { mutableStateOf("") }
        var purchaseCostStr by remember { mutableStateOf(prod.purchasePrice.toString()) }
        var supplierName by remember { mutableStateOf(prod.supplier) }

        Dialog(onDismissRequest = { productToRestock = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .testTag("restock_dialog"),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Warehouse Restock Intake (Sel3a In)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Increasing storage for: ${prod.name}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = quantityRestockStr,
                        onValueChange = { quantityRestockStr = it },
                        label = { Text("Quantity Restocked (Boxes/Units)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = purchaseCostStr,
                        onValueChange = { purchaseCostStr = it },
                        label = { Text("Unit Buying Cost ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = supplierName,
                        onValueChange = { supplierName = it },
                        label = { Text("Provider/Supplier name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { productToRestock = null },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val qty = quantityRestockStr.toIntOrNull()
                                val costVal = purchaseCostStr.toDoubleOrNull()
                                if (qty == null || qty <= 0 || costVal == null || costVal <= 0.0) {
                                    Toast.makeText(context, "Invalid input bounds.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                viewModel.addStockQuantity(
                                    productId = prod.id,
                                    quantity = qty,
                                    purchasePrice = costVal,
                                    supplier = supplierName,
                                    onSuccess = {
                                        productToRestock = null
                                        Toast.makeText(context, "Stock levels aggregated successfully!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("restock_submit_button")
                        ) {
                            Text("Import Stock")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(
    title: String,
    existingProduct: ProductEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var pName by remember { mutableStateOf(existingProduct?.name ?: "") }
    var barcode by remember { mutableStateOf(existingProduct?.barcode ?: "") }
    var category by remember { mutableStateOf(existingProduct?.category ?: "Electronics") }
    var purchaseCost by remember { mutableStateOf(existingProduct?.purchasePrice?.toString() ?: "") }
    var sellingCost by remember { mutableStateOf(existingProduct?.sellingPrice?.toString() ?: "") }
    var stockAmt by remember { mutableStateOf(existingProduct?.stockQuantity?.toString() ?: "0") }
    var minLimit by remember { mutableStateOf(existingProduct?.minimumStockAlert?.toString() ?: "5") }
    var supplier by remember { mutableStateOf(existingProduct?.supplier ?: "") }

    var errorText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .testTag("product_dialog_form"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                item {
                    OutlinedTextField(
                        value = pName,
                        onValueChange = { pName = it },
                        label = { Text("Product name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text("Barcode / SKU") },
                            leadingIcon = { Icon(Icons.Default.QrCode, "SKU") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )

                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("Category") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = purchaseCost,
                            onValueChange = { purchaseCost = it },
                            label = { Text("Cost Price ($)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = sellingCost,
                            onValueChange = { sellingCost = it },
                            label = { Text("Selling Price ($)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = stockAmt,
                            onValueChange = { stockAmt = it },
                            label = { Text("Initial Stock") },
                            enabled = existingProduct == null, // Only initial for safety
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = minLimit,
                            onValueChange = { minLimit = it },
                            label = { Text("Alert Limit") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = supplier,
                        onValueChange = { supplier = it },
                        label = { Text("Supplier provider name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorText.isNotEmpty()) {
                    item {
                        Text(errorText, fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.SemiBold)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Exit")
                        }

                        Button(
                            onClick = {
                                val pCost = purchaseCost.toDoubleOrNull()
                                val sCost = sellingCost.toDoubleOrNull()
                                val stockVal = stockAmt.toIntOrNull()
                                val alertLimit = minLimit.toIntOrNull()

                                if (pName.isBlank() || pCost == null || sCost == null || stockVal == null || alertLimit == null) {
                                    errorText = "Please fill in all numerical thresholds correctly."
                                    return@Button
                                }

                                val payload = ProductEntity(
                                    id = existingProduct?.id ?: 0,
                                    name = pName,
                                    barcode = if (barcode.isBlank()) (System.currentTimeMillis() % 100000).toString() else barcode,
                                    category = category,
                                    purchasePrice = pCost,
                                    sellingPrice = sCost,
                                    stockQuantity = stockVal,
                                    minimumStockAlert = alertLimit,
                                    supplier = if (supplier.isBlank()) "General supplier" else supplier
                                )

                                onSave(payload)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("product_dialog_submit")
                        ) {
                            Text("Confirm Save")
                        }
                    }
                }
            }
        }
    }
}
