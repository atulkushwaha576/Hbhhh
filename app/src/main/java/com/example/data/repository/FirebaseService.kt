package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.*
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

object FirebaseService {
  private const val TAG = "NOT_BATTLE_PROD_FIREBASE"
  private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private var isInitialized = false
  private var authStateListener: FirebaseAuth.AuthStateListener? = null

  // Firebase Instances
  val auth: FirebaseAuth?
    get() = try {
      FirebaseAuth.getInstance()
    } catch (e: Exception) {
      Log.e(TAG, "Failed to get FirebaseAuth instance: ${e.message}", e)
      null
    }

  val realtimeDatabase: FirebaseDatabase?
    get() = try {
      FirebaseDatabase.getInstance().apply {
        try {
          setPersistenceEnabled(true)
        } catch (_: Exception) {}
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to get FirebaseDatabase instance: ${e.message}", e)
      null
    }

  val firestore: FirebaseFirestore?
    get() = try {
      FirebaseFirestore.getInstance().apply {
        firestoreSettings = FirebaseFirestoreSettings.Builder()
          .setPersistenceEnabled(true)
          .build()
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to get FirebaseFirestore instance: ${e.message}", e)
      null
    }

  val storage: FirebaseStorage?
    get() = try {
      FirebaseStorage.getInstance()
    } catch (e: Exception) {
      Log.e(TAG, "Failed to get FirebaseStorage instance: ${e.message}", e)
      null
    }

  // Reactive State Flows
  private val _currentUserProfile = MutableStateFlow<UserProfile?>(null)
  val currentUserProfile: StateFlow<UserProfile?> = _currentUserProfile.asStateFlow()

  private val _matchesList = MutableStateFlow<List<TournamentMatch>>(emptyList())
  val matchesList: StateFlow<List<TournamentMatch>> = _matchesList.asStateFlow()

  private val _userTransactions = MutableStateFlow<List<UserTransaction>>(emptyList())
  val userTransactions: StateFlow<List<UserTransaction>> = _userTransactions.asStateFlow()

  private val _userPaymentRequests = MutableStateFlow<List<PaymentRequest>>(emptyList())
  val userPaymentRequests: StateFlow<List<PaymentRequest>> = _userPaymentRequests.asStateFlow()

  private val _userWithdrawRequests = MutableStateFlow<List<WithdrawRequest>>(emptyList())
  val userWithdrawRequests: StateFlow<List<WithdrawRequest>> = _userWithdrawRequests.asStateFlow()

  private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
  val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

  private val _remoteAudioConfig = MutableStateFlow(RemoteAudioConfig())
  val remoteAudioConfig: StateFlow<RemoteAudioConfig> = _remoteAudioConfig.asStateFlow()

  // Listener Registrations
  private var userProfileListener: ListenerRegistration? = null
  private var matchesListener: ListenerRegistration? = null
  private var transactionsListener: ListenerRegistration? = null
  private var paymentRequestsListener: ListenerRegistration? = null
  private var withdrawRequestsListener: ListenerRegistration? = null
  private var notificationsListener: ListenerRegistration? = null
  private var audioConfigListener: ListenerRegistration? = null

  /**
   * Generates a permanent, unique uppercase alphanumeric user ID in format NBXXXXXXXX
   * (e.g. NB7K42P9Q) with unambiguous character set.
   */
  fun generateUniqueUserId(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val sb = StringBuilder()
    for (i in 0 until 8) {
      sb.append(chars[Random.nextInt(chars.length)])
    }
    return "NB$sb"
  }

  fun initialize(context: Context? = null) {
    if (context != null) {
      try {
        if (FirebaseApp.getApps(context).isEmpty()) {
          FirebaseApp.initializeApp(context)
          Log.i(TAG, "FirebaseApp initialized with project: ${FirebaseApp.getInstance().options.projectId}")
        }
        SessionManager.init(context)
      } catch (e: Exception) {
        Log.e(TAG, "Error initializing FirebaseApp: ${e.message}", e)
      }
    }

    // Restore cached session if present
    val savedSession = SessionManager.getSavedSession()
    if (savedSession != null && _currentUserProfile.value == null) {
      _currentUserProfile.value = savedSession
    }

    if (isInitialized) return
    isInitialized = true

    // Log diagnostic Firebase project ID
    try {
      val projId = FirebaseApp.getInstance().options.projectId
      Log.i(TAG, " Authoritative Production Firebase Project ID: $projId")
    } catch (e: Exception) {
      Log.w(TAG, "Could not fetch projectId: ${e.message}")
    }

    // Register FirebaseAuth AuthStateListener for persistent reactive state
    try {
      val firebaseAuth = auth
      if (firebaseAuth != null && authStateListener == null) {
        authStateListener = FirebaseAuth.AuthStateListener { fAuth ->
          val firebaseUser = fAuth.currentUser
          if (firebaseUser != null) {
            val uid = firebaseUser.uid
            val userEmail = firebaseUser.email ?: ""
            Log.d(TAG, "AuthState changed: User is logged in with UID=$uid, Email=$userEmail")
            repositoryScope.launch {
              try {
                val profile = fetchUserProfileFromFirestore(uid, userEmail)
                if (profile.isSuspended) {
                  Log.w(TAG, "User $uid is suspended. Signing out.")
                  fAuth.signOut()
                  _currentUserProfile.value = null
                  SessionManager.clearSession()
                  detachUserListeners()
                } else {
                  _currentUserProfile.value = profile
                  SessionManager.saveSession(profile)
                  attachUserListeners(uid)
                }
              } catch (e: Exception) {
                Log.w(TAG, "Failed to load profile on auth state change: ${e.message}")
              }
            }
          } else {
            Log.d(TAG, "AuthState changed: User logged out")
            _currentUserProfile.value = null
            SessionManager.clearSession()
            detachUserListeners()
          }
        }
        firebaseAuth.addAuthStateListener(authStateListener!!)
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error adding AuthStateListener: ${e.message}")
    }

    repositoryScope.launch {
      try {
        listenToMatches()
        listenToAudioConfig()

        val currentAuthUid = auth?.currentUser?.uid ?: savedSession?.uid
        if (currentAuthUid != null) {
          attachUserListeners(currentAuthUid)
        }
      } catch (e: Exception) {
        Log.w(TAG, "Initialization background listeners error: ${e.message}")
      }
    }
  }

  fun isUserAuthenticated(): Boolean {
    val user = auth?.currentUser
    val profile = _currentUserProfile.value
    if (user != null && profile != null) {
      return !profile.isSuspended
    }
    if (user != null && SessionManager.isUserLoggedIn()) {
      val saved = SessionManager.getSavedSession()
      if (saved != null && saved.uid == user.uid && !saved.isSuspended) {
        return true
      }
    }
    return false
  }

  // ==========================================
  // AUTHENTICATION: LOGIN & SIGNUP
  // ==========================================

  /**
   * Logs in an existing Firebase Authentication user using email and password.
   * Authenticates against authoritative Firebase, preserves existing UID, loads Firestore profile.
   */
  suspend fun loginWithEmail(emailInput: String, passwordInput: String): Result<UserProfile> {
    val firebaseAuth = auth ?: return Result.failure(Exception("Firebase Authentication is not available."))
    val fs = firestore ?: return Result.failure(Exception("Firestore database is not available."))

    val cleanEmail = emailInput.trim()
    val cleanPassword = passwordInput.trim()

    if (cleanEmail.isBlank()) return Result.failure(Exception("Please enter your email address."))
    if (cleanPassword.isBlank()) return Result.failure(Exception("Please enter your password."))

    return try {
      Log.d(TAG, "Attempting login for email: $cleanEmail")
      val authResult = firebaseAuth.signInWithEmailAndPassword(cleanEmail, cleanPassword).await()
      val firebaseUser = authResult.user ?: return Result.failure(Exception("Login succeeded but user profile was null."))

      val uid = firebaseUser.uid
      Log.i(TAG, " Firebase Login Successful! UID: $uid, Email: ${firebaseUser.email}")

      // Fetch or initialize existing profile from Firestore
      val profile = fetchUserProfileFromFirestore(uid, firebaseUser.email ?: cleanEmail)

      if (profile.isSuspended) {
        Log.w(TAG, "Account $uid is suspended.")
        firebaseAuth.signOut()
        _currentUserProfile.value = null
        SessionManager.clearSession()
        detachUserListeners()
        return Result.failure(Exception("Your account has been suspended. Please contact support."))
      }

      val updatedProfile = profile.copy(lastLoginAt = System.currentTimeMillis())
      fs.collection("users").document(uid).set(updatedProfile, SetOptions.merge())

      _currentUserProfile.value = updatedProfile
      SessionManager.saveSession(updatedProfile)

      attachUserListeners(uid)
      Result.success(updatedProfile)
    } catch (e: FirebaseAuthInvalidUserException) {
      Log.w(TAG, "Login failed: User not found", e)
      Result.failure(Exception("Account not found. Please check your email or create an account."))
    } catch (e: FirebaseAuthInvalidCredentialsException) {
      Log.w(TAG, "Login failed: Invalid credentials", e)
      val msg = e.message.orEmpty().lowercase()
      if (msg.contains("password") || msg.contains("wrong") || e.errorCode == "ERROR_WRONG_PASSWORD") {
        Result.failure(Exception("Incorrect password. Please try again."))
      } else if (msg.contains("badly formatted") || msg.contains("invalid email") || e.errorCode == "ERROR_INVALID_EMAIL") {
        Result.failure(Exception("Please enter a valid email address."))
      } else {
        Result.failure(Exception("Email or password is incorrect."))
      }
    } catch (e: Exception) {
      Log.e(TAG, "Login exception: ${e.message}", e)
      val msg = e.message.orEmpty().lowercase()
      when {
        msg.contains("no user record") || msg.contains("user-not-found") || msg.contains("user not found") -> {
          Result.failure(Exception("Account not found. Please check your email or create an account."))
        }
        msg.contains("wrong password") || msg.contains("wrong-password") -> {
          Result.failure(Exception("Incorrect password. Please try again."))
        }
        msg.contains("invalid-credential") || msg.contains("invalid credential") -> {
          Result.failure(Exception("Email or password is incorrect."))
        }
        msg.contains("invalid email") || msg.contains("invalid-email") -> {
          Result.failure(Exception("Please enter a valid email address."))
        }
        msg.contains("network") || msg.contains("network-request-failed") || msg.contains("connection") -> {
          Result.failure(Exception("Network error. Please check your internet connection."))
        }
        msg.contains("permission") || msg.contains("permission-denied") -> {
          Result.failure(Exception("You don't have permission to access this data."))
        }
        msg.contains("suspended") -> {
          Result.failure(Exception("Your account has been suspended. Please contact support."))
        }
        else -> {
          Result.failure(Exception(e.message ?: "Authentication failed. Please check your credentials."))
        }
      }
    }
  }

  /**
   * Registers a new user with Firebase Authentication and creates a single profile in Firestore.
   */
  suspend fun signUpWithEmail(
    fullName: String,
    mobile: String,
    email: String,
    password: String,
    referralCode: String = ""
  ): Result<UserProfile> {
    val firebaseAuth = auth ?: return Result.failure(Exception("Firebase Authentication is not available."))
    val fs = firestore ?: return Result.failure(Exception("Firestore database is not available."))

    val cleanName = fullName.trim()
    val cleanMobile = mobile.trim()
    val cleanEmail = email.trim()
    val cleanPassword = password.trim()

    if (cleanName.isBlank()) return Result.failure(Exception("Please enter your full name."))
    if (cleanMobile.length < 10) return Result.failure(Exception("Please enter a valid 10-digit mobile number."))
    if (cleanEmail.isBlank()) return Result.failure(Exception("Please enter your email address."))
    if (cleanPassword.length < 6) return Result.failure(Exception("Password must be at least 6 characters."))

    return try {
      Log.d(TAG, "Registering user: $cleanEmail")
      val authResult = firebaseAuth.createUserWithEmailAndPassword(cleanEmail, cleanPassword).await()
      val firebaseUser = authResult.user ?: return Result.failure(Exception("Account creation returned empty user."))

      val uid = firebaseUser.uid
      val uniqueUserId = generateUniqueUserId()
      Log.i(TAG, " Firebase SignUp Successful! UID: $uid, UserID: $uniqueUserId")

      val newProfile = UserProfile(
        uid = uid,
        userId = uniqueUserId,
        fullName = cleanName,
        name = cleanName,
        email = cleanEmail,
        mobile = cleanMobile,
        phone = cleanMobile,
        username = cleanName.replace(" ", "_").lowercase(),
        balance = 0,
        coins = 0,
        bonusCoins = 0,
        winningCoins = 0,
        depositCoins = 0,
        isSuspended = false,
        role = "USER",
        createdAt = System.currentTimeMillis(),
        lastLoginAt = System.currentTimeMillis(),
        referralCode = referralCode.trim().uppercase()
      )

      fs.collection("users").document(uid).set(newProfile).await()
      _currentUserProfile.value = newProfile
      SessionManager.saveSession(newProfile)

      attachUserListeners(uid)
      Result.success(newProfile)
    } catch (e: FirebaseAuthUserCollisionException) {
      Log.w(TAG, "Sign up failed: Email collision", e)
      Result.failure(Exception("An account with this email already exists."))
    } catch (e: FirebaseAuthWeakPasswordException) {
      Log.w(TAG, "Sign up failed: Weak password", e)
      Result.failure(Exception("Password is too weak."))
    } catch (e: FirebaseAuthInvalidCredentialsException) {
      Log.w(TAG, "Sign up failed: Invalid credentials", e)
      Result.failure(Exception("Please enter a valid email address."))
    } catch (e: Exception) {
      Log.e(TAG, "Sign up error: ${e.message}", e)
      val msg = e.message.orEmpty().lowercase()
      when {
        msg.contains("already in use") || msg.contains("email-already-in-use") -> {
          Result.failure(Exception("An account with this email already exists."))
        }
        msg.contains("weak password") || msg.contains("weak-password") -> {
          Result.failure(Exception("Password is too weak."))
        }
        msg.contains("invalid email") || msg.contains("invalid-email") -> {
          Result.failure(Exception("Please enter a valid email address."))
        }
        msg.contains("network") || msg.contains("network-request-failed") || msg.contains("connection") -> {
          Result.failure(Exception("Network error. Please check your internet connection."))
        }
        msg.contains("permission") || msg.contains("permission-denied") -> {
          Result.failure(Exception("You don't have permission to access this data."))
        }
        else -> {
          Result.failure(Exception(e.message ?: "Account registration failed. Please try again."))
        }
      }
    }
  }

  suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
    val firebaseAuth = auth ?: return Result.failure(Exception("Firebase Authentication not available."))
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank()) return Result.failure(Exception("Please enter your email address."))

    return try {
      firebaseAuth.sendPasswordResetEmail(cleanEmail).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Password reset failed: ${e.message}", e)
      Result.failure(Exception(e.message ?: "Failed to send password reset email."))
    }
  }

  fun logout() {
    try {
      auth?.signOut()
    } catch (e: Exception) {
      Log.w(TAG, "Logout error: ${e.message}")
    }
    _currentUserProfile.value = null
    SessionManager.clearSession()
    detachUserListeners()
  }

  // ==========================================
  // PROFILE & FIRESTORE LISTENERS
  // ==========================================

  private suspend fun fetchUserProfileFromFirestore(uid: String, fallbackEmail: String): UserProfile {
    val fs = firestore ?: return UserProfile(uid = uid, email = fallbackEmail)

    val doc = fs.collection("users").document(uid).get().await()
    return if (doc.exists()) {
      doc.toObject(UserProfile::class.java)?.apply {
        this.uid = uid
        if (this.userId.isBlank()) {
          this.userId = generateUniqueUserId()
          fs.collection("users").document(uid).update("userId", this.userId)
        }
      } ?: UserProfile(uid = uid, userId = generateUniqueUserId(), email = fallbackEmail)
    } else {
      val newProf = UserProfile(
        uid = uid,
        userId = generateUniqueUserId(),
        email = fallbackEmail,
        fullName = fallbackEmail.substringBefore("@").replace(".", " ").capitalize(Locale.ROOT),
        balance = 0,
        coins = 0,
        createdAt = System.currentTimeMillis()
      )
      fs.collection("users").document(uid).set(newProf).await()
      newProf
    }
  }

  private fun attachUserListeners(uid: String) {
    attachUserProfileListener(uid)
    attachUserTransactionsListener(uid)
    attachUserPaymentRequestsListener(uid)
    attachUserWithdrawRequestsListener(uid)
    attachUserNotificationsListener(uid)
  }

  private fun detachUserListeners() {
    userProfileListener?.remove()
    transactionsListener?.remove()
    paymentRequestsListener?.remove()
    withdrawRequestsListener?.remove()
    notificationsListener?.remove()

    userProfileListener = null
    transactionsListener = null
    paymentRequestsListener = null
    withdrawRequestsListener = null
    notificationsListener = null
  }

  private fun attachUserProfileListener(uid: String) {
    userProfileListener?.remove()
    val fs = firestore ?: return

    userProfileListener = fs.collection("users").document(uid)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "UserProfile listen failed: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null && snapshot.exists()) {
          val prof = snapshot.toObject(UserProfile::class.java)
          if (prof != null) {
            prof.uid = uid
            if (prof.isSuspended) {
              logout()
            } else {
              _currentUserProfile.value = prof
              SessionManager.saveSession(prof)
            }
          }
        }
      }
  }

  private fun attachUserTransactionsListener(uid: String) {
    transactionsListener?.remove()
    val fs = firestore ?: return

    transactionsListener = fs.collection("users").document(uid).collection("transactions")
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(50)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "Transactions listen error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null) {
          val list = snapshot.documents.mapNotNull { it.toObject(UserTransaction::class.java)?.apply { id = it.id } }
          _userTransactions.value = list
        }
      }
  }

  private fun attachUserPaymentRequestsListener(uid: String) {
    paymentRequestsListener?.remove()
    val fs = firestore ?: return

    paymentRequestsListener = fs.collection("payment_requests")
      .whereEqualTo("uid", uid)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(30)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "Payment requests listen error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null) {
          val list = snapshot.documents.mapNotNull { it.toObject(PaymentRequest::class.java)?.apply { id = it.id } }
          _userPaymentRequests.value = list
        }
      }
  }

  private fun attachUserWithdrawRequestsListener(uid: String) {
    withdrawRequestsListener?.remove()
    val fs = firestore ?: return

    withdrawRequestsListener = fs.collection("withdraw_requests")
      .whereEqualTo("uid", uid)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(30)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "Withdraw requests listen error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null) {
          val list = snapshot.documents.mapNotNull { it.toObject(WithdrawRequest::class.java)?.apply { id = it.id } }
          _userWithdrawRequests.value = list
        }
      }
  }

  private fun attachUserNotificationsListener(uid: String) {
    notificationsListener?.remove()
    val fs = firestore ?: return

    notificationsListener = fs.collection("users").document(uid).collection("notifications")
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(30)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "Notifications listen error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null) {
          val list = snapshot.documents.mapNotNull { it.toObject(AppNotification::class.java)?.apply { id = it.id } }
          _notifications.value = list
        }
      }
  }

  private fun listenToMatches() {
    matchesListener?.remove()
    val fs = firestore ?: return

    matchesListener = fs.collection("tournaments")
      .orderBy("startTimeMillis", Query.Direction.ASCENDING)
      .limit(100)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "Tournaments listen error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null) {
          val list = snapshot.documents.mapNotNull { it.toObject(TournamentMatch::class.java)?.apply { id = it.id } }
          _matchesList.value = if (list.isNotEmpty()) list else getDefaultMatches()
        }
      }
  }

  private fun listenToAudioConfig() {
    audioConfigListener?.remove()
    val fs = firestore ?: return

    audioConfigListener = fs.collection("app_config").document("audio_settings")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          Log.w(TAG, "AudioConfig listen error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshot != null && snapshot.exists()) {
          val cfg = snapshot.toObject(RemoteAudioConfig::class.java)
          if (cfg != null) {
            _remoteAudioConfig.value = cfg
          }
        }
      }
  }

  // ==========================================
  // MATCH & TOURNAMENT ACTIONS
  // ==========================================

  suspend fun joinMatch(matchId: String, igName: String): Result<Unit> {
    val current = _currentUserProfile.value ?: return Result.failure(Exception("Please login to join match."))
    val fs = firestore ?: return Result.failure(Exception("Database not available."))
    val match = _matchesList.value.find { it.id == matchId } ?: return Result.failure(Exception("Match not found."))

    if (match.isFull) return Result.failure(Exception("This match is already full."))
    if (match.joinedPlayers.contains(current.uid)) return Result.failure(Exception("You have already joined this match."))
    if (current.totalCoins < match.entryFee) return Result.failure(Exception("Insufficient balance. Please add ₹${match.entryFee - current.totalCoins} to join."))

    return try {
      val newBalance = current.totalCoins - match.entryFee
      val matchDocRef = fs.collection("tournaments").document(matchId)
      val userDocRef = fs.collection("users").document(current.uid)

      fs.runTransaction { tx ->
        val userSnap = tx.get(userDocRef)
        val userCoins = (userSnap.getLong("coins") ?: userSnap.getLong("balance") ?: 0L).toInt()
        if (userCoins < match.entryFee) {
          throw Exception("Insufficient balance to join match.")
        }
        tx.update(userDocRef, mapOf("coins" to (userCoins - match.entryFee), "balance" to (userCoins - match.entryFee)))
      }.await()

      // Record transaction
      val txItem = UserTransaction(
        id = UUID.randomUUID().toString(),
        uid = current.uid,
        amount = match.entryFee,
        isCredit = false,
        type = "MATCH_FEE",
        description = "Joined ${match.title} (${match.gameCategory}) - IGN: $igName",
        timestamp = System.currentTimeMillis(),
        status = "SUCCESS",
        referenceId = matchId
      )
      fs.collection("users").document(current.uid).collection("transactions").document(txItem.id).set(txItem).await()

      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Join match error: ${e.message}", e)
      Result.failure(Exception(e.message ?: "Failed to join match."))
    }
  }

  // ==========================================
  // PAYMENT & WALLET ACTIONS
  // ==========================================

  suspend fun submitPaymentRequest(
    amount: Int,
    utrNumber: String,
    proofUrl: String = ""
  ): Result<PaymentRequest> {
    val current = _currentUserProfile.value ?: return Result.failure(Exception("Please login first."))
    val fs = firestore ?: return Result.failure(Exception("Database not available."))

    val cleanUtr = utrNumber.trim()
    if (cleanUtr.length < 10) return Result.failure(Exception("Please enter a valid 12-digit UTR / Reference Number."))
    if (amount <= 0) return Result.failure(Exception("Please enter a valid amount."))

    return try {
      val reqId = "DEP_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
      val req = PaymentRequest(
        id = reqId,
        uid = current.uid,
        userId = current.userId,
        userEmail = current.email,
        userName = current.displayName,
        userPhone = current.effectiveMobile,
        amount = amount,
        utrNumber = cleanUtr,
        paymentProofUrl = proofUrl,
        status = "PENDING",
        timestamp = System.currentTimeMillis()
      )

      fs.collection("payment_requests").document(reqId).set(req).await()

      // Also record pending user transaction
      val txItem = UserTransaction(
        id = reqId,
        uid = current.uid,
        amount = amount,
        isCredit = true,
        type = "DEPOSIT",
        description = "UPI Deposit Request - UTR: $cleanUtr",
        utrNumber = cleanUtr,
        timestamp = System.currentTimeMillis(),
        status = "PENDING",
        referenceId = reqId
      )
      fs.collection("users").document(current.uid).collection("transactions").document(reqId).set(txItem).await()

      Result.success(req)
    } catch (e: Exception) {
      Log.e(TAG, "Submit payment request error: ${e.message}", e)
      Result.failure(Exception(e.message ?: "Failed to submit payment request."))
    }
  }

  suspend fun submitWithdrawalRequest(
    amount: Int,
    upiId: String,
    accountHolderName: String
  ): Result<WithdrawRequest> {
    val current = _currentUserProfile.value ?: return Result.failure(Exception("Please login first."))
    val fs = firestore ?: return Result.failure(Exception("Database not available."))

    val cleanUpi = upiId.trim()
    if (cleanUpi.isBlank() || !cleanUpi.contains("@")) return Result.failure(Exception("Please enter a valid UPI ID (e.g. name@upi)."))
    if (amount < 50) return Result.failure(Exception("Minimum withdrawal amount is ₹50."))
    if (current.totalCoins < amount) return Result.failure(Exception("Insufficient balance for withdrawal."))

    return try {
      val reqId = "WTH_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
      val req = WithdrawRequest(
        id = reqId,
        uid = current.uid,
        userId = current.userId,
        userEmail = current.email,
        userName = accountHolderName.ifBlank { current.displayName },
        amount = amount,
        upiId = cleanUpi,
        accountHolderName = accountHolderName,
        status = "PENDING",
        timestamp = System.currentTimeMillis()
      )

      // Deduct balance atomically
      val userDocRef = fs.collection("users").document(current.uid)
      fs.runTransaction { tx ->
        val userSnap = tx.get(userDocRef)
        val userCoins = (userSnap.getLong("coins") ?: userSnap.getLong("balance") ?: 0L).toInt()
        if (userCoins < amount) throw Exception("Insufficient balance for withdrawal.")
        tx.update(userDocRef, mapOf("coins" to (userCoins - amount), "balance" to (userCoins - amount)))
      }.await()

      fs.collection("withdraw_requests").document(reqId).set(req).await()

      val txItem = UserTransaction(
        id = reqId,
        uid = current.uid,
        amount = amount,
        isCredit = false,
        type = "WITHDRAWAL",
        description = "Withdrawal Request to $cleanUpi",
        timestamp = System.currentTimeMillis(),
        status = "PENDING",
        referenceId = reqId
      )
      fs.collection("users").document(current.uid).collection("transactions").document(reqId).set(txItem).await()

      Result.success(req)
    } catch (e: Exception) {
      Log.e(TAG, "Withdrawal error: ${e.message}", e)
      Result.failure(Exception(e.message ?: "Failed to submit withdrawal request."))
    }
  }

  suspend fun claimDailyBonus(): Result<Int> {
    val current = _currentUserProfile.value ?: return Result.failure(Exception("Please login first."))
    val fs = firestore ?: return Result.failure(Exception("Database not available."))

    val todayDate = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    if (current.lastStreakDate == todayDate) {
      return Result.failure(Exception("Daily bonus already claimed for today. Come back tomorrow!"))
    }

    val bonusAmount = 10
    val newStreak = current.streakCount + 1

    return try {
      val userDocRef = fs.collection("users").document(current.uid)
      fs.runTransaction { tx ->
        val userSnap = tx.get(userDocRef)
        val userCoins = (userSnap.getLong("coins") ?: userSnap.getLong("balance") ?: 0L).toInt()
        tx.update(
          userDocRef,
          mapOf(
            "coins" to (userCoins + bonusAmount),
            "balance" to (userCoins + bonusAmount),
            "bonusCoins" to (current.bonusCoins + bonusAmount),
            "lastBonusClaimTime" to System.currentTimeMillis(),
            "streakCount" to newStreak,
            "lastStreakDate" to todayDate
          )
        )
      }.await()

      val txItem = UserTransaction(
        id = UUID.randomUUID().toString(),
        uid = current.uid,
        amount = bonusAmount,
        isCredit = true,
        type = "DAILY_BONUS",
        description = "Daily Login Streak Bonus (Day $newStreak)",
        timestamp = System.currentTimeMillis(),
        status = "SUCCESS"
      )
      fs.collection("users").document(current.uid).collection("transactions").document(txItem.id).set(txItem).await()

      Result.success(bonusAmount)
    } catch (e: Exception) {
      Log.e(TAG, "Daily bonus error: ${e.message}", e)
      Result.failure(Exception(e.message ?: "Failed to claim daily bonus."))
    }
  }

  private fun getDefaultMatches(): List<TournamentMatch> {
    val now = System.currentTimeMillis()
    return listOf(
      TournamentMatch(
        id = "MATCH_BGMI_01",
        title = "BGMI Daily Grand Showdown #101",
        gameCategory = "BGMI",
        matchType = "SQUAD",
        map = "Erangel",
        entryFee = 30,
        prizePool = 1200,
        perKill = 15,
        startTimeMillis = now + 1800000L,
        totalSlots = 100,
        status = "UPCOMING",
        version = "TPP"
      ),
      TournamentMatch(
        id = "MATCH_BGMI_02",
        title = "BGMI Solo Rush Survival #102",
        gameCategory = "BGMI",
        matchType = "SOLO",
        map = "Miramar",
        entryFee = 20,
        prizePool = 800,
        perKill = 10,
        startTimeMillis = now + 5400000L,
        totalSlots = 100,
        status = "UPCOMING",
        version = "TPP"
      ),
      TournamentMatch(
        id = "MATCH_FF_01",
        title = "Free Fire Clash Squad Mega #201",
        gameCategory = "FREE_FIRE",
        matchType = "SQUAD",
        map = "Bermuda",
        entryFee = 25,
        prizePool = 1000,
        perKill = 12,
        startTimeMillis = now + 3600000L,
        totalSlots = 48,
        status = "UPCOMING",
        version = "TPP"
      ),
      TournamentMatch(
        id = "MATCH_COD_01",
        title = "COD Mobile Battle Royale Pro #301",
        gameCategory = "COD",
        matchType = "SQUAD",
        map = "Isolated",
        entryFee = 50,
        prizePool = 2000,
        perKill = 25,
        startTimeMillis = now + 7200000L,
        totalSlots = 100,
        status = "UPCOMING",
        version = "TPP"
      ),
      TournamentMatch(
        id = "MATCH_TDM_01",
        title = "BGMI Warehouse 4v4 TDM Masters #401",
        gameCategory = "TDM",
        matchType = "SQUAD",
        map = "Warehouse",
        entryFee = 40,
        prizePool = 1500,
        perKill = 20,
        startTimeMillis = now + 9000000L,
        totalSlots = 8,
        status = "UPCOMING",
        version = "TPP"
      )
    )
  }
}
