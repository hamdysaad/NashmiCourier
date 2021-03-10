package com.mnasat.nashmi.courier.revamp.base_integration

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseFragment
import base.shgardi.basestructure.base.FusedLocation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.doToast

abstract class CourierAppBaseAFragment<T : ViewDataBinding> : AppBaseFragment<T>() {


    fun checkInternetConnection(action :( () -> Unit)? = null ) {

        activity?.let {

            it.runOnUiThread {
                if (activity is CourierAppBaseActivity<*>) {
                    (activity as CourierAppBaseActivity<*> ).checkInternetConnection(action)
                }
            }
        }
    }

    fun checkInternetConnection(action :( () -> Unit)? = null , onDisconnected : (() -> Unit)?= null ) {

        activity?.let {

            it.runOnUiThread {
                if (activity is CourierAppBaseActivity<*>) {
                    (activity as CourierAppBaseActivity<*> ).checkInternetConnection( action = action , onDisconnected =  onDisconnected)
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

}