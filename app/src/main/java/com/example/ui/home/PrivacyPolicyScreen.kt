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
fun PrivacyPolicyScreen(onBack: () -> Unit) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Privacy Policy", fontWeight = FontWeight.Bold, color = TextPrimary) },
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
          Text("Data Privacy & Protection", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 16.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "We value your privacy. NOT BATTLE collects minimum required information (name, email, mobile, and in-game name) solely to authenticate users, distribute prize pools, and coordinate matches.",
            color = TextSecondary,
            fontSize = 13.sp
          )
          Spacer(modifier = Modifier.height(14.dp))
          Text("Security", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 16.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "All account credentials and transaction histories are protected using industry-standard Firebase encryption and secure cloud protocols.",
            color = TextSecondary,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}
