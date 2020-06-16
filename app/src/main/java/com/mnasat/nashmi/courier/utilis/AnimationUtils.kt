package com.mnasat.nashmi.courier.utilis

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.transition.Explode
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.animation.AnticipateOvershootInterpolator
import android.view.animation.TranslateAnimation
import com.mnasat.nashmi.courier.R


fun slideViewDownWithAlpha(view: View) {
    view.visibility = View.VISIBLE;
    view.alpha = 0.0f;

// Start the animation
    view.animate()
            .translationY(0f)
            .alpha(1.0f)
            .setDuration(300)
            .setListener(null)
}

fun slideViewUpWithAlpha(view: View) {
    view.animate()
            .translationY(-100f)
            .alpha(0.0f)
            .setDuration(300)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    view.visibility = View.GONE
                }
            })
}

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


fun runFadeAnimation(activity: Activity, vararg views: View) {
    val aniFade = AnimationUtils.loadAnimation(activity, R.anim.fade_in)
    for (view in views) {
        view.startAnimation(aniFade)
    }
}


fun View.slideUp(duration: Int = 500/*,activity: Activity,viewHeight : Float*/) {
    visibility = View.VISIBLE
//    val animate = TranslateAnimation(0f, 0f, viewHeight, 0f)
    val animate = TranslateAnimation(0f, 0f, 0f, 0f - height.toFloat())
    animate.duration = duration.toLong()
    animate.fillAfter = false
    this.startAnimation(animate)
    visibility = View.GONE
}

fun View.slideDown(duration: Int = 500) {
    visibility = View.VISIBLE
    val animate = TranslateAnimation(0f, 0f, 0 - height.toFloat(), 0f)
//    val animate = TranslateAnimation(0f, 0f,0-height.toFloat(), 70f)
    animate.duration = duration.toLong()
    animate.fillAfter = false
    this.startAnimation(animate)
//    visibility = View.VISIBLE
}


fun slideUpAnimation(view: View) {
    view.animate()
            .translationY(0 - view.height.toFloat())
            /*.alpha(0.0f)*/
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    if (view != null) {
                        view.visibility = View.GONE
                    }
                }
            })
}

fun slideDownAnimation(view: View) {
    view.visibility = View.VISIBLE
    view.animate().translationY(view.height.toFloat())
}

fun slideUpAnimation(view: View, viewHeight: Float) {
    view.animate()
            .translationY(0 - viewHeight)
            /*.alpha(0.0f)*/
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    view.visibility = View.GONE
                }
            })
}


fun showViewWithSlideUp(view: View?) {
    if (view != null) {
        view.visibility = View.VISIBLE
        val animate = TranslateAnimation(
                0f,
                0f,
                view.height.toFloat(),
                0f)
        animate.duration = 500
        animate.fillAfter = false
        view.startAnimation(animate)
    }
}

fun moveViewUpVertically(view: View) {
    val anim = ValueAnimator.ofInt(view.measuredHeight, -100)
    anim.addUpdateListener { valueAnimator ->
        val value = valueAnimator.animatedValue as Int
        val layoutParams: ViewGroup.LayoutParams = view.layoutParams
        layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        view.layoutParams = layoutParams
    }
    anim.duration = 100
    anim.start()
//        ObjectAnimator.ofFloat(view, "translationY", 0f).apply {
//            duration = 100
//            start()
//        }
}

fun moveViewDownVertically(view: View, density: Float) {
    val anim = ValueAnimator.ofInt(view.measuredHeight, -100)
    anim.addUpdateListener { valueAnimator ->

        val layoutParams: ViewGroup.LayoutParams = view.layoutParams
        layoutParams.height = 150 * density.toInt()
        view.layoutParams = layoutParams
    }
    anim.duration = 100
    anim.start()
//        ObjectAnimator.ofFloat(view, "translationY", 750f).apply {
//            duration = 100
//            start()
//        }
}

fun animateOrderDetailsWithSlideUp(view: View?) {
    if (view != null) {
        view.visibility = View.VISIBLE
        val animate = TranslateAnimation(
                view.height.toFloat(),
                0f,
                view.height.toFloat() + 200,
                0f)
        animate.duration = 500
        animate.fillAfter = false
        view.startAnimation(animate)
    }
}

fun hideViewWithSlideUp(view: View) {
    view.visibility = View.VISIBLE
    val animate = TranslateAnimation(
            0f,
            0f,
            view.height.toFloat(),
            0f)
    animate.duration = 500
    animate.fillAfter = false
    view.startAnimation(animate)
    view.visibility = View.GONE
}


fun makeExplodeTransition(): Explode {
    val explode = Explode()
    explode.duration = 3000
    explode.interpolator = AnticipateOvershootInterpolator()
    return explode
}

fun hideViewWithSlideDown(view: View) {
    val animate = TranslateAnimation(
            0f,
            0f,
            0f,
            view.height.toFloat())
    animate.duration = 500
    animate.fillAfter = false
    view.startAnimation(animate)
    view.visibility = View.GONE
}

fun slideViewDown(view: View) {
    val animate = TranslateAnimation(
            0f,
            0f,
            0f,
            view.height.toFloat())
    animate.duration = 1000
    animate.fillAfter = false
    view.startAnimation(animate)
    view.visibility = View.GONE
}