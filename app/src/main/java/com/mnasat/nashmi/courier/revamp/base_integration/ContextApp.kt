package com.mnasat.nashmi.courier.revamp.base_integration

import android.app.Activity


open class ContextApp : AppBase() {

    var mCurrentActivity: Activity? = null

    fun getCurrentActivity(): Activity? {
        return mCurrentActivity
    }

    fun setCurrentActivity(mCurrentActivity: Activity?) {
        this.mCurrentActivity = mCurrentActivity
    }

}

