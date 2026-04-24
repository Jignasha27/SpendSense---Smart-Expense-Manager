package com.spendsense.app.frontend.screens

import android.os.Environment
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.spendsense.app.backend.local.ExpenseEntity
import com.spendsense.app.frontend.components.StandardCard
import com.spendsense.app.frontend.theme.*
import com.spendsense.app.frontend.viewmodels.MainViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsScreen(navController: NavController, viewModel: MainViewModel) {
    val expenses by viewModel.allExpenses.collectAsState()
    val insights by viewModel.aiInsights.collectAsState()
    val suggestedBudget by viewModel.suggestedBudget.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.generateAiInsights()
    }

    ReportsContent(
        expenses = expenses,
        insights = insights,
        suggestedBudget = suggestedBudget,
        onBack = { navController.popBackStack() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsContent(
    expenses: List<ExpenseEntity>,
    insights: List<String>,
    suggestedBudget: Double,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BackgroundSlate,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.clip(CircleShape).background(Color.White).size(44.dp)
                    ) {
                        Icon(Icons.Rounded.ArrowBack, "Back", tint = TextDark)
                    }
                    Text("Smart Reports", style = MaterialTheme.typography.titleLarge, color = TextDark, fontWeight = FontWeight.ExtraBold)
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

            // AI Suggested Budget with MainGradient
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(32.dp)),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.Transparent
                ) {
                    Column(modifier = Modifier.background(MainGradient).padding(28.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.TipsAndUpdates, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI SUGGESTED BUDGET", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("₹${String.format("%.0f", suggestedBudget)}", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Your ideal spending target based on recent history and velocity.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f), lineHeight = 20.sp)
                    }
                }
            }

            // AI Insights
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(PrimaryIndigo.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = PrimaryIndigo, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Personal Insights", style = MaterialTheme.typography.titleLarge, color = TextDark, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    if (insights.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryIndigo, strokeWidth = 3.dp)
                        }
                    } else {
                        insights.forEach { InsightCardInteractive(it) }
                    }
                }
            }

            // Export Section
            item {
                StandardCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.IosShare, null, tint = PrimaryIndigo)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Export Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("From") }, modifier = Modifier.weight(1f), placeholder = { Text("YYYY-MM-DD") }, shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("To") }, modifier = Modifier.weight(1f), placeholder = { Text("YYYY-MM-DD") }, shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                    }
                    
                    Spacer(modifier = Modifier.height(28.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MainGradient)
                            .clickable {
                                coroutineScope.launch {
                                    try {
                                        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                        val file = File(downloadsDir, "SpendSense_Report_${System.currentTimeMillis()}.csv")
                                        val writer = FileWriter(file)
                                        writer.append("Date,Category,Amount,Note,PaymentMethod\n")
                                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                        expenses.forEach { exp ->
                                            writer.append("${sdf.format(Date(exp.date))},${exp.category},${exp.amount},${exp.note},${exp.paymentMethod}\n")
                                        }
                                        writer.flush()
                                        writer.close()
                                        Toast.makeText(context, "Report exported to Downloads", Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Download CSV Report", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun InsightCardInteractive(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.05f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Lightbulb, null, tint = AccentAmber, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = TextDark, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        }
    }
}
