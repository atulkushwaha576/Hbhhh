package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.UserProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object SessionManager {
  private const val PREFS_NAME = "not_battle_user_prefs"
  private const val KEY_USER_PROFILE = "key_user_profile"
  private const val KEY_IS_LOGGED_IN = "key_is_logged_in"
  private const val KEY_SFX_MUTED = "key_sfx_muted"
  private const val KEY_BGM_MUTED = "key_bgm_muted"
  private const val KEY_SFX_VOLUME = "key_sfx_volume"
  private const val KEY_BGM_VOLUME = "key_bgm_volume"

  private var prefs: SharedPreferences? = null
  private val json = Json { ignoreUnknownKeys = true }

  fun init(context: Context) {
    if (prefs == null) {
      prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
  }

  fun saveSession(userProfile: UserProfile) {
    try {
      val jsonString = json.encodeToString(userProfile)
      prefs?.edit()
        ?.putString(KEY_USER_PROFILE, jsonString)
        ?.putBoolean(KEY_IS_LOGGED_IN, true)
        ?.apply()
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  fun getSavedSession(): UserProfile? {
    val jsonString = prefs?.getString(KEY_USER_PROFILE, null) ?: return null
    return try {
      json.decodeFromString<UserProfile>(jsonString)
    } catch (e: Exception) {
      null
    }
  }

  fun isUserLoggedIn(): Boolean {
    return prefs?.getBoolean(KEY_IS_LOGGED_IN, false) ?: false
  }

  fun clearSession() {
    prefs?.edit()
      ?.remove(KEY_USER_PROFILE)
      ?.putBoolean(KEY_IS_LOGGED_IN, false)
      ?.apply()
  }

  fun isSfxMuted(): Boolean = prefs?.getBoolean(KEY_SFX_MUTED, false) ?: false
  fun setSfxMuted(muted: Boolean) {
    prefs?.edit()?.putBoolean(KEY_SFX_MUTED, muted)?.apply()
  }

  fun isBgmMuted(): Boolean = prefs?.getBoolean(KEY_BGM_MUTED, false) ?: false
  fun setBgmMuted(muted: Boolean) {
    prefs?.edit()?.putBoolean(KEY_BGM_MUTED, muted)?.apply()
  }

  fun getSfxVolume(): Float = prefs?.getFloat(KEY_SFX_VOLUME, 0.75f) ?: 0.75f
  fun setSfxVolume(vol: Float) {
    prefs?.edit()?.putFloat(KEY_SFX_VOLUME, vol)?.apply()
  }

  fun getBgmVolume(): Float = prefs?.getFloat(KEY_BGM_VOLUME, 0.35f) ?: 0.35f
  fun setBgmVolume(vol: Float) {
    prefs?.edit()?.putFloat(KEY_BGM_VOLUME, vol)?.apply()
  }
}
