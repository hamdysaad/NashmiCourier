package com.mnasat.nashmi.courier.revamp.base_integration

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseFragment

abstract class CourierAppBaseAFragment<T : ViewDataBinding> : AppBaseFragment<T>() {

     fun checkInternetConnection(action :( () -> Unit)? = null ) {

        activity?.let {

            it.runOnUiThread {
                if (activity is CourierAppBaseActivity<*>) {
                    (activity as CourierAppBaseActivity<*> ).checkInternetConnection(action)
                }
            }
        }
    }
}