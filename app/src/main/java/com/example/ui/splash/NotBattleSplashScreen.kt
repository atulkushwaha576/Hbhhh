package com.example.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun NotBattleSplashScreen(
  onSplashFinished: () -> Unit
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.95f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseScale"
  )

  var startAnimation by remember { mutableStateOf(false) }
  val alphaAnim by animateFloatAsState(
    targetValue = if (startAnimation) 1f else 0f,
    animationSpec = tween(durationMillis = 800),
    label = "alpha"
  )

  LaunchedEffect(Unit) {
    startAnimation = true
    AppSoundManager.playSuccessSound()
    delay(2000)
    onSplashFinished()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(DarkBg, Color(0xFF0D1424), DarkBg)
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .alpha(alphaAnim)
        .scale(pulseScale)
    ) {
      Box(
        modifier = Modifier
          .size(100.dp)
          .background(
            Brush.radialGradient(
              colors = listOf(NeonCyan.copy(alpha = 0.25f), Color.Transparent)
            ),
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.SportsEsports,
          contentDescription = "NOT BATTLE Logo",
          tint = NeonCyan,
          modifier = Modifier.size(64.dp)
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "NOT BATTLE",
        fontSize = 32.sp,
        fontWeight = FontWeight.Black,
        color = NeonCyan,
        letterSpacing = 3.sp
      )

      Text(
        text = "PRO ESPORTS TOURNAMENT PLATFORM",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = BrightOrange,
        letterSpacing = 2.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 6.dp)
      )

      Spacer(modifier = Modifier.height(32.dp))

      Text(
        text = "PLAY • COMPETE • WIN CASH",
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        letterSpacing = 1.sp
      )
    }
  }
}
