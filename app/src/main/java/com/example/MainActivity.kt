package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.ClientEntity
import com.example.data.ProductEntity
import com.example.data.TransactionEntity
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.SalesScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize DB & Repository singletons
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(database)

        setContent {
            // 2. ViewModel instantiation inside Compose
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModelFactory(repository)
            )

            val context = LocalContext.current
            val themeModeState by viewModel.themeMode.collectAsState()
            val isDarkTheme = when (themeModeState) {
                1 -> false
                2 -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                // 3. Auto database seeder and settings initialization
                LaunchedEffect(Unit) {
                    viewModel.loadBusinessSettings(context)
                }

                val currentUser by viewModel.currentUser.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    bottomBar = {
                        if (currentUser != null) {
                            AppBottomBar(viewModel)
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (currentUser == null) {
                            AuthScreen(viewModel)
                        } else {
                            MainNavigationController(viewModel)
                        }
                    }
                }
            }
        }
    }
}

// Bottom tab tracking state helper
private object NavigationState {
    var activeTab = mutableIntStateOf(0) // 0: Dashboard, 1: Sales, 2: Inventory, 3: Clients, 4: Finance
}

@Composable
fun AppBottomBar(viewModel: MainViewModel) {
    var selectedTab by NavigationState.activeTab

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = NavigationBarItemDefaults.colors().selectedIconColor?.let { 4.dp } ?: 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_navigation_bar")
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = {
                viewModel.setSearchQuery("")
                selectedTab = 0
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
            label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ),
            modifier = Modifier.testTag("nav_dashboard")
        )

        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = {
                viewModel.setSearchQuery("")
                selectedTab = 1
            },
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Sales") },
            label = { Text("Sales", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ),
            modifier = Modifier.testTag("nav_sales")
        )

        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = {
                viewModel.setSearchQuery("")
                selectedTab = 2
            },
            icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventory") },
            label = { Text("Inventory", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ),
            modifier = Modifier.testTag("nav_inventory")
        )

        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = {
                viewModel.setSearchQuery("")
                selectedTab = 3
            },
            icon = { Icon(Icons.Default.People, contentDescription = "Clients") },
            label = { Text("Clients", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ),
            modifier = Modifier.testTag("nav_clients")
        )

        NavigationBarItem(
            selected = selectedTab == 4,
            onClick = {
                viewModel.setSearchQuery("")
                selectedTab = 4
            },
            icon = { Icon(Icons.Default.AttachMoney, contentDescription = "Finance") },
            label = { Text("Finance", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ),
            modifier = Modifier.testTag("nav_finance")
        )
    }
}

@Composable
fun MainNavigationController(viewModel: MainViewModel) {
    val selectedTab by NavigationState.activeTab

    when (selectedTab) {
        0 -> DashboardScreen(
            viewModel = viewModel,
            onNavigateToSales = { NavigationState.activeTab.intValue = 1 }
        )
        1 -> SalesScreen(viewModel)
        2 -> InventoryScreen(viewModel)
        3 -> ClientsScreen(viewModel)
        4 -> FinanceScreen(viewModel)
    }
}

// SEEDER LOGIC helper
private suspend fun seedDatabase(repository: AppRepository) {
    val date = System.currentTimeMillis()

    // 1. Seed standard clients
    repository.insertClient(
        ClientEntity(1, "Sami Wholesales", "+213 550 11-2233", "Algiers Center, Algeria", "Premium Wholesaler", 3000.0, 0.0, 3000.0, 0.0)
    )
    repository.insertClient(
        ClientEntity(2, "Fatima Zahra", "+33 612 34-5678", "Marseille, France", "Regular client", 500.0, 0.0, 500.0, 0.0)
    )

    // 2. Seed standard products
    repository.insertProduct(
        ProductEntity(1, "Gold Sunflower Olive Oil", "613456789012", "Groceries", 6.20, 8.50, 45, 10, "Ecoland Farm")
    )
    repository.insertProduct(
        ProductEntity(2, "Premium Arabica Coffee Beans 1KG", "400456201399", "Beverages", 11.15, 15.00, 24, 5, "Espresso Direct")
    )
    repository.insertProduct(
        ProductEntity(3, "Organic Wheat Flour 5KG", "613992014601", "Groceries", 1.80, 2.50, 6, 8, "Algerian Mills") // Low stock initial!
    )
    repository.insertProduct(
        ProductEntity(4, "High Fidelity Bluetooth Speaker", "880912140501", "Electronics", 18.00, 29.90, 15, 3, "SoundMax Corp")
    )

    // 3. Seed initial standard corporate cash-flow ledger
    repository.insertTransaction(
        TransactionEntity(1, "Starting Ledger Pool", "Preceded general balance", 15000.00, "Miscellaneous", "Income", "Transfer", date, "System")
    )
    repository.insertTransaction(
        TransactionEntity(2, "Paid Store Rent", "Monthly lease payment", 850.00, "Rent", "Expense", "Cash", date, "Admin")
    )
    repository.insertTransaction(
        TransactionEntity(3, "Store Assistant Pay", "Part-time assistant fee", 400.00, "Salaries", "Expense", "Cash", date, "Admin")
    )
}
