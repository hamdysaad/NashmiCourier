package com.mnasat.nashmi.courier.presentation.base

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.presentation.bases.BaseFragment

abstract class CourierAppBaseAFragment<T : ViewDataBinding> : BaseFragment<T>() {


    fun checkInternetConnection(action :( () -> Unit)? = null , onDisconnected : (() -> Unit)?= null ) {
        activity?.let {
            it.runOnUiThread {
                (activity as CourierAppBaseActivity<*>).checkInternetConnection( action = action , onDisconnected =  onDisconnected)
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