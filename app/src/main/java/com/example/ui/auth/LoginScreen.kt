package com.example.ui.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
  onLoginSuccess: (String) -> Unit,
  onNavigateToSignUp: () -> Unit
) {
  val focusManager = LocalFocusManager.current
  val coroutineScope = rememberCoroutineScope()
  val scrollState = rememberScrollState()
  val context = LocalContext.current

  var emailInput by remember { mutableStateOf("") }
  var passwordInput by remember { mutableStateOf("") }
  var isPasswordVisible by remember { mutableStateOf(false) }

  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showForgotPasswordDialog by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(DarkBg)
      .systemBarsPadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(20.dp))

      // App Logo Badge
      Box(
        modifier = Modifier
          .size(76.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(NeonCyan.copy(alpha = 0.2f), CardBg)
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.SportsEsports,
          contentDescription = "NOT BATTLE",
          tint = NeonCyan,
          modifier = Modifier.size(44.dp)
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "NOT BATTLE",
        fontSize = 26.sp,
        fontWeight = FontWeight.Black,
        color = NeonCyan,
        letterSpacing = 2.sp
      )

      Text(
        text = "Welcome Back, Gamer",
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 4.dp)
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Login Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.verticalGradient(listOf(CardBorder, SurfaceDark)))
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "Player Login",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Email Field
          OutlinedTextField(
            value = emailInput,
            onValueChange = {
              emailInput = it
              errorMessage = null
            },
            label = { Text("Email Address") },
            placeholder = { Text("e.g. player@gmail.com") },
            leadingIcon = {
              Icon(Icons.Default.Email, contentDescription = null, tint = NeonCyan)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Email,
              imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
              onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedLabelColor = NeonCyan,
              unfocusedLabelColor = TextSecondary,
              cursorColor = NeonCyan,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Password Field
          OutlinedTextField(
            value = passwordInput,
            onValueChange = {
              passwordInput = it
              errorMessage = null
            },
            label = { Text("Password") },
            leadingIcon = {
              Icon(Icons.Default.Lock, contentDescription = null, tint = NeonCyan)
            },
            trailingIcon = {
              IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                Icon(
                  imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                  contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                  tint = TextSecondary
                )
              }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
              onDone = { focusManager.clearFocus() }
            ),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedLabelColor = NeonCyan,
              unfocusedLabelColor = TextSecondary,
              cursorColor = NeonCyan,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          // Forgot Password Link
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp),
            horizontalArrangement = Arrangement.End
          ) {
            Text(
              text = "Forgot Password?",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = BrightOrange,
              modifier = Modifier
                .clickable {
                  AppSoundManager.playClickSound()
                  showForgotPasswordDialog = true
                }
                .padding(4.dp)
            )
          }

          // Error Message Banner
          AnimatedVisibility(visible = errorMessage != null) {
            errorMessage?.let { msg ->
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 12.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(DangerRed, DangerRed)))
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(text = msg, fontSize = 12.sp, color = DangerRed, fontWeight = FontWeight.Medium)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          // Login Button
          Button(
            onClick = {
              focusManager.clearFocus()
              val trimmedEmail = emailInput.trim()
              val trimmedPass = passwordInput.trim()

              if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
                errorMessage = "Please enter both email and password."
                AppSoundManager.playErrorSound()
                return@Button
              }

              AppSoundManager.playClickSound()
              isLoading = true
              errorMessage = null

              coroutineScope.launch {
                val result = FirebaseService.loginWithEmail(trimmedEmail, trimmedPass)
                isLoading = false
                result.onSuccess { profile ->
                  AppSoundManager.playSuccessSound()
                  Toast.makeText(context, "Welcome back, ${profile.displayName}!", Toast.LENGTH_SHORT).show()
                  onLoginSuccess(profile.displayName)
                }.onFailure { err ->
                  AppSoundManager.playErrorSound()
                  errorMessage = err.message ?: "Authentication failed. Please check credentials."
                }
              }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NeonCyan,
              contentColor = DarkBg
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = DarkBg,
                strokeWidth = 2.5.dp
              )
            } else {
              Text(
                text = "LOGIN",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 1.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Navigate to Sign Up
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Text(
          text = "Don't have an account? ",
          fontSize = 13.sp,
          color = TextSecondary
        )
        Text(
          text = "Create Account",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = NeonCyan,
          modifier = Modifier
            .clickable {
              AppSoundManager.playClickSound()
              onNavigateToSignUp()
            }
            .padding(4.dp)
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }

  // Forgot Password Dialog
  if (showForgotPasswordDialog) {
    var resetEmail by remember { mutableStateOf(emailInput) }
    var isSendingReset by remember { mutableStateOf(false) }
    var resetMsg by remember { mutableStateOf<String?>(null) }
    var resetSuccess by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showForgotPasswordDialog = false },
      containerColor = CardBg,
      title = {
        Text("Reset Password", fontWeight = FontWeight.Bold, color = TextPrimary)
      },
      text = {
        Column {
          Text(
            "Enter your registered email address. We will send you a password reset link.",
            fontSize = 13.sp,
            color = TextSecondary
          )
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedTextField(
            value = resetEmail,
            onValueChange = { resetEmail = it },
            label = { Text("Email Address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            )
          )
          if (resetMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = resetMsg!!,
              fontSize = 12.sp,
              color = if (resetSuccess) ElectricGreen else DangerRed,
              fontWeight = FontWeight.Medium
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (resetEmail.isBlank()) {
              resetMsg = "Please enter your email."
              return@Button
            }
            isSendingReset = true
            resetMsg = null
            coroutineScope.launch {
              val res = FirebaseService.sendPasswordResetEmail(resetEmail)
              isSendingReset = false
              res.onSuccess {
                resetSuccess = true
                resetMsg = "Password reset email sent! Check your inbox."
              }.onFailure { err ->
                resetSuccess = false
                resetMsg = err.message ?: "Failed to send reset link."
              }
            }
          },
          enabled = !isSendingReset,
          colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DarkBg)
        ) {
          if (isSendingReset) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DarkBg, strokeWidth = 2.dp)
          } else {
            Text("Send Link", fontWeight = FontWeight.Bold)
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { showForgotPasswordDialog = false }) {
          Text("Cancel", color = TextSecondary)
        }
      }
    )
  }
}
