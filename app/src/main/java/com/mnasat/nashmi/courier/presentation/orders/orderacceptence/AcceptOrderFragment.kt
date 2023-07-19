package com.mnasat.nashmi.courier.presentation.orders.orderacceptence
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.content.res.AppCompatResources
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.AcceptOrderDetailsBinding
import com.mnasat.nashmi.courier.databinding.FragmentAcceptOrderBinding
import com.mnasat.nashmi.courier.databinding.NewOrderPaymentInfoBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.domain.usecases.orders.accept_order.AcceptOrderState
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSound
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.dialog.DialogTipsHint
import com.mnasat.nashmi.courier.presentation.disableacceptorder.DisallowedToAcceptOrderDialog
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.presentation.models.CustomOrderItemHandler
import com.mnasat.nashmi.courier.presentation.models.OrderItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.order_cancellation.OrderCancellationMessage
import com.mnasat.nashmi.courier.presentation.orderdetails.OrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID_LIST_QUEUE
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.chargewallet.presentation.ChargeWalletActivity
import com.shgardi.network.Status
import com.shgardi.shgardimap.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
open class AcceptOrderFragment : CourierLocationBaseFragment<FragmentAcceptOrderBinding>() {

    private lateinit var tvAddressDistance: TextView
    private lateinit var tvDistanceFromCourierToClient: TextView
    private lateinit var distanceFromCourierToClientLoading: ProgressBar
    private lateinit var addressDistanceLoading: ProgressBar
    private lateinit var tvPlaceDistance: TextView
    private lateinit var extraStoreContainerHome: ConstraintLayout
    private lateinit var rvExtraStoreItems: RecyclerView
    private lateinit var rvOrderItems: RecyclerView
    private lateinit var ll_integration_determined_later: LinearLayout
    private lateinit var ll_pickup_distance: LinearLayout
    private lateinit var tvProductsCount: TextView
    private lateinit var order_number: TextView
    private lateinit var shgardi_partner: TextView
    private lateinit var civStoreImage: ImageView
    private lateinit var civStoreImagePlaceHolder: ImageView
    private lateinit var tvStoreName: TextView
    private lateinit var iv_user: ImageView
    private lateinit var iv_userPlaceHolder: ImageView
    private lateinit var order_type_icon: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var cardview_order_type: CardView
    private lateinit var tvOrderType: TextView
    private lateinit var estimated_cost_container_2: LinearLayout
    private lateinit var cash_to_store_container_2: LinearLayout
    private lateinit var cash_from_user_container_2: LinearLayout
    private lateinit var orderItemsContainer: LinearLayout
    private lateinit var order_details_container: AcceptOrderDetailsBinding
    private lateinit var order_payment_info_container: NewOrderPaymentInfoBinding
    private lateinit var back: ImageView
    private lateinit var btnReject: Button
    private lateinit var btnAccept: Button
    private var acceptOrderJob: Job? = null
    private var map: IShgardiMap? = null
    private val orderDetailsViewModel: OrderDetailsViewModel by viewModels()
    protected lateinit var acceptBinding: FragmentAcceptOrderBinding
    private var sheetBehavior: BottomSheetBehavior<*>? = null
    protected var orderId: String? = null

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle
    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle
    private var chargeWalletResult: ActivityResultLauncher<Intent>? = null
    private val mainFragmentViewModel by activityViewModels<MainFragmentViewModel>()


    override val layoutRes: Int
        get() = R.layout.fragment_accept_order


    override fun initUI(savedInstanceState: Bundle?) {
        btnAccept = binding.orderDetailsContainer.btnAccept
        btnReject = binding.orderDetailsContainer.btnReject
        back = binding.back
        orderItemsContainer = binding.orderItemsContainer
        order_details_container = binding.orderDetailsContainer
        order_payment_info_container = order_details_container.orderPaymentInfoContainer
        cash_from_user_container_2 = order_payment_info_container.cashFromUserContainer2
        cash_to_store_container_2 = order_payment_info_container.cashToStoreContainer2
        estimated_cost_container_2 = order_payment_info_container.estimatedCostContainer2
        tvOrderType = binding.tvOrderType
        cardview_order_type = binding.cardviewOrderType
        order_type_icon = binding.orderTypeIcon
        tvUserName = order_details_container.tvUserName
        iv_userPlaceHolder = order_details_container.ivUserPlaceHolder
        iv_user = order_details_container.ivUser
        tvStoreName = order_details_container.tvStoreName
        civStoreImagePlaceHolder = order_details_container.civStoreImagePlaceHolder
        civStoreImage = order_details_container.civStoreImage
        tvProductsCount = binding.tvProductsCount
        order_number = binding.orderNumber
        shgardi_partner = binding.shgardiPartner
        ll_pickup_distance = order_details_container.llPickupDistance
        ll_integration_determined_later = order_details_container.llIntegrationDeterminedLater
        tvPlaceDistance = order_details_container.tvPlaceDistance
        addressDistanceLoading = order_details_container.addressDistanceLoading
        distanceFromCourierToClientLoading = order_details_container.distanceFromCourierToClientLoading
        tvDistanceFromCourierToClient = order_details_container.tvDistanceFromCourierToClient
        tvAddressDistance = order_details_container.tvAddressDistance
        rvOrderItems = binding.rvOrderItems
        rvExtraStoreItems = binding.rvExtraStoreItems
        extraStoreContainerHome = binding.extraStoreContainerHome
        acceptBinding = binding

        orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        orderId?.let { orderDetailsViewModel.getOrderDetails(it) }
        initMap()
        listenObserver()
        listenClicksListeners()
        chargeWalletResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {

        }
        initViewModel()
        initOrderAccepted()
        initOrderCancellation()
    }

