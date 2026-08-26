package com.example.ui.tournament

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TournamentMatch
import com.example.data.model.UserProfile
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryMatchListScreen(
  category: String,
  userProfile: UserProfile?,
  onBack: () -> Unit,
  onNavigateToWallet: () -> Unit
) {
  val matches by FirebaseService.matchesList.collectAsState()
  val filteredMatches = remember(matches, category) {
    if (category == "ALL") matches else matches.filter { it.gameCategory.equals(category, ignoreCase = true) }
  }

  var selectedMatchToJoin by remember { mutableStateOf<TournamentMatch?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = when (category) {
              "BGMI" -> "BGMI Battlegrounds"
              "FREE_FIRE" -> "Free Fire Max"
              "COD" -> "Call of Duty Mobile"
              "TDM" -> "4v4 TDM Masters"
              else -> "All Tournaments"
            },
            fontWeight = FontWeight.Bold,
            color = TextPrimary
          )
        },
        navigationIcon = {
          IconButton(onClick = {
            AppSoundManager.playClickSound()
            onBack()
          }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
          }
        },
        actions = {
          Row(
            modifier = Modifier
              .padding(end = 12.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(SurfaceDark)
              .clickable {
                AppSoundManager.playClickSound()
                onNavigateToWallet()
              }
              .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = GoldYellow, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("₹${userProfile?.totalCoins ?: 0}", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
      )
    },
    containerColor = DarkBg
  ) { padding ->
    if (filteredMatches.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Default.SportsEsports, contentDescription = null, tint = TextMuted, modifier = Modifier.size(54.dp))
          Spacer(modifier = Modifier.height(10.dp))
          Text("No matches currently available", fontWeight = FontWeight.Bold, color = TextSecondary, fontSize = 15.sp)
          Text("New tournaments are scheduled every hour!", color = TextMuted, fontSize = 12.sp)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding)
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(filteredMatches, key = { it.id }) { match ->
          TournamentCardItem(
            match = match,
            userProfile = userProfile,
            onJoinClick = {
              AppSoundManager.playClickSound()
              selectedMatchToJoin = match
            }
          )
        }
      }
    }
  }

  // Join Match Dialog
  if (selectedMatchToJoin != null) {
    val currentMatch = selectedMatchToJoin!!
    JoinMatchDialog(
      match = currentMatch,
      userProfile = userProfile,
      onDismiss = { selectedMatchToJoin = null },
      onNavigateToWallet = onNavigateToWallet
    )
  }
}

