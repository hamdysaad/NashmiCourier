package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.Intent
import android.net.Uri
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment


object ShgardiMapUtils {
    fun openGoogleMap(
        destination: ShgardiLatLng?,
        fragment: CourierAppBaseAFragment<*>? = null,
        onSuccess: (() -> Unit)? = null,
        onFail: (() -> Unit)? = null
    ) {
        destination ?: return
        fragment ?: return

        try {
            fragment.showDialogLoading()
            fragment.getLocationBuilder()?.addOnSuccess {
                fragment.hideDialogLoading()
                val source = ShgardiLatLng(it?.latitude, it?.longitude)
                launchGoogleMap(fragment.requireContext(), source, destination)
                onSuccess?.invoke()
            }?.addOnError {
                fragment.hideDialogLoading()
                onFail?.invoke()
            }?.addOnPermissionDeny {
                fragment.hideDialogLoading()
                onFail?.invoke()
            }?.getCurrentLocation()
        } catch (e: Exception) {
        }
    }

    private fun launchGoogleMap(
        context: Context, source: ShgardiLatLng, destination: ShgardiLatLng
    ) {
        try {
            val uri =
                "http://maps.google.com/maps?saddr=" + source.latitude.toString() + "," + source.longitude.toString()
                    .plus("&daddr=" + destination.latitude.toString() + "," + destination.longitude.toString())

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
            context.startActivity(intent)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

}


