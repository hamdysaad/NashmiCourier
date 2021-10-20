package com.mnasat.nashmi.courier.presentation.orders.orderacceptence

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.asFlow
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.*
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.AcceptOrderDetailsBinding
import com.mnasat.nashmi.courier.databinding.ActivityAcceptOrderBinding
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.orderdetails.OrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID_LIST_QUEUE
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import com.mnasat.nashmi.courier.presentation.utiles.showViewWithSlideUp
import kotlinx.android.synthetic.main.accept_order_details.*
import kotlinx.android.synthetic.main.activity_accept_order.*
import kotlinx.android.synthetic.main.activity_accept_order.nested_scroll_view
import kotlinx.android.synthetic.main.activity_accept_order.orderItemsContainer
import kotlinx.android.synthetic.main.activity_accept_order.rvOrderItems
import kotlinx.android.synthetic.main.activity_accept_order.tvLocationName
import kotlinx.android.synthetic.main.activity_accept_order.tvProductsDummy
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.layout_order_price_range.*
import kotlinx.android.synthetic.main.layout_recycler_order_details.*
import kotlinx.android.synthetic.main.order_payment_info.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*

class AcceptOrderFragment : BaseFragment() {

    private var map: IShgardiMap? = null
    val mapOrderDetailsViewModel by sharedViewModel<MapOrderDetailsViewModel>()
    private var currentLatLng: ShgardiLatLng? = null
    val orderDetailsViewModel: OrderDetailsViewModel by viewModel()
    lateinit var acceptBinding : AcceptOrderDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        acceptBinding = AcceptOrderDetailsBinding.inflate(inflater, container, false)

        return inflater.inflate(R.layout.activity_accept_order, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        orderId?.let { orderDetailsViewModel.getOrderDetails(it) }
        initMap()
        listenObserver()



    }

    private fun listenObserver() {
        mapOrderDetailsViewModel.removedFromQueueLiveData.observe(
            viewLifecycleOwner,
            Observer { removedOrderId ->
                removedOrderId ?: return@Observer
                detectCurrentLocation()
            })

        orderDetailsViewModel.orderDetailsResult.observeForever { result ->
            when (result.status) {
                Status.SUCCESS ->
                    displayReceivedOrder(result.data)
                Status.ERROR
                -> {
                    result.message?.let { doToast(requireContext(), it,Toast.LENGTH_SHORT) }
                }
                Status.LOADING -> {

                }
            }
        }


    }


    private fun displayReceivedOrder(orderModel: OrderModel?) {
        nested_scroll_view.visibility = View.VISIBLE
        tvProductsDummy.visibility = View.VISIBLE
        //showViewWithSlideUp(driver_new_order_footer)
        orderItemsContainer.visibility = View.VISIBLE
        showViewWithSlideUp(orderItemsContainer)
        //btn_detect_location?.visibility = View.GONE
        setUIData(orderModel)
    }


    private fun setUIData(orderModel: OrderModel?) {
        setOrderItemsAdapters(orderModel)
        setOrderInfo(orderModel)
        updateDistances(orderModel)
    }

    private fun setOrderInfo(orderModel: OrderModel?) {

        orderModel ?: return

        acceptBinding.orderPaymentInfo = orderModel.orderPaymentInfo

        var clientProfilePic = ""
        if (orderModel.buyerInfo != null) {
            if (orderModel.orderType !in listOf(
                    OrderType.SYSTEM_INTEGRATION,
                    OrderType.SYSTEM_INTEGRATION_CASH,
                    OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
                    OrderType.SYSTEM_INTEGRATION_SILENT
                )
            ) {
                tvUserName.text = orderModel.buyerInfo?.fullName
                clientProfilePic = imageIdentityURL + orderModel.buyerInfo?.profilePictureUrl
            }
        }

        if (GeneralConfig.instance?.showPaymentType == true) {
            payment_type_value.text = getPaymentTypeText(orderModel.paymentType)
        }

        // todo handle for order merchant
        if (orderModel.orderType == OrderType.MERCHANT) {
            if (orderModel.deliveryFeeR == 0.0 && orderModel.distanceTimesR == 0.0) {
                ll_pickup_distance.visibility = View.GONE
                ll_integration_determined_later.visibility = View.VISIBLE
            }
        }

        if (orderModel.orderType == OrderType.INTEGRATION) {
            ll_pickup_distance.visibility = View.GONE
            ll_integration_determined_later.visibility = View.VISIBLE
        }

        tvAddressDistance?.text = orderModel.getFromCourierToStoreDistanceFormat(currentLatLng)

        //user info
        if (clientProfilePic.isNotEmpty()) setImage(
            clientProfilePic,
            iv_user as ImageView,
            requireContext()
        )
        val pickupGeoLocation = orderModel.pickupLocationDetails
        tvLocationName.text = pickupGeoLocation



//        if (orderModel.needEstimatePrice() == true) {
//            include_layout_order_range.visibility = View.VISIBLE
//            view112.visibility = View.VISIBLE
//            tv_order_price_range.text = orderModel.extractOrderPriceRange(requireContext())
//            cl_order_price.visibility = View.GONE
//            view11.visibility = View.GONE
//        } else {
//            include_layout_order_range.visibility = View.GONE
//            view112.visibility = View.GONE
//            cl_order_price.visibility = View.VISIBLE
//            view11.visibility = View.VISIBLE
//        }


    }

