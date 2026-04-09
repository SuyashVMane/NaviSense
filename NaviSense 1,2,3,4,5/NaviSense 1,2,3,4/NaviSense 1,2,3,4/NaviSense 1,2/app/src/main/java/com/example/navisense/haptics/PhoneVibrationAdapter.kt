package com.example.navisense.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class PhoneVibrationAdapter(context: Context) : HapticOutput {

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    override fun vibrateLeft() {
        vibratePattern(longArrayOf(0, 500))
    }

    override fun vibrateRight() {
        vibratePattern(longArrayOf(0, 200, 100, 200))
    }

    override fun vibrateHazard() {
        vibratePattern(longArrayOf(0, 400, 150, 400))
    }

    private fun vibratePattern(pattern: LongArray) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            vibrator.vibrate(pattern, -1)
        }
    }
}