package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import android.location.Location
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.huawei.location_handler.LocationPermissionHandler
import base.shgardi.basestructure.huawei.location_handler.UpdateLocationHandler
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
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


    override fun requestUpdateLocation(locationPermissionHandler: LocationPermissionHandler?, onDenyCallback: (() -> Unit)?, callback: (Location?) -> Unit) {

        Timber.e("requestUpdateLocation locationPermissionHandler")

        baseHandler = UpdateLocationHandler.requestUpdateLocation(
                locationPermissionHandler,
                onDenyCallback = {
                    onDenyCallback?.invoke()
                },
                onSuccess = {
                    GlobalScope.launch(Dispatchers.Main) {
                        Timber.e("requestUpdateLocation $it" )
                        callback.invoke(it)
                    }
                }
        )
    }
}