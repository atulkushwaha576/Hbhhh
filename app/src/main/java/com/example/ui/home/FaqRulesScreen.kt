package com.example.ui.home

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
fun FaqRulesScreen(onBack: () -> Unit) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Rules & FAQ", fontWeight = FontWeight.Bold, color = TextPrimary) },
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
          Text("How do I get Room ID & Password?", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 15.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "Room details are published directly inside the match card 15 minutes before the match start time.",
            color = TextSecondary,
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(14.dp))
          Text("When will prize money be added?", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 15.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "Match results are verified within 30-45 minutes after match completion. Winnings are automatically credited to your wallet.",
            color = TextSecondary,
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(14.dp))
          Text("What if my deposit is pending?", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 15.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "Ensure you entered the correct 12-digit UPI UTR number. Deposits are verified manually or automatically within 5-15 minutes.",
            color = TextSecondary,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}
