package com.mnasat.nashmi.courier.revamp.base_integration

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast
import com.mnasat.nashmi.courier.utilis.showErrorToast

abstract class CourierAppBaseActivity<T : ViewDataBinding> : AppBaseActivity<T>() {

    override fun initTheme() {}


    fun checkInternetConnection(action: (() -> Unit)?) {
        if (!checkInternet(this)) {
            doToast(this, getString(R.string.no_internet_connection))
            return
        }

        action?.invoke()
    }

    fun checkInternetConnection(action: (() -> Unit)? , onDisconnected : (() -> Unit)? ) {
        if (!checkInternet(this)) {
            doToast(this, getString(R.string.no_internet_connection))
            onDisconnected?.invoke()
            return
        }

        action?.invoke()
    }

}