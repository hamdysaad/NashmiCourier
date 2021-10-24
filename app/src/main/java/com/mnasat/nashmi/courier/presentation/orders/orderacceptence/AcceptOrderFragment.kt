package com.mnasat.nashmi.courier.presentation.orders.orderacceptence

import android.annotation.SuppressLint
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.asFlow
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.*
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAcceptOrderBinding
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.disableacceptorder.DisallowedToAcceptOrderDialog
import com.mnasat.nashmi.courier.presentation.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.orderdetails.OrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID_LIST_QUEUE
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.wallet.chargewallet.CourierChargeWalletActivity
import kotlinx.android.synthetic.main.accept_order_details.*
import kotlinx.android.synthetic.main.activity_accept_order.*
import kotlinx.android.synthetic.main.activity_accept_order.extraStoreContainerHome
import kotlinx.android.synthetic.main.activity_accept_order.orderItemsContainer
import kotlinx.android.synthetic.main.activity_accept_order.rvOrderItems
import kotlinx.android.synthetic.main.activity_accept_order.tvLocationName
import kotlinx.android.synthetic.main.faq_parent.*
import kotlinx.android.synthetic.main.layout_order_price_range.*
import kotlinx.android.synthetic.main.order_payment_info.*
import kotlinx.android.synthetic.main.order_payment_info.view.*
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
    lateinit var acceptBinding: ActivityAcceptOrderBinding
    private var sheetBehavior: BottomSheetBehavior<*>? = null


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        orderId?.let { orderDetailsViewModel.getOrderDetails(it) }
        initMap()
        listenObserver()
        listenClicksListeners()
    }

    private fun listenClicksListeners() {
        btnAccept.setOnClickListener{
            orderDetailsViewModel.onAcceptOrder()?.observe(viewLifecycleOwner,{
                onOrderAccepted(it)
            })
        }

//        btnReject.setOnClickListener{
//            orderDetailsViewModel.onAcceptOrder()?.observe(viewLifecycleOwner,{
//                onOrderAccepted(it)
//            })
//        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        acceptBinding = ActivityAcceptOrderBinding.inflate(layoutInflater)
        return acceptBinding.root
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
                Status.SUCCESS -> {
                    hideDialogLoading()
                    displayReceivedOrder(result.data)
                }
                Status.ERROR -> {
                    hideDialogLoading()
                    result.message?.let { doToast(requireContext(), it, Toast.LENGTH_SHORT) }
                }
                Status.LOADING -> {
                    showDialogLoading()
                }
            }
        }

        orderDetailsViewModel.orderedCanceled.observe(viewLifecycleOwner,{
            if (it == orderDetailsViewModel.orderDetails?.id) {
                dismissOrderView()
                doToast(requireContext(),getText(R.string.order_cancelled).toString(),Toast.LENGTH_SHORT)
            }
        })

        orderDetailsViewModel.isStoreCanceled.observe(viewLifecycleOwner,{
            if (it == orderDetailsViewModel.orderDetails?.id) {
                dismissOrderView()
                doToast(requireContext(),getText(R.string.order_canceled_from_store).toString(),Toast.LENGTH_SHORT)
            }
        })

        orderDetailsViewModel.closeOrderBySystem.observe(viewLifecycleOwner,{
            if (it == orderDetailsViewModel.orderDetails?.id) {
                dismissOrderView()
                doToast(requireContext(),getText(R.string.order_cancelled_by_system).toString(),Toast.LENGTH_SHORT)
            }
        })

        orderDetailsViewModel.canAcceptOrder.observe(viewLifecycleOwner, {
            if (it.data == false)
                DisallowedToAcceptOrderDialog().showDialog(requireActivity()) {
                    CourierChargeWalletActivity.startChargeWallet(context)
                }
        })

    }


    private fun displayReceivedOrder(orderModel: OrderModel?) {
        sheetBehavior = BottomSheetBehavior.from(orderItemsContainer)
        setUIData(orderModel)
        updateMap()
    }


    private fun setUIData(orderModel: OrderModel?) {
        setOrderItemsAdapters(orderModel)
        setOrderInfo(orderModel)
        updateDistances(orderModel)
    }

    private fun setOrderInfo(orderModel: OrderModel?) {

        orderModel ?: return

        acceptBinding.orderPaymentInfo = orderModel.orderPaymentInfo


        (activity as MainActivity).setToolbarTitle(
            orderModel.orderNumber ?: getText(R.string.app_name).toString()
        )
        orderModel.orderPaymentInfo?.controlVisibilityContainers(
            cash_from_user_container, cash_to_store_container,
            estimated_cost_container, delimiter2
        )


        //// bind user ifo
        tvUserName.text = orderModel.buyerInfo?.fullName ?: getText(R.string.user_name)
        val clientProfilePic = imageIdentityURL + orderModel.buyerInfo?.profilePictureUrl
        Glide.with(requireContext()).load(clientProfilePic).error(R.drawable.user_default)
            .into(iv_user)

        //// bind store ifo
        tvStoreName.text = orderModel.store?.fullName ?: getText(R.string.store)
        val storeProfilePic = imageIdentityURL + orderModel.store?.profilePictureUrl
        Glide.with(requireContext()).load(storeProfilePic).error(R.drawable.user_default)
            .into(civStoreImage)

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
        tvProductsCount?.text = (orderModel.items?.size?:0.plus(orderModel.extraItems?.size?:0)).toString().plus(" ").plus(getText(R.string.items).toString())
    }

    private fun setOrderItemsAdapters(orderModel: OrderModel?) {
        if (orderModel?.isOrderFood() == true) {
            rvOrderItems?.adapter =
                orderModel.orderItemWithAdditionsList?.let {
                    FinalOrderDetailsAdapter(
                        it as MutableList<CustomOrderItemHandler>,
                        requireContext()
                    )
                }
        } else {
            val orderDetailsAdapter = OrderDetailsAdapter(
                orderModel?.items as ArrayList<OrderItemModel>,
                requireContext(),
                orderType = orderModel.orderType
                    ?: OrderType.NORMAL
            )
            rvOrderItems?.adapter = orderDetailsAdapter
        }

        if (!orderModel.extraItems.isNullOrEmpty()) {
            val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(
                orderModel.extraItems as ArrayList<OrderItemModel>, requireContext(),
                orderType = orderModel.orderType ?: OrderType.NORMAL
            )
            rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
            extraStoreContainerHome.visibility = View.VISIBLE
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
                addMarker(
                    currentLocation,
                    getString(R.string.you),
                    R.drawable.ic_shgardi_current_location
                )
                map?.animateCamera(
                    ShgardiLatLng(
                        currentLocation.latitude,
                        currentLocation.longitude
                    ), 13f
                )
                addMarkers(orderDetailsViewModel.orderDetails)
                updateDistances(orderDetailsViewModel.orderDetails)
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


    }


    private fun onOrderAccepted(it: Resource<String?>) {
        hideDialogLoading()
        it ?: return
        when (it.status) {
            Status.LOADING -> showDialogLoading()
            Status.SUCCESS -> {
                navigateToOrderProcess(it.data)
                MainActivity.sendRefreshOrderPanelBoradCast(context)
            }
            else -> {
                if (!checkInternet(requireContext())) {
                    showConfirmMessagDialog(getString(R.string.poorConnectionPleaseTryAgain)) {
                        acceptOrder()
                    }
                    return
                }
                if (orderDetailsViewModel.orderDetails?.id.isNullOrEmpty()) {
                    showOrderNotFoundError()
                    dismissOrderView()
                    return
                }
                it.message?.let {
                    activity?.let { it1 -> doToast(it1, it, Toast.LENGTH_LONG) }
                    dismissOrderView()
                    return
                }
                orderDetailsViewModel.getOrderDetails(orderDetailsViewModel.orderDetails?.id.orEmpty())
            }
        }
    }

    private fun dismissOrderView() {
        findNavController().popBackStack()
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


    private fun navigateToOrderProcess(orderId: String?) {
        val activity = activity
        findNavController().popBackStack()
        if (activity is MainActivity) {
            findNavController().navigate(R.id.order_process_graph, Bundle().apply {
                putString(EXTRA_ORDER_ID, orderId)
            })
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

    override val layoutRes: Int
        get() = R.layout.activity_accept_order


}