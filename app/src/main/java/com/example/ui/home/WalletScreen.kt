package com.example.ui.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentRequest
import com.example.data.model.UserProfile
import com.example.data.model.UserTransaction
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.audio.HindiVoiceGuidance
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
  userProfile: UserProfile?,
  onBack: () -> Unit
) {
  var selectedTab by remember { mutableStateOf(0) } // 0: Deposit, 1: Withdraw, 2: History
  val transactions by FirebaseService.userTransactions.collectAsState()
  val paymentRequests by FirebaseService.userPaymentRequests.collectAsState()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text("Wallet & Payments", fontWeight = FontWeight.Bold, color = TextPrimary)
        },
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
    ) {
      // Balance Overview Banner
      BalanceBanner(userProfile = userProfile)

      // Tabs
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = DarkBg,
        contentColor = NeonCyan,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
            color = NeonCyan
          )
        }
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = {
            AppSoundManager.playClickSound()
            selectedTab = 0
          },
          text = { Text("Add Money", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = {
            AppSoundManager.playClickSound()
            selectedTab = 1
          },
          text = { Text("Withdraw", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 2,
          onClick = {
            AppSoundManager.playClickSound()
            selectedTab = 2
          },
          text = { Text("History", fontWeight = FontWeight.Bold) }
        )
      }

      when (selectedTab) {
        0 -> DepositTabContent()
        1 -> WithdrawTabContent(userProfile = userProfile)
        2 -> HistoryTabContent(transactions = transactions, paymentRequests = paymentRequests)
      }
    }
  }
}

@Composable
private fun BalanceBanner(userProfile: UserProfile?) {
  val coins = userProfile?.totalCoins ?: 0

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = CardBg),
    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(NeonCyan, BrightOrange)))
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column {
        Text("TOTAL BALANCE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = GoldYellow, modifier = Modifier.size(28.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("₹$coins", fontSize = 28.sp, fontWeight = FontWeight.Black, color = TextPrimary)
          Text(" (${coins} Coins)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = NeonCyan, modifier = Modifier.padding(start = 4.dp))
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text("User ID", fontSize = 11.sp, color = TextSecondary)
        Text(userProfile?.userId ?: "NB-PLAYER", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
      }
    }
  }
}

@Composable
private fun DepositTabContent() {
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  val officialUpiId = "notbattle@upi"
  var depositAmount by remember { mutableStateOf("100") }
  var utrNumber by remember { mutableStateOf("") }
  var isSubmitting by remember { mutableStateOf(false) }
  var isPlayingHindiGuide by remember { mutableStateOf(false) }
  var resultMessage by remember { mutableStateOf<String?>(null) }
  var isSuccess by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
  ) {
    // Hindi Voice Assistance Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.VolumeUp, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(24.dp))
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text("Hindi Voice Guidance", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
            Text("पैसे ऐड करने का सही तरीका सुनें", color = TextSecondary, fontSize = 11.sp)
          }
        }

        Button(
          onClick = {
            if (isPlayingHindiGuide) {
              HindiVoiceGuidance.stop()
              isPlayingHindiGuide = false
            } else {
              isPlayingHindiGuide = true
              HindiVoiceGuidance.speak(
                "नोट बैटल में पैसे ऐड करने के लिए दिए गए यू पी आई आईडी पर पेमेंट करें, उसके बाद बारह अंकों का यू टी आर नंबर नीचे डालकर सबमिट करें। पांच से दस मिनट में पैसे आपके वॉलेट में ऐड हो जाएंगे।"
              ) {
                isPlayingHindiGuide = false
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DarkBg),
          shape = RoundedCornerShape(8.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text(if (isPlayingHindiGuide) "Stop Audio" else "Play Hindi", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Step 1: UPI ID Copy Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text("STEP 1: Copy Official UPI ID", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(DarkBg, RoundedCornerShape(8.dp))
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(officialUpiId, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp)
          IconButton(onClick = {
            clipboardManager.setText(AnnotatedString(officialUpiId))
            AppSoundManager.playClickSound()
            Toast.makeText(context, "UPI ID Copied!", Toast.LENGTH_SHORT).show()
          }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = NeonCyan)
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Pay via Google Pay, PhonePe, Paytm, or BHIM UPI.", fontSize = 11.sp, color = TextSecondary)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Step 2: Form for Amount & UTR
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text("STEP 2: Enter Amount & 12-Digit UTR", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Amount Chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf("50", "100", "200", "500").forEach { chipAmt ->
            FilterChip(
              selected = depositAmount == chipAmt,
              onClick = {
                AppSoundManager.playClickSound()
                depositAmount = chipAmt
              },
              label = { Text("₹$chipAmt", fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NeonCyan,
                selectedLabelColor = DarkBg,
                containerColor = SurfaceDark,
                labelColor = TextPrimary
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = depositAmount,
          onValueChange = { if (it.all { char -> char.isDigit() }) depositAmount = it },
          label = { Text("Deposit Amount (₹)") },
          leadingIcon = { Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = NeonCyan) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = utrNumber,
          onValueChange = { if (it.length <= 16) utrNumber = it.trim() },
          label = { Text("12-Digit UTR / Reference No.") },
          placeholder = { Text("e.g. 423589123456") },
          leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = BrightOrange) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrightOrange,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          modifier = Modifier.fillMaxWidth()
        )

        if (resultMessage != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = resultMessage!!,
            fontSize = 12.sp,
            color = if (isSuccess) ElectricGreen else DangerRed,
            fontWeight = FontWeight.Medium
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = {
            val amt = depositAmount.toIntOrNull() ?: 0
            val cleanUtr = utrNumber.trim()
            if (amt <= 0) {
              resultMessage = "Please enter a valid deposit amount."
              AppSoundManager.playErrorSound()
              return@Button
            }
            if (cleanUtr.length < 10) {
              resultMessage = "Please enter a valid 12-digit UPI UTR number."
              AppSoundManager.playErrorSound()
              return@Button
            }

            AppSoundManager.playClickSound()
            isSubmitting = true
            resultMessage = null

            coroutineScope.launch {
              val res = FirebaseService.submitPaymentRequest(amount = amt, utrNumber = cleanUtr)
              isSubmitting = false
              res.onSuccess {
                AppSoundManager.playSuccessSound()
                isSuccess = true
                resultMessage = "Deposit request submitted! Verification takes 5-15 mins."
                utrNumber = ""
              }.onFailure { err ->
                AppSoundManager.playErrorSound()
                isSuccess = false
                resultMessage = err.message ?: "Failed to submit deposit."
              }
            }
          },
          enabled = !isSubmitting,
          colors = ButtonDefaults.buttonColors(containerColor = BrightOrange, contentColor = DarkBg),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          if (isSubmitting) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = DarkBg, strokeWidth = 2.5.dp)
          } else {
            Text("SUBMIT DEPOSIT PROOF", fontWeight = FontWeight.Bold, fontSize = 14.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun WithdrawTabContent(userProfile: UserProfile?) {
  val coroutineScope = rememberCoroutineScope()
  var upiId by remember { mutableStateOf("") }
  var accountName by remember { mutableStateOf(userProfile?.displayName ?: "") }
  var withdrawAmount by remember { mutableStateOf("100") }
  var isSubmitting by remember { mutableStateOf(false) }
  var msg by remember { mutableStateOf<String?>(null) }
  var isSuccess by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
  ) {
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text("Instant UPI Withdrawal", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 16.sp)
        Text("Minimum withdrawal is ₹50. Directly sent to your UPI account.", fontSize = 12.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
          value = accountName,
          onValueChange = { accountName = it },
          label = { Text("Account Holder Name") },
          leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NeonCyan) },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = upiId,
          onValueChange = { upiId = it.trim() },
          label = { Text("UPI ID (e.g. mobile@upi / name@okaxis)") },
          leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, tint = NeonCyan) },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = withdrawAmount,
          onValueChange = { if (it.all { c -> c.isDigit() }) withdrawAmount = it },
          label = { Text("Withdrawal Amount (₹)") },
          leadingIcon = { Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = NeonCyan) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          ),
          modifier = Modifier.fillMaxWidth()
        )

        if (msg != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(text = msg!!, fontSize = 12.sp, color = if (isSuccess) ElectricGreen else DangerRed, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
          onClick = {
            val amt = withdrawAmount.toIntOrNull() ?: 0
            if (amt < 50) {
              msg = "Minimum withdrawal amount is ₹50."
              AppSoundManager.playErrorSound()
              return@Button
            }
            if (upiId.isBlank() || !upiId.contains("@")) {
              msg = "Please enter a valid UPI ID."
              AppSoundManager.playErrorSound()
              return@Button
            }

            AppSoundManager.playClickSound()
            isSubmitting = true
            msg = null

            coroutineScope.launch {
              val res = FirebaseService.submitWithdrawalRequest(
                amount = amt,
                upiId = upiId,
                accountHolderName = accountName
              )
              isSubmitting = false
              res.onSuccess {
                AppSoundManager.playSuccessSound()
                isSuccess = true
                msg = "Withdrawal request submitted! Amount will be credited to UPI shortly."
                withdrawAmount = ""
              }.onFailure { err ->
                AppSoundManager.playErrorSound()
                isSuccess = false
                msg = err.message ?: "Withdrawal failed."
              }
            }
          },
          enabled = !isSubmitting,
          colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DarkBg),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          if (isSubmitting) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = DarkBg, strokeWidth = 2.5.dp)
          } else {
            Text("WITHDRAW FUNDS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun HistoryTabContent(
  transactions: List<UserTransaction>,
  paymentRequests: List<PaymentRequest>
) {
  val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  if (transactions.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(54.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text("No transactions yet", fontWeight = FontWeight.Bold, color = TextSecondary, fontSize = 16.sp)
        Text("Your tournament winnings and deposits will appear here.", color = TextMuted, fontSize = 12.sp)
      }
    }
  } else {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(transactions, key = { it.id }) { tx ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          colors = CardDefaults.cardColors(containerColor = CardBg)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(if (tx.isCredit) ElectricGreen.copy(alpha = 0.15f) else DangerRed.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (tx.isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                  contentDescription = null,
                  tint = if (tx.isCredit) ElectricGreen else DangerRed,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(tx.description, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 13.sp)
                Text(dateFormat.format(Date(tx.timestamp)), color = TextMuted, fontSize = 11.sp)
              }
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "${if (tx.isCredit) "+" else "-"}₹${tx.amount}",
                fontWeight = FontWeight.Bold,
                color = if (tx.isCredit) ElectricGreen else DangerRed,
                fontSize = 15.sp
              )
              Text(
                text = tx.status,
                color = when (tx.status) {
                  "SUCCESS" -> ElectricGreen
                  "PENDING" -> GoldYellow
                  else -> DangerRed
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}
