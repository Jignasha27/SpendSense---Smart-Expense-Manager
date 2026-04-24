package com.spendsense.app.frontend.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.spendsense.app.backend.local.ExpenseEntity
import com.spendsense.app.backend.local.IncomeEntity
import com.spendsense.app.frontend.theme.*
import com.spendsense.app.frontend.viewmodels.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

sealed class Transaction {
    abstract val id: Int
    abstract val amount: Double
    abstract val date: Long
    abstract val note: String
    abstract val title: String

    data class Expense(val entity: ExpenseEntity) : Transaction() {
        override val id = entity.id
        override val amount = entity.amount
        override val date = entity.date
        override val note = entity.note
        override val title = entity.category
    }

    data class Income(val entity: IncomeEntity) : Transaction() {
        override val id = entity.id
        override val amount = entity.amount
        override val date = entity.date
        override val note = entity.note
        override val title = entity.source
    }
}

@Composable
fun HistoryScreen(navController: NavController, viewModel: MainViewModel) {
    val expenses by viewModel.allExpenses.collectAsState()
    val incomes by viewModel.allIncomes.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val currency = userProfile?.currencySymbol ?: "₹"
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("ALL") }

    val transactions = remember(expenses, incomes, searchQuery, selectedType) {
        val combined = mutableListOf<Transaction>()
        if (selectedType == "ALL" || selectedType == "EXPENSE") {
            combined.addAll(expenses.map { Transaction.Expense(it) })
        }
        if (selectedType == "ALL" || selectedType == "INCOME") {
            combined.addAll(incomes.map { Transaction.Income(it) })
        }
        
        combined.filter {
            it.title.contains(searchQuery, ignoreCase = true) || it.note.contains(searchQuery, ignoreCase = true)
        }.sortedByDescending { it.date }
    }

    HistoryContent(
        transactions = transactions,
        currency = currency,
        searchQuery = searchQuery,
        selectedType = selectedType,
        onSearchChange = { searchQuery = it },
        onTypeChange = { selectedType = it },
        onDelete = { transaction ->
            when (transaction) {
                is Transaction.Expense -> viewModel.deleteExpense(transaction.entity)
                is Transaction.Income -> viewModel.deleteIncome(transaction.entity)
            }
        },
        onEdit = { transaction ->
            if (transaction is Transaction.Expense) {
                navController.navigate(Screen.AddEntry.createRoute(transaction.id))
            }
        },
        onBack = { navController.popBackStack() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryContent(
    transactions: List<Transaction>,
    currency: String,
    searchQuery: String,
    selectedType: String,
    onSearchChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onDelete: (Transaction) -> Unit,
    onEdit: (Transaction) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = BackgroundSlate,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.clip(CircleShape).background(Color.White).size(44.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextDark)
                    }
                    Text("History", style = MaterialTheme.typography.titleLarge, color = TextDark, fontWeight = FontWeight.ExtraBold)
                    Box(modifier = Modifier.size(44.dp))
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search transactions...", color = TextGray.copy(alpha = 0.5f)) },
                    modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(20.dp)),
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = PrimaryIndigo) },
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = Color.Transparent)
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("ALL", "EXPENSE", "INCOME").forEach { type ->
                        val isSelected = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) MainGradient else Brush.linearGradient(listOf(Color.White, Color.White)))
                                .clickable { onTypeChange(type) }
                                .shadow(if (isSelected) 8.dp else 0.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(type, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else TextGray)
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (transactions.isEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(PrimaryIndigo.copy(alpha = 0.05f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.SearchOff, null, modifier = Modifier.size(48.dp), tint = TextGray.copy(alpha = 0.2f))
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("No records found", style = MaterialTheme.typography.titleMedium, color = TextDark, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                val grouped = transactions.groupBy { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(it.date)) }
                grouped.forEach { (month, txs) ->
                    item {
                        Text(month, style = MaterialTheme.typography.labelLarge, color = PrimaryIndigo, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                    }
                    items(txs) { TransactionInteractiveItem(it, currency, onDelete, onEdit) }
                }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun TransactionInteractiveItem(transaction: Transaction, currency: String, onDelete: (Transaction) -> Unit, onEdit: (Transaction) -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isExpense = transaction is Transaction.Expense
    val tintColor = if (isExpense) ErrorRose else SecondaryEmerald
    val gradient = if (isExpense) ErrorGradient else SuccessGradient

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color.White,
            title = { Text("Delete Entry?", fontWeight = FontWeight.ExtraBold) },
            confirmButton = { Button(onClick = { onDelete(transaction); showDeleteDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } },
            shape = RoundedCornerShape(28.dp)
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onEdit(transaction) }.shadow(4.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(tintColor.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = when(transaction.title) {
                        "Food" -> Icons.Rounded.Restaurant
                        "Shopping" -> Icons.Rounded.ShoppingCart
                        "Travel" -> Icons.Rounded.DirectionsBus
                        "Rent" -> Icons.Rounded.Home
                        "Health" -> Icons.Rounded.HealthAndSafety
                        "Salary" -> Icons.Rounded.AccountBalance
                        else -> if (isExpense) Icons.Rounded.Payments else Icons.Rounded.Savings
                    },
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.title, style = MaterialTheme.typography.bodyLarge, color = TextDark, fontWeight = FontWeight.Bold)
                Text(SimpleDateFormat("MMM dd • hh:mm a", Locale.getDefault()).format(Date(transaction.date)), style = MaterialTheme.typography.labelSmall, color = TextGray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text((if (isExpense) "-" else "+") + currency + String.format("%.0f", transaction.amount), style = MaterialTheme.typography.titleLarge, color = tintColor, fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = TextGray.copy(alpha = 0.2f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
