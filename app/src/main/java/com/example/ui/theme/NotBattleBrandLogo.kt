package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * High-precision esports brand emblem and logo for NOT BATTLE.
 * Features the signature geometric NB shield crest with sharp hexagonal contours,
 * custom monogram typography, light blue cyan highlights, and navy accents.
 *
 * Supported Variants:
 * 1. Full Logo (Shield Crest + NOT BATTLE wordmark)
 * 2. App Icon / Emblem Only
 * 3. Light-Background Version
 * 4. Dark-Background Version
 * 5. Monochrome Version
 * 6. Small Size / Favicon Version
 */
enum class LogoVariant {
  FULL_LIGHT,
  FULL_DARK,
  ICON_ONLY,
  MONOCHROME,
  SMALL_FAVICON
}

@Composable
fun NotBattleLogo(
  modifier: Modifier = Modifier,
  variant: LogoVariant = LogoVariant.FULL_DARK,
  size: Dp = 48.dp
) {
  when (variant) {
    LogoVariant.FULL_LIGHT, LogoVariant.FULL_DARK -> {
      Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        NotBattleEmblem(size = size, isDark = true)
        Spacer(modifier = Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.Center) {
          Text(
            text = "NOT BATTLE",
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.2.sp,
            color = TextPrimary
          )
          Text(
            text = "ESPORTS ARENA",
            fontSize = (size.value * 0.20f).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.5.sp,
            color = NeonCyan
          )
        }
      }
    }

    LogoVariant.ICON_ONLY -> {
      NotBattleEmblem(
        modifier = modifier,
        size = size,
        isDark = true
      )
    }

    LogoVariant.MONOCHROME -> {
      NotBattleEmblem(
        modifier = modifier,
        size = size,
        isMonochrome = true
      )
    }

    LogoVariant.SMALL_FAVICON -> {
      NotBattleEmblem(
        modifier = modifier,
        size = size,
        isDark = true
      )
    }
  }
}

/**
 * Geometric Vector NB Shield Crest drawn procedurally on Canvas.
 */
@Composable
fun NotBattleEmblem(
  modifier: Modifier = Modifier,
  size: Dp = 48.dp,
  isDark: Boolean = true,
  isMonochrome: Boolean = false
) {
  val primaryColor = when {
    isMonochrome -> if (isDark) TextPrimary else DarkBg
    else -> NeonCyan
  }
  val accentColor = when {
    isMonochrome -> if (isDark) TextPrimary.copy(alpha = 0.7f) else DarkBg.copy(alpha = 0.7f)
    else -> CyanAccent
  }
  val shieldBg = when {
    isMonochrome -> if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    isDark -> DarkBg
    else -> CardBg
  }
  val borderColor = when {
    isMonochrome -> if (isDark) TextPrimary.copy(alpha = 0.3f) else DarkBg.copy(alpha = 0.3f)
    else -> CardBorder
  }

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = this.size.width
      val h = this.size.height

      // 1. Draw Outer Hexagonal Shield Path
      val shieldPath = Path().apply {
        moveTo(w * 0.50f, h * 0.04f)   // Top center apex
        lineTo(w * 0.92f, h * 0.22f)   // Top right shoulder
        lineTo(w * 0.92f, h * 0.65f)   // Right flank
        lineTo(w * 0.50f, h * 0.96f)   // Bottom apex point
        lineTo(w * 0.08f, h * 0.65f)   // Left flank
        lineTo(w * 0.08f, h * 0.22f)   // Top left shoulder
        close()
      }

      // Shield Body Fill
      drawPath(
        path = shieldPath,
        color = shieldBg,
        style = Fill
      )

      // Gradient Accent Border
      drawPath(
        path = shieldPath,
        brush = Brush.verticalGradient(
          colors = listOf(primaryColor, accentColor)
        ),
        style = Stroke(
          width = w * 0.07f,
          cap = StrokeCap.Round,
          join = StrokeJoin.Round
        )
      )

      // Inner Precision Border
      val innerPath = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.84f, h * 0.26f)
        lineTo(w * 0.84f, h * 0.62f)
        lineTo(w * 0.50f, h * 0.88f)
        lineTo(w * 0.16f, h * 0.62f)
        lineTo(w * 0.16f, h * 0.26f)
        close()
      }
      drawPath(
        path = innerPath,
        color = borderColor.copy(alpha = 0.5f),
        style = Stroke(width = w * 0.025f)
      )

      // 2. Center "NB" Interlocking Monogram
      drawNBMonogram(
        w = w,
        h = h,
        primaryColor = primaryColor,
        accentColor = accentColor,
        darkNavy = if (isDark) TextPrimary else DarkBg
      )
    }
  }
}

private fun DrawScope.drawNBMonogram(
  w: Float,
  h: Float,
  primaryColor: Color,
  accentColor: Color,
  darkNavy: Color
) {
  val strokeWidth = w * 0.075f

  // Letter "N" (Left Half)
  val nPath = Path().apply {
    // Left vertical stem
    moveTo(w * 0.26f, h * 0.68f)
    lineTo(w * 0.26f, h * 0.32f)
    // Diagonal cross stroke
    lineTo(w * 0.48f, h * 0.68f)
    // Right vertical stem of N
    lineTo(w * 0.48f, h * 0.32f)
  }

  drawPath(
    path = nPath,
    brush = Brush.verticalGradient(
      listOf(primaryColor, accentColor)
    ),
    style = Stroke(
      width = strokeWidth,
      cap = StrokeCap.Square,
      join = StrokeJoin.Miter
    )
  )

  // Letter "B" (Right Half)
  val bStemPath = Path().apply {
    moveTo(w * 0.54f, h * 0.68f)
    lineTo(w * 0.54f, h * 0.32f)
  }
  drawPath(
    path = bStemPath,
    color = darkNavy,
    style = Stroke(
      width = strokeWidth,
      cap = StrokeCap.Square
    )
  )

  // Top Loop of B
  val bTopLoop = Path().apply {
    moveTo(w * 0.54f, h * 0.32f)
    lineTo(w * 0.68f, h * 0.32f)
    lineTo(w * 0.76f, h * 0.40f)
    lineTo(w * 0.76f, h * 0.48f)
    lineTo(w * 0.68f, h * 0.50f)
    lineTo(w * 0.54f, h * 0.50f)
  }
  drawPath(
    path = bTopLoop,
    color = primaryColor,
    style = Stroke(
      width = strokeWidth * 0.9f,
      cap = StrokeCap.Square,
      join = StrokeJoin.Miter
    )
  )

  // Bottom Loop of B
  val bBottomLoop = Path().apply {
    moveTo(w * 0.54f, h * 0.50f)
    lineTo(w * 0.70f, h * 0.50f)
    lineTo(w * 0.78f, h * 0.59f)
    lineTo(w * 0.78f, h * 0.68f)
    lineTo(w * 0.54f, h * 0.68f)
  }
  drawPath(
    path = bBottomLoop,
    brush = Brush.verticalGradient(
      listOf(primaryColor, accentColor)
    ),
    style = Stroke(
      width = strokeWidth * 0.9f,
      cap = StrokeCap.Square,
      join = StrokeJoin.Miter
    )
  )

  // Center Tactical Spark Node
  drawCircle(
    color = accentColor,
    radius = w * 0.04f,
    center = Offset(w * 0.50f, h * 0.50f)
  )
}
