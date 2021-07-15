package com.mnasat.nashmi.courier.presentation.utiles

import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation

object AnimationsUtils {
    fun moveViewUpVertically(view: View) {
        ObjectAnimator.ofFloat(view, "translationY", -500f).apply {
            duration = 100
            start()
        }
    }

    fun moveViewDownVertically(view: View) {
        ObjectAnimator.ofFloat(view, "translationY", 0f).apply {
            duration = 100
            start()
        }
    }

    fun rotateUp(view: View) {
        try {
            val rotate = RotateAnimation(180f, 0f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
            rotate.duration = 100
            rotate.fillAfter = true
            rotate.interpolator = LinearInterpolator()
            view.startAnimation(rotate)
        } catch (e: Exception) {
        }
    }

    fun rotateDown(view: View) {
        try {
            val rotate = RotateAnimation(0f, 180f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
            rotate.duration = 100
            rotate.fillAfter = true
            rotate.interpolator = LinearInterpolator()
            view.startAnimation(rotate)
        } catch (e: Exception) {
        }
    }
}