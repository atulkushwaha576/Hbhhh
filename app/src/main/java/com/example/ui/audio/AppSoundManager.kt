package com.example.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import com.example.data.repository.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

object AppSoundManager {
  private const val TAG = "NOT_BATTLE_SOUND"
  private const val SAMPLE_RATE = 44100
  private val audioScope = CoroutineScope(Dispatchers.Default)

  var masterSfxVolume: Float = 0.75f
  var masterBgmVolume: Float = 0.35f
  var isSfxEnabled: Boolean = true
  var isBgmEnabled: Boolean = true

  private var bgmPlayer: MediaPlayer? = null
  private var synthBgmJob: Job? = null
  private var synthBgmTrack: AudioTrack? = null
  private var currentBgmUrl: String? = null

  fun init(context: Context) {
    SessionManager.init(context)
    isSfxEnabled = !SessionManager.isSfxMuted()
    isBgmEnabled = !SessionManager.isBgmMuted()
    masterSfxVolume = SessionManager.getSfxVolume()
    masterBgmVolume = SessionManager.getBgmVolume()
    startBackgroundMusic(context)
  }

  fun setSfxMuted(muted: Boolean) {
    isSfxEnabled = !muted
    SessionManager.setSfxMuted(muted)
  }

  fun setBgmMuted(muted: Boolean) {
    isBgmEnabled = !muted
    SessionManager.setBgmMuted(muted)
    if (muted) {
      pauseBackgroundMusic()
    } else {
      resumeBackgroundMusic()
    }
  }

  fun updateSfxVolume(vol: Float) {
    masterSfxVolume = vol.coerceIn(0f, 1f)
    SessionManager.setSfxVolume(masterSfxVolume)
  }

  fun updateBgmVolume(vol: Float) {
    masterBgmVolume = vol.coerceIn(0f, 1f)
    SessionManager.setBgmVolume(masterBgmVolume)
    bgmPlayer?.setVolume(masterBgmVolume, masterBgmVolume)
    synthBgmTrack?.setVolume(masterBgmVolume)
  }

  // ==========================================
  // SFX SYNTHESIZERS (Audible, Professional Esports Style)
  // ==========================================

  fun playClickSound() {
    if (!isSfxEnabled || masterSfxVolume <= 0f) return
    audioScope.launch {
      playToneSeries(
        listOf(
          Tone(780f, 0.035f, 0.65f * masterSfxVolume),
          Tone(1100f, 0.045f, 0.85f * masterSfxVolume)
        )
      )
    }
  }

  fun playSuccessSound() {
    if (!isSfxEnabled || masterSfxVolume <= 0f) return
    audioScope.launch {
      playToneSeries(
        listOf(
          Tone(523.25f, 0.07f, 0.70f * masterSfxVolume), // C5
          Tone(659.25f, 0.07f, 0.75f * masterSfxVolume), // E5
          Tone(783.99f, 0.08f, 0.85f * masterSfxVolume), // G5
          Tone(1046.50f, 0.16f, 0.95f * masterSfxVolume) // C6
        )
      )
    }
  }

  fun playCoinSound() {
    if (!isSfxEnabled || masterSfxVolume <= 0f) return
    audioScope.launch {
      playToneSeries(
        listOf(
          Tone(987.77f, 0.06f, 0.80f * masterSfxVolume), // B5
          Tone(1318.51f, 0.15f, 0.95f * masterSfxVolume) // E6
        )
      )
    }
  }

  fun playErrorSound() {
    if (!isSfxEnabled || masterSfxVolume <= 0f) return
    audioScope.launch {
      playToneSeries(
        listOf(
          Tone(330f, 0.09f, 0.85f * masterSfxVolume),
          Tone(220f, 0.14f, 0.90f * masterSfxVolume)
        )
      )
    }
  }

  fun playTournamentJoinSound() {
    if (!isSfxEnabled || masterSfxVolume <= 0f) return
    audioScope.launch {
      playToneSeries(
        listOf(
          Tone(440f, 0.06f, 0.7f * masterSfxVolume),
          Tone(660f, 0.06f, 0.8f * masterSfxVolume),
          Tone(880f, 0.12f, 0.95f * masterSfxVolume)
        )
      )
    }
  }

  private data class Tone(val freq: Float, val durationSec: Float, val amplitude: Float)

