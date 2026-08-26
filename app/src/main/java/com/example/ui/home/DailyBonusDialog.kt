package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun DailyBonusDialog(
  streakCount: Int,
  canClaimToday: Boolean,
  onDismiss: () -> Unit
) {
  val coroutineScope = rememberCoroutineScope()
  var isClaiming by remember { mutableStateOf(false) }
  var claimSuccess by remember { mutableStateOf(false) }
  var claimError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CardBg,
    shape = RoundedCornerShape(20.dp),
    title = null,
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(GoldYellow.copy(alpha = 0.3f), CardBg)
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.CardGiftcard,
            contentDescription = null,
            tint = GoldYellow,
            modifier = Modifier.size(42.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "DAILY LOGIN REWARD",
          fontWeight = FontWeight.Black,
          fontSize = 18.sp,
          color = GoldYellow,
          letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = if (canClaimToday) "Claim your daily reward of 10 Bonus Coins!" else "You already claimed today's reward. Current Streak: $streakCount Days",
          fontSize = 13.sp,
          color = TextSecondary,
          textAlign = TextAlign.Center
        )

        if (claimError != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(text = claimError!!, fontSize = 12.sp, color = DangerRed)
        }

        if (claimSuccess) {
          Spacer(modifier = Modifier.height(10.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "+10 Coins added to wallet!", fontSize = 13.sp, color = ElectricGreen, fontWeight = FontWeight.Bold)
          }
        }
      }
    },
    confirmButton = {
      if (canClaimToday && !claimSuccess) {
        Button(
          onClick = {
            isClaiming = true
            claimError = null
            coroutineScope.launch {
              val res = FirebaseService.claimDailyBonus()
              isClaiming = false
              res.onSuccess {
                AppSoundManager.playCoinSound()
                claimSuccess = true
              }.onFailure { err ->
                AppSoundManager.playErrorSound()
                claimError = err.message ?: "Failed to claim bonus."
              }
            }
          },
          enabled = !isClaiming,
          colors = ButtonDefaults.buttonColors(containerColor = GoldYellow, contentColor = DarkBg),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          if (isClaiming) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkBg, strokeWidth = 2.dp)
          } else {
            Text("CLAIM 10 COINS", fontWeight = FontWeight.Bold)
          }
        }
      } else {
        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DarkBg),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("CLOSE", fontWeight = FontWeight.Bold)
        }
      }
    },
    dismissButton = null
  )
}
