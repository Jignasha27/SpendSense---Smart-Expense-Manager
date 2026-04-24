package com.spendsense.app.frontend.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.spendsense.app.frontend.components.PrimaryButton
import com.spendsense.app.frontend.components.StandardCard
import com.spendsense.app.frontend.theme.*
import com.spendsense.app.frontend.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSettingsScreen(navController: NavController, viewModel: MainViewModel) {
    val groupId by viewModel.groupId.collectAsState()
    var joinId by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.clip(CircleShape).background(Color.White).size(44.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextDark)
                    }
                    Text("Cloud Groups", style = MaterialTheme.typography.titleLarge, color = TextDark, fontWeight = FontWeight.ExtraBold)
                    Box(modifier = Modifier.size(44.dp))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BackgroundSlate
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (groupId == null) {
                Spacer(modifier = Modifier.height(32.dp))
                Surface(modifier = Modifier.size(120.dp).shadow(12.dp, CircleShape), shape = CircleShape, color = Color.White) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Groups, null, modifier = Modifier.size(56.dp), tint = PrimaryIndigo) }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Text("Collaborative Spending", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = TextDark, textAlign = TextAlign.Center)
                Text("Sync budgets and expenses with your family or partner in real-time.", style = MaterialTheme.typography.bodyLarge, color = TextGray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp, start = 16.dp, end = 16.dp))
                
                Spacer(modifier = Modifier.height(48.dp))
                StandardCard(modifier = Modifier.fillMaxWidth()) {
                    Text("JOIN A GROUP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryIndigo, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedTextField(value = joinId, onValueChange = { joinId = it.uppercase() }, label = { Text("Invite Group ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Numbers, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton(text = "Connect to Group", onClick = { if (joinId.isNotEmpty()) viewModel.joinGroup(joinId) }, modifier = Modifier.fillMaxWidth(), enabled = joinId.length >= 4)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Surface(onClick = { viewModel.createGroup() }, modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(20.dp), color = PrimaryIndigo.copy(alpha = 0.05f), border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.1f))) {
                    Box(contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AddCircle, null, tint = PrimaryIndigo, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Create New Group Workspace", color = PrimaryIndigo, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
                Surface(modifier = Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(32.dp)), shape = RoundedCornerShape(32.dp), color = Color.Transparent) {
                    Column(modifier = Modifier.background(MainGradient).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("YOUR CLOUD WORKSPACE", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(groupId ?: "", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Share this ID with others to collaborate on this budget.", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Active Group Syncing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextDark)
                    Spacer(modifier = Modifier.height(24.dp))
                    FeatureInteractiveRow(Icons.Rounded.CloudSync, "Real-time Expense Syncing", "Every transaction is shared instantly.")
                    FeatureInteractiveRow(Icons.Rounded.InsertChart, "Unified Analytics", "View combined spending reports.")
                }
                
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = { viewModel.leaveGroup() }, modifier = Modifier.padding(bottom = 32.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, null, tint = ErrorRose, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Disconnect from Group", color = ErrorRose, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureInteractiveRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(PrimaryIndigo.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = PrimaryIndigo, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextDark)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextGray)
        }
    }
}
