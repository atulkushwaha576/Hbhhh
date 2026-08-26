package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TournamentMatch
import com.example.data.model.UserProfile
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*
import com.example.ui.tournament.JoinMatchDialog
import com.example.ui.tournament.TournamentCardItem
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  userProfile: UserProfile?,
  onNavigateToCategory: (String) -> Unit,
  onNavigateToWallet: () -> Unit,
  onNavigateToProfile: () -> Unit
) {
  var selectedTab by remember { mutableStateOf(0) } // 0: Home, 1: Wallet, 2: Profile
  var showDailyBonusDialog by remember { mutableStateOf(false) }
  var selectedMatchToJoin by remember { mutableStateOf<TournamentMatch?>(null) }

  val matches by FirebaseService.matchesList.collectAsState()

  // Daily Streak Eligibility check
  val todayDate = remember { SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date()) }
  val canClaimBonus = userProfile?.lastStreakDate != todayDate

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(NeonCyan.copy(alpha = 0.3f), CardBg))),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.SportsEsports, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "NOT BATTLE",
              fontWeight = FontWeight.Black,
              color = NeonCyan,
              fontSize = 18.sp,
              letterSpacing = 1.sp
            )
          }
        },
        actions = {
          // Daily Streak Fire Badge
          IconButton(onClick = {
            AppSoundManager.playClickSound()
            showDailyBonusDialog = true
          }) {
            Badge(
              containerColor = if (canClaimBonus) BrightOrange else TextMuted
            ) {
              Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = "Daily Reward",
                tint = if (canClaimBonus) GoldYellow else TextSecondary,
                modifier = Modifier.size(22.dp)
              )
            }
          }

          // Balance Chip
          Row(
            modifier = Modifier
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

          Spacer(modifier = Modifier.width(8.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = CardBg,
        contentColor = NeonCyan
      ) {
        NavigationBarItem(
          selected = selectedTab == 0,
          onClick = {
            AppSoundManager.playClickSound()
            selectedTab = 0
          },
          icon = { Icon(Icons.Default.SportsEsports, contentDescription = "Tournaments") },
          label = { Text("Tournaments", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = DarkBg,
            selectedTextColor = NeonCyan,
            indicatorColor = NeonCyan,
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextSecondary
          )
        )

        NavigationBarItem(
          selected = selectedTab == 1,
          onClick = {
            AppSoundManager.playClickSound()
            onNavigateToWallet()
          },
          icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Wallet") },
          label = { Text("Wallet", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = DarkBg,
            selectedTextColor = NeonCyan,
            indicatorColor = NeonCyan,
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextSecondary
          )
        )

        NavigationBarItem(
          selected = selectedTab == 2,
          onClick = {
            AppSoundManager.playClickSound()
            onNavigateToProfile()
          },
          icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
          label = { Text("Profile", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = DarkBg,
            selectedTextColor = NeonCyan,
            indicatorColor = NeonCyan,
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextSecondary
          )
        )
      }
    },
    containerColor = DarkBg
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        Spacer(modifier = Modifier.height(4.dp))
        // Welcome Card / Hero Banner
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = CardBg),
          border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(NeonCyan, BrightOrange)))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(
                text = "Welcome, ${userProfile?.displayName ?: "Champion"}!",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = TextPrimary
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "ID: ${userProfile?.userId ?: "NB-PLAYER"}",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = BrightOrange
              )
              Text(
                text = "Compete in live daily matches & earn real cash prizes.",
                fontSize = 11.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp)
              )
            }

            IconButton(onClick = {
              AppSoundManager.playClickSound()
              showDailyBonusDialog = true
            }) {
              Icon(Icons.Default.CardGiftcard, contentDescription = "Bonus", tint = GoldYellow, modifier = Modifier.size(32.dp))
            }
          }
        }
      }

      // Game Categories Section
      item {
        Text("SELECT GAME", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          GameCategoryCard(
            title = "BGMI",
            subtitle = "Battlegrounds",
            icon = Icons.Default.Shield,
            tint = NeonCyan,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateToCategory("BGMI") }
          )
          GameCategoryCard(
            title = "Free Fire",
            subtitle = "Clash Squad",
            icon = Icons.Default.LocalFireDepartment,
            tint = BrightOrange,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateToCategory("FREE_FIRE") }
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          GameCategoryCard(
            title = "COD Mobile",
            subtitle = "Battle Royale",
            icon = Icons.Default.GpsFixed,
            tint = GoldYellow,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateToCategory("COD") }
          )
          GameCategoryCard(
            title = "4v4 TDM",
            subtitle = "Warehouse",
            icon = Icons.Default.FlashOn,
            tint = ElectricGreen,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateToCategory("TDM") }
          )
        }
      }

      // Live & Upcoming Tournaments Header
      item {
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("LIVE & UPCOMING MATCHES", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary, letterSpacing = 1.sp)
          Text(
            text = "View All",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = NeonCyan,
            modifier = Modifier
              .clickable {
                AppSoundManager.playClickSound()
                onNavigateToCategory("ALL")
              }
              .padding(4.dp)
          )
        }
      }

      // Match Cards List
      items(matches, key = { it.id }) { match ->
        TournamentCardItem(
          match = match,
          userProfile = userProfile,
          onJoinClick = {
            AppSoundManager.playClickSound()
            selectedMatchToJoin = match
          }
        )
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  // Daily Bonus Dialog
  if (showDailyBonusDialog) {
    DailyBonusDialog(
      streakCount = userProfile?.streakCount ?: 0,
      canClaimToday = canClaimBonus,
      onDismiss = { showDailyBonusDialog = false }
    )
  }

  // Join Match Dialog
  if (selectedMatchToJoin != null) {
    JoinMatchDialog(
      match = selectedMatchToJoin!!,
      userProfile = userProfile,
      onDismiss = { selectedMatchToJoin = null },
      onNavigateToWallet = onNavigateToWallet
    )
  }
}

@Composable
private fun GameCategoryCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Card(
    modifier = modifier.clickable {
      AppSoundManager.playClickSound()
      onClick()
    },
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = CardBg)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(tint.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(title, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
        Text(subtitle, color = TextSecondary, fontSize = 10.sp)
      }
    }
  }
}
