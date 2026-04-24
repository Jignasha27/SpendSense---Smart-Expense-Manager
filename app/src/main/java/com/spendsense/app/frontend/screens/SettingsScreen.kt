package com.spendsense.app.frontend.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.spendsense.app.frontend.components.PrimaryButton
import com.spendsense.app.frontend.components.StandardCard
import com.spendsense.app.frontend.theme.*
import com.spendsense.app.frontend.viewmodels.MainViewModel

@Composable
fun SettingsScreen(navController: NavController, viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val dashboardState by viewModel.dashboardState.collectAsState()
    val suggestedBudget by viewModel.suggestedBudget.collectAsState()
    val groupId by viewModel.groupId.collectAsState()

    SettingsContentInteractive(
        initialName = userProfile?.name ?: "",
        initialCurrency = userProfile?.currencySymbol ?: "₹",
        initialBudget = dashboardState.budgetLimit,
        initialIncomeRange = userProfile?.incomeRange ?: "Medium",
        suggestedBudget = suggestedBudget,
        groupId = groupId,
        onSave = { name, currency, budget, range -> viewModel.saveUserProfile(name, currency, budget, range) },
        onLogout = { viewModel.logout() },
        onJoinGroup = { viewModel.joinGroup(it) },
        onBack = { navController.popBackStack() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContentInteractive(
    initialName: String,
    initialCurrency: String,
    initialBudget: Double,
    initialIncomeRange: String,
    suggestedBudget: Double,
    groupId: String?,
    onSave: (String, String, Double, String) -> Unit,
    onLogout: () -> Unit,
    onJoinGroup: (String) -> Unit,
    onBack: () -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var currency by remember(initialCurrency) { mutableStateOf(initialCurrency) }
    var budget by remember(initialBudget) { mutableStateOf(initialBudget.toInt().toString()) }
    var incomeRange by remember(initialIncomeRange) { mutableStateOf(initialIncomeRange) }
    
    val ranges = listOf("Low", "Medium", "High")

    Scaffold(
        containerColor = BackgroundSlate,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.clip(CircleShape).background(Color.White).size(44.dp)) {
                        Icon(Icons.Rounded.ArrowBack, "Back", tint = TextDark)
                    }
                    Text("App Settings", style = MaterialTheme.typography.titleLarge, color = TextDark, fontWeight = FontWeight.ExtraBold)
                    Box(modifier = Modifier.size(44.dp))
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Cloud Collaboration
            item {
                StandardCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(PrimaryIndigo.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CloudSync, null, tint = PrimaryIndigo, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Cloud Collaboration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    if (groupId == null) {
                        var groupInput by remember { mutableStateOf("") }
                        Text("Sync your transactions and budgets with family members.", style = MaterialTheme.typography.bodySmall, color = TextGray)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(value = groupInput, onValueChange = { groupInput = it }, label = { Text("Group ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Groups, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                        Spacer(modifier = Modifier.height(20.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(16.dp)).background(MainGradient).clickable { onJoinGroup(groupInput) }, contentAlignment = Alignment.Center) {
                            Text("Join Sync Group", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = SecondaryEmerald.copy(alpha = 0.05f), border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryEmerald.copy(alpha = 0.1f))) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("ACTIVE CLOUD SESSION", style = MaterialTheme.typography.labelSmall, color = SecondaryEmerald, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Group ID: $groupId", style = MaterialTheme.typography.titleMedium, color = TextDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Personalization
            item {
                StandardCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Personalization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Person, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("Currency Symbol") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.CurrencyExchange, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                }
            }

            item {
                PrimaryButton(
                    text = "Sync & Save Settings",
                    onClick = {
                        onSave(name, currency, budget.toDoubleOrNull() ?: 0.0, incomeRange)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            item {
                TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Logout, null, modifier = Modifier.size(18.dp), tint = ErrorRose)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Disconnect My Account", color = ErrorRose, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}