  private fun playToneSeries(tones: List<Tone>) {
    try {
      var totalSamples = 0
      tones.forEach { totalSamples += (it.durationSec * SAMPLE_RATE).toInt() }
      val pcmData = ShortArray(totalSamples)

      var offset = 0
      for (tone in tones) {
        val numSamples = (tone.durationSec * SAMPLE_RATE).toInt()
        val amp = (Short.MAX_VALUE * tone.amplitude).toInt()
        for (i in 0 until numSamples) {
          val time = i.toDouble() / SAMPLE_RATE
          // Subtle envelope for smooth click-free sound
          val envelope = when {
            i < (numSamples * 0.1) -> i / (numSamples * 0.1)
            i > (numSamples * 0.7) -> (numSamples - i) / (numSamples * 0.3)
            else -> 1.0
          }
          val sample = (sin(2.0 * Math.PI * tone.freq * time) * amp * envelope).toInt()
          pcmData[offset + i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        offset += numSamples
      }

      val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

      val audioFormat = AudioFormat.Builder()
        .setSampleRate(SAMPLE_RATE)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .build()

      val audioTrack = AudioTrack(
        audioAttributes,
        audioFormat,
        pcmData.size * 2,
        AudioTrack.MODE_STATIC,
        AudioManager.AUDIO_SESSION_ID_GENERATE
      )

      audioTrack.write(pcmData, 0, pcmData.size)
      audioTrack.setVolume(1.0f)
      audioTrack.play()
    } catch (e: Exception) {
      Log.w(TAG, "playToneSeries error: ${e.message}")
    }
  }

  // ==========================================
  // BACKGROUND MUSIC (Dynamic Stream & Synthetic Esports Loop)
  // ==========================================

  fun startBackgroundMusic(context: Context? = null, remoteUrl: String? = null) {
    if (!isBgmEnabled) return

    if (!remoteUrl.isNullOrBlank() && remoteUrl != currentBgmUrl) {
      currentBgmUrl = remoteUrl
      playRemoteBgm(remoteUrl)
      return
    }

    if (bgmPlayer != null || synthBgmJob != null) return
    startSynthEsportsBgmLoop()
  }

  private fun playRemoteBgm(url: String) {
    try {
      stopSynthBgm()
      bgmPlayer?.release()
      bgmPlayer = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        setDataSource(url)
        isLooping = true
        setVolume(masterBgmVolume, masterBgmVolume)
        setOnPreparedListener { start() }
        setOnErrorListener { _, _, _ ->
          startSynthEsportsBgmLoop()
          true
        }
        prepareAsync()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed to stream remote BGM: ${e.message}, falling back to synth")
      startSynthEsportsBgmLoop()
    }
  }

  private fun startSynthEsportsBgmLoop() {
    stopSynthBgm()
    synthBgmJob = audioScope.launch {
      try {
        val audioAttributes = AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()

        val audioFormat = AudioFormat.Builder()
          .setSampleRate(SAMPLE_RATE)
          .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .build()

        val bufferSize = AudioTrack.getMinBufferSize(
          SAMPLE_RATE,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT
        )

        synthBgmTrack = AudioTrack(
          audioAttributes,
          audioFormat,
          bufferSize * 4,
          AudioTrack.MODE_STREAM,
          AudioManager.AUDIO_SESSION_ID_GENERATE
        )

        synthBgmTrack?.play()
        synthBgmTrack?.setVolume(masterBgmVolume)

        // Modern Esports Bassline & Pad Progression (A Minor / F / C / G)
        val chordNotes = listOf(
          listOf(110.0, 220.0, 329.63, 440.0), // Am
          listOf(87.31, 174.61, 261.63, 349.23), // F
          listOf(130.81, 261.63, 329.63, 523.25), // C
          listOf(98.00, 196.00, 293.66, 392.00) // G
        )

        val beatDuration = 0.45 // 133 BPM esports vibe
        var step = 0
        val chunkSize = (beatDuration * SAMPLE_RATE).toInt()
        val chunk = ShortArray(chunkSize)

        while (isActive && isBgmEnabled) {
          val chordIndex = (step / 4) % chordNotes.size
          val currentChord = chordNotes[chordIndex]
          val baseFreq = currentChord[0]
          val midFreq = currentChord[step % currentChord.size]

          for (i in 0 until chunkSize) {
            val t = i.toDouble() / SAMPLE_RATE
            val bass = sin(2.0 * Math.PI * baseFreq * t) * 0.45
            val pad = sin(2.0 * Math.PI * midFreq * t) * 0.25
            val sub = sin(2.0 * Math.PI * (baseFreq * 0.5) * t) * 0.30

            val sampleVal = ((bass + pad + sub) * Short.MAX_VALUE * 0.40).toInt()
            chunk[i] = sampleVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
          }

          synthBgmTrack?.write(chunk, 0, chunkSize)
          step++
        }
      } catch (e: Exception) {
        Log.w(TAG, "Synth BGM loop ended: ${e.message}")
      }
    }
  }

  fun pauseBackgroundMusic() {
    try {
      if (bgmPlayer?.isPlaying == true) {
        bgmPlayer?.pause()
      }
      synthBgmTrack?.pause()
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  fun resumeBackgroundMusic() {
    if (!isBgmEnabled) return
    try {
      if (bgmPlayer != null) {
        bgmPlayer?.start()
      } else {
        startSynthEsportsBgmLoop()
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  private fun stopSynthBgm() {
    synthBgmJob?.cancel()
    synthBgmJob = null
    try {
      synthBgmTrack?.stop()
      synthBgmTrack?.release()
    } catch (e: Exception) {
      // ignore
    }
    synthBgmTrack = null
  }

  fun release() {
    stopSynthBgm()
    bgmPlayer?.release()
    bgmPlayer = null
  }
}