    private fun setOrderItemsAdapters(orderModel: OrderModel?) {

        if (orderModel?.isOrderFood() == true) {
            rvDetails?.layoutManager =
                LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            rvDetails?.adapter =
                orderModel.itemWithAdditionsList?.let { FinalOrderDetailsAdapter(it as MutableList<CustomItemHandler>, requireContext()) }
        } else {
            rvOrderItems?.layoutManager = LinearLayoutManager(context)

            val orderDetailsAdapter = OrderDetailsAdapter(
                orderModel?.items as ArrayList<OrderItemModel>,
                requireContext(),
                orderType = orderModel.orderType?.toInt()
                    ?: OrderType.NORMAL
            )
            rvOrderItems?.adapter = orderDetailsAdapter
            rvOrderItems?.visibility = View.VISIBLE
            nested_scroll_view.visibility = View.VISIBLE
            tvProductsDummy?.visibility = View.VISIBLE
        }

    }


    private fun updateMap() {
        try {
            currentLatLng?.let { currentLatLng ->
                map?.clear()
                base.shgardi.basestructure.utils.PolygonUtils.drawPolygonsGeometryMap(
                    requireContext(),
                    map ?: return,
                    base.shgardi.basestructure.utils.PolygonUtils.geometries
                )
                val currentLocation = ShgardiLatLng(currentLatLng.latitude, currentLatLng.longitude)
                addMarker(currentLocation, getString(R.string.you), R.drawable.courier_default)
                addMarkers(mapOrderDetailsViewModel.orderModel)
                updateDistances(mapOrderDetailsViewModel.orderModel)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }

    @SuppressLint("SetTextI18n")
    private fun updateDistances(orderModel: OrderModel?) {
        currentLatLng ?: return
        try {
            tvPlaceDistance.text =
                orderModel?.getFromStoreToClientDistanceFormat()//round(distanceToPickup, 1).toString()
            tvDistanceFromCourierToClient.text =
                orderModel?.getFromCourierToClientDistanceFormat(currentLatLng)//round(distanceToPickup, 1).toString()
        } catch (e: Exception) {
        }
    }


    private fun detectCurrentLocation() {
        getCurrentLocation { location ->
            location?.let {
                currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
                updateMap()
            }
        }
    }


    private fun acceptOrder() {

        val orderModel = mapOrderDetailsViewModel.orderModel
        if (orderModel == null) {
            showOrderNotFoundError()
            return
        }
        if (orderModel.id == null) {
            showOrderNotFoundError()
            return
        }
//        orderDetailsViewModel.callGetWallet().observe(viewLifecycleOwner, Observer {
//            hideDialogLoading()
//            when (it.status) {
//                Status.LOADING -> showDialogLoading()
//                Status.SUCCESS -> {
//                    val walletValue = it.data?.response?.balance?.toDouble() ?: 0.0
//                    if (walletValue <= -100.0) {
//                        DisallowedToAcceptOrderDialog().showDialog(requireActivity()) {
//                            CourierChargeWalletActivity.startChargeWallet(context)
//                        }
//                        return@Observer
//                    }
//                    orderDetailsViewModel.onAcceptOrder(orderModel, isFromQueue)
//                        .observe(viewLifecycleOwner, Observer {
//                            //Observe accept order socket
//                            onOrderAccepted(it)
//                        })
//                }
//                else -> activity?.let { it1 ->
//                    showErrorToast(
//                        it1,
//                        getString(R.string.anErrorOccured)
//                    )
//                }
//            }
//        })


    }


    private fun addMarkers(orderModel: OrderModel?) {

        orderModel ?: return

        //store marker
        val storeLocation = ShgardiLatLng(
            orderModel.pickupLocation?.latitude ?: 0.0,
            orderModel.pickupLocation?.longitude ?: 0.0
        )
        addMarker(storeLocation, getString(R.string.store), R.drawable.bitmap_store_new)

        //client marker
        val clientLocation = ShgardiLatLng(
            orderModel.dropOffLocation?.latitude ?: 0.0,
            orderModel.dropOffLocation?.longitude ?: 0.0
        )
        addMarker(clientLocation, getString(R.string.client), R.drawable.bitmap_user)
    }


    private fun addMarker(location: ShgardiLatLng, title: String, icon: Int) {
        val marker = ShgardiMarketOption().position(
            ShgardiLatLng(location.latitude, location.longitude)
        )
        marker.title(title)
        marker.icon(icon, requireActivity())
        try {
            map?.addMarker(marker)
        } catch (e: Exception) {
        }
    }

    private fun getPaymentTypeText(paymentType: Int): CharSequence? {
        return when (paymentType) {
            PaymentType.Cash -> context?.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context?.getString(R.string.paid_with_wallet2)
            PaymentType.Online -> context?.getString(R.string.paid_with_bank2)
            else -> context?.getString(R.string.paid_with_cash2)
        }
    }

    private fun initMap() {
        val mapFragment =
            childFragmentManager.findFragmentById(R.id.fragmentMapHomeFragment) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {
                if (!isAdded || isDetached) return
                map = iMyMap
                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)
                //setMapStyle(map, requireActivity())
                try {
                    viewLifecycleOwner.let {
                        it.lifecycleScope.launchWhenStarted {
                            mapOrderDetailsViewModel.currentLocation.asFlow()
                                .collectLatest { location ->
                                    try {
                                        Timber.e("CollectingLocation ${location.toString()}")
                                        if (!isAdded || isDetached) return@collectLatest
                                        location?.let { location ->
                                            currentLatLng =
                                                ShgardiLatLng(location.latitude, location.longitude)
                                            addMarker(
                                                currentLatLng!!,
                                                getText(R.string.you).toString(),
                                                R.drawable.courier_default
                                            )
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                        }
                    }
                } catch (e: Exception) {
                }
            }
        })
    }


}