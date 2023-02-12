package com.mnasat.nashmi.courier.presentation.base

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.shgardi.shgardimap.ShgardiMapLatLng
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.shgardi.network.NetworkResource

abstract class CourierLocationBaseFragment<T : ViewDataBinding> : CourierAppBaseAFragment<T>() {


    override fun onDestroy() {
        hideDialogLoading()
        hideKeyboard()
        super.onDestroy()
    }

    fun getCurrentLocation(function: (NetworkResource<ShgardiLatLng>) -> Unit) {
        (activity as CourierLocationBaseActivity<*>).getCurrentLocation(function)
    }

    fun getCurrentLocation(): ShgardiLatLng? {
        val activity = activity
        return (activity as? CourierLocationBaseActivity<*>)?.getCurrentLocation()
    }


    fun showLocationError() {
        (activity as CourierLocationBaseActivity<*>).showLocationError()
    }

}