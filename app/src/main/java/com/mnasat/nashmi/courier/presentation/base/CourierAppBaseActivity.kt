package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import timber.log.Timber

abstract class CourierAppBaseActivity<T : ViewDataBinding> : AppBaseThemeActivity<T>() {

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

    override fun initLocation() {
        Timber.e("initLocation")
        super.initLocation()
    }

    override fun stopLocationUpdates() {
        try {
            super.stopLocationUpdates()
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }

}