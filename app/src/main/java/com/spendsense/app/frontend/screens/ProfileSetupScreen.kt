package com.spendsense.app.frontend.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.spendsense.app.frontend.components.PrimaryButton
import com.spendsense.app.frontend.components.StandardCard
import com.spendsense.app.frontend.theme.*
import com.spendsense.app.frontend.viewmodels.MainViewModel

@Composable
fun ProfileSetupScreen(navController: NavController, viewModel: MainViewModel) {
    ProfileSetupContentInteractive(
        onGetStarted = { name, currency, budget, incomeRange ->
            viewModel.saveUserProfile(name, currency, budget, incomeRange)
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Onboarding.route) { inclusive = true }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupContentInteractive(
    onGetStarted: (String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("₹") }
    var budget by remember { mutableStateOf("") }
    var incomeRange by remember { mutableStateOf("Medium") }
    
    val ranges = listOf("Low", "Medium", "High")

    Box(modifier = Modifier.fillMaxSize().background(BackgroundSlate)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            Surface(modifier = Modifier.size(90.dp).shadow(16.dp, RoundedCornerShape(28.dp)), shape = RoundedCornerShape(28.dp), color = Color.Transparent) {
                Box(modifier = Modifier.background(MainGradient), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Face, null, tint = Color.White, modifier = Modifier.size(48.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Personalize Your Space", style = MaterialTheme.typography.headlineLarge, color = TextDark, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("Let's configure SpendSense for your needs.", style = MaterialTheme.typography.bodyLarge, color = TextGray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
            
            Spacer(modifier = Modifier.height(40.dp))
            StandardCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("How should we call you?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Person, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                Spacer(modifier = Modifier.height(20.dp))
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(value = incomeRange, onValueChange = {}, readOnly = true, label = { Text("Income Profile") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.AccountBalance, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
                        ranges.forEach { DropdownMenuItem(text = { Text(it, fontWeight = FontWeight.Bold) }, onClick = { incomeRange = it; expanded = false }) }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("Currency") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.CurrencyExchange, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                    OutlinedTextField(value = budget, onValueChange = { if (it.all { c -> c.isDigit() }) budget = it }, label = { Text("Monthly Cap") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.5f), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Timeline, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            PrimaryButton(text = "Complete Setup", onClick = { val budgetValue = budget.toDoubleOrNull() ?: 0.0; if(name.isNotBlank()) onGetStarted(name, currency, budgetValue, incomeRange) }, modifier = Modifier.fillMaxWidth(), enabled = name.isNotBlank())
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
