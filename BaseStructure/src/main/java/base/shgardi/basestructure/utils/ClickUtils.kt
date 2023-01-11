package base.shgardi.basestructure.utils

import android.os.SystemClock

object ClickUtils {


    const val RC_CHECKOUT_RESULT = 1000


    var mLastClickTime: Long = 0

    fun canClick(callback: () -> Unit) {
        if (isClickOnce(mLastClickTime)) return
        mLastClickTime = SystemClock.elapsedRealtime()
        callback.invoke()
    }

    fun isClickOnce(mLastClickTime: Long): Boolean {
        if (SystemClock.elapsedRealtime() - mLastClickTime < RC_CHECKOUT_RESULT) {
            return true
        }
        return false
    }
}