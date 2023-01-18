package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.shgardi.network.Status
import com.shgardi.shgardimap.ShgardiMapLatLng


object ShgardiMapUtils {
    fun openGoogleMap(
        destination: ShgardiMapLatLng?,
        fragment: CourierLocationBaseFragment<*>? = null,
        onSuccess: (() -> Unit)? = null,
        onFail: (() -> Unit)? = null
    ) {
        destination ?: return
        fragment ?: return

        fragment.getCurrentLocation {
            when (it.status) {
                Status.SUCCESS -> {
                    fragment.hideDialogLoading()
                    val source = ShgardiMapLatLng(it.data?.latitude, it.data?.longitude)
                    launchGoogleMap(fragment.requireContext(), source, destination)
                    onSuccess?.invoke()
                }
                Status.LOADING -> {}
                else -> {
                    fragment.hideDialogLoading()
                    onFail?.invoke()
                }
            }
        }

    }

    private fun launchGoogleMap(
        context: Context, source: ShgardiMapLatLng, destination: ShgardiMapLatLng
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


