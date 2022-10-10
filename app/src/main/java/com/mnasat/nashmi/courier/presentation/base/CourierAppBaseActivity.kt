package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import android.location.Location
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.AppBaseThemeActivity
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import timber.log.Timber
import javax.inject.Inject


abstract class CourierAppBaseActivity<T : ViewDataBinding> : AppBaseThemeActivity<T>() {


    override var ignoreAccessBackgroundPermission: Boolean
        get() = false
        set(value) {}

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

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
        return LocaleHelper.onAttach(base)
    }

    override fun initLocation() {
        Timber.e("initLocation")
        super.initLocation()
    }

    override fun stopLocationUpdates() {
        try {
            super.stopLocationUpdates()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }


    fun getCurrentLocation(function: (Resource<ShgardiLatLng>) -> Unit) {
        val lastLocation = getCurrentLocation()
        if (lastLocation != null) {
            function(Resource.success(lastLocation))
            return
        }

        var observer :Observer<Resource<Location?>>? = null
         observer = Observer<Resource<Location?>>{
             when(it.status){
                 Status.LOADING->{function(Resource.loading())}
                 Status.SUCCESS -> {
                     it?.data?.toShgardiLatLng()?.let { it1 -> function(Resource.success(it1)) }
                     observer?.let { it1 ->
                         updateDriverLocationSingle.lastLocationLD.removeObserver(it1)
                     }
                 }
                 else -> {
                     function(Resource.error(null))
                 }
             }
        }

       if( lastLocation == null)
           updateDriverLocationSingle.refreshGetCurrentLocation()

        updateDriverLocationSingle.lastLocationLD.observe(this , observer)
    }

    fun getCurrentLocation(): ShgardiLatLng? = updateDriverLocationSingle.getLastLocation()


    fun showLocationError() {
        showErrorMsgDialog(getString(R.string.cant_get_location))
    }

}