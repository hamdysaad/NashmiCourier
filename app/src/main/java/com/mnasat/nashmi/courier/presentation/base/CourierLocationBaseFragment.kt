package com.mnasat.nashmi.courier.presentation.base

import androidx.databinding.ViewDataBinding
import com.shgardi.network.NetworkResource
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.presentation.bases.BaseFragment
import timber.log.Timber

abstract class CourierLocationBaseFragment<T : ViewDataBinding> : CourierAppBaseAFragment<T>() {


    override fun onDestroy() {
        hideDialogLoading()
        hideKeyboard()
        super.onDestroy()
    }

    fun getCurrentLocation(function: (NetworkResource<ShgardiLatLng>) -> Unit) {
        (activity as CourierLocationBaseActivity<*>).getCurrentLocation (function)
    }

    fun getCurrentLocation() : ShgardiLatLng? {
       val activity = activity
        return  (activity is CourierLocationBaseActivity<*>).getCurrentLocation()
    }


    fun showLocationError() {
        (activity is CourierLocationBaseActivity<*>).showLocationError()
    }

}