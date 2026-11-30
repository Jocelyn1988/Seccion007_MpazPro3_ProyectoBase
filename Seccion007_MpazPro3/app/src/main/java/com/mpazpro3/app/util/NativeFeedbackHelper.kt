package com.mpazpro3.app.util

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import com.mpazpro3.app.R
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object NativeFeedbackHelper {

    fun vibrar(context: Context, duracionMs: Long = 180L) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager =
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vibrator = vibratorManager?.defaultVibrator ?: return
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        duracionMs,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator =
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(
                            duracionMs,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duracionMs)
                }
            }
        } catch (_: Exception) {
            // Evita fallos en dispositivos o emuladores sin vibrador.
        }
    }
    fun reproducirSonidoConfirmacion(context: Context) {
        reproducirAudio(context, R.raw.confirmacion)
    }

    fun reproducirSonidoAlerta(context: Context) {
        reproducirAudio(context, R.raw.alerta)
    }

    private fun reproducirAudio(context: Context, recurso: Int) {

        var mediaPlayer: MediaPlayer? = null

        try {
            val audioManager =
                context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

            if (audioManager != null &&
                audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL
            ) return

            val reproductor = MediaPlayer.create(context, recurso) ?: return
            mediaPlayer = reproductor

            reproductor.setOnCompletionListener {
                it.release()
            }

            reproductor.setOnErrorListener { player, _, _ ->
                player.release()
                true
            }

            reproductor.start()

        } catch (_: Exception) {
            mediaPlayer?.release()
        }
    }
}