@Composable
fun TournamentCardItem(
  match: TournamentMatch,
  userProfile: UserProfile?,
  onJoinClick: () -> Unit
) {
  val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
  val isJoined = userProfile != null && match.joinedPlayers.contains(userProfile.uid)

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = CardBg),
    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(CardBorder, SurfaceDark)))
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(NeonCyan.copy(alpha = 0.15f))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(match.gameCategory, fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 11.sp)
          }
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(SurfaceDark)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(match.matchType, fontWeight = FontWeight.SemiBold, color = TextSecondary, fontSize = 11.sp)
          }
        }

        Text(
          text = dateFormat.format(Date(match.startTimeMillis)),
          color = BrightOrange,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = match.title,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = TextPrimary
      )

      Text(
        text = "Map: ${match.map} • ${match.version}",
        fontSize = 12.sp,
        color = TextSecondary,
        modifier = Modifier.padding(top = 2.dp)
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Stats Grid: Prize, Entry, Per Kill
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(SurfaceDark, RoundedCornerShape(8.dp))
          .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceAround
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("PRIZE POOL", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
          Text("₹${match.prizePool}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoldYellow)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("PER KILL", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
          Text("₹${match.perKill}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ElectricGreen)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("ENTRY FEE", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
          Text("₹${match.entryFee}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Slots progress
      val progress = (match.filledSlots.toFloat() / match.totalSlots.toFloat()).coerceIn(0f, 1f)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text("Spots: ${match.filledSlots}/${match.totalSlots}", fontSize = 11.sp, color = TextSecondary)
        Text(if (match.isFull) "FULL" else "${match.totalSlots - match.filledSlots} Left", fontSize = 11.sp, color = if (match.isFull) DangerRed else ElectricGreen, fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(4.dp))

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = if (match.isFull) DangerRed else NeonCyan,
        trackColor = SurfaceDark
      )

      Spacer(modifier = Modifier.height(14.dp))

      if (isJoined) {
        Button(
          onClick = { /* Already joined */ },
          enabled = false,
          colors = ButtonDefaults.buttonColors(disabledContainerColor = ElectricGreen.copy(alpha = 0.2f), disabledContentColor = ElectricGreen),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("JOINED (Room ID in App)", fontWeight = FontWeight.Bold)
        }
      } else {
        Button(
          onClick = onJoinClick,
          enabled = !match.isFull,
          colors = ButtonDefaults.buttonColors(containerColor = if (match.isFull) SurfaceDark else BrightOrange, contentColor = DarkBg),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(if (match.isFull) "MATCH FULL" else "JOIN TOURNAMENT (₹${match.entryFee})", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun JoinMatchDialog(
  match: TournamentMatch,
  userProfile: UserProfile?,
  onDismiss: () -> Unit,
  onNavigateToWallet: () -> Unit
) {
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current
  var ignInput by remember { mutableStateOf("") }
  var isJoining by remember { mutableStateOf(false) }
  var errMsg by remember { mutableStateOf<String?>(null) }

  val userBalance = userProfile?.totalCoins ?: 0
  val hasEnoughBalance = userBalance >= match.entryFee

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CardBg,
    shape = RoundedCornerShape(16.dp),
    title = {
      Text("Join ${match.gameCategory} Tournament", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 17.sp)
    },
    text = {
      Column {
        Text("Match: ${match.title}", fontWeight = FontWeight.SemiBold, color = NeonCyan, fontSize = 14.sp)
        Text("Entry Fee: ₹${match.entryFee} • Your Balance: ₹$userBalance", fontSize = 13.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = ignInput,
          onValueChange = { ignInput = it },
          label = { Text("In-Game Name (IGN)") },
          placeholder = { Text("Exact Game Username") },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          modifier = Modifier.fillMaxWidth()
        )

        if (errMsg != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = errMsg!!, fontSize = 12.sp, color = DangerRed)
        }
      }
    },
    confirmButton = {
      if (hasEnoughBalance) {
        Button(
          onClick = {
            if (ignInput.trim().isBlank()) {
              errMsg = "Please enter your in-game name."
              AppSoundManager.playErrorSound()
              return@Button
            }
            isJoining = true
            errMsg = null
            coroutineScope.launch {
              val res = FirebaseService.joinMatch(match.id, ignInput.trim())
              isJoining = false
              res.onSuccess {
                AppSoundManager.playTournamentJoinSound()
                Toast.makeText(context, "Successfully joined tournament!", Toast.LENGTH_LONG).show()
                onDismiss()
              }.onFailure { err ->
                AppSoundManager.playErrorSound()
                errMsg = err.message ?: "Failed to join match."
              }
            }
          },
          enabled = !isJoining,
          colors = ButtonDefaults.buttonColors(containerColor = BrightOrange, contentColor = DarkBg)
        ) {
          if (isJoining) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkBg, strokeWidth = 2.dp)
          } else {
            Text("CONFIRM JOIN (₹${match.entryFee})", fontWeight = FontWeight.Bold)
          }
        }
      } else {
        Button(
          onClick = {
            onDismiss()
            onNavigateToWallet()
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DarkBg)
        ) {
          Text("ADD CASH (₹${match.entryFee - userBalance} Needed)", fontWeight = FontWeight.Bold)
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = TextSecondary)
      }
    }
  )
}
