package com.mnasat.nashmi.courier.presentation.base

import androidx.databinding.ViewDataBinding
import com.shgardi.shgardimap.ShgardiMapLatLng
import com.mnasat.nashmi.courier.base.CourierLocationBaseActivity
import com.shgardi.network.NetworkResource

abstract class CourierLocationBaseFragment<T : ViewDataBinding> : CourierAppBaseAFragment<T>() {


    override fun onDestroy() {
        hideDialogLoading()
        hideKeyboard()
        super.onDestroy()
    }

    fun getCurrentLocation(function: (NetworkResource<ShgardiMapLatLng>) -> Unit) {
        (activity as CourierLocationBaseActivity<*>).getCurrentLocation(function)
    }

    fun getCurrentLocation(): ShgardiMapLatLng? {
        val activity = activity
        return (activity as? CourierLocationBaseActivity<*>)?.getCurrentLocation()
    }


    fun showLocationError() {
        (activity as CourierLocationBaseActivity<*>).showLocationError()
    }

}