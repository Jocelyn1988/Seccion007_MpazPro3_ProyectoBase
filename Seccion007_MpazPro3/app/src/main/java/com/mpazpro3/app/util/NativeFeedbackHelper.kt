package com.mpazpro3.app.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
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
                    VibrationEffect.createOneShot(duracionMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(duracionMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duracionMs)
                }
            }
        } catch (_: Exception) {
            // Evita fallos en dispositivos o emuladores sin vibrador
        }
    }

    fun reproducirSonidoConfirmacion(context: Context) {
        reproducirTono(context, ToneGenerator.TONE_PROP_ACK)
    }

    fun reproducirSonidoAlerta(context: Context) {
        reproducirTono(context, ToneGenerator.TONE_PROP_NACK)
    }

    private fun reproducirTono(context: Context, tipoTono: Int) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager?.ringerMode == AudioManager.RINGER_MODE_SILENT) return

            val toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneGenerator.startTone(tipoTono, 150)
        } catch (_: Exception) {
            // Evita fallos si el canal de audio no está disponible en el emulador
        }
    }
}