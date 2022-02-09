package com.mnasat.nashmi.courier.presentation.orders.orderacceptence

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.*
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentAcceptOrderBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.disableacceptorder.DisallowedToAcceptOrderDialog
import com.mnasat.nashmi.courier.presentation.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.models.CustomOrderItemHandler
import com.mnasat.nashmi.courier.presentation.models.OrderItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.orderdetails.OrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.wallet.chargewallet.CourierChargeWalletActivity
import com.mnasat.nashmi.courier.visible
import com.mnasat.nashmi.courier.visibleIf
import kotlinx.android.synthetic.main.accept_order_details.*
import kotlinx.android.synthetic.main.fragment_accept_order.*
import kotlinx.android.synthetic.main.item_queue_order.view.*
import kotlinx.android.synthetic.main.order_payment_info.*
import kotlinx.android.synthetic.main.order_payment_info.view.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*


class AcceptOrderFragment : BaseFragment() {

    private var map: IShgardiMap? = null
    val mapOrderDetailsViewModel by sharedViewModel<MapOrderDetailsViewModel>()
    private var currentLatLng: ShgardiLatLng? = null
    val orderDetailsViewModel: OrderDetailsViewModel by viewModel()
    lateinit var acceptBinding: FragmentAcceptOrderBinding
    private var sheetBehavior: BottomSheetBehavior<*>? = null
    private var isOneToOneAssigning: Boolean = false
    private var oneToOneCount: Int = 0


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as MainActivity).showOrHideToolbar(false)
        getCourierCurrentLocation()
        val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        orderId?.let { orderDetailsViewModel.getOrderDetails(it) }
        detectCurrentLocation()
        initMap()
        listenObserver()
        listenClicksListeners()
        checkOneToOneAssigning()
    }

    private fun checkOneToOneAssigning() {
        arguments?.getBoolean(ORDER_IS_ONE_TO_ONE_ASSIGNING)?.let { isOneToOne ->
            isOneToOneAssigning = isOneToOne
            acceptBinding.back.visibleIf(!isOneToOne)
            acceptBinding.oneToOneCounter.apply {
                if (!isOneToOne)
                    return@apply

                oneToOneCount = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0
                seekbar.max = oneToOneCount
                count.text = oneToOneCount.toString()
                root.visible()

                lifecycleScope.launch {
                    while (true) {
                        if (oneToOneCount <= 0) {
                            back()
                            return@launch
                        }

                        seekbar.progress = oneToOneCount
                        oneToOneCount--
                        count.text = oneToOneCount.toString()
                        delay(1000)
                    }
                }
            }
        }
    }


    private fun getCourierCurrentLocation() {
        getLocationBuilder()?.addOnError {
            dismissOrderView()
        }?.addOnSuccess { location ->
            location ?: dismissOrderView()
            val currentLocation =
                ShgardiLatLng(location?.latitude ?: 0.0, location?.longitude ?: 0.0)
            currentLatLng = currentLocation
        }?.getLocation()
    }

    private fun listenClicksListeners() {
        btnAccept.setOnClickListener {
            acceptOrder()
        }

        btnReject.setOnClickListener {
            dismissOrderView()
        }

        back.setOnClickListener {
            dismissOrderView()
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        initLocation()
        acceptBinding = FragmentAcceptOrderBinding.inflate(layoutInflater)
        return acceptBinding.root
    }

    private fun back() {
        (activity as MainActivity).navController.popBackStack()
    }

    private fun listenObserver() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (isOneToOneAssigning)
                return@addCallback

            back()
        })

        orderDetailsViewModel.orderDetailsResult.observe(viewLifecycleOwner, { result ->
            when (result.status) {
                Status.SUCCESS -> {
                    hideDialogLoading()
                    displayReceivedOrder(result.data)
                }
                Status.ERROR -> {
                    hideDialogLoading()
                    dismissOrderView()
                    doToast(
                        requireContext(),
                        result.message ?: getText(R.string.orderNotFound).toString(),
                        Toast.LENGTH_SHORT
                    )
                    refreshOrderPanel()
                }
                Status.LOADING -> {
                    showDialogLoading()
                }
            }
        })
        orderDetailsViewModel.orderedCanceled.observe(viewLifecycleOwner, {
            it ?: return@observe
            if (it == orderDetailsViewModel.orderDetails?.id) {
                dismissOrderView()
                doToast(
                    requireContext(),
                    getText(R.string.order_cancelled).toString(),
                    Toast.LENGTH_SHORT
                )
            }
        })


        orderDetailsViewModel.isStoreCanceled.observe(viewLifecycleOwner, {
            it ?: return@observe
            if (it == orderDetailsViewModel.orderDetails?.id) {
                dismissOrderView()
                doToast(
                    requireContext(),
                    getText(R.string.order_canceled_from_store).toString(),
                    Toast.LENGTH_SHORT
                )
            }
        })

        orderDetailsViewModel.closeOrderBySystem.observe(viewLifecycleOwner, {
            it ?: return@observe
            if (it == orderDetailsViewModel.orderDetails?.id) {
                dismissOrderView()
                doToast(
                    requireContext(),
                    getText(R.string.order_cancelled_by_system).toString(),
                    Toast.LENGTH_SHORT
                )
            }
        })

        orderDetailsViewModel.socketErrorLiveData.observe(viewLifecycleOwner, {
            it ?: return@observe
            hideDialogLoading()
            dismissOrderView()
            showErrorToast(requireActivity(), it, Toast.LENGTH_LONG)
        })

        orderDetailsViewModel.canAcceptOrderLiveData.observe(viewLifecycleOwner, {
            it ?: return@observe
            when (it.status) {
                Status.ERROR -> {
                    hideDialogLoading()
                    DisallowedToAcceptOrderDialog().showDialog(requireActivity()) {
                        CourierChargeWalletActivity.startChargeWallet(context)
                    }
                }
                Status.LOADING -> showDialogLoading()
            }
        })

        orderDetailsViewModel.orderAcceptedLiveData.observe(viewLifecycleOwner, acceptObserver)
    }

    private fun refreshOrderPanel() {
        MainActivity.sendRefreshOrderPanelBoradCast(requireContext())
    }


    private fun displayReceivedOrder(orderModel: OrderModel?) {
        sheetBehavior = BottomSheetBehavior.from(orderItemsContainer)
        sheetBehavior?.isDraggable = false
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
        orderModel.orderPaymentInfo?.controlVisibilityContainers(
            cash_from_user_container, cash_to_store_container,
            estimated_cost_container, delimiter2
        )

        payment_statues.visibility = View.GONE

        ////set order type info
        val orderTypeTheme = OrderTypeTheme(orderModel.orderType ?: OrderType.FOOD)
        tvOrderType.text = context?.getString(orderTypeTheme.stringText)
        cardview_order_type.background =
            (AppCompatResources.getDrawable(requireContext(), orderTypeTheme.normalBackGround))
        order_type_icon.setImageResource(orderTypeTheme.drawableStart)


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

        shgardi_partner.text = orderModel.getOrderTitle(orderModel.orderType ?: 0, requireContext())
            ?: orderModel.pickupGeoLocation
        order_number.text = orderModel.orderNumber


        // todo handle for order merchant
        if (orderModel.orderType == OrderType.MERCHANT) {
            if (orderModel.deliveryFeeR == 0.0 && orderModel.distanceTimesR == 0.0) {
                hidePickUpDistance()
            }
        }

        if (orderModel.orderType == OrderType.INTEGRATION) {
            hidePickUpDistance()
        }

        tvAddressDistance?.text = orderModel.getFromCourierToStoreDistanceFormat(currentLatLng)
        tvProductsCount?.text =
            ((orderModel.items?.size ?: 0) + (orderModel.extraItems?.size ?: 0)).toString()
                .plus(" ").plus(getText(R.string.items).toString())

        acceptBinding.orderDetailsContainer.apply {
            llDistanceTo.isVisible = orderModel.orderType in listOf(
                OrderType.GROCERY,
                OrderType.SERVE,
                OrderType.PHARMACY
            )
            llDistanceFromTo.isVisible = orderModel.orderType !in listOf(
                OrderType.GROCERY,
                OrderType.SERVE,
                OrderType.PHARMACY
            )

            tvOrderNearest.isVisible =
                orderModel.orderType in listOf(OrderType.GROCERY, OrderType.PHARMACY)

            if (orderModel.orderType == OrderType.GROCERY) tvOrderNearest.text =
                requireContext().getString(R.string.order_from_nearest_gorcery)

        }

    }

    private fun hidePickUpDistance() {
        ll_pickup_distance.visibility = View.GONE
        ll_integration_determined_later.visibility = View.VISIBLE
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
        getLocationBuilder()?.addOnSuccess { location ->
            location?.let {
                currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
            }
        }?.getLocation()
    }

    private fun acceptOrder() {
        orderDetailsViewModel.onAcceptOrder()
    }

    val acceptObserver: androidx.lifecycle.Observer<Resource<String>> =
        androidx.lifecycle.Observer<Resource<String>> {
            it ?: return@Observer
            onOrderAccepted(it)
        }

    private fun onOrderAccepted(it: Resource<String?>) {
        it ?: return
        when (it.status) {
            Status.LOADING -> showDialogLoading()
            Status.SUCCESS -> {
                hideDialogLoading()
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
        if (isAdded.not()) return
        findNavController().popBackStack()
    }


    private fun addMarkers(orderModel: OrderModel?) {
        orderModel ?: return

        // courier marker
        addMarker(
            currentLatLng!!,
            getString(R.string.you),
            R.drawable.ic_shgardi_current_location
        )
        map?.animateCamera(
            ShgardiLatLng(
                currentLatLng?.latitude!!,
                currentLatLng?.longitude!!
            ), 13f
        )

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
        val activity = requireActivity()
        if (activity is MainActivity)
            activity.popStackThenNavigateToNewOrderProcess(orderId)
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
            }
        })
    }

    override val layoutRes: Int
        get() = R.layout.fragment_accept_order


    override fun onDestroy() {
        super.onDestroy()
        (activity as MainActivity).showOrHideToolbar(true)
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbar(false)
    }
}