    override fun onDestroy() {
        super.onDestroy()
        orderDetailsViewModel.onDestroyView()
    }

    private fun initViewModel() {
        orderDetailsViewModel.initView(orderId)
    }

    private fun initOrderCancellation() {
        lifecycleScope.launchWhenResumed {
            orderDetailsViewModel.orderCancellationStatus.collectLatest {
                Timber.e("orderCancellationStatus $it")
                it ?: return@collectLatest
                onOrderCancelled(it)
            }
        }
    }

    private fun initOrderAccepted() {
        lifecycleScope.launchWhenResumed {
            orderDetailsViewModel.driverAcceptOrderState.collectLatest {
                Timber.e("driverAcceptOrderState $it")
                it ?: return@collectLatest
                when (it) {
                    is AcceptOrderState.Loading -> showDialogLoading()
                    is AcceptOrderState.OrderNotFound -> orderNotFound()
                    is AcceptOrderState.OrderPickupNotFound -> orderPickupNotFound()
                    is AcceptOrderState.CourierBalanceLimitToAcceptOrder -> onCourierBalanceLessThantTheLimit(it)
                    is AcceptOrderState.AcceptOrderError -> acceptOrderError(it)
                    is AcceptOrderState.AcceptOrderSuccess -> onOrderAccepted(it)
                    is AcceptOrderState.CantGetWallet -> cantGetWallet(it)
                    is AcceptOrderState.CantGetLocation -> cantGetLocation(it)
                    is AcceptOrderState.Error -> showAnErrorOccured(it)
                    is AcceptOrderState.OrderNotInPickupRang -> orderNotInPickupRang(it)
                }
            }
        }
    }

    private fun orderNotInPickupRang(it: AcceptOrderState.OrderNotInPickupRang) {
        hideDialogLoading()
        showErrorMsgDialog(R.string.u_are_out_of_order_pickup_range)
    }

    private fun showAnErrorOccured(it: AcceptOrderState.Error) {
        hideDialogLoading()
        showErrorMsgDialog(R.string.anErrorOccured)
        dismissOrderView()
    }

    private fun cantGetLocation(it: AcceptOrderState.CantGetLocation) {
        hideDialogLoading()
        showErrorMsgDialog(R.string.cant_get_location)
    }

    private fun cantGetWallet(it: AcceptOrderState.CantGetWallet) {
        hideDialogLoading()
        DisallowedToAcceptOrderDialog().showDialog(requireActivity()) {
            ChargeWalletActivity.startActivityForResult(context, chargeWalletResult)
        }
    }

    private fun acceptOrderError(it: AcceptOrderState.AcceptOrderError) {
        hideDialogLoading()
        showErrorMsgDialog(it.acceptOrderResource.getErrorMessage(requireContext()))
    }

    private fun onCourierBalanceLessThantTheLimit(it: AcceptOrderState.CourierBalanceLimitToAcceptOrder) {
        hideDialogLoading()
       showErrorMsgDialog(R.string.cant_accept_for_wallet)
        DisallowedToAcceptOrderDialog().showDialog(requireActivity()) {
            ChargeWalletActivity.startActivityForResult(context,chargeWalletResult,  UserType.DRIVER.typeId )
        }
    }

    private fun orderPickupNotFound() {
        hideDialogLoading()
        //showErrorMsgDialog(R.string.order_pickup_location_not_found)
    }

    private fun orderNotFound() {
        hideDialogLoading()
        toast(R.string.orderNotFound)
    }

