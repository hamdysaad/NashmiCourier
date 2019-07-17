package com.mnasat.nashmi.courier.ui.fragment

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.SuppressLint
import android.app.Activity
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.*
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.support.v4.app.ActivityCompat
import android.support.v4.app.ActivityOptionsCompat
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.navigation.Navigation
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
import com.akexorcist.googledirection.model.Direction
import com.akexorcist.googledirection.model.Leg
import com.akexorcist.googledirection.util.DirectionConverter
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.common.GooglePlayServicesNotAvailableException
import com.google.android.gms.common.GooglePlayServicesRepairableException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.location.places.ui.PlacePicker
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.PolylineOptions
import com.google.maps.GeoApiContext

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.service.FetchAddressResultReceiver
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.ui.activity.LocationPermissionActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationFragment
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationViewModel
import com.mnasat.nashmi.courier.utilis.*
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.lang.ClassCastException
import java.math.BigDecimal
import java.util.ArrayList
import kotlin.coroutines.CoroutineContext

class AccOrRejOrderFragment : PickupLocationFragment(){

    private var mListener: OnAccOrRejOrderFragmentListener? = null

    @SuppressLint("LogNotTimber")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (isAdded)
            (activity as MainActivity).clearSelectedMenuItem()

        acceptOrRejectUi(clientData!!)
        btnAccept.setOnClickListener {
            //            dismissView()
            btnAccept.isEnabled = false
            acceptOrderModel.orderId = orderId
            SocketService.instance?.sendMessage("AcceptOrder", acceptOrderModel)
            val args = Bundle()
            args.putSerializable(LOCATION, response)
            mListener?.onOrderAccepted(args)
            btnAccept.isEnabled = true
        }

