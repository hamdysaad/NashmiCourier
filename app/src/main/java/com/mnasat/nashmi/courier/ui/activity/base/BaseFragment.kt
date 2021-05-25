package com.mnasat.nashmi.courier.ui.activity.base

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.utilis.CrashlyticsUtils


// TODO: 5/25/2021  remove this class after make other fragments implements other basefragment
open class BaseFragment : CourierAppBaseAFragment<ViewDataBinding>() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashlyticsUtils.setCurrentFragmentKey(this::class.java.simpleName)
    }

    override fun onBackPressed(): Boolean {
        return false
    }

    override val layoutRes: Int
        get() = 0

    override fun initUI(savedInstanceState: Bundle?) {}


}
