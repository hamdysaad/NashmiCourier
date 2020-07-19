package com.mnasat.nashmi.courier.revamp.home.order_details

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PorterDuff
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.base.FusedLocation
import base.shgardi.basestructure.data_layer.Status
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.GeneralConfig
import com.mnasat.nashmi.courier.databinding.FragmentHomeBinding
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderType
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsAdapter
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.DECLINE_ORDER
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.revamp.home.main.MainFragment
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.revamp.home.map.MapHomeFragment
import com.mnasat.nashmi.courier.revamp.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_close_order.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_home.rvExtraStoreItems
import kotlinx.android.synthetic.main.fragment_home.tvProductsDummy
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*


class MapOrderDetailsFragment : MapHomeFragment(), OnMapReadyCallback, FragmentLifecycle {



    override val layoutRes: Int
        get() = R.layout.fragment_home

    override fun initUI(savedInstanceState: Bundle?) {}

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        checkOrderFromQueue()
    }


    private fun checkOrderFromQueue() {

        val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        isFromQueue = arguments?.getBoolean(ORDER_IS_FROM_QUEUE) ?: false



        if (orderId == null) {
            showOrderNotFoundError()
            return
        }

        orderDetailsViewModel.fetchOrder(orderId)

    }

    override fun addObservers() {
        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            checkOnlineStatus(isOnline)
        })

        mainModel.getHeatMapLiveData.observe(viewLifecycleOwner, Observer { nearstHeatPoints ->
//            ordersPoints = nearstHeatPoints
//            drawHeatMap()
        })



        mainModel.addedToHeatMapLiveData.observe(viewLifecycleOwner, Observer { newHeatPoint ->
//            ordersPoints.putAll(newHeatPoint)
//            updateHeatMap()
        })

        mainModel.removedFromQueueLiveData.observe(viewLifecycleOwner, Observer { removedOrderId ->
//            ordersPoints.remove(removedOrderId)
//            updateHeatMap()
        })



        mainModel.orderDeclinedLiveData.observe(viewLifecycleOwner, Observer {
//            navigateToOrderPanel()
        })



        mainModel.isStoreCanceled.observe(viewLifecycleOwner, Observer {
//            navigateToOrderPanel()
        })


        mainModel.socketErrorLiveData.observe(viewLifecycleOwner, Observer { socketErrorMessage ->
//            doToast(requireContext(), socketErrorMessage)
//            progressBarHome?.visibility = View.GONE
        })


        orderDetailsViewModel.orderDetailsRes.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when(it.status ){

                Status.LOADING -> {showDialogLoading()}

                Status.SUCCESS -> { addOrderDetailsPandelView(it.data)}

                else -> {showErrorMsgDialog(it.message)}
            }


        })

        model.receivedOrderSocket.observe(viewLifecycleOwner, Observer {
            addOrderDetailsPandelView(it)
        })

        model.orderDismissedSocket.observe(viewLifecycleOwner, Observer {
            onOrderCanceled(it)

        })

        observeOnOrderAccepted()
    }

}
