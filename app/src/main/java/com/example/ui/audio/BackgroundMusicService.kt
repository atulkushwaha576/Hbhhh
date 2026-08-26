package com.example.ui.audio

import android.app.Service
import android.content.Intent
import android.os.IBinder

class BackgroundMusicService : Service() {
  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    AppSoundManager.startBackgroundMusic(this)
    return START_STICKY
  }

  override fun onDestroy() {
    super.onDestroy()
    AppSoundManager.pauseBackgroundMusic()
  }
}
