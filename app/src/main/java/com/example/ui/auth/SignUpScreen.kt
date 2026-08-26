package com.example.ui.auth

import android.util.Patterns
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
  onSignUpSuccess: (String) -> Unit,
  onNavigateToLogin: () -> Unit,
  onOpenTerms: () -> Unit,
  onOpenPrivacy: () -> Unit
) {
  val focusManager = LocalFocusManager.current
  val coroutineScope = rememberCoroutineScope()
  val scrollState = rememberScrollState()
  val context = LocalContext.current

  var fullName by remember { mutableStateOf("") }
  var mobileNumber by remember { mutableStateOf("") }
  var emailInput by remember { mutableStateOf("") }
  var passwordInput by remember { mutableStateOf("") }
  var confirmPasswordInput by remember { mutableStateOf("") }
  var referralCode by remember { mutableStateOf("") }
  var acceptedTerms by remember { mutableStateOf(true) }

  var isPasswordVisible by remember { mutableStateOf(false) }
  var isConfirmPasswordVisible by remember { mutableStateOf(false) }

  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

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
      Spacer(modifier = Modifier.height(10.dp))

      // Logo
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(BrightOrange.copy(alpha = 0.25f), CardBg)
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.PersonAdd,
          contentDescription = "Create Account",
          tint = BrightOrange,
          modifier = Modifier.size(36.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = "CREATE ACCOUNT",
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = TextPrimary,
        letterSpacing = 2.sp
      )

      Text(
        text = "Join NOT BATTLE Esports Arena",
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 4.dp)
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Form Card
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
          // Full Name
          OutlinedTextField(
            value = fullName,
            onValueChange = {
              fullName = it
              errorMessage = null
            },
            label = { Text("Full Name") },
            placeholder = { Text("e.g. Rahul Sharma") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NeonCyan) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Mobile Number
          OutlinedTextField(
            value = mobileNumber,
            onValueChange = {
              if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                mobileNumber = it
                errorMessage = null
              }
            },
            label = { Text("Mobile Number (10 Digits)") },
            placeholder = { Text("9876543210") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = NeonCyan) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Email
          OutlinedTextField(
            value = emailInput,
            onValueChange = {
              emailInput = it
              errorMessage = null
            },
            label = { Text("Email Address") },
            placeholder = { Text("e.g. player@gmail.com") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NeonCyan) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Password
          OutlinedTextField(
            value = passwordInput,
            onValueChange = {
              passwordInput = it
              errorMessage = null
            },
            label = { Text("Password (Min 6 chars)") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NeonCyan) },
            trailingIcon = {
              IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                Icon(
                  imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                  contentDescription = null,
                  tint = TextSecondary
                )
              }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Confirm Password
          OutlinedTextField(
            value = confirmPasswordInput,
            onValueChange = {
              confirmPasswordInput = it
              errorMessage = null
            },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Default.LockClock, contentDescription = null, tint = NeonCyan) },
            trailingIcon = {
              IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                Icon(
                  imageVector = if (isConfirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                  contentDescription = null,
                  tint = TextSecondary
                )
              }
            },
            visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Optional Referral Code
          OutlinedTextField(
            value = referralCode,
            onValueChange = { referralCode = it.uppercase() },
            label = { Text("Referral Code (Optional)") },
            placeholder = { Text("e.g. NB123456") },
            leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = GoldYellow) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldYellow,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Terms and conditions checkbox
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .clickable { acceptedTerms = !acceptedTerms }
          ) {
            Checkbox(
              checked = acceptedTerms,
              onCheckedChange = { acceptedTerms = it },
              colors = CheckboxDefaults.colors(
                checkedColor = NeonCyan,
                uncheckedColor = TextSecondary,
                checkmarkColor = DarkBg
              )
            )
            Text(
              text = "I agree to the Terms & Conditions and Privacy Policy",
              fontSize = 12.sp,
              color = TextSecondary
            )
          }

          // Error Banner
          AnimatedVisibility(visible = errorMessage != null) {
            errorMessage?.let { msg ->
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 10.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.15f))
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

          Spacer(modifier = Modifier.height(18.dp))

          // Sign Up Button
          Button(
            onClick = {
              focusManager.clearFocus()
              val cleanName = fullName.trim()
              val cleanMobile = mobileNumber.trim()
              val cleanEmail = emailInput.trim()
              val cleanPassword = passwordInput.trim()
              val cleanConfirm = confirmPasswordInput.trim()

              if (cleanName.isBlank()) {
                errorMessage = "Please enter your full name."
                AppSoundManager.playErrorSound()
                return@Button
              }
              if (cleanMobile.length < 10) {
                errorMessage = "Please enter a valid 10-digit mobile number."
                AppSoundManager.playErrorSound()
                return@Button
              }
              if (cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                errorMessage = "Please enter a valid email address."
                AppSoundManager.playErrorSound()
                return@Button
              }
              if (cleanPassword.length < 6) {
                errorMessage = "Password must be at least 6 characters."
                AppSoundManager.playErrorSound()
                return@Button
              }
              if (cleanPassword != cleanConfirm) {
                errorMessage = "Passwords do not match."
                AppSoundManager.playErrorSound()
                return@Button
              }
              if (!acceptedTerms) {
                errorMessage = "Please accept the Terms & Conditions."
                AppSoundManager.playErrorSound()
                return@Button
              }

              AppSoundManager.playClickSound()
              isLoading = true
              errorMessage = null

              coroutineScope.launch {
                val result = FirebaseService.signUpWithEmail(
                  fullName = cleanName,
                  mobile = cleanMobile,
                  email = cleanEmail,
                  password = cleanPassword,
                  referralCode = referralCode
                )
                isLoading = false
                result.onSuccess { profile ->
                  AppSoundManager.playSuccessSound()
                  Toast.makeText(context, "Account created successfully.", Toast.LENGTH_SHORT).show()
                  onSignUpSuccess(profile.displayName)
                }.onFailure { err ->
                  AppSoundManager.playErrorSound()
                  errorMessage = err.message ?: "Registration failed. Please try again."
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
              CircularProgressIndicator(modifier = Modifier.size(24.dp), color = DarkBg, strokeWidth = 2.5.dp)
            } else {
              Text(
                text = "SIGN UP",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 1.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Navigate to Login
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Text(text = "Already registered? ", fontSize = 13.sp, color = TextSecondary)
        Text(
          text = "Login",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = NeonCyan,
          modifier = Modifier
            .clickable {
              AppSoundManager.playClickSound()
              onNavigateToLogin()
            }
            .padding(4.dp)
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
