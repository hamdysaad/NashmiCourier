package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.data.utils.localization.LocaleHelper
import com.shgardi.basecore.presentation.bases.BaseActivity


abstract class CourierAppBaseActivity<T : ViewDataBinding> : BaseActivity<T>() {


    fun checkInternetConnection(action: (() -> Unit)?, onDisconnected: (() -> Unit)? = null) {
        if (!checkInternet(this)) {
            doToast(this, getString(R.string.no_internet_connection))
            onDisconnected?.invoke()
            return
        }

        action?.invoke()
    }


    override fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base)
    }



}