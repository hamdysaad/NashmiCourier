package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast

abstract class CourierAppBaseActivity<T : ViewDataBinding> : AppBaseThemeActivity<T>() {

    override val mainActivity: Class<*>?
        get() = MainActivity::class.java

    fun checkInternetConnection(action: (() -> Unit)?) {
        if (!checkInternet(this)) {
            doToast(this, getString(R.string.no_internet_connection))
            return
        }

        action?.invoke()
    }

    fun checkInternetConnection(action: (() -> Unit)?, onDisconnected: (() -> Unit)?) {
        if (!checkInternet(this)) {
            doToast(this, getString(R.string.no_internet_connection))
            onDisconnected?.invoke()
            return
        }

        action?.invoke()
    }


    override fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base, AppCompatDelegate.getDefaultNightMode())
    }

}