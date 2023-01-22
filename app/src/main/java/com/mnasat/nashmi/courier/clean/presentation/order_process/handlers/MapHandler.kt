package com.mnasat.nashmi.courier.clean.presentation.order_process.handlers

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.isShgardiLatLngEmpty
import com.shgardi.shgardimap.IShgardiMap
import com.shgardi.shgardimap.ShgardiMapLatLng
import com.shgardi.shgardimap.ShgardiMarketOption

object MapHandler {

    fun addMarkersAndAnimate(
        activity: CourierLocationBaseActivity<*>, map: IShgardiMap?, orderModel: OrderModel?
    ) {
        try {
            activity.getLocationBuilder()?.addOnSuccess { location ->

                map?.clear()

                    location ?: return@addOnSuccess
                    val myLatLng = ShgardiMapLatLng(
                        location.latitude, location.longitude
                    )
                    val markerOptions = ShgardiMarketOption().position(
                        myLatLng
                    )
                    markerOptions.title(activity.getString(R.string.you))
                    markerOptions.icon(
                        R.drawable.ic_shgardi_delivery
                    )
                    map?.addMarker(markerOptions)
                    map?.moveCamera(myLatLng, 13f)


                    val pickupLatLng = ShgardiMapLatLng(
                        orderModel?.pickupLocation?.latitude ?: 0.0,
                        orderModel?.pickupLocation?.longitude ?: 0.0
                    )

                    if (!isShgardiLatLngEmpty(pickupLatLng)) {
                        val markerOptions2 = ShgardiMarketOption().position(pickupLatLng)
                        markerOptions2.title(activity.getString(R.string.store))
                        markerOptions2.icon(
                            if (orderModel?.orderType == OrderType.INTEGRATION) R.drawable.bask
                            else R.drawable.bitmap_store_new
                        )
                        map?.addMarker(markerOptions2)

                    }

                    val dropOffLatLng = ShgardiMapLatLng(
                        orderModel?.dropOffLocation?.latitude ?: 0.0,
                        orderModel?.dropOffLocation?.longitude ?: 0.0
                    )

                    if (!isShgardiLatLngEmpty(dropOffLatLng)) {
                        val markerOptions3 = ShgardiMarketOption().position(
                            dropOffLatLng
                        )
                        markerOptions3.title(activity.getString(R.string.user))
                        markerOptions3.icon(
                            R.drawable.bitmap_user
                        )

                        try {
                            map?.addMarker(markerOptions3)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    //map?.setCameraPosition(arrayListOf(myLatLng, pickupLatLng, dropOffLatLng), true)
                }?.getLocation()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}