    private fun listenClicksListeners() {
        btnAccept.setOnClickListener {
            ClickUtills.canClick {
                acceptOrder()
            }
        }

        btnReject.setOnClickListener {
            ClickUtills.canClick {
                doDismissOrder()
            }
        }

        back.setOnClickListener {
            ClickUtills.canClick {
                dismissOrderView()
            }
        }

        order_payment_info_container.diamondContainer.setOnClickListener {
            DialogTipsHint().showDialog(requireActivity())
        }

    }

    open fun onOrderDismissed() {
        runningShiftSingle.refreshActiveShifts()
        dismissOrderView()
    }

    private fun doDismissOrder() {
        orderDetailsViewModel.dismissOrder(orderId)
        onOrderDismissed()
    }

    private fun listenObserver() {
        orderDetailsViewModel.orderDetailsResult.observe(viewLifecycleOwner) { result ->
            when (result.status) {
                Status.SUCCESS -> {
                    order_details_container.acceptOrderDataContainer.isVisible = true
                    order_details_container.acceptLoadingShimmer.root.isVisible = false
                    displayReceivedOrder(result.data)
                }
                Status.LOADING -> {
                    order_details_container.acceptOrderDataContainer.isVisible = false
                    order_details_container.acceptLoadingShimmer.root.isVisible = true
                }
                else -> {
                    order_details_container.acceptOrderDataContainer.isVisible = true
                    order_details_container.acceptLoadingShimmer.root.isVisible = false
                    dismissOrderView()
                    doToast(
                        requireContext(),
                        result.message ?: getText(R.string.orderNotFound).toString(),
                        Toast.LENGTH_SHORT
                    )
                    refreshOrderPanel()
                }
            }
        }

    }


    private fun onOrderCancelled(orderCancellationStatus: OrderCancellationStatus) {
        val stringRes =  OrderCancellationMessage().getCancelMessage(orderCancellationStatus)
        showErrorMsgDialog(stringRes)
        dismissOrderView()
    }

    private fun onOrderRemovedFromQueue(it: String?) {
        if (it != orderDetailsViewModel.orderDetails?.id)
            return
        AssigningSound.stop(it)
        doToast(
            requireContext(),
            getText(R.string.order_assigned_to_another_driver).toString(),
            Toast.LENGTH_SHORT
        )
        dismissOrderView()
    }

    private fun refreshOrderPanel() {
        orderDetailsViewModel.refreshCurrentOrders()
    }


    private fun displayReceivedOrder(orderModel: OrderModel?) {
        sheetBehavior = BottomSheetBehavior.from(orderItemsContainer)
        sheetBehavior?.isDraggable = true
        setUIData(orderModel)
    }

    private fun setUIData(orderModel: OrderModel?) {
        orderModel ?: return
        setOrderItemsAdapters(orderModel)
        setOrderInfo(orderModel)
        detectCurrentLocation(orderModel)
    }

