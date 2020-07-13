package com.mnasat.nashmi.courier.ui.fragment.orderDetailsFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.multipleInvoices
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.DELIVERY_FEE
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_order_details.*

class OrderDetails : BaseFragment(), OnMapReadyCallback {

    //views
    lateinit var rootView: View
    private lateinit var mMap: GoogleMap


    val model by viewModels<OrderProcessViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        model.listenSocketMethods()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_order_details, null)
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeSocketResponses()
    }


    override fun onMapReady(map: GoogleMap?) {
        mMap = map!!
        mMap.uiSettings?.isCompassEnabled = false
        mMap.uiSettings?.isRotateGesturesEnabled = false
    }


    private fun observeSocketResponses() {
        model.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                goBack()
            }
        })
        model.isStoreCanceled.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                goBack()
            }
        })
        model.orderStatusResponse.observe(viewLifecycleOwner, Observer {

        })
        model.receiveMessageResponse.observe(viewLifecycleOwner, Observer {

        })
        model.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                goBack()
            }

        })
        model.userOrderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {

        })
        model.userOrderPaymentTypeUpdated.observe(viewLifecycleOwner, Observer {

        })
        model.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {

        })
    }

    fun setUi(orderStatus: Int) {
        when (orderStatus) {
            1 -> {
            }
            2 -> {
            }
            3 -> {
            }
            4 -> {
            }
            5 -> {
            }
            6 -> {
            }
            7 -> {
            }
            8 -> {
            }
            9 -> {
            }
        }
        moveToNextStep(orderStatus)
    }

    private fun moveToNextStep(status: Int) {

        if (status in 2..4)
            step_view_order_process.go(status - 1, true)
        if (status == 5) {
            step_view_order_process.go(3, true)
            step_view_order_process.done(true)

        }
    }


    private fun finishOrder() {
        try {
            if (activity != null)
                (activity as MainActivity).setFloatingButtonVisibility(false)
            MainActivity.isOrderFinished = true
            btnChangeStatus.isEnabled = false
            FastSave.getInstance().deleteValue(ORDER_ID)
            FastSave.getInstance().deleteValue(CLIENT_DATA)
            FastSave.getInstance().deleteValue(DELIVERY_FEE)
            FastSave.getInstance().deleteValue(IS_ISSUE_INVOICED)
            if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, "")))
                multipleInvoices.remove(FastSave.getInstance().getString(ORDER_ID, ""))
            FastSave.getInstance().deleteValue(ORDER_NUMBER)
        } catch (e: TypeCastException) {
            e.printStackTrace()
        }

    }

    private fun addCourierMarker(courierLatLng: LatLng) {
        mMap.addMarker(
                MarkerOptions()
                        .position(courierLatLng)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))

        )
    }

    private fun addUserMarker(userLatLng: LatLng) {
        mMap.addMarker(
                MarkerOptions()
                        .position(userLatLng)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_user))

        )
    }

    private fun addStoreMarker(storeLatLng: LatLng) {
        mMap.addMarker(
                MarkerOptions()
                        .position(storeLatLng)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_store_new))

        )
    }

    private fun goBack() {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.mainFragment, Bundle().apply {
            putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
        })
    }
}