package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.R

object SoundHelper {
    private var activePlayer: MediaPlayer? = null

    fun playFaahPaySound(context: Context) {
        try {
            activePlayer?.run {
                try {
                    if (isPlaying) stop()
                } catch (_: IllegalStateException) {
                }
                release()
            }
            activePlayer = null

            val appContext = context.applicationContext
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                val afd = appContext.resources.openRawResourceFd(R.raw.faah_pay)
                afd.use { fd ->
                    setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                }
                setOnCompletionListener { mp ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                    true
                }
                prepare()
                start()
            }
            activePlayer = player
        } catch (_: Exception) {
            // Silently ignore if audio output is unavailable in headless environments
        }
    }
}
