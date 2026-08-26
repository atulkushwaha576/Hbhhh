package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  userProfile: UserProfile?,
  onBack: () -> Unit,
  onLogout: () -> Unit,
  onOpenTerms: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenFaq: () -> Unit
) {
  var isSfxMuted by remember { mutableStateOf(!AppSoundManager.isSfxEnabled) }
  var isBgmMuted by remember { mutableStateOf(!AppSoundManager.isBgmEnabled) }
  var sfxVolume by remember { mutableStateOf(AppSoundManager.masterSfxVolume) }
  var bgmVolume by remember { mutableStateOf(AppSoundManager.masterBgmVolume) }
  var showLogoutConfirm by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Gamer Profile", fontWeight = FontWeight.Bold, color = TextPrimary) },
        navigationIcon = {
          IconButton(onClick = {
            AppSoundManager.playClickSound()
            onBack()
          }) {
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
      // Profile Avatar Badge
      Box(
        modifier = Modifier
          .size(80.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(NeonCyan.copy(alpha = 0.25f), CardBg)
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Person,
          contentDescription = null,
          tint = NeonCyan,
          modifier = Modifier.size(44.dp)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = userProfile?.displayName ?: "Player",
        fontWeight = FontWeight.Black,
        fontSize = 20.sp,
        color = TextPrimary
      )

      Text(
        text = userProfile?.userId ?: "NB-PLAYER",
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = BrightOrange,
        modifier = Modifier.padding(top = 2.dp)
      )

      Text(
        text = userProfile?.email ?: "",
        fontSize = 12.sp,
        color = TextSecondary,
        modifier = Modifier.padding(top = 2.dp)
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Stats Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StatCard(
          title = "Balance",
          value = "₹${userProfile?.totalCoins ?: 0}",
          icon = Icons.Default.AccountBalanceWallet,
          tint = GoldYellow,
          modifier = Modifier.weight(1f)
        )
        StatCard(
          title = "Matches",
          value = "${userProfile?.matchesPlayed ?: 0}",
          icon = Icons.Default.SportsEsports,
          tint = NeonCyan,
          modifier = Modifier.weight(1f)
        )
        StatCard(
          title = "Streak",
          value = "${userProfile?.streakCount ?: 0}D",
          icon = Icons.Default.LocalFireDepartment,
          tint = BrightOrange,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Audio & Sound Settings Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Audio & Sound FX", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp)
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Sound Effects Switch & Slider
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Sound Effects (SFX)", color = TextPrimary, fontSize = 13.sp)
            Switch(
              checked = !isSfxMuted,
              onCheckedChange = {
                isSfxMuted = !it
                AppSoundManager.setSfxMuted(isSfxMuted)
                AppSoundManager.playClickSound()
              },
              colors = SwitchDefaults.colors(
                checkedThumbColor = DarkBg,
                checkedTrackColor = NeonCyan,
                uncheckedTrackColor = SurfaceDark
              )
            )
          }

          if (!isSfxMuted) {
            Slider(
              value = sfxVolume,
              onValueChange = {
                sfxVolume = it
                AppSoundManager.updateSfxVolume(it)
              },
              valueRange = 0f..1f,
              colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = SurfaceDark
              )
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Background Music Switch & Slider
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Esports Music (BGM)", color = TextPrimary, fontSize = 13.sp)
            Switch(
              checked = !isBgmMuted,
              onCheckedChange = {
                isBgmMuted = !it
                AppSoundManager.setBgmMuted(isBgmMuted)
              },
              colors = SwitchDefaults.colors(
                checkedThumbColor = DarkBg,
                checkedTrackColor = BrightOrange,
                uncheckedTrackColor = SurfaceDark
              )
            )
          }

          if (!isBgmMuted) {
            Slider(
              value = bgmVolume,
              onValueChange = {
                bgmVolume = it
                AppSoundManager.updateBgmVolume(it)
              },
              valueRange = 0f..1f,
              colors = SliderDefaults.colors(
                thumbColor = BrightOrange,
                activeTrackColor = BrightOrange,
                inactiveTrackColor = SurfaceDark
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Informational & Support Options
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
      ) {
        Column {
          ProfileOptionItem(icon = Icons.Default.Gavel, title = "Rules & Tournament FAQ", onClick = {
            AppSoundManager.playClickSound()
            onOpenFaq()
          })
          Divider(color = SurfaceDark, thickness = 1.dp)
          ProfileOptionItem(icon = Icons.Default.Description, title = "Terms & Conditions", onClick = {
            AppSoundManager.playClickSound()
            onOpenTerms()
          })
          Divider(color = SurfaceDark, thickness = 1.dp)
          ProfileOptionItem(icon = Icons.Default.Security, title = "Privacy Policy", onClick = {
            AppSoundManager.playClickSound()
            onOpenPrivacy()
          })
          Divider(color = SurfaceDark, thickness = 1.dp)
          ProfileOptionItem(icon = Icons.Default.Info, title = "About NOT BATTLE", onClick = {
            AppSoundManager.playClickSound()
            onOpenAbout()
          })
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Logout Button
      Button(
        onClick = {
          AppSoundManager.playClickSound()
          showLogoutConfirm = true
        },
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark, contentColor = DangerRed),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("LOGOUT", fontWeight = FontWeight.Bold, fontSize = 14.sp)
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  // Logout Confirm Dialog
  if (showLogoutConfirm) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirm = false },
      containerColor = CardBg,
      title = { Text("Logout Confirmation", fontWeight = FontWeight.Bold, color = TextPrimary) },
      text = { Text("Are you sure you want to log out from NOT BATTLE?", color = TextSecondary, fontSize = 14.sp) },
      confirmButton = {
        Button(
          onClick = {
            showLogoutConfirm = false
            FirebaseService.logout()
            onLogout()
          },
          colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = TextPrimary)
        ) {
          Text("Logout", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirm = false }) {
          Text("Cancel", color = TextSecondary)
        }
      }
    )
  }
}

@Composable
private fun StatCard(
  title: String,
  value: String,
  icon: ImageVector,
  tint: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = CardBg)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.height(4.dp))
      Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
      Text(title, fontSize = 11.sp, color = TextSecondary)
    }
  }
}

@Composable
private fun ProfileOptionItem(
  icon: ImageVector,
  title: String,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(12.dp))
      Text(title, fontWeight = FontWeight.Medium, color = TextPrimary, fontSize = 14.sp)
    }
    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
  }
}
