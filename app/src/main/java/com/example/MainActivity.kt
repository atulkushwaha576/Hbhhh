package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.repository.FirebaseService
import com.example.ui.audio.AppSoundManager
import com.example.ui.audio.HindiVoiceGuidance
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.SignUpScreen
import com.example.ui.home.*
import com.example.ui.splash.NotBattleSplashScreen
import com.example.ui.theme.DarkBg
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.tournament.CategoryMatchListScreen

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)

    // Single Authoritative Initialization
    FirebaseService.initialize(this)
    AppSoundManager.init(this)
    HindiVoiceGuidance.init(this)

    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = DarkBg
        ) {
          NotBattleAppNavigation()
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    AppSoundManager.resumeBackgroundMusic()
  }

  override fun onPause() {
    super.onPause()
    AppSoundManager.pauseBackgroundMusic()
  }

  override fun onDestroy() {
    super.onDestroy()
    AppSoundManager.release()
    HindiVoiceGuidance.shutdown()
  }
}

@Composable
fun NotBattleAppNavigation() {
  val navController = rememberNavController()
  val currentUserProfile by FirebaseService.currentUserProfile.collectAsState()

  NavHost(
    navController = navController,
    startDestination = "splash"
  ) {
    // 1. Splash Screen
    composable("splash") {
      NotBattleSplashScreen(
        onSplashFinished = {
          if (FirebaseService.isUserAuthenticated()) {
            navController.navigate("home") {
              popUpTo("splash") { inclusive = true }
            }
          } else {
            navController.navigate("login") {
              popUpTo("splash") { inclusive = true }
            }
          }
        }
      )
    }

    // 2. User Login Screen (Strictly Normal User Auth)
    composable("login") {
      LoginScreen(
        onLoginSuccess = { _ ->
          navController.navigate("home") {
            popUpTo("login") { inclusive = true }
          }
        },
        onNavigateToSignUp = {
          navController.navigate("signup")
        }
      )
    }

    // 3. User Sign Up Screen (Strictly Normal User Auth)
    composable("signup") {
      SignUpScreen(
        onSignUpSuccess = { _ ->
          navController.navigate("home") {
            popUpTo("signup") { inclusive = true }
          }
        },
        onNavigateToLogin = {
          navController.popBackStack()
        },
        onOpenTerms = { navController.navigate("terms") },
        onOpenPrivacy = { navController.navigate("privacy") }
      )
    }

    // 4. Normal User Home Screen
    composable("home") {
      HomeScreen(
        userProfile = currentUserProfile,
        onNavigateToCategory = { category ->
          navController.navigate("category/$category")
        },
        onNavigateToWallet = {
          navController.navigate("wallet")
        },
        onNavigateToProfile = {
          navController.navigate("profile")
        }
      )
    }

    // 5. Category Tournament Matches
    composable(
      route = "category/{categoryId}",
      arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
    ) { backStackEntry ->
      val categoryId = backStackEntry.arguments?.getString("categoryId") ?: "ALL"
      CategoryMatchListScreen(
        category = categoryId,
        userProfile = currentUserProfile,
        onBack = { navController.popBackStack() },
        onNavigateToWallet = { navController.navigate("wallet") }
      )
    }

    // 6. User Wallet & UPI Payments
    composable("wallet") {
      WalletScreen(
        userProfile = currentUserProfile,
        onBack = { navController.popBackStack() }
      )
    }

    // 7. User Profile & Audio Settings
    composable("profile") {
      ProfileScreen(
        userProfile = currentUserProfile,
        onBack = { navController.popBackStack() },
        onLogout = {
          navController.navigate("login") {
            popUpTo(0) { inclusive = true }
          }
        },
        onOpenTerms = { navController.navigate("terms") },
        onOpenPrivacy = { navController.navigate("privacy") },
        onOpenAbout = { navController.navigate("about") },
        onOpenFaq = { navController.navigate("faq") }
      )
    }

    // 8. Legal & Information Pages
    composable("terms") {
      TermsConditionsScreen(onBack = { navController.popBackStack() })
    }

    composable("privacy") {
      PrivacyPolicyScreen(onBack = { navController.popBackStack() })
    }

    composable("about") {
      AboutUsScreen(onBack = { navController.popBackStack() })
    }

    composable("faq") {
      FaqRulesScreen(onBack = { navController.popBackStack() })
    }
  }
}
