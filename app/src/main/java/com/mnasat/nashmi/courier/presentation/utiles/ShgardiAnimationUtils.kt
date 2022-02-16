package com.mnasat.nashmi.courier.presentation.utiles

import android.animation.Animator
import android.animation.ObjectAnimator
import android.content.Context
import android.view.View
import android.view.ViewAnimationUtils
import android.view.animation.*
import androidx.core.animation.doOnStart
import com.mnasat.nashmi.courier.R
import java.util.*
import kotlin.math.hypot
import kotlin.math.roundToLong


object ShgardiAnimationUtils {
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


    fun slideViewUp(view: View,context: Context){

                val animate = TranslateAnimation(
                0f,
                0f,
                view.height.toFloat(),
                0f)
        animate.duration = 1000
        animate.fillAfter = true
        view.startAnimation(animate)

//        view.startAnimation(AnimationUtils.loadAnimation(context,
//                R.anim.slide_up))

    }

//    fun slideViewDown(view: View, context: Context){
//
//
//        view.startAnimation(AnimationUtils.loadAnimation(context,
//                R.anim.slide_down))
//    }

//    fun slideHeaderViewUp(view: View,context: Context){
//
//
////        val animate = TranslateAnimation(
////                0f,
////                0f,
////                view.height.toFloat(),
////                0f)
////        animate.duration = 2000
////        animate.fillAfter = true
////        view.startAnimation(animate)
//
//        view.startAnimation(AnimationUtils.loadAnimation(context,
//                R.anim.slide_down_header))
//
//    }

//    fun slideHeaderViewDown(view: View, context: Context){
//
////        val animate = TranslateAnimation(
////                0f,
////                0f,
////                0f,
////                0f)
////        animate.duration = 1500
////        animate.fillAfter = true
////        view.startAnimation(animate)
//
//        view.startAnimation(AnimationUtils.loadAnimation(context,
//                R.anim.slide_up_header))
//    }

    fun rotateUp(view: View) {
        try {
            val rotate = RotateAnimation(
                180f,
                0f,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
            )
            rotate.duration = 100
            rotate.fillAfter = true
            rotate.interpolator = LinearInterpolator()
            view.startAnimation(rotate)
        } catch (e: Exception) {
        }
    }

    fun rotateUp(view: View, fromDegree: Float, toDegree: Float) {
        try {
            val rotate = RotateAnimation(
                fromDegree,
                toDegree,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
            )
            rotate.duration = 100
            rotate.fillAfter = true
            rotate.interpolator = LinearInterpolator()
            view.startAnimation(rotate)
        } catch (e: Exception) {
        }
    }

    fun rotateDown(view: View) {
        try {
            val rotate = RotateAnimation(
                0f,
                180f,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
            )
            rotate.duration = 100
            rotate.fillAfter = true
            rotate.interpolator = LinearInterpolator()
            view.startAnimation(rotate)
        } catch (e: Exception) {
        }
    }


    fun rotateDown(view: View, toDegree: Float) {
        try {
            val rotate = RotateAnimation(
                0f,
                toDegree,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
            )
            rotate.duration = 100
            rotate.fillAfter = true
            rotate.interpolator = LinearInterpolator()
            view.startAnimation(rotate)
        } catch (e: Exception) {
        }
    }


    fun applyCircleRevealAnimate(ivReveal: View, clMainLanding: View) {
        val x: Int = ivReveal.right / 2
        val y: Int = ivReveal.bottom / 2

        val startRadius = 0
        val endRadius =
            hypot(clMainLanding.width.toDouble(), clMainLanding.height.toDouble()).toInt()

        val anim: Animator = ViewAnimationUtils.createCircularReveal(
            clMainLanding,
            x,
            y,
            startRadius.toFloat(),
            endRadius.toFloat()
        )
        anim.duration = 1200L
        anim.doOnStart {
            ivReveal.visibility = View.GONE
        }
        anim.start()
    }

    fun View.applyCircleRevealOnItself(duration: Float) {
        val x: Int = this.right / 2
        val y: Int = this.bottom / 2

        val startRadius = 0
        val endRadius = hypot(this.width.toDouble(), this.height.toDouble()).toInt()

        val anim: Animator = ViewAnimationUtils.createCircularReveal(
            this,
            x,
            y,
            startRadius.toFloat(),
            endRadius.toFloat()
        )
        anim.duration = duration.roundToLong()
//        anim.startDelay = 300
        anim.doOnStart {
//            ivReveal.visibility = View.GONE
//            this.isEnabled = true
        }
        anim.start()
    }

    var enterSideAnim: Int = if (Locale.getDefault().language == "ar")
        R.anim.anim_slide_in_from_left else R.anim.anim_slide_in_from_right

    var exitSideAnim: Int = if (Locale.getDefault().language == "ar")
        R.anim.anim_slide_out_from_right else R.anim.anim_slide_out_from_left

//    var cartEnter: Int = if (Locale.getDefault().language == "ar")
//        R.anim.anim_cart_pop_in_en else R.anim.anim_cart_pop_in_ar
//
//    var cartExit: Int = if (Locale.getDefault().language == "ar")
//        R.anim.anim_cart_pop_out_en else R.anim.anim_cart_pop_out_ar
//

    var slideUp: Int = R.anim.slide_up_dialog

}

fun View?.scalingViewY(startScale: Float, endScale: Float, duration: Long = 400) {
    val anim: Animation = ScaleAnimation(
        1f, 1f,  // Start and end values for the X axis scaling
        startScale, endScale,  // Start and end values for the Y axis scaling
        Animation.RELATIVE_TO_SELF,
        0f,  // Pivot point of X scaling
        Animation.RELATIVE_TO_SELF,
        1f
    ) // Pivot point of Y scaling
//            -1f) // Pivot point of Y scaling
    anim.fillAfter = true // Needed to keep the result of the animation
    anim.duration = duration
    this?.startAnimation(anim)
}

fun View?.translateViewX(startScale: Float, endScale: Float, duration: Long) {
    val animation = TranslateAnimation(startScale, endScale, 0f, 0f).apply { }
    animation.duration = duration
    animation.fillAfter = true
    this?.startAnimation(animation)
}
