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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import com.example.data.DebtEntity
import com.example.data.TransactionEntity
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FinanceScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(0) } // 0 = Cash Ledger, 1 = Debts Ledger

    val transactions by viewModel.filteredTransactions.collectAsState()
    val debts by viewModel.filteredDebts.collectAsState()

    var showAddTxDialog by remember { mutableStateOf(false) }
    var showAddDebtDialog by remember { mutableStateOf(false) }
    var debtPaymentTarget by remember { mutableStateOf<DebtEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("finance_screen")
    ) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Cash Flows", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.ReceiptLong, "Ledger") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Debts Tracker", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Payments, "Debts") }
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (activeTab == 0) {
                // --- CASH FLOW STATEMENT LEDGER ---
                if (transactions.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No financial movement recorded.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Incomes/Expenses logs appear here.",
                            fontSize = 11.sp,
                            color = Color.Gray.copy(alpha = 0.7f),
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
                        items(transactions) { tx ->
                            val isIncome = tx.type == "Income"
                            val bulletColor = if (isIncome) Color(0xFF2E7D32) else Color(0xFFD32F2F)

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(bulletColor.copy(alpha = 0.12f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isIncome) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                                contentDescription = tx.type,
                                                tint = bulletColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = tx.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Cat: ${tx.category} • Method: ${tx.paymentMethod}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                            Text(
                                                text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(
                                                    Date(tx.date)
                                                ),
                                                fontSize = 10.sp,
                                                color = Color.LightGray
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${if (isIncome) "+" else "-"}$${String.format(Locale.getDefault(), "%.2f", tx.amount)}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = bulletColor
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        IconButton(
                                            onClick = {
                                                viewModel.deleteTransaction(
                                                    id = tx.id,
                                                    onSuccess = { Toast.makeText(context, "Transaction deleted", Toast.LENGTH_SHORT).show() },
                                                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                                )
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.LightGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = { showAddTxDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("add_tx_fab")
                ) {
                    Icon(Icons.Default.Add, "Debit Transaction", tint = Color.White)
                }

            } else {
                // --- DEBTS LEDGER COMPONENT (Module 6) ---
                if (debts.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No active Debts/Owed money.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Click FAB below to create Supplier or Custom client debt reminders.",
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
                        items(debts) { debt ->
                            val isClientDebt = debt.type == "Client"
                            val headerLabel = if (isClientDebt) "Clients (Credit)" else "Supplier Debt"
                            val stateColor = when (debt.status) {
                                "Paid" -> Color(0xFF2E7D32)
                                "Pending" -> Color(0xFFF57C00)
                                "Partially Paid" -> Color(0xFF1976D2)
                                else -> Color(0xFFD32F2F) // Overdue
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (debt.status != "Paid") {
                                            debtPaymentTarget = debt
                                        } else {
                                            Toast.makeText(context, "Debt has already been settled and fully cleared!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = debt.personName,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "$headerLabel • Status: ${debt.status}",
                                                fontSize = 11.sp,
                                                color = stateColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "$${String.format(Locale.getDefault(), "%.1f", debt.remainingAmount)}",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = stateColor
                                                )
                                                Text(
                                                    text = "/ $${String.format(Locale.getDefault(), "%.1f", debt.amount)} total",
                                                    fontSize = 10.sp,
                                                    color = Color.Gray
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(6.dp))

                                            IconButton(
                                                onClick = {
                                                    viewModel.deleteDebt(
                                                        id = debt.id,
                                                        onSuccess = { Toast.makeText(context, "Debt deleted", Toast.LENGTH_SHORT).show() },
                                                        onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                                    )
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Debt",
                                                    tint = Color.LightGray,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = "Due Date",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            val limitDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
                                                Date(debt.dueDate)
                                            )
                                            Text(
                                                text = " Due Limit: $limitDate",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }

                                        if (debt.status != "Paid") {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    "Click to Pay (Recouvrement)",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = { showAddDebtDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("add_debt_fab")
                ) {
                    Icon(Icons.Default.Add, "Add Debt", tint = Color.White)
                }
            }
        }
    }

    // --- DIALOG: ADD TRANSACTION MANUAL ---
    if (showAddTxDialog) {
        val categories = listOf("Rent", "Salaries", "Utilities", "Transport", "Sales Revenue", "Miscellaneous")
        var title by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("Expense") } // Income, Expense
        var category by remember { mutableStateOf("Rent") }
        var paymentMethod by remember { mutableStateOf("Cash") } // Cash, Card, Transfer

        var expandedCatDrop by remember { mutableStateOf(false) }
        var expandedMethodDrop by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAddTxDialog = false }) {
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
                        .testTag("add_transaction_dialog"),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Add Manual Ledger Entry",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title (e.g., Shop electricity bill)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Type Income or Expense selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { type = "Expense" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "Expense") Color(0xFFD32F2F) else Color(0xFFE2E9E5)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Expense", color = if (type == "Expense") Color.White else Color.DarkGray, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { type = "Income" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "Income") Color(0xFF2E7D32) else Color(0xFFE2E9E5)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Income", color = if (type == "Income") Color.White else Color.DarkGray, fontSize = 12.sp)
                        }
                    }

                    // Category dropdown
                    @OptIn(ExperimentalMaterial3Api::class)
                    ExposedDropdownMenuBox(
                        expanded = expandedCatDrop,
                        onExpandedChange = { expandedCatDrop = !expandedCatDrop }
                    ) {
                        TextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Ledger Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCatDrop) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCatDrop,
                            onDismissRequest = { expandedCatDrop = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        category = cat
                                        expandedCatDrop = false
                                    }
                                )
                            }
                        }
                    }

                    // Payment method selection
                    @OptIn(ExperimentalMaterial3Api::class)
                    ExposedDropdownMenuBox(
                        expanded = expandedMethodDrop,
                        onExpandedChange = { expandedMethodDrop = !expandedMethodDrop }
                    ) {
                        TextField(
                            value = paymentMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Payment Method") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMethodDrop) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedMethodDrop,
                            onDismissRequest = { expandedMethodDrop = false }
                        ) {
                            listOf("Cash", "Card", "Transfer").forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method) },
                                    onClick = {
                                        paymentMethod = method
                                        expandedMethodDrop = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddTxDialog = false },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Discard")
                        }

                        Button(
                            onClick = {
                                val amt = amountStr.toDoubleOrNull()
                                if (title.isBlank() || amt == null || amt <= 0) {
                                    Toast.makeText(context, "Please configure exact numerical entries.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                val payload = TransactionEntity(
                                    title = title,
                                    description = "Manual record",
                                    amount = amt,
                                    category = category,
                                    type = type,
                                    paymentMethod = paymentMethod,
                                    date = System.currentTimeMillis(),
                                    createdBy = viewModel.currentUser.value?.username ?: "User"
                                )

                                viewModel.saveTransaction(
                                    tx = payload,
                                    onSuccess = {
                                        showAddTxDialog = false
                                        Toast.makeText(context, "Ledger entry updated!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("tx_submit_button")
                        ) {
                            Text("Record Cash")
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: CREATE CUSTOM DEBT (Supplier or Customer debt manual) ---
    if (showAddDebtDialog) {
        var debtorName by remember { mutableStateOf("") }
        var totalDebtStr by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("Supplier") } // Client or Supplier

        Dialog(onDismissRequest = { showAddDebtDialog = false }) {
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
                        .testTag("add_debt_dialog"),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Register Debt Ledger Entry",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = debtorName,
                        onValueChange = { debtorName = it },
                        label = { Text("Person / Provider Company name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = totalDebtStr,
                        onValueChange = { totalDebtStr = it },
                        label = { Text("Owed Amount ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Debt Type Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { type = "Supplier" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "Supplier") Color(0xFFE65100) else Color(0xFFE2E9E5)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("We Owe (Supplier)", color = if (type == "Supplier") Color.White else Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { type = "Client" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == "Client") Color(0xFF1976D2) else Color(0xFFE2E9E5)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("They Owe (Client)", color = if (type == "Client") Color.White else Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDebtDialog = false },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val amt = totalDebtStr.toDoubleOrNull()
                                if (debtorName.isBlank() || amt == null || amt <= 0) {
                                    Toast.makeText(context, "Invalid name or amount details.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                val payload = DebtEntity(
                                    personName = debtorName,
                                    clientId = null, // Manual ledger
                                    amount = amt,
                                    paidAmount = 0.0,
                                    remainingAmount = amt,
                                    dueDate = System.currentTimeMillis() + (14 * 24 * 60 * 60 * 1000), // 14 days due
                                    status = "Pending",
                                    type = type,
                                    notes = "Manually configured debt sheet"
                                )

                                viewModel.saveDebt(
                                    debt = payload,
                                    onSuccess = {
                                        showAddDebtDialog = false
                                        Toast.makeText(context, "Debt ledger initialized!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("debt_submit_button")
                        ) {
                            Text("Log Debt")
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: RECORD PAYMENT AGAINST DEBT (RECOUVREMENT) ---
    debtPaymentTarget?.let { target ->
        var registerProgressPaymentStr by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { debtPaymentTarget = null }) {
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
                        .testTag("debt_payment_dialog"),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Commit Debt Installment Payment",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Recording cash collected against outstanding balance of ${target.personName}.\nActive balance due: $${target.remainingAmount}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = registerProgressPaymentStr,
                        onValueChange = { registerProgressPaymentStr = it },
                        label = { Text("Cash Amount Received ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { debtPaymentTarget = null },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Discard")
                        }

                        Button(
                            onClick = {
                                val inputAmt = registerProgressPaymentStr.toDoubleOrNull()
                                if (inputAmt == null || inputAmt <= 0) {
                                    Toast.makeText(context, "Invalid number inputs.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (inputAmt > target.remainingAmount) {
                                    Toast.makeText(context, "Paid exceeds limit balance!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                viewModel.recordDebtPayment(
                                    debtId = target.id,
                                    amt = inputAmt,
                                    onSuccess = {
                                        debtPaymentTarget = null
                                        Toast.makeText(context, "Payment registered, active cash books updated!", Toast.LENGTH_LONG).show()
                                    },
                                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("debt_payment_confirm")
                        ) {
                            Text("Proceed Cash")
                        }
                    }
                }
            }
        }
    }
}


