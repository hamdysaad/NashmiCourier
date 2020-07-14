package com.mnasat.nashmi.courier.revamp.base_integration

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseActivity

abstract class CourierAppBaseActivity<T : ViewDataBinding> : AppBaseActivity<T>() {

    override fun initTheme() {
    }
}