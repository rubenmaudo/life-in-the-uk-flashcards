package com.rubenmaudo.lifeintheuk.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object HapticHelper {

    private fun vibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    fun tap(context: Context) {
        val v = vibrator(context) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(12L, 80))
            }
        } catch (_: Exception) {}
    }

    fun success(context: Context) {
        val v = vibrator(context) ?: return
        try {
            val timings = longArrayOf(0L, 22L, 45L, 32L)
            val amplitudes = intArrayOf(0, 120, 0, 180)
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } catch (_: Exception) {}
    }

    fun error(context: Context) {
        val v = vibrator(context) ?: return
        try {
            val timings = longArrayOf(0L, 60L, 45L, 70L)
            val amplitudes = intArrayOf(0, 200, 0, 200)
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } catch (_: Exception) {}
    }

    fun swipe(context: Context) {
        val v = vibrator(context) ?: return
        try {
            v.vibrate(VibrationEffect.createOneShot(16L, 100))
        } catch (_: Exception) {}
    }
}
