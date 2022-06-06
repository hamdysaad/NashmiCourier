package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import org.koin.android.ext.android.inject
import timber.log.Timber

abstract class CourierAppBaseActivity<T : ViewDataBinding> : AppBaseThemeActivity<T>() {


    protected val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()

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


    fun getCurrentLocation(function: (Resource<ShgardiLatLng>) -> Unit) {
        val lastLocation = getCurrentLocation()
        if(lastLocation!= null) {
            function(Resource.success(lastLocation))
            return
        }
        getLocationBuilder()
            ?.addOnSuccess {
                updateDriverLocationSingle.setLocationLocation(it)
                it?.toShgardiLatLng()?.let { it1 ->    function(Resource.success(it1)) }
            }?.addOnError {
                function(Resource.error(null))
            }?.addOnPermissionDeny {
                function(Resource.error(null))
            }?.getLocation()
    }

    fun getCurrentLocation() : ShgardiLatLng? = updateDriverLocationSingle.getLastLocation()


    fun showLocationError() {
        showErrorMsgDialog(getString(R.string.cant_get_location))
    }

}