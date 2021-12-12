package com.mnasat.nashmi.courier.clean.presentation.order_process.handlers

import base.shgardi.basestructure.App_base.AppBaseActivity
import base.shgardi.basestructure.huawei.map_handler.IShgardiMap
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.huawei.map_handler.ShgardiMarketOption
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.isShgardiLatLngEmpty

object MapHandler {

    fun addMarkersAndAnimate(
            activity: AppBaseActivity<*>,
            map: IShgardiMap?,
            orderModel: OrderModel?
    ) {
        try {
            activity.getLocationHandler()
                    .builder()
                    .addOnSuccess { location ->

                        location ?: return@addOnSuccess
                        val myLatLng = ShgardiLatLng(
                                location.latitude, location.longitude
                        )
                        val markerOptions = ShgardiMarketOption().position(
                                myLatLng
                        )
                        markerOptions.title(activity.getString(R.string.you))
                        markerOptions.icon(
                                R.drawable.ic_shgardi_current_location,
                                activity
                        )
                        map?.addMarker(markerOptions)
                        map?.moveCamera(myLatLng, 13f)


                        val pickupLatLng = ShgardiLatLng(
                                orderModel?.pickupLocation?.latitude ?: 0.0,
                                orderModel?.pickupLocation?.longitude ?: 0.0
                        )

                        if (!isShgardiLatLngEmpty(pickupLatLng)) {
                            val markerOptions2 = ShgardiMarketOption().position(pickupLatLng)
                            markerOptions2.title(activity.getString(R.string.store))
                            markerOptions2.icon(
                                    if (orderModel?.orderType == OrderType.INTEGRATION)
                                        R.drawable.bask
                                    else
                                        R.drawable.bitmap_store_new,
                                    activity
                            )
                            map?.addMarker(markerOptions2)

                        }

                        val dropOffLatLng = ShgardiLatLng(
                                orderModel?.dropOffLocation?.latitude ?: 0.0,
                                orderModel?.dropOffLocation?.longitude ?: 0.0
                        )

                        if (!isShgardiLatLngEmpty(dropOffLatLng)) {
                            val markerOptions3 = ShgardiMarketOption().position(
                                    dropOffLatLng
                            )
                            markerOptions3.title(activity.getString(R.string.user))
                            markerOptions3.icon(
                                    R.drawable.bitmap_user,
                                    activity
                            )

                            try {
                                map?.addMarker(markerOptions3)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }

                        //map?.setCameraPosition(arrayListOf(myLatLng, pickupLatLng, dropOffLatLng), true)
                    }.build()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}