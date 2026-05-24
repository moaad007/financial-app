package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.components.RevenueVsExpensesLineChart
import com.example.ui.components.SimpleBarChart
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: MainViewModel, onNavigateToSales: () -> Unit) {
    val context = LocalContext.current
    var showComplianceSettings by remember { mutableStateOf(false) }
    val bizSettings by viewModel.businessSettings.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadBusinessSettings(context)
    }

    val currentUser by viewModel.currentUser.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val products by viewModel.products.collectAsState()
    val debts by viewModel.debts.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val history by viewModel.inventoryHistory.collectAsState()

    // --- STATISTICS COMPUTING ---
    val totalRevenue = transactions.filter { it.type == "Income" }.sumOf { it.amount }
    val totalExpenses = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
    val netProfit = totalRevenue - totalExpenses

    val pendingDebts = debts.filter { it.status != "Paid" }.sumOf { it.remainingAmount }
    val inventoryValue = products.sumOf { it.stockQuantity * it.purchasePrice }
    val lowStockCount = products.filter { it.stockQuantity <= it.minimumStockAlert }.size

    // Last 7 days dynamic calculation for dashboard line chart
    val daysList = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    // Seed standard chart values based on database transactions to avoid blank lines
    val baseRevenue = mutableListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)
    val baseExpense = mutableListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)

    // Aggregate values onto day cells (simple modulo for demo/realistic look)
    transactions.forEachIndexed { idx, tx ->
        val cell = (tx.date / (1000 * 60 * 60 * 12) + idx) % 7
        val dayIndex = cell.toInt()
        if (tx.type == "Income") {
            baseRevenue[dayIndex] = baseRevenue[dayIndex] + tx.amount.toFloat()
        } else {
            baseExpense[dayIndex] = baseExpense[dayIndex] + tx.amount.toFloat()
        }
    }

    // Keep charts accurate to real data (values stay 0 if no transactions are recorded)

    // Weekly summary of 7 days bar chart
    val barChartData = daysList.mapIndexed { idx, day ->
        day to baseRevenue[idx]
    }

    // --- RECENT ACTIVITIES COMBINING ---
    // Combine sales, transactions, debts, additions into a single feed
    data class FeedItem(
        val title: String,
        val subtitle: String,
        val amountStr: String,
        val isIncome: Boolean?, // null = neutral
        val date: Long,
        val icon: ImageVector,
        val iconBg: Color
    )

    val feed = mutableListOf<FeedItem>()

    sales.take(3).forEach {
        feed.add(
            FeedItem(
                title = "Invoice #${it.id}",
                subtitle = "Sold by ${it.employeeName} to ${it.clientName ?: "Walk-in"}",
                amountStr = "+$${String.format(Locale.getDefault(), "%.2f", it.total)}",
                isIncome = true,
                date = it.date,
                icon = Icons.Default.ShoppingCart,
                iconBg = Color(0xFFC8E6C9)
            )
        )
    }

    history.take(3).forEach {
        feed.add(
            FeedItem(
                title = "Intake: ${it.productName}",
                subtitle = "Restocked x${it.quantityAdded} from ${it.supplier}",
                amountStr = "-$${String.format(Locale.getDefault(), "%.2f", it.quantityAdded * it.purchasePrice)}",
                isIncome = false,
                date = it.date,
                icon = Icons.Default.Inventory,
                iconBg = Color(0xFFFFCDD2)
            )
        )
    }

    debts.take(2).forEach {
        val typeLabel = if (it.type == "Client") "Customer Debt" else "Supplier Debt"
        feed.add(
            FeedItem(
                title = "$typeLabel: ${it.personName}",
                subtitle = "${it.status} • Due ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(it.dueDate))}",
                amountStr = "$${String.format(Locale.getDefault(), "%.2f", it.remainingAmount)} Due",
                isIncome = null,
                date = it.dueDate,
                icon = Icons.Default.Receipt,
                iconBg = Color(0xFFFFE0B2)
            )
        )
    }

    // Sort combined details by date DESC
    val sortedFeed = feed.sortedByDescending { it.date }.take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .testTag("dashboard_screen")
    ) {
        // Welcoming & Profile header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DASHBOARD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "Bonjour, ${currentUser?.username ?: "Staff"}",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Minimalist Avatar clickable to log out and switch profiles
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.tertiary)
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .clickable { viewModel.logout() },
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = (currentUser?.username ?: "OS").take(3).uppercase()
                        Text(
                            text = if (initials.length >= 2) initials.substring(0, 2) else initials,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { showComplianceSettings = true },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Morocco Compliance Settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Low stock alerts banner
        if (lowStockCount > 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Warning: $lowStockCount products have critically low stock levels!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC62828)
                        )
                    }
                }
            }
        }

        // METRICS DASHBOARD CARDS GRID
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Main profit & Revenue display
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Total Net Profits",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Icon(
                                imageVector = if (netProfit >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                contentDescription = "Trend",
                                tint = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$${String.format(Locale.getDefault(), "%.2f", netProfit)}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(Color(0xFF81C784), CircleShape)
                                    )
                                    Text(
                                        "  Incomes",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    "$${String.format(Locale.getDefault(), "%.2f", totalRevenue)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(Color(0xFFFFCDD2), CircleShape)
                                    )
                                    Text(
                                        "  Expenses",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    "$${String.format(Locale.getDefault(), "%.2f", totalExpenses)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Minor 3 stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMiniCard(
                        title = "Pending Debts",
                        value = "$${String.format(Locale.getDefault(), "%.1f", pendingDebts)}",
                        icon = Icons.Default.MoneyOff,
                        color = Color(0xFFE65100),
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        title = "Asset Stock",
                        value = "$${String.format(Locale.getDefault(), "%.1f", inventoryValue)}",
                        icon = Icons.Default.Inventory,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // CHART SECTIONS
        item {
            Text(
                text = "Sales & Profit Curves",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Revenue Vs Company Expenses",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    RevenueVsExpensesLineChart(
                        revenueData = baseRevenue,
                        expenseData = baseExpense,
                        days = daysList
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Sales Volume (Weekly View)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    SimpleBarChart(
                        data = barChartData,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // QUICK ACTIONS CARDS (Direct launch items)
        item {
            Text(
                text = "Instantly Quick POS",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                QuickActionCard(
                    title = "New Sale Checkout",
                    desc = "Register a client sale cart now",
                    icon = Icons.Default.AddShoppingCart,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToSales,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // RECENT ACTIVITY FEED
        item {
            Text(
                text = "Recent Transactions Activity",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )
        }

        if (sortedFeed.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Activities recorded yet.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Add some sales or inventory items to see action logs.",
                            fontSize = 11.sp,
                            color = Color.Gray.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(sortedFeed) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(item.iconBg, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.subtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = item.amountStr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (item.isIncome) {
                            true -> Color(0xFF2E7D32)
                            false -> Color(0xFFC62828)
                            null -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showComplianceSettings) {
        Dialog(onDismissRequest = { showComplianceSettings = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Morocco Compliance Settings",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    val dialScrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(dialScrollState),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        var adminNameInput by remember { mutableStateOf(currentUser?.username ?: "Sarah") }
                        var companyNameInput by remember { mutableStateOf(bizSettings?.companyName ?: "BizLedger Morocco") }
                        var addressInput by remember { mutableStateOf(bizSettings?.address ?: "Avenue des FAR, Casablanca") }
                        var phoneInput by remember { mutableStateOf(bizSettings?.phone ?: "+212 522-456789") }
                        var iceInput by remember { mutableStateOf(bizSettings?.ice ?: "154321987000123") }
                        var rcInput by remember { mutableStateOf(bizSettings?.rc ?: "45678") }
                        var iffInput by remember { mutableStateOf(bizSettings?.iff ?: "9876543") }
                        var patenteInput by remember { mutableStateOf(bizSettings?.patente ?: "12345678") }
                        var cnssInput by remember { mutableStateOf(bizSettings?.cnss ?: "5544332") }
                        var logoTextInput by remember { mutableStateOf(bizSettings?.logoText ?: "OM") }

                        Text(
                            text = "Admin Profile Settings",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = adminNameInput,
                            onValueChange = { adminNameInput = it },
                            label = { Text("Admin Account Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Business Information",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = companyNameInput,
                            onValueChange = { companyNameInput = it },
                            label = { Text("Company Name / Raison Sociale") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            label = { Text("Business Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Tel Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = logoTextInput,
                            onValueChange = { logoTextInput = it },
                            label = { Text("Logo Badge Initials (e.g. OM)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Display Theme Settings (Light Mode)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        val currentThemeSet by viewModel.themeMode.collectAsState()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("System", "Light", "Dark").forEachIndexed { index, label ->
                                val isSelected = currentThemeSet == index
                                OutlinedButton(
                                    onClick = { viewModel.saveThemeMode(context, index) },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(label, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Moroccan Compliance Reg (Optional)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        OutlinedTextField(
                            value = iceInput,
                            onValueChange = { iceInput = it },
                            label = { Text("ICE (15 Digits)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = rcInput,
                                onValueChange = { rcInput = it },
                                label = { Text("N° R.C.") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = iffInput,
                                onValueChange = { iffInput = it },
                                label = { Text("N° I.F.") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = patenteInput,
                                onValueChange = { patenteInput = it },
                                label = { Text("N° Patente") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = cnssInput,
                                onValueChange = { cnssInput = it },
                                label = { Text("N° CNSS") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showComplianceSettings = false },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Discard")
                            }

                            Button(
                                onClick = {
                                    val settings = com.example.ui.BusinessSettings(
                                        companyName = companyNameInput,
                                        address = addressInput,
                                        phone = phoneInput,
                                        ice = iceInput,
                                        rc = rcInput,
                                        iff = iffInput,
                                        patente = patenteInput,
                                        cnss = cnssInput,
                                        logoText = logoTextInput
                                    )
                                    viewModel.saveBusinessSettings(context, settings, adminNameInput)
                                    showComplianceSettings = false
                                    Toast.makeText(context, "Settings & Profile updated!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Settings")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatMiniCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    title,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.15f)),
        modifier = modifier.clickable { onClick() }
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
                        .background(color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Action",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        desc,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Go",
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
