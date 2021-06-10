package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.Context.VIBRATOR_SERVICE
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class VibrationUtils {
    companion object{
        fun playVibration(context: Context,time: Long ) {
            val v: Vibrator = context.getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(time, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                //deprecated in API 26
                v.vibrate(time);
            }
        }

        fun playVibrationTick(context: Context,time: Long ) {
            val v: Vibrator = context.getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(time, VibrationEffect.EFFECT_TICK));
            } else {
                //deprecated in API 26
                v.vibrate(time);
            }
        }
    }

}