        btnReject.setOnClickListener {
            if (activity != null) {
                acceptOrderModel.orderId = orderId
                SocketService.instance?.sendMessage("DeclineOrder", acceptOrderModel)
            }
        }
    }

    private fun calcDistanceBetweenTwoLocations(pickupLocationLat: Double?, pickupLocationLng: Double?,
                                                dropoffLocationLat: Double?, dropoffLocationLng: Double?): Float {
        val firstLocation = Location("")
        if (pickupLocationLat != null && pickupLocationLng != null && dropoffLocationLat != null && dropoffLocationLng != null) {
            firstLocation.latitude = pickupLocationLat
            firstLocation.longitude = pickupLocationLng

            val secondLocation = Location("")
            secondLocation.latitude = dropoffLocationLat
            secondLocation.longitude = dropoffLocationLng

            return firstLocation.distanceTo(secondLocation) / 1000
        } else {
            return 0.0f
        }
    }

    private fun animateAcceptAndRejectToGone() {
        slideDownAnimation(driver_new_order_footer)
        slideUpAnimation(header)
    }

    private fun slideDownAnimation(view: View) {
        view.animate()
                .translationY(view.height.toFloat())
                /*.alpha(0.0f)*/
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        super.onAnimationEnd(animation)
                        if (view != null)
                            view.visibility = View.GONE
                    }
                })
    }

    private fun slideUpAnimation(view: View) {
        view.animate()
                .translationY(0 - view.height.toFloat())
                /*.alpha(0.0f)*/
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        super.onAnimationEnd(animation)
                        if (view != null)
                            view.visibility = View.GONE
                    }
                })
    }

    private fun acceptOrRejectUi(orderDetails: String) {
        disableBackButton(rootView!!, true, activity!!)
        header?.visibility = View.VISIBLE
        driver_new_order_footer?.visibility = View.VISIBLE
        driverOnOrOffContainer?.visibility = View.GONE
        btn_detect_location?.visibility = View.GONE
        (activity as MainActivity).enableOrDisableToolbarMenuButton(false)

        observeOrderDetails.observe(this, Observer {
            if (it != null) {
                setUIData()
            }
        })

        if (map != null && pickupItemLocation != null && dropOffItemLocation != null && activity != null) {
            Handler().postDelayed({
                getDirections(pickupItemLocation!!, dropOffItemLocation!!, activity!!, map!!)
            }, 200)

        } else {
            isMapInitialized = false
        }


    }


    override fun onMarkerClick(p0: Marker?) = false


    private fun setUIData() {
        tvClientName.text = response?.user?.fullName
        tvRating.text = response?.user?.rate?.toString()
        tvTotalCost.text = "" + response?.price
        val calculatedPlaceDistance = round(response?.distance.toFloat(), 1)
        tvTotalDistance.text = "" + calculatedPlaceDistance + getString(R.string.km)
        orderId = response?.order?.id
        FastSave.getInstance().saveString(ORDER_ID, orderId)
        val clientProfilePic = response?.user?.profilePictureUrl
        if (clientProfilePic != null && clientProfilePic.isNotEmpty()) {
            Picasso
                    .with(activity)
                    .load(clientProfilePic)
                    .resize(100, 100)
                    .centerCrop()
                    .into(civClientImage)
        }
        val pickupGeoLocation = response?.order?.pickupGeoLocation
        val dropOffGeoLocation = response?.order?.dropOffGeoLocation
        tvPlaceName?.text = pickupGeoLocation.toString()
        tvPlaceAddress?.text = dropOffGeoLocation.toString()


        Handler().postDelayed({
            var calculatedDistance: BigDecimal? = null
            var calculatedAddressDistance: BigDecimal? = null

//            launch {
            calculatedDistance = round(calcDistanceBetweenTwoLocations(
                    lastLocation?.latitude,
                    lastLocation?.longitude,
                    response.order?.pickupLocation?.latitude,
                    response.order?.pickupLocation?.longitude
            ), 1)

            calculatedAddressDistance = round(calcDistanceBetweenTwoLocations(
                    response.order?.pickupLocation?.latitude,
                    response.order?.pickupLocation?.longitude,
                    response.order?.dropOffLocation?.latitude,
                    response.order?.dropOffLocation?.longitude)
                    , 1)
//            }

            tvPlaceDistance?.text = "" + calculatedDistance + "Km"
            tvAddressDistance?.text = "" + calculatedAddressDistance + "Km"

        }, 1000)

        if (response.order != null) {
            pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
            dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)
        }
    }





    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbarButtonsButton(true)
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
        (activity as MainActivity).showOrHideNotificationButton(true)
        if (isAdded) {
            model.declineOrderResponse.observe(this, Observer {
                if (it != null) {
                    progressBar.visibility = View.GONE
                    mListener?.onAccOrRejOrderFragmentInteraction()
                }
            })

            model.socketErrorType.observe(this, Observer {
                if (it != null && it == DISALLOWED_OPERATION) {
                    activity?.runOnUiThread(kotlinx.coroutines.Runnable {
                        //                        dismissView()
                        mListener?.onAccOrRejOrderFragmentInteraction()

                    })
                }
            })
        }


        model.listenToOrderDismiss()

        model.isOrderDismissed.observe(this, Observer {
            if (it != null) {
                mListener?.onAccOrRejOrderFragmentInteraction()
            }
        })

        if (FastSave.getInstance().getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java) != null) {
            mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer {
                if (it != null) {
                    val args = Bundle()
                    args.putSerializable(DRIVER_STATE_OBEJCT, it.response)
                    Navigation.findNavController(rootView!!).navigate(R.id.orderProcessFragment, args)
                }
            })
        }
    }


    private fun dismissView() {
        driverOnOrOffContainer.visibility = View.VISIBLE
        btn_detect_location.visibility = View.VISIBLE
        animateAcceptAndRejectToGone()
        Handler().postDelayed({
            (activity as MainActivity).enableOrDisableToolbarMenuButton(true)
            disableBackButton(rootView!!, false, activity!!)
        }, 1000)
    }



    interface OnAccOrRejOrderFragmentListener {
        fun onAccOrRejOrderFragmentInteraction()
        fun onOrderAccepted(orderDetails: Bundle)
    }

}
