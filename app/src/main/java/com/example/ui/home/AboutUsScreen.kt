package com.example.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutUsScreen(onBack: () -> Unit) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("About NOT BATTLE", fontWeight = FontWeight.Bold, color = TextPrimary) },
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
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Icon(Icons.Default.SportsEsports, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(60.dp))
      Spacer(modifier = Modifier.height(10.dp))
      Text("NOT BATTLE ESPORTS", fontWeight = FontWeight.Black, color = TextPrimary, fontSize = 20.sp)
      Text("India's Premier Gaming Tournament Arena", color = BrightOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)

      Spacer(modifier = Modifier.height(20.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text("Our Mission", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 15.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            "To empower competitive mobile gamers with seamless daily tournaments, transparent instant prize payouts, anti-cheat security, and a fair esports ecosystem.",
            color = TextSecondary,
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(14.dp))
          Text("Official Support", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 15.sp)
          Spacer(modifier = Modifier.height(6.dp))
          Text("Email: support@notbattle.esports\nTelegram: @NotBattleOfficial\nHours: 10:00 AM - 11:00 PM IST", color = TextSecondary, fontSize = 13.sp)
        }
      }
    }
  }
}
