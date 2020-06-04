package com.mnasat.nashmi.courier.ui.activity.base

import android.os.Bundle
import com.mnasat.nashmi.courier.utilis.CrashlyticsUtils


open class BaseFragment : androidx.fragment.app.Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashlyticsUtils.setCurrentFragmentKey(this::class.java.simpleName)
    }

    open fun onBackPressed(): Boolean {
        return false
    }


}
