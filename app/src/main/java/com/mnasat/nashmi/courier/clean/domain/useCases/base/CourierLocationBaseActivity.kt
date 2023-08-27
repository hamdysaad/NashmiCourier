package com.mnasat.nashmi.courier.clean.domain.useCases.base

import android.location.Location
import android.os.Bundle
import androidx.annotation.CallSuper
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Observer
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import com.shgardi.gms_hms.GmsHmsModule
import com.shgardi.gms_hms_location.ShgardiLocationHandler
import com.shgardi.gms_hms_location.base.LocationHandler
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import timber.log.Timber
import javax.inject.Inject

abstract class CourierLocationBaseActivity<T : ViewDataBinding> : CourierAppBaseActivity<T>() {

    private lateinit var shgardiLocationHandler: ShgardiLocationHandler

    @Inject
    lateinit var gmsHmsModule  : GmsHmsModule

    @Inject
    lateinit var updateDriverLocationSingle  : UpdateDriverLocationSingle

    open val ignoreAccessLocationBackground : Boolean = false

    @CallSuper
    override fun initUI(savedInstanceState: Bundle?) {
          shgardiLocationHandler = ShgardiLocationHandler(this, gmsHmsModule.isGmsAvailable() ,ignoreAccessLocationBackground)
    }


    @Synchronized
    fun getLocationBuilder(): LocationHandler.LocationHandlerBuilder? {
        return shgardiLocationHandler.getLocationBuilder()
    }


    @Synchronized
    fun stopLocationUpdates() {
        shgardiLocationHandler.stopLocationUpdates()
    }

    @Synchronized
    fun resumeLocationUpdates() {
        shgardiLocationHandler.resumeLocationUpdates()
    }

    fun getCurrentLocation(function: (NetworkResource<ShgardiLatLng>) -> Unit) {
        val lastLocation = getCurrentLocation()
        if (lastLocation != null) {
            function(NetworkResource.success(lastLocation))
            return
        }

        var observer : Observer<NetworkResource<Location?>>? = null
        observer = Observer<NetworkResource<Location?>>{
            Timber.e("Observer<NetworkResource<Location?>> $it")
            if(it.status != Status.LOADING)
                observer?.let { it1 -> updateDriverLocationSingle.lastLocationLD.removeObserver(it1) }

             when(it.status){
                 Status.LOADING->{function(NetworkResource.loading())}
                 Status.SUCCESS -> {
                     it?.data?.toShgardiLatLng()?.let { it1 -> function(NetworkResource.success(it1)) }
                 }
                 else -> {
                     function(NetworkResource.error(null))
                 }
             }
        }
        updateDriverLocationSingle.lastLocationLD.observe(this , observer)
    }

    fun getCurrentLocation(): ShgardiLatLng? = updateDriverLocationSingle.getLastLocation()

    fun showLocationError() {
        showErrorMsgDialog(getString(R.string.cant_get_location))
    }
}