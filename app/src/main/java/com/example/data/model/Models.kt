package com.example.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@IgnoreExtraProperties
@Serializable
data class UserProfile(
  var uid: String = "",
  var userId: String = "",
  var fullName: String = "",
  var name: String = "",
  var firstName: String = "",
  var lastName: String = "",
  var email: String = "",
  var mobile: String = "",
  var phone: String = "",
  var username: String = "",
  var balance: Int = 0,
  var coins: Int = 0,
  var bonusCoins: Int = 0,
  var winningCoins: Int = 0,
  var depositCoins: Int = 0,
  var totalDeposited: Int = 0,
  var totalWithdrawn: Int = 0,
  var matchesPlayed: Int = 0,
  var matchesWon: Int = 0,
  var kills: Int = 0,
  var isSuspended: Boolean = false,
  var suspensionReason: String = "",
  var role: String = "USER",
  var createdAt: Long = System.currentTimeMillis(),
  var lastLoginAt: Long = System.currentTimeMillis(),
  var lastBonusClaimTime: Long = 0L,
  var streakCount: Int = 0,
  var lastStreakDate: String = "",
  var referralCode: String = "",
  var avatarUrl: String = ""
) {
  val displayName: String
    get() = when {
      fullName.isNotBlank() -> fullName
      name.isNotBlank() -> name
      firstName.isNotBlank() -> "$firstName $lastName".trim()
      username.isNotBlank() -> username
      email.isNotBlank() -> email.substringBefore("@")
      else -> "Player"
    }

  val effectiveMobile: String
    get() = if (mobile.isNotBlank()) mobile else phone

  val totalCoins: Int
    get() = if (coins > 0) coins else balance
}

@IgnoreExtraProperties
@Serializable
data class TournamentMatch(
  var id: String = "",
  var title: String = "",
  var gameCategory: String = "BGMI", // BGMI, FREE_FIRE, COD, TDM
  var matchType: String = "SQUAD", // SOLO, DUO, SQUAD
  var map: String = "Erangel",
  var entryFee: Int = 50,
  var prizePool: Int = 1000,
  var perKill: Int = 20,
  var startTimeMillis: Long = System.currentTimeMillis() + 3600000L,
  var totalSlots: Int = 100,
  var joinedPlayers: MutableList<String> = mutableListOf(),
  var status: String = "UPCOMING", // UPCOMING, LIVE, COMPLETED, CANCELLED
  var roomId: String = "",
  var roomPassword: String = "",
  var roomAnnounced: Boolean = false,
  var version: String = "TPP"
) {
  val filledSlots: Int get() = joinedPlayers.size
  val isFull: Boolean get() = filledSlots >= totalSlots
}

@IgnoreExtraProperties
@Serializable
data class PaymentRequest(
  var id: String = "",
  var uid: String = "",
  var userId: String = "",
  var userEmail: String = "",
  var userName: String = "",
  var userPhone: String = "",
  var amount: Int = 0,
  var utrNumber: String = "",
  var paymentProofUrl: String = "",
  var status: String = "PENDING", // PENDING, APPROVED, REJECTED
  var timestamp: Long = System.currentTimeMillis(),
  var reviewTimestamp: Long = 0L,
  var reviewedBy: String = "",
  var rejectionReason: String = "",
  var upiTransactionId: String = ""
)

@IgnoreExtraProperties
@Serializable
data class WithdrawRequest(
  var id: String = "",
  var uid: String = "",
  var userId: String = "",
  var userEmail: String = "",
  var userName: String = "",
  var amount: Int = 0,
  var upiId: String = "",
  var accountHolderName: String = "",
  var status: String = "PENDING", // PENDING, PROCESSED, REJECTED
  var timestamp: Long = System.currentTimeMillis(),
  var processedTimestamp: Long = 0L,
  var processedBy: String = "",
  var remarks: String = ""
)

@IgnoreExtraProperties
@Serializable
data class UserTransaction(
  var id: String = "",
  var uid: String = "",
  var amount: Int = 0,
  var isCredit: Boolean = true,
  var type: String = "DEPOSIT", // DEPOSIT, WITHDRAWAL, MATCH_FEE, MATCH_PRIZE, DAILY_BONUS, REFUND, STAFF_ADJUSTMENT
  var description: String = "",
  var utrNumber: String = "",
  var timestamp: Long = System.currentTimeMillis(),
  var status: String = "SUCCESS", // SUCCESS, PENDING, FAILED
  var referenceId: String = ""
)

@IgnoreExtraProperties
@Serializable
data class AppNotification(
  var id: String = "",
  var uid: String = "",
  var title: String = "",
  var message: String = "",
  var timestamp: Long = System.currentTimeMillis(),
  var isRead: Boolean = false,
  var type: String = "INFO" // INFO, MATCH, WALLET, SYSTEM
)

@IgnoreExtraProperties
@Serializable
data class RemoteAudioConfig(
  var bgmUrl: String = "",
  var isBgmEnabled: Boolean = true,
  var defaultVolume: Float = 0.35f,
  var defaultSfxVolume: Float = 0.75f,
  var trackTitle: String = "NOT BATTLE Esports Anthem",
  var lastUpdated: Long = System.currentTimeMillis()
)
