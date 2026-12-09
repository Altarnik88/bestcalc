package com.altarnik88.calculator.ui.calculator

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

fun vibrateKey(context: Context, vibrationMs: Int) {
    if (vibrationMs <= 0) return
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        context.getSystemService(Vibrator::class.java)
    } ?: return
    if (!vibrator.hasVibrator()) return
    vibrator.vibrate(
        VibrationEffect.createOneShot(
            vibrationMs.toLong().coerceAtLeast(1L),
            VibrationEffect.DEFAULT_AMPLITUDE,
        ),
    )
}
