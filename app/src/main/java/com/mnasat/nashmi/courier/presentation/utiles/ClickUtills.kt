package com.mnasat.nashmi.courier.presentation.utiles

import android.os.SystemClock

object  ClickUtills {


    val RC_CHECKOUT_RESULT = 1000

    var mLastClickTime: Long = 0

    fun canClick(callback: () -> Unit) {
        if (isClickOnce(mLastClickTime)) return
        mLastClickTime = SystemClock.elapsedRealtime()
        callback.invoke()
    }


    fun isClickOnce(mLastClickTime: Long): Boolean {
        if (SystemClock.elapsedRealtime() - mLastClickTime < 1500) {
            return true
        }
        return false
    }


}