    private fun detectCurrentLocation(orderModel: OrderModel) {
        try {
            val lastLocation = updateDriverLocationSingle.getLastLocation()
            if (lastLocation == null) {
                getCurrentLocation {
                    when (it.status) {
                        Status.LOADING -> {
                        }
                        Status.SUCCESS -> {
                            val location = it.data
                            if (location == null) {
                                showLocationError()
                                return@getCurrentLocation
                            }
                            updateDistances(orderModel, location)
                            addMarkers(orderModel, location)
                        }
                        else -> showLocationError()
                    }
                }
            } else {
                updateDistances(orderModel, lastLocation)
                addMarkers(orderModel, lastLocation)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun setOrderInfo(orderModel: OrderModel?) {

        orderModel ?: return
        acceptBinding.orderPaymentInfo = orderModel.orderPaymentInfo
        orderModel.orderPaymentInfo?.controlVisibilityContainers(
            cash_from_user_container_2, cash_to_store_container_2,
            estimated_cost_container_2
        )

        ////set order type info
        val orderTypeTheme = OrderTypeTheme(orderModel.orderType ?: OrderType.FOOD)
        tvOrderType.text = context?.getString(orderTypeTheme.stringText)
        cardview_order_type.background =
            (AppCompatResources.getDrawable(requireContext(), orderTypeTheme.normalBackGround))
        order_type_icon.setImageResource(orderTypeTheme.drawableStart)


        //// bind user ifo
        tvUserName.text = orderModel.buyerInfo?.fullName ?: getText(R.string.user_name)
        val clientProfilePic = orderModel.buyerInfo?.profilePictureUrl?.let {
            imageIdentityURL + it
        }

        Timber.d("Full profilePictureUrl $clientProfilePic")
        clientProfilePic.apply {
            if (isNullOrEmpty()) {
                iv_userPlaceHolder.visibility = View.VISIBLE
            } else {
                iv_user.visibility = View.VISIBLE
                Glide.with(requireContext()).load(clientProfilePic)
                    .error(R.drawable.ic_user_orange)
                    .into(iv_user)
            }
        }

        //// bind store ifo
        tvStoreName.text = orderModel.pickupLocationDetails ?: getText(R.string.store)
        val storeProfilePic = orderModel.store?.profilePictureUrl?.let {
            imageIdentityURL + it
        }
        storeProfilePic.apply {
            if (isNullOrEmpty()) {
                civStoreImagePlaceHolder.visibility = View.VISIBLE
            } else {
                civStoreImage.visibility = View.VISIBLE
                Glide.with(requireContext()).load(storeProfilePic)
                    .error(R.drawable.ic_store_red)
                    .into(civStoreImage)
            }
        }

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
        orderModel ?: return
        if (orderModel.isOrderFood()) {
            rvOrderItems.adapter =
                orderModel.orderItemWithAdditionsList?.let {
                    FinalOrderDetailsAdapter(
                        it as MutableList<CustomOrderItemHandler>,
                        requireContext()
                    )
                }
        } else {
            val orderDetailsAdapter = OrderDetailsAdapter(
                (orderModel.items as? ArrayList<OrderItemModel>) ?: ArrayList(),
                requireContext(),
                orderType = orderModel.orderType ?: OrderType.NORMAL
            )
            rvOrderItems.adapter = orderDetailsAdapter
        }

        if (!orderModel.extraItems.isNullOrEmpty()) {
            val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(
                (orderModel.extraItems as? ArrayList<OrderItemModel>) ?: ArrayList(),
                requireContext(),
                orderType = orderModel.orderType ?: OrderType.NORMAL
            )
            rvExtraStoreItems.adapter = extraStoreOrderDetailsAdapter
            extraStoreContainerHome.visibility = View.VISIBLE
            rvExtraStoreItems.visibility = View.VISIBLE
        }
    }


    @SuppressLint("SetTextI18n")
    private fun updateDistances(orderModel: OrderModel, location: ShgardiLatLng) {
        try {
            tvPlaceDistance.text =
                orderModel.getFromStoreToClientDistanceFormat()//round(distanceToPickup, 1).toString()
            location.let { it1 ->
                //ADD DISTANCE FROM COURIER TO STORE
                addressDistanceLoading.gone()
                tvAddressDistance.text = orderModel.getFromCourierToStoreDistanceFormat(it1)

                //ADD DISTANCE FROM COURIER TO USER
                distanceFromCourierToClientLoading.gone()
                tvDistanceFromCourierToClient.text =
                    orderModel.getFromCourierToClientDistanceFormat(it1)//round(distanceToPickup, 1).toString()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    open fun acceptOrder() {
        orderDetailsViewModel.onAcceptOrder()
    }


    private fun onOrderAccepted(acceptOrderState: AcceptOrderState.AcceptOrderSuccess) {
        hideDialogLoading()
        mainFragmentViewModel.openRunningOrders()
        refreshOrderPanel()
        navigateToOrderProcess(acceptOrderState.orderId)
    }

    open fun dismissOrderView() {
        try {
            if (isAdded.not()) return
            findNavController().popBackStack()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }


    private fun addMarkers(orderModel: OrderModel, location: ShgardiLatLng) {
        try {
            map?.clear()

            // courier marker
            addMarker(
                location,
                getString(R.string.you),
                R.drawable.ic_driver_yellow
            )
            map?.animateCamera(
                ShgardiMapLatLng(
                    location.latitude,
                    location.longitude
                ), 13f
            )

            //store marker
            val storeLocation = ShgardiLatLng(
                orderModel.pickupLocation?.latitude ?: 0.0,
                orderModel.pickupLocation?.longitude ?: 0.0
            )
            addMarker(storeLocation, getString(R.string.store), R.drawable.ic_store_red)

            //client marker
            val clientLocation = ShgardiLatLng(
                orderModel.dropOffLocation?.latitude ?: 0.0,
                orderModel.dropOffLocation?.longitude ?: 0.0
            )

            addMarker(clientLocation, getString(R.string.client), R.drawable.ic_user_orange)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }


    private fun addMarker(location: ShgardiLatLng, title: String, icon: Int) {
        val marker = ShgardiMarketOption().position(
            ShgardiMapLatLng(location.latitude, location.longitude)
        )
        marker.title(title)
        marker.icon(icon)
        try {
            map?.addMarker(marker)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    open fun navigateToOrderProcess(orderId: String?) {
        val activity = requireActivity()
        (activity as? MainActivity)?.popStackThenNavigateToNewOrderProcess(orderId)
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


}