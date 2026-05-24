package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Business
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.ClientEntity
import com.example.ui.MainViewModel
import java.util.Locale

@Composable
fun ClientsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val clients by viewModel.filteredClients.collectAsState()

    var showAddClientDialog by remember { mutableStateOf(false) }
    var clientToEdit by remember { mutableStateOf<ClientEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("clients_screen")
    ) {
        if (clients.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No clients tracked.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Add clients profiles to track specific credit limits or custom budgets.",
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(clients) { client ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "User avatar",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = client.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Call,
                                                contentDescription = "Phone",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = " ${client.phone}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { clientToEdit = client },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Profile",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.deleteClient(
                                                id = client.id,
                                                onSuccess = { Toast.makeText(context, "Client deleted", Toast.LENGTH_SHORT).show() },
                                                onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                            )
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Profile",
                                            tint = Color(0xFFD32F2F),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Dynamic location address
                            if (client.address.isNotBlank()) {
                                Row(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Address",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = " ${client.address}",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Spent & Debt status
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Cumulative Value Spent", fontSize = 10.sp, color = Color.Gray)
                                    Text("$${String.format(Locale.getDefault(), "%.2f", client.totalSpent)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Active Credit / Debt", fontSize = 10.sp, color = Color.Gray)
                                    Text(
                                        text = "$${String.format(Locale.getDefault(), "%.2f", client.currentDebt)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (client.currentDebt > 0.0) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                    )
                                }
                            }

                            // BUDGET LIMIT (Module 5)
                            if (client.totalBudget > 0.0) {
                                Spacer(modifier = Modifier.height(14.dp))
                                val progressRatio = (client.usedBudget / client.totalBudget).coerceIn(0.0, 1.0).toFloat()
                                val isOverBudget = client.usedBudget > client.totalBudget

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Badge,
                                                contentDescription = "Budget tag",
                                                tint = if (isOverBudget) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                " Client Account Budget Balance",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isOverBudget) Color(0xFFD32F2F) else Color.DarkGray
                                            )
                                        }

                                        Text(
                                            text = "$${String.format(Locale.getDefault(), "%.0f", client.usedBudget)} / $${String.format(Locale.getDefault(), "%.0f", client.totalBudget)}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOverBudget) Color(0xFFD32F2F) else Color.DarkGray
                                        )
                                    }

                                    LinearProgressIndicator(
                                        progress = { progressRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = if (isOverBudget) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                        trackColor = Color(0xFFE2E9E5)
                                    )

                                    if (isOverBudget) {
                                        Row(
                                            modifier = Modifier.padding(top = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = "Over Budget Alert",
                                                tint = Color(0xFFD32F2F),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = " Credit Exceeded: Account limits reached!",
                                                fontSize = 9.sp,
                                                color = Color(0xFFD32F2F),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "$${String.format(Locale.getDefault(), "%.1f", client.remainingBudget)} remaining allowance",
                                            fontSize = 9.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // Add Customer Fab
        FloatingActionButton(
            onClick = { showAddClientDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_client_fab")
        ) {
            Icon(Icons.Default.Add, "Add Clients", tint = Color.White)
        }
    }

    // --- FORM DIALOG: ADD CLIENT ---
    if (showAddClientDialog) {
        ClientFormDialog(
            title = "Register Corporate Client",
            onDismiss = { showAddClientDialog = false },
            onSave = { entity ->
                viewModel.saveClient(
                    client = entity,
                    onStringSuccess = {
                        showAddClientDialog = false
                        Toast.makeText(context, "Client registered successfully", Toast.LENGTH_SHORT).show()
                    },
                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                )
            }
        )
    }

    // --- FORM DIALOG: EDIT CLIENT ---
    clientToEdit?.let { existing ->
        ClientFormDialog(
            title = "Edit Client Settings",
            existingClient = existing,
            onDismiss = { clientToEdit = null },
            onSave = { entity ->
                viewModel.saveClient(
                    client = entity,
                    onStringSuccess = {
                        clientToEdit = null
                        Toast.makeText(context, "Client settings updated", Toast.LENGTH_SHORT).show()
                    },
                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                )
            }
        )
    }
}

// Intercept save helper to keep code visual structures uniform
private fun MainViewModel.saveClient(
    client: ClientEntity,
    onStringSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    this.saveClient(client, onStringSuccess, onError)
}

@Composable
fun ClientFormDialog(
    title: String,
    existingClient: ClientEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ClientEntity) -> Unit
) {
    var name by remember { mutableStateOf(existingClient?.name ?: "") }
    var phone by remember { mutableStateOf(existingClient?.phone ?: "") }
    var address by remember { mutableStateOf(existingClient?.address ?: "") }
    var notes by remember { mutableStateOf(existingClient?.notes ?: "") }
    var limitBudgetStr by remember { mutableStateOf(existingClient?.totalBudget?.toString() ?: "0") }
    
    // Morocco Compliance Fields (Optional)
    var ice by remember { mutableStateOf(existingClient?.ice ?: "") }
    var rc by remember { mutableStateOf(existingClient?.rc ?: "") }
    var iff by remember { mutableStateOf(existingClient?.iff ?: "") }
    var patente by remember { mutableStateOf(existingClient?.patente ?: "") }

    var errorText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Dialog(onDismissRequest = onDismiss) {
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
                    .testTag("client_dialog_form"),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name / Entity Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Corporate Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = limitBudgetStr,
                        onValueChange = { limitBudgetStr = it },
                        label = { Text("Client Budget Allocation Limit ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Internal Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Morocco Compliance (Optional)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )

                    OutlinedTextField(
                        value = ice,
                        onValueChange = { ice = it },
                        label = { Text("ICE (Identifiant Commun de l'Entreprise)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rc,
                            onValueChange = { rc = it },
                            label = { Text("Reg. Comm. (RC)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = iff,
                            onValueChange = { iff = it },
                            label = { Text("ID Fiscal (IF)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = patente,
                        onValueChange = { patente = it },
                        label = { Text("N° Patente / TP") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorText.isNotEmpty()) {
                    Text(errorText, fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Text("Exit")
                    }

                    Button(
                        onClick = {
                            val limitAmt = limitBudgetStr.toDoubleOrNull()
                            if (name.isBlank() || phone.isBlank() || limitAmt == null) {
                                errorText = "Please fill in Name, Phone, and numeric budget limit bounds."
                                return@Button
                            }

                            val used = existingClient?.usedBudget ?: 0.0
                            val payload = ClientEntity(
                                id = existingClient?.id ?: 0,
                                name = name,
                                phone = phone,
                                address = address,
                                notes = notes,
                                totalBudget = limitAmt,
                                usedBudget = used,
                                remainingBudget = (limitAmt - used).coerceAtLeast(0.0),
                                currentDebt = existingClient?.currentDebt ?: 0.0,
                                ice = ice,
                                rc = rc,
                                iff = iff,
                                patente = patente
                            )

                            onSave(payload)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("client_dialog_submit")
                    ) {
                        Text("Save Client")
                    }
                }
            }
        }
    }
}
