package com.mnasat.nashmi.courier.presentation.base

import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import timber.log.Timber

abstract class CourierAppBaseAFragment<T : ViewDataBinding> : AppBaseFragment<T>() {


    fun checkInternetConnection(action :( () -> Unit)? = null ) {

        activity?.let {

            it.runOnUiThread {
                if (activity is CourierAppBaseActivity<*>) {
                    (activity as CourierAppBaseActivity<*>).checkInternetConnection(action)
                }
            }
        }
    }

    fun checkInternetConnection(action :( () -> Unit)? = null , onDisconnected : (() -> Unit)?= null ) {

        activity?.let {

            it.runOnUiThread {
                if (activity is CourierAppBaseActivity<*>) {
                    (activity as CourierAppBaseActivity<*>).checkInternetConnection( action = action , onDisconnected =  onDisconnected)
                }
            }
        }
    }

    fun showOrderNotFoundError(){
        doToast(requireActivity() , getString(R.string.orderNotFound))
    }

    override fun onDestroy() {
        hideDialogLoading()
        hideKeyboard()
        super.onDestroy()
    }

    override fun initLocation() {
        Timber.e("initLocation")
        super.initLocation()
    }


    fun getCurrentLocation(function: (Resource<ShgardiLatLng>) -> Unit) {
       val activity = activity
        if(activity is CourierAppBaseActivity<*>)
            activity.getCurrentLocation (function)
    }

    fun getCurrentLocation() : ShgardiLatLng? {
       val activity = activity
        if(activity is CourierAppBaseActivity<*>)
            return activity.getCurrentLocation ()
        return  null
    }


    fun showLocationError() {
        val activity = activity
        if(activity is CourierAppBaseActivity<*>)
            activity.showLocationError ()
    }

}