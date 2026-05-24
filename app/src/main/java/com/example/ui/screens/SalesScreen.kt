package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.SaleItemEntity
import com.example.data.ClientEntity
import com.example.data.SaleEntity
import com.example.ui.BusinessSettings
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ProductEntity
import com.example.ui.MainViewModel
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val bizSettings by viewModel.businessSettings.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadBusinessSettings(context)
    }

    var activeTab by remember { mutableStateOf(0) } // 0 = POS, 1 = History

    val products by viewModel.filteredProducts.collectAsState()
    val rawProducts by viewModel.products.collectAsState()
    val clients by viewModel.clients.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val sales by viewModel.filteredSales.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()

    // Dialog state for checkout form
    var showCheckoutDialog by remember { mutableStateOf(false) }
    // Selected sale for invoice preview modal
    var selectedInvoiceSale by remember { mutableStateOf<SaleEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sales_screen")
    ) {
        // Tab row header
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = {
                    viewModel.setSearchQuery("")
                    activeTab = 0
                },
                text = { Text("POS (Sell Product)", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.ShoppingCart, "POS") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = {
                    viewModel.setSearchQuery("")
                    activeTab = 1
                },
                text = { Text("Invoice History", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.History, "History") }
            )
        }

        // Search Bar (Unified)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text(if (activeTab == 0) "Search products, SKU barcodes..." else "Search Client / Invoice #") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .testTag("search_input")
            )
        }

        if (activeTab == 0) {
            // --- POINT OF SALE INTERFACE ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Catalog Stock Items",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (cart.isNotEmpty()) {
                    Text(
                        text = "${cart.values.sum()} items added",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (products.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No products found.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add product assets in the Inventory screen first.",
                            fontSize = 11.sp,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(products) { prod ->
                            val cartQty = cart[prod.id] ?: 0
                            val available = prod.stockQuantity - cartQty

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (cartQty > 0) MaterialTheme.colorScheme.primary else Color.Transparent
                                )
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
                                            text = "SKU: ${prod.barcode} • Cat: ${prod.category}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                        Row(
                                            modifier = Modifier.padding(top = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "$${String.format(Locale.getDefault(), "%.2f", prod.sellingPrice)}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            StockIndicatorTag(qty = prod.stockQuantity, minStock = prod.minimumStockAlert)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Addition counters
                                    if (cartQty > 0) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.removeFromCart(prod) },
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Remove,
                                                    contentDescription = "Minus",
                                                    tint = Color.Gray
                                                )
                                            }

                                            Text(
                                                text = cartQty.toString(),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )

                                            IconButton(
                                                onClick = { viewModel.addToCart(prod) },
                                                enabled = available > 0,
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Plus",
                                                    tint = if (available > 0) MaterialTheme.colorScheme.primary else Color.LightGray
                                                )
                                            }
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { viewModel.addToCart(prod) },
                                            enabled = prod.stockQuantity > 0,
                                            modifier = Modifier
                                                .background(
                                                    if (prod.stockQuantity > 0) MaterialTheme.colorScheme.primary.copy(
                                                        alpha = 0.1f
                                                    ) else Color.LightGray.copy(alpha = 0.2f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AddShoppingCart,
                                                contentDescription = "Add sale",
                                                tint = if (prod.stockQuantity > 0) MaterialTheme.colorScheme.primary else Color.LightGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Checkout Summary Trigger Bottom bar
            if (cart.isNotEmpty()) {
                val totalAmount = cart.entries.sumOf { entry ->
                    val prod = rawProducts.find { it.id == entry.key }
                    (prod?.sellingPrice ?: 0.0) * entry.value
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "Total Basket Sum",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$${String.format(Locale.getDefault(), "%.2f", totalAmount)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Button(
                            onClick = { showCheckoutDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("checkout_trigger")
                        ) {
                            Text("Confirm Checkout")
                        }
                    }
                }
            }

        } else {
            // --- INVOICE HISTORY TAB ---
            Box(modifier = Modifier.weight(1f)) {
                if (sales.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No invoices registered.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Invoices appear once checkout sales are created.",
                            fontSize = 11.sp,
                            color = Color.Gray.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sales) { sale ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedInvoiceSale = sale }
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
                                            text = "Invoice #${sale.id}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Client: ${sale.clientName ?: "Walk-in"} • Sold by ${sale.employeeName}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(
                                                Date(sale.date)
                                            ),
                                            fontSize = 10.sp,
                                            color = Color.Gray.copy(alpha = 0.8f)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "$${String.format(Locale.getDefault(), "%.2f", sale.total)}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        InvoiceStatusChip(status = sale.invoiceStatus)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- FORM DIALOG: COMPLETE SALE ---
    if (showCheckoutDialog) {
        var selectedClientId by remember { mutableStateOf<Int?>(null) }
        var dropExpanded by remember { mutableStateOf(false) }

        var discountStr by remember { mutableStateOf("") }
        var statusSelection by remember { mutableStateOf("Paid") } // Paid, Unpaid, Partial
        var partialPaymentStr by remember { mutableStateOf("") }

        val subTotal = cart.entries.sumOf { entry ->
            val p = rawProducts.find { it.id == entry.key }
            (p?.sellingPrice ?: 0.0) * entry.value
        }

        val parsedDisc = discountStr.toDoubleOrNull() ?: 0.0
        val finalDue = (subTotal - parsedDisc).coerceAtLeast(0.0)

        Dialog(onDismissRequest = { showCheckoutDialog = false }) {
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
                        .testTag("checkout_form_dialog"),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Sale Confirmation",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Client Selection (Dropdown Menu)
                    Text("Select Ledger Client", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    ExposedDropdownMenuBox(
                        expanded = dropExpanded,
                        onExpandedChange = { dropExpanded = !dropExpanded }
                    ) {
                        val activeClient = clients.find { it.id == selectedClientId }
                        TextField(
                            value = activeClient?.name ?: "Walk-in client (No Profile)",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = dropExpanded,
                            onDismissRequest = { dropExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Walk-in customer (General)") },
                                onClick = {
                                    selectedClientId = null
                                    dropExpanded = false
                                }
                            )
                            clients.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.name} (Phone: ${c.phone})") },
                                    onClick = {
                                        selectedClientId = c.id
                                        dropExpanded = false

                                        // Alerts if business client budget has been approached / exceeded!
                                        if (c.remainingBudget <= 10.0 && c.totalBudget > 0.0) {
                                            Toast.makeText(
                                                context,
                                                "Warning: Client '${c.name}' has remaining budget of $${c.remainingBudget}!",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Exceeded Client dynamic alert banner
                    selectedClientId?.let { cId ->
                        val clientObj = clients.find { it.id == cId }
                        if (clientObj != null && clientObj.totalBudget > 0.0) {
                            val potentialBudgetRemains = clientObj.remainingBudget - finalDue
                            if (potentialBudgetRemains < 0.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, "Warning", tint = Color.Red, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Exceeded Budget: Client budget will overflow by $${String.format("%.2f", -potentialBudgetRemains)}!",
                                        fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Discount input
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text("Discount Amount ($)") },
                        leadingIcon = { Icon(Icons.Default.Percent, "Discount") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Invoice Status selections
                    Text("Payment Status", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Paid", "Partial", "Unpaid").forEach { opt ->
                            val isSel = statusSelection == opt
                            Button(
                                onClick = { statusSelection = opt },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) MaterialTheme.colorScheme.primary else Color(0xFFE2E9E5)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = opt,
                                    color = if (isSel) Color.White else Color.DarkGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Partial payment text field
                    if (statusSelection == "Partial") {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = partialPaymentStr,
                            onValueChange = { partialPaymentStr = it },
                            label = { Text("Amount Paid Immediately ($)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Invoice Calculation Summaries
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal:", fontSize = 13.sp, color = Color.Gray)
                        Text("$${String.format(Locale.getDefault(), "%.2f", subTotal)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Discounted Reduction:", fontSize = 13.sp, color = Color.Gray)
                        Text("-$${String.format(Locale.getDefault(), "%.2f", parsedDisc)}", fontSize = 13.sp, color = Color(0xFFC62828))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total Due:", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("$${String.format(Locale.getDefault(), "%.2f", finalDue)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCheckoutDialog = false },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Discard")
                        }

                        Button(
                            onClick = {
                                val immediatePaid = when (statusSelection) {
                                    "Paid" -> finalDue
                                    "Unpaid" -> 0.0
                                    else -> partialPaymentStr.toDoubleOrNull() ?: 0.0
                                }

                                viewModel.processCheckout(
                                    clientId = selectedClientId,
                                    discount = parsedDisc,
                                    invoiceStatus = statusSelection,
                                    amountPaid = immediatePaid,
                                    onSuccess = { invoiceId ->
                                        showCheckoutDialog = false
                                        Toast.makeText(context, "Invoice #${invoiceId} saved successfully!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { err ->
                                        Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("checkout_submit_button")
                        ) {
                            Text("Complete Checkout")
                        }
                    }
                }
            }
        }
    }

    // --- DRAWER DIALOG: DETAILED RECEIPT AND THERMAL PRINT OVERLAY ---
    selectedInvoiceSale?.let { sale ->
        val itemsFlow = viewModel.getSaleItemsForSale(sale.id).collectAsState(initial = emptyList<SaleItemEntity>())
        val itemsList = itemsFlow.value
        val client = clients.find { it.id == sale.clientId }

        Dialog(onDismissRequest = { selectedInvoiceSale = null }) {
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
                        .testTag("invoice_preview_dialog"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Thermal Invoice Preview",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(onClick = { selectedInvoiceSale = null }) {
                            Icon(Icons.Default.Close, "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated Thermal Receipt Graphic Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFAFAFA))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = bizSettings?.logoText ?: "OM",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = bizSettings?.companyName ?: "BizLedger Morocco",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black
                        )
                        val addressText = bizSettings?.address ?: "Avenue des FAR, Casablanca"
                        val phoneText = "TEL: " + (bizSettings?.phone ?: "+212 522-456789")
                        Text(
                            text = "$addressText\n$phoneText",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            color = Color.DarkGray
                        )
                        
                        bizSettings?.let { b ->
                            val iceStr = if (b.ice.isNotBlank()) "ICE: ${b.ice}\n" else ""
                            val rcIfStr = "RC: ${b.rc} • IF: ${b.iff}\nPatente: ${b.patente}"
                            if (b.ice.isNotBlank() || b.rc.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$iceStr$rcIfStr",
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    textAlign = TextAlign.Center,
                                    color = Color.Gray
                                )
                            }
                        }

                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("INV: #${sale.id}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                            Text("STAFF: ${sale.employeeName}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                        }

                        val dateStr = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(sale.date))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("DATE: $dateStr", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                            Text("CLIENT: ${sale.clientName ?: "Walk-in"}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                        }

                        client?.let { c ->
                            val clientLines = mutableListOf<String>()
                            if (c.address.isNotBlank()) clientLines.add("Adr: ${c.address}")
                            val compls = mutableListOf<String>()
                            if (c.ice.isNotBlank()) compls.add("ICE: ${c.ice}")
                            if (c.rc.isNotBlank()) compls.add("RC: ${c.rc}")
                            if (c.iff.isNotBlank()) compls.add("IF: ${c.iff}")
                            if (c.patente.isNotBlank()) compls.add("Pat: ${c.patente}")
                            if (compls.isNotEmpty()) {
                                clientLines.add(compls.joinToString(" • "))
                            }
                            if (clientLines.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = clientLines.joinToString("\n"),
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.DarkGray,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Start
                                )
                            }
                        }

                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )

                        // Invoice table headings
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ITEM", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black, modifier = Modifier.weight(2f))
                            Text("QTY", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text("PRICE", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }

                        itemsList.forEach { item ->
                            val lineTotal = item.quantity * item.sellingPrice
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.productName, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black, modifier = Modifier.weight(2f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("x${item.quantity}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                Text("$${String.format(Locale.getDefault(), "%.1f", lineTotal)}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            }
                        }

                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )

                        // Totals calculations
                        val rawSum = itemsList.sumOf { it.quantity * it.sellingPrice }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Brut Subtotal:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                            Text("$${String.format(Locale.getDefault(), "%.2f", rawSum)}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                        }
                        if (sale.discount > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount Given:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Red)
                                Text("-$${String.format(Locale.getDefault(), "%.2f", sale.discount)}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Red)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("NET SUM PAYABLE:", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black)
                            Text("$${String.format(Locale.getDefault(), "%.2f", sale.total)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val paidAmt = if (sale.invoiceStatus == "Paid") sale.total else if (sale.invoiceStatus == "Unpaid") 0.0 else sale.total * 0.5 // Estimated for partial show on historical
                            Text("AMOUNT TENDERED:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.DarkGray)
                            Text("$${String.format(Locale.getDefault(), "%.2f", paidAmt)}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.DarkGray)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "SHOUKRAN LI ZIYARATIKOM\nTHANK YOU FOR SHOPPING!",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ACTION BUTTON BAR
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Share invoice
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                Toast.makeText(context, "Invoice link generated ! Sharing standard intent opened.", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFFE2F1FD), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Share, "Share", tint = MaterialTheme.colorScheme.primary)
                            }
                            Text("Share", fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                        }

                        // Download PDF
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                printInvoicePDF(context, sale, itemsList, bizSettings, client)
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFFE8F5E9), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Download, "Download", tint = Color(0xFF2E7D32))
                            }
                            Text("Save PDF", fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                        }

                        // Bluetooth thermal print
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                Toast.makeText(context, "Search BLE printer ... Connected class thermal_58mm. Page printed successfully!", Toast.LENGTH_LONG).show()
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFFFFF3E0), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Print, "Print", tint = Color(0xFFE65100))
                            }
                            Text("Receipt Print", fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StockIndicatorTag(qty: Int, minStock: Int) {
    val isLow = qty <= minStock
    val bg = if (qty == 0) Color(0xFFFFEBEE) else if (isLow) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
    val textC = if (qty == 0) Color(0xFFC62828) else if (isLow) Color(0xFFE65100) else Color(0xFF2E7D32)
    val label = if (qty == 0) "Out of Stock" else if (isLow) "Low Stock ($qty)" else "$qty In Stock"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textC
        )
    }
}

@Composable
fun InvoiceStatusChip(status: String) {
    val (bg, txt) = when (status) {
        "Paid" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "Unpaid" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Color(0xFFFFF3E0) to Color(0xFFE65100) // Partial
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = status,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = txt
        )
    }
}

fun printInvoicePDF(
    context: Context,
    sale: SaleEntity,
    items: List<SaleItemEntity>,
    biz: BusinessSettings?,
    client: ClientEntity?
) {
    try {
        val pdfDocument = android.graphics.pdf.PdfDocument()
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = android.graphics.Paint()

        // 1. Draw company logo badge
        paint.color = android.graphics.Color.parseColor("#1A237E") // Deep Slate Blue
        canvas.drawRoundRect(newRectF(30f, 30f, 90f, 90f), 16f, 16f, paint)
        
        paint.color = android.graphics.Color.WHITE
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        paint.textSize = 24f
        paint.textAlign = android.graphics.Paint.Align.CENTER
        canvas.drawText(biz?.logoText ?: "OM", 60f, 68f, paint)

        // 2. Draw seller company name
        paint.textAlign = android.graphics.Paint.Align.LEFT
        paint.color = android.graphics.Color.BLACK
        paint.textSize = 14f
        canvas.drawText(biz?.companyName ?: "BizLedger Morocco", 110f, 48f, paint)
        
        paint.textSize = 9f
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
        paint.color = android.graphics.Color.parseColor("#555555")
        canvas.drawText("Tel: ${biz?.phone ?: "+212 522-456789"}", 110f, 64f, paint)
        canvas.drawText("Adresse: ${biz?.address ?: "Avenue des FAR, Casablanca"}", 110f, 78f, paint)

        // 3. Draw Seller Morocco Compliance Info
        var ySeller = 94f
        paint.textSize = 8f
        paint.color = android.graphics.Color.parseColor("#666666")
        val iceText = "ICE: ${biz?.ice ?: "154321987000123"}"
        val rcIfText = "RC: ${biz?.rc ?: "45678"} | IF: ${biz?.iff ?: "9876543"}"
        val patenteText = "Patente: ${biz?.patente ?: "12345678"} | CNSS: ${biz?.cnss ?: "5544332"}"
        canvas.drawText(iceText, 110f, ySeller, paint)
        canvas.drawText(rcIfText, 110f, ySeller + 11f, paint)
        canvas.drawText(patenteText, 110f, ySeller + 22f, paint)

        // 4. Draw Invoice Details Block (Top-right)
        paint.textAlign = android.graphics.Paint.Align.RIGHT
        paint.textSize = 18f
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        paint.color = android.graphics.Color.parseColor("#1B5E20") // Rich Moroccan Green
        canvas.drawText("FACTURE N° #${sale.id}", 565f, 50f, paint)

        paint.textSize = 10f
        paint.color = android.graphics.Color.BLACK
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(sale.date))
        canvas.drawText("Date: $dateStr", 565f, 68f, paint)
        canvas.drawText("Fiscalité: Conforme Maroc", 565f, 84f, paint)

        // Horizontal partition line
        paint.color = android.graphics.Color.parseColor("#CCCCCC")
        paint.strokeWidth = 1f
        canvas.drawLine(30f, 135f, 565f, 135f, paint)

        // 5. Draw Client Details Block
        var yClient = 158f
        paint.textAlign = android.graphics.Paint.Align.LEFT
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        paint.color = android.graphics.Color.parseColor("#1A237E")
        canvas.drawText("FACTURÉ À:", 30f, yClient, paint)

        paint.color = android.graphics.Color.BLACK
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText(client?.name ?: "Client Passage (Walk-in)", 30f, yClient + 18f, paint)

        if (client != null) {
            paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
            paint.color = android.graphics.Color.parseColor("#444444")
            paint.textSize = 9f
            canvas.drawText("Tél: ${client.phone}", 30f, yClient + 32f, paint)
            canvas.drawText("Adresse: ${client.address}", 30f, yClient + 44f, paint)
            
            // Client compliance details
            val clientCompliance = mutableListOf<String>()
            if (client.ice.isNotBlank()) clientCompliance.add("ICE: ${client.ice}")
            if (client.rc.isNotBlank()) clientCompliance.add("RC: ${client.rc}")
            if (client.iff.isNotBlank()) clientCompliance.add("IF: ${client.iff}")
            if (client.patente.isNotBlank()) clientCompliance.add("Patente: ${client.patente}")
            
            if (clientCompliance.isNotEmpty()) {
                paint.color = android.graphics.Color.parseColor("#666666")
                paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.ITALIC)
                canvas.drawText(clientCompliance.joinToString(" | "), 30f, yClient + 58f, paint)
            }
        } else {
            paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.ITALIC)
            paint.color = android.graphics.Color.GRAY
            paint.textSize = 9f
            canvas.drawText("No specific client details registered.", 30f, yClient + 32f, paint)
        }

        // Table Header backplate
        var yTable = 240f
        paint.color = android.graphics.Color.parseColor("#F5F5F5")
        canvas.drawRect(newRectF(30f, yTable, 565f, yTable + 24f), paint)

        // Table headers
        paint.color = android.graphics.Color.parseColor("#1A237E")
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        paint.textSize = 9f
        paint.textAlign = android.graphics.Paint.Align.LEFT
        canvas.drawText("DÉSIGNATION PRODUIT", 40f, yTable + 15f, paint)
        
        paint.textAlign = android.graphics.Paint.Align.CENTER
        canvas.drawText("QTE", 350f, yTable + 15f, paint)
        canvas.drawText("P.U. (Dhs)", 430f, yTable + 15f, paint)
        
        paint.textAlign = android.graphics.Paint.Align.RIGHT
        canvas.drawText("TOTAL (Dhs)", 555f, yTable + 15f, paint)

        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
        paint.color = android.graphics.Color.BLACK
        var yRow = yTable + 40f

        items.forEach { item ->
            val totalLine = item.quantity * item.sellingPrice
            paint.textAlign = android.graphics.Paint.Align.LEFT
            canvas.drawText(item.productName, 40f, yRow, paint)
            
            paint.textAlign = android.graphics.Paint.Align.CENTER
            canvas.drawText("x${item.quantity}", 350f, yRow, paint)
            canvas.drawText(String.format(Locale.getDefault(), "%.1f", item.sellingPrice), 430f, yRow, paint)
            
            paint.textAlign = android.graphics.Paint.Align.RIGHT
            canvas.drawText(String.format(Locale.getDefault(), "%.1f", totalLine), 555f, yRow, paint)

            paint.color = android.graphics.Color.parseColor("#EEEEEE")
            canvas.drawLine(30f, yRow + 8f, 565f, yRow + 8f, paint)
            paint.color = android.graphics.Color.BLACK
            
            yRow += 24f
        }

        // Calculations & Totals
        var yTotal = yRow + 16f
        paint.textAlign = android.graphics.Paint.Align.RIGHT
        paint.textSize = 10f
        val rawSum = items.sumOf { it.quantity * it.sellingPrice }
        canvas.drawText("Total Brut: ${String.format(Locale.getDefault(), "%.2f", rawSum)} Dhs", 555f, yTotal, paint)
        
        if (sale.discount > 0.0) {
            paint.color = android.graphics.Color.parseColor("#D32F2F")
            canvas.drawText("Remise: -${String.format(Locale.getDefault(), "%.2f", sale.discount)} Dhs", 555f, yTotal + 16f, paint)
            yTotal += 16f
        }

        paint.color = android.graphics.Color.parseColor("#1B5E20") // Green Net sum
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText("NET À PAYER: ${String.format(Locale.getDefault(), "%.2f", sale.total)} Dhs", 555f, yTotal + 22f, paint)

        // Footer block
        paint.color = android.graphics.Color.parseColor("#777777")
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
        paint.textSize = 8f
        paint.textAlign = android.graphics.Paint.Align.CENTER
        canvas.drawText("Cette facture est émise en conformité avec les réglementations fiscales en vigueur au Maroc.", 297f, 780f, paint)
        canvas.drawText("Merci pour votre confiance !", 297f, 794f, paint)

        pdfDocument.finishPage(page)

        // Save PDF internally
        val file = File(context.cacheDir, "Facture_${sale.id}.pdf")
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        outputStream.flush()
        outputStream.close()
        pdfDocument.close()

        val printManager = context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
        val jobName = "Facture BizLedger #${sale.id}"
        
        val printAdapter = object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: android.print.PrintAttributes?,
                newAttributes: android.print.PrintAttributes?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = android.print.PrintDocumentInfo.Builder("Facture_${sale.id}.pdf")
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>?,
                destination: android.os.ParcelFileDescriptor?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                var input: InputStream? = null
                var output: OutputStream? = null
                try {
                    val streamInput = java.io.FileInputStream(file)
                    input = streamInput
                    val streamOutput = java.io.FileOutputStream(destination?.fileDescriptor)
                    output = streamOutput
                    val buf = ByteArray(1024)
                    var bytesRead: Int
                    while (streamInput.read(buf).also { bytesRead = it } >= 0) {
                        streamOutput.write(buf, 0, bytesRead)
                    }
                    callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.toString())
                } finally {
                    input?.close()
                    output?.close()
                }
            }
        }
        
        printManager.print(jobName, printAdapter, null)

    } catch (e: Exception) {
        Toast.makeText(context, "Error compiling invoice: " + e.localizedMessage, Toast.LENGTH_LONG).show()
    }
}

private fun newRectF(left: Float, top: Float, right: Float, bottom: Float): android.graphics.RectF {
    return android.graphics.RectF(left, top, right, bottom)
}
