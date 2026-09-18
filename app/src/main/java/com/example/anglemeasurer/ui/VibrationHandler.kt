package com.example.anglemeasurer.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun VibrationHandler(
    currentAngle: Int,
    targetAngle: Int,
    isTargetEnabled: Boolean
) {
    val context = LocalContext.current
    var hasVibrated by remember { mutableStateOf(false) }

    LaunchedEffect(currentAngle, isTargetEnabled, targetAngle) {
        if (isTargetEnabled) {
            // Absolute value logic: 30 degrees matches 30, -30, 210, -150 etc relative to modular 180
            // The user said: "if the target is 30 degrees, and when the measurement says -150. 
            // You have to assume that it is that 30 degrees that we are looking for"
            // -150 % 180 = -150. Math.abs(-150) = 150.
            // Actually, if they are 180 apart, it's the same orientation.
            
            val normCurrent = ((currentAngle % 180) + 180) % 180
            val normTarget = ((targetAngle % 180) + 180) % 180
            
            if (normCurrent == normTarget) {
                if (!hasVibrated) {
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(500)
                    }
                    hasVibrated = true
                }
            } else {
                hasVibrated = false
            }
        }
    }
}
