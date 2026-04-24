package com.spendsense.app.frontend.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.spendsense.app.frontend.components.PrimaryButton
import com.spendsense.app.frontend.components.StandardCard
import com.spendsense.app.frontend.theme.*
import com.spendsense.app.frontend.viewmodels.OnboardingViewModel

data class ProfessionItem(val name: String, val icon: ImageVector)

@Composable
fun OnboardingFlow(
    navController: NavController,
    viewModel: OnboardingViewModel,
    onFinish: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableIntStateOf(1) }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(DividerLight)) {
                    Box(modifier = Modifier.fillMaxWidth(uiState.currentProgress).fillMaxHeight().background(MainGradient))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step $currentStep of 3",
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryIndigo,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    TextButton(onClick = onFinish) {
                        Text("Skip", color = TextGray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        containerColor = BackgroundSlate
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(tween(400)) togetherWith fadeOut(tween(400))
                },
                label = "onboarding_step"
            ) { step ->
                when (step) {
                    1 -> GatewayScreenInteractive(viewModel) { viewModel.updateProgress(0.66f); currentStep = 2 }
                    2 -> ProfessionScreenInteractive(viewModel, { viewModel.updateProgress(1.0f); currentStep = 3 }, { viewModel.updateProgress(0.33f); currentStep = 1 })
                    3 -> PersonalizationScreenInteractive(viewModel, onFinish, { viewModel.updateProgress(0.66f); currentStep = 2 })
                }
            }
        }
    }
}

@Composable
fun GatewayScreenInteractive(viewModel: OnboardingViewModel, onNext: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(modifier = Modifier.size(100.dp).shadow(16.dp, RoundedCornerShape(28.dp)), shape = RoundedCornerShape(28.dp), color = Color.Transparent) {
            Box(modifier = Modifier.background(MainGradient), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text("Start Your Journey", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = TextDark, textAlign = TextAlign.Center)
        Text("AI-powered insights for smarter spending.", color = TextGray, modifier = Modifier.padding(top = 8.dp), textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(48.dp))
        StandardCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(value = uiState.email, onValueChange = { viewModel.updateEmail(it) }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Email, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedTextField(value = uiState.password, onValueChange = { viewModel.updatePassword(it) }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, null, tint = TextGray) } }, leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
        }

        Spacer(modifier = Modifier.weight(1f))
        PrimaryButton(text = "Continue Journey", onClick = onNext, modifier = Modifier.fillMaxWidth(), enabled = uiState.email.isNotEmpty() && uiState.password.length >= 6)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ProfessionScreenInteractive(viewModel: OnboardingViewModel, onNext: () -> Unit, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val professions = listOf(
        ProfessionItem("Student", Icons.Rounded.School),
        ProfessionItem("Professional", Icons.Rounded.Work),
        ProfessionItem("Freelancer", Icons.Rounded.LaptopMac),
        ProfessionItem("Business", Icons.Rounded.Business),
        ProfessionItem("Home Maker", Icons.Rounded.Home),
        ProfessionItem("Retired", Icons.Rounded.AccountBox)
    )

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Who are you?", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Text("Tailoring insights to your lifestyle.", color = TextGray, modifier = Modifier.padding(top = 8.dp))
        Spacer(modifier = Modifier.height(32.dp))

        LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
            items(professions) { item ->
                val isSelected = uiState.selectedProfession == item.name
                Box(
                    modifier = Modifier.fillMaxWidth().height(130.dp).shadow(if (isSelected) 12.dp else 0.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(if (isSelected) MainGradient else Brush.linearGradient(listOf(Color.White, Color.White))).clickable { viewModel.updateProfession(item.name) }.border(if (!isSelected) BorderStroke(1.dp, DividerLight) else BorderStroke(0.dp, Color.Transparent), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(if (isSelected) Color.White.copy(alpha = 0.2f) else PrimaryIndigo.copy(alpha = 0.05f)), contentAlignment = Alignment.Center) {
                            Icon(item.icon, null, tint = if (isSelected) Color.White else PrimaryIndigo, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(item.name, color = if (isSelected) Color.White else TextDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(onClick = onBack, modifier = Modifier.weight(1f).height(60.dp), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, DividerLight)) {
                Box(contentAlignment = Alignment.Center) { Text("Back", fontWeight = FontWeight.Bold, color = TextGray) }
            }
            PrimaryButton(text = "Next", onClick = onNext, modifier = Modifier.weight(1f), enabled = uiState.selectedProfession.isNotEmpty())
        }
    }
}

@Composable
fun PersonalizationScreenInteractive(viewModel: OnboardingViewModel, onFinish: () -> Unit, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Final Touches", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Text("Define your initial budget goals.", color = TextGray, modifier = Modifier.padding(top = 8.dp))
        Spacer(modifier = Modifier.height(32.dp))

        StandardCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(value = uiState.username, onValueChange = { viewModel.updateUsername(it) }, label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Rounded.Face, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedTextField(value = uiState.budget, onValueChange = { viewModel.updateBudget(it) }, label = { Text("Monthly Budget Goal") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), prefix = { Text("₹") }, leadingIcon = { Icon(Icons.Rounded.TrackChanges, null, tint = PrimaryIndigo) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryIndigo, unfocusedBorderColor = DividerLight))
            Spacer(modifier = Modifier.height(24.dp))
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = PrimaryIndigo.copy(alpha = 0.05f)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = PrimaryIndigo, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("AI will help you stay on track with 50/30/20 rule!", style = MaterialTheme.typography.bodySmall, color = TextDark, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(onClick = onBack, modifier = Modifier.weight(1f).height(60.dp), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, DividerLight)) {
                Box(contentAlignment = Alignment.Center) { Text("Back", fontWeight = FontWeight.Bold, color = TextGray) }
            }
            PrimaryButton(text = "Get Started", onClick = onFinish, modifier = Modifier.weight(1f))
        }
    }
}
