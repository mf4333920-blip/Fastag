package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import com.example.R

object SoundHelper {
    private const val TAG = "SoundHelper"
    private var activePlayer: MediaPlayer? = null

    fun playFaahPaySound(context: Context) {
        val appContext = context.applicationContext
        try {
            stopAndRelease()

            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attributes)
                    .build()
                audioManager?.requestAudioFocus(focusRequest)
            }

            val afd = appContext.resources.openRawResourceFd(R.raw.faah_pay)
            val player = MediaPlayer().apply {
                setAudioAttributes(attributes)
                afd.use { fd ->
                    setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                }
                setVolume(1.0f, 1.0f)
                setOnPreparedListener { mp ->
                    try {
                        mp.start()
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to start FAAAH sound", e)
                        stopAndRelease()
                    }
                }
                setOnCompletionListener { mp ->
                    if (activePlayer === mp) {
                        activePlayer = null
                    }
                    mp.release()
                }
                setOnErrorListener { mp, what, extra ->
                    Log.w(TAG, "MediaPlayer error what=$what extra=$extra")
                    if (activePlayer === mp) {
                        activePlayer = null
                    }
                    mp.release()
                    true
                }
                prepareAsync()
            }
            activePlayer = player
        } catch (e: Exception) {
            Log.w(TAG, "Unable to play FAAAH sound", e)
            stopAndRelease()
        }
    }

    private fun stopAndRelease() {
        val existing = activePlayer ?: return
        activePlayer = null
        try {
            if (existing.isPlaying) existing.stop()
        } catch (_: Exception) {
        }
        try {
            existing.release()
        } catch (_: Exception) {
        }
    }
}
