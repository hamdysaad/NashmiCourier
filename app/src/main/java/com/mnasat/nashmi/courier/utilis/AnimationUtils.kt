package com.mnasat.nashmi.courier.utilis

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.app.Activity
import android.app.Application
import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.TranslateAnimation
import com.mnasat.nashmi.courier.R
import android.view.animation.Animation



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


fun View.slideUp(duration: Int = 500/*,activity: Activity,viewHeight : Float*/) {
    visibility = View.VISIBLE
//    val animate = TranslateAnimation(0f, 0f, viewHeight, 0f)
    val animate = TranslateAnimation(0f, 0f, height.toFloat(), 0f)
    animate.duration = duration.toLong()
    animate.fillAfter = true
    this.startAnimation(animate)
}

fun View.slideDown(duration: Int = 500) {
    visibility = View.VISIBLE
    val animate = TranslateAnimation(0f, 0f, 0f, height.toFloat())
    animate.duration = duration.toLong()
    animate.fillAfter = true
    this.startAnimation(animate)
    visibility = View.GONE
}




 fun slideUpAnimation(view: View) {
     var viewHeight = view.height.toFloat()
    view.animate()
            .translationY(0 - view.height.toFloat())
            /*.alpha(0.0f)*/
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    if (view != null) {
                        view.visibility = View.GONE
                        view.animate()
                                .translationY(viewHeight)
                    }
                }
            })
}

private fun slideUpAnimation(view: View, viewHeight: Float) {
    view.animate()
            .translationY(0 - viewHeight)
            /*.alpha(0.0f)*/
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)

                }
            })
}