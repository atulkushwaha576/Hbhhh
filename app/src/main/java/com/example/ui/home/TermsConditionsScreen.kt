package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsConditionsScreen(onBack: () -> Unit) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Terms & Conditions", fontWeight = FontWeight.Bold, color = TextPrimary) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
      )
    },
    containerColor = DarkBg
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
    ) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text("1. Platform Rules", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 16.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "NOT BATTLE is a competitive skills-based esports platform. Participants must be 18+ years of age and comply with all applicable local tournament regulations.",
            color = TextSecondary,
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(16.dp))
          Text("2. Fair Play & Anti-Cheat", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 16.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "Any use of hacks, scripts, third-party aimbots, or team teaming in solo matches will result in immediate permanent account suspension and forfeiture of wallet balances.",
            color = TextSecondary,
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(16.dp))
          Text("3. Wallet & UPI Transactions", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 16.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "Deposits require a valid 12-digit UPI UTR number. False UTR submissions are subject to immediate account review. Withdrawals are processed directly to verified UPI IDs within 1-24 hours.",
            color = TextSecondary,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}
