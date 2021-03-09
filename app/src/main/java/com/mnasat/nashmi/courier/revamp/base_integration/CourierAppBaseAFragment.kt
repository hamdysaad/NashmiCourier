package com.mnasat.nashmi.courier.revamp.base_integration

import android.location.Location
import android.os.Bundle
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App_base.AppBaseActivity
import base.shgardi.basestructure.App_base.AppBaseFragment
import base.shgardi.basestructure.base.FusedLocation
import base.shgardi.basestructure.huawei.location_handler.LocationPermissionHandler
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.doToast
import com.mnasat.nashmi.courier.utilis.showErrorToast

abstract class CourierAppBaseAFragment<T : ViewDataBinding> : AppBaseFragment<T>() {

     var locationPermision: LocationPermissionHandler? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationPermision = LocationPermissionHandler(this)

    }
    var fusedLocationModel: FusedLocation? = null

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

     /*fun getCurrentLocation(callback : (Location?) -> Unit){

         try {
             fusedLocationModel =  FusedLocation(this)

             fusedLocationModel?.getLocation {

                 if(it == null){
                     context?.let { context -> doToast(context , getString(R.string.need_open_location)) }
                 }

                 callback.invoke(it)

             }
         }catch (ex : Exception){
             ex.printStackTrace()
         }
     }*/

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        fusedLocationModel?.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
    override fun onDestroy() {
        hideDialogLoading()
        hideKeyboard()
        super.onDestroy()
    }

}