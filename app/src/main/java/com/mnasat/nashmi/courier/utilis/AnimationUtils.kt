package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.app.Application
import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import com.mnasat.nashmi.courier.R

fun flipRootView(view: View, applicationContext: Context, duration: Long) {
    val scale = applicationContext.resources.displayMetrics.density
    val distance = view.cameraDistance * (scale + scale / 3)
    view.cameraDistance = distance
    view.animate().withLayer()
            .rotationY(90f)
            .setDuration(duration)
            .withEndAction {
                // second quarter turn
                view.rotationY = -90f
                view.animate().withLayer()
                        .rotationY(0f)
                        .setDuration(duration)
                        .start()
            }.start()
}


fun runFadeAnimation(activity: Activity,vararg views:View) {
    val aniFade = AnimationUtils.loadAnimation(activity, R.anim.fade_in)
    for (view in views) {
        view.startAnimation(aniFade)
    }
}