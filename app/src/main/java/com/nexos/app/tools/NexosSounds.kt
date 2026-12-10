package com.nexos.app.tools

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.nexos.app.R

object NexosSounds {
    fun play(context: Context, resId: Int) {
        runCatching {
            MediaPlayer.create(context.applicationContext, resId)?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setOnCompletionListener { it.release() }
                start()
            }
        }
    }
}
