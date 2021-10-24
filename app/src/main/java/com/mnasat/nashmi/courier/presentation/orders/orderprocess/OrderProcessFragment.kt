package com.mnasat.nashmi.courier.presentation.orders.orderprocess


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.huawei.map_handler.*
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.bumptech.glide.Glide
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
import com.mnasat.nashmi.courier.presentation.changedriverstatus.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.presentation.dialog.ClientWalletInfoDialog
import com.mnasat.nashmi.courier.presentation.dialog.ConfirmOrderFromPartnerDialog
import com.mnasat.nashmi.courier.presentation.dialog.InfoDialog
import com.mnasat.nashmi.courier.presentation.dialog.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.presentation.home.map.LocationDeterminedLaterDialog
import com.mnasat.nashmi.courier.presentation.listeners.ChangeStatusBtnBehavior
import com.mnasat.nashmi.courier.presentation.listeners.OrderStepViewHandler
import com.mnasat.nashmi.courier.presentation.listeners.OrderTypeView
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_order_process.*
import kotlinx.android.synthetic.main.layout_order_is_ready.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*
import kotlinx.android.synthetic.main.layout_recycler_order_details.*
import kotlinx.android.synthetic.main.normal_order_proccess_layout.*
import kotlinx.android.synthetic.main.order_process_courier_actions.*
import kotlinx.android.synthetic.main.order_process_details.*
import kotlinx.android.synthetic.main.order_process_direction.*
import kotlinx.android.synthetic.main.system_integration_order_proccess_layout.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3
const val CURRENT_LOCATION_MARKER = 1


class OrderProcessFragment : CourierAppBaseAFragment<FragmentOrderProcessBinding>(),
    ShgardiOnMapReadyCallback, ChangeDriverStatusCustomDialog.ChangeStatusListener,
    View.OnClickListener, GoogleMap.OnInfoWindowClickListener {

    private var isCanceld: Boolean = false
    val chatUnreadMessagesEventSingle by inject<ChatUnreadMessagesEventSingle>()

    private var startForResult: ActivityResultLauncher<Intent>? = null
    private var map: IShgardiMap? = null
    private var oldLocationLat: Double? = null
    private var oldLocationLong: Double? = null
    private var pickupItemLocation: LatLng? = null
    private var dropOffItemLocation: LatLng? = null
    private var storeMarker: IShgardiMarker? = null
    private var userMarker: IShgardiMarker? = null
    private var nashmiMarker: IShgardiMarker? = null
    private var mainActivity: MainActivity? = null
    private var confirmOrderFromPartnerDialog: ConfirmOrderFromPartnerDialog? = null

    private var shownUponFirstLaunch = false

    /*------START ORDER STATE OBJECTS */
    /*Order Acceptance*/
    val orderAcceptanceViewHandler = object : OrderStepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")
            if (!isAdded || isDetached) return
            //Set Step Number to 1
            setStepNember(1)

            changeStatusBtnBehavior = defaultChangeStatusBtnBehavior

        }
    }



    /*Order Pickup 4*/
    val orderPickupViewHandler = object : OrderStepViewHandler {
        override fun update(order: OrderModel?) {

            if (!isAdded || isDetached) return

            Timber.e("orderstatus ${order?.orderStatus}")

            //Set Step Number to 2
            setStepNember(2)

            changeStatusBtnBehavior = object : ChangeStatusBtnBehavior {
                override fun onClick() {

                    when (order?.orderType) {
                        OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                            // todo check if invoice is needed and already issued or not and do toast
                            if ((order.priceR ?: -1.0) > -1)
                                defaultChangeStatusBtnBehavior?.onClick()
                            else
                                navigatToPutPriceFragment(order)

                        }
                        OrderType.FOOD.type -> {
                            defaultChangeStatusBtnBehavior?.onClick()
                        }

                        else -> {
                            defaultChangeStatusBtnBehavior?.onClick()

                        }
                    }
                }

            }
        }
    }

    private fun navigatToPutPriceFragment(order: OrderModel) {

        val activity = activity
        if (activity is MainActivity)
            activity.navigateToPutPriceFragment(order.id, startForResult)
    }

    /*Order Delivering 5*/
    val orderDeliveringViewHandler = object : OrderStepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")
            if (!isAdded || isDetached) return
            //Set Step Number to 3
            setStepNember(3)

            changeStatusBtnBehavior = object : ChangeStatusBtnBehavior {
                override fun onClick() {

                    order?.id?.let {
                        orderProcessViewModel.orderRepo.callGerOrderDetails(it)
                            .observe(viewLifecycleOwner, Observer {
                                hideDialogLoading()

                                it ?: return@Observer

                                when (it.status) {
                                    Status.LOADING -> showDialogLoading()
                                    Status.SUCCESS -> {

                                        val order = it.data


                                        if (order?.isPaid == false && order.paymentType != PaymentType.Cash) {
                                            doToast(
                                                requireContext(),
                                                getString(R.string.ask_customer_to_pay)
                                            )
                                            return@Observer
                                        }

                                        if (order?.isDelivered == false && order.paymentType != PaymentType.Cash) {
                                            OrderAlertConfirmOrderDialog(requireContext()).showDialog(
                                                object :
                                                    OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
                                                    override fun onDialogConfirmed() {
                                                        orderProcessViewModel.invokeShowUserConfirmed(
                                                            order
                                                        )
                                                    }
                                                })
                                            return@Observer
                                        }


                                        // finish order in type integration
                                        if (order?.orderType == OrderType.INTEGRATION.type) {
                                            defaultChangeStatusBtnBehavior?.onClick()
                                            return@Observer
                                        }


                                        getCurrentLocation {
                                            if (!isAdded || isDetached) return@getCurrentLocation
                                            it ?: return@getCurrentLocation

                                            if (isLatLngEmptyOrNull(
                                                    LatLng(
                                                        order?.dropOffLocation?.latitude
                                                            ?: 0.0,
                                                        order?.dropOffLocation?.longitude
                                                            ?: 0.0
                                                    )
                                                )
                                                || isLatLngEmptyOrNull(
                                                    LatLng(
                                                        order?.dropOffLocation?.latitude
                                                            ?: 0.0,
                                                        order?.dropOffLocation?.longitude
                                                            ?: 0.0
                                                    )
                                                )
                                                || isLatLngEmptyOrNull(
                                                    LatLng(
                                                        it.latitude,
                                                        it.longitude
                                                    )
                                                )
                                            )
                                                return@getCurrentLocation

                                            if (!isDriverInRange(
                                                    it.latitude,
                                                    it.longitude,
                                                    order?.dropOffLocation?.latitude,
                                                    order?.dropOffLocation?.longitude
                                                )
                                                && order?.orderType in listOf(
                                                    OrderType.SYSTEM_INTEGRATION.type,
                                                    OrderType.SYSTEM_INTEGRATION_CASH.type,
                                                    OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
                                                    OrderType.SYSTEM_INTEGRATION_SILENT.type
                                                )
                                            ) {
                                                doToast(
                                                    requireActivity(),
                                                    getString(R.string.change_status_customer)
                                                )
                                                return@getCurrentLocation
                                            }
                                            defaultChangeStatusBtnBehavior?.onClick()
                                        }


                                    }
                                    else -> context?.let { it1 ->
                                        doToast(
                                            it1,
                                            it.message ?: getString(R.string.anErrorOccured)
                                        )
                                    }
                                }

                            })
                    }
                }
            }
        }
    }

    /*Order Delivering*/
    val orderDeliveredViewHandler = object : OrderStepViewHandler {
        override fun update(order: OrderModel?) {
            if (!isAdded || isDetached) return
            Timber.e("orderstatus ${order?.orderStatus}")

            //Set Step Number to 4
            setStepNember(4)


        }
    }

    /*----------END ORDER STATE OBJECTS*/

    /*ORDER TYPES */
    /*NORMAL*/
    val orderNormalViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {

        }

    }

    /*PACKAGE*/
    val orderPackageViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
        }

    }

    /*SYSTEM INTEGRATION*/
    val orderSystemIntegrationViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
        }

    }

    /* SYSTEM INTEGRATION SILENT*/
    val orderSystemIntegrationSilent = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            ib_chat_driver_order_process.visibility = View.GONE

        }

    }
    /* SYSTEM INTEGRATION CASH SILENT*/

    val orderSystemIntegrationCashSilent = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            ib_chat_driver_order_process.visibility = View.GONE


        }

    }

    /*SERVE*/
    val orderServeViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

        }
    }

    /*SEARCH*/
    val orderSearchiewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

        }

    }


    /*MERCHANT*/
    val orderMerchantViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            includeOrderReady.visibility = View.VISIBLE

            tvStoreReceivableOrderReady.text = if ((order?.storeReceivablesR
                    ?: 0.0) > 0.0
            ) order?.storeReceivablesR?.toString() else "0"


        }

    }


    /*GROCERY*/
    val orderGroceryViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

            cv_info_process_order.visibility =
                if (order?.isPaid == true || order?.isDelivered == true) View.GONE else View.VISIBLE
            tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)

            hideStoreMapIcon()
        }

    }


    /*PHARMACY*/
    val orderPharamacyViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

            cv_info_process_order.visibility =
                if (order?.isPaid == true || order?.isDelivered == true) View.GONE else View.VISIBLE

            tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)

            hideStoreMapIcon()
        }

    }

    /*INTEGRATION*/
    val orderIntegrationViewHandler = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            cv_info_process_order.visibility = View.GONE
            ib_chat_driver_order_process.setImageResource(R.drawable.new_iv_whatsapp)


        }

    }


    val orderFoodViewHolder = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            selectColorsBasedOnOrderType(
                R.drawable.order_process_jasper_header,
                R.drawable.cornered_selective_yellow
            )
            binding.btnChangeStatus.background =
                ContextCompat.getDrawable(requireContext(), R.drawable.process_order_bg_btn_orange)
        }

    }

    val orderSysIntegCash = object : OrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
           // setIntegrationColors()
        }

    }


    private fun hideStoreMapIcon() {
        linearStoreGoogleMap?.visibility = View.GONE
    }

    private fun hideClientMapIcon() {
        linearClientGoogleMap?.visibility = View.GONE
    }

    private fun showClientMapIcon() {
        linearClientGoogleMap?.visibility = View.VISIBLE
    }


    val orderStepsMap = HashMap<OrderStateEnum, OrderStepViewHandler>().apply {
        put(OrderStateEnum.DriverAssigned, orderAcceptanceViewHandler)
        put(OrderStateEnum.PICKUP, orderPickupViewHandler)
        put(OrderStateEnum.DELIVERING, orderDeliveringViewHandler)
        put(OrderStateEnum.DELIVERED, orderDeliveredViewHandler)
    }

    val orderTypesMap = HashMap<OrderType, OrderTypeView>().apply {
        put(OrderType.NORMAL, orderNormalViewHandler)
        put(OrderType.PACKAGE, orderPackageViewHandler)
        put(OrderType.SERVE, orderServeViewHandler)
        put(OrderType.SYSTEM_INTEGRATION, orderSystemIntegrationViewHandler)
        put(OrderType.SEARCH, orderSearchiewHandler)
        put(OrderType.MERCHANT, orderMerchantViewHandler)
        put(OrderType.GROCERY, orderGroceryViewHandler)
        put(OrderType.PHARMACY, orderPharamacyViewHandler)
        put(OrderType.INTEGRATION, orderIntegrationViewHandler)
        put(OrderType.FOOD, orderFoodViewHolder)
        put(OrderType.SYSTEM_INTEGRATION_CASH, orderSysIntegCash)
        put(OrderType.SYSTEM_INTEGRATION_SILENT, orderSystemIntegrationSilent)
        put(OrderType.SYSTEM_INTEGRATION_CASH_SILENT, orderSystemIntegrationCashSilent)
    }

    private fun finishOrder(order: OrderModel?) {
        orderProcessViewModel.finishOrder()
        mainActivity?.showDialogRating(order)
        mainActivity?.onBackPressed()
    }


    private fun selectColorsBasedOnOrderType(containerBgColor: Int, btnBgColor: Int) {
        orderItemsContainer.background =
            ContextCompat.getDrawable(requireActivity(), containerBgColor)
        btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), btnBgColor)
    }


    var defaultChangeStatusBtnBehavior: ChangeStatusBtnBehavior? =
        object : ChangeStatusBtnBehavior {
            override fun onClick() {

                val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

                changeDriverStatusCustomDialog.showDialog(
                    requireActivity(),
                    object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                        override fun changeStatus(id: Int) {
                            orderProcessViewModel.changeState()
                        }

                        override fun onUpdateOrderCanceled() {}
                    })

            }
        }

    /*Change status btn behavoir*/
    var changeStatusBtnBehavior: ChangeStatusBtnBehavior? = defaultChangeStatusBtnBehavior


    private fun initializeOrderProcessView(data: AbstractOrderStep?) {


        initOrderOnMap(data?.orderModel)

        data?.orderModel?.let { initOrderItems(it) }

        data?.orderModel?.let { assignViews(it) }

        data?.orderModel?.let { initFloatingLayout(it) }

    }

    private fun initFloatingLayout(model: OrderModel) {


        if (isLatLngEmptyOrNull(
                LatLng(
                    model.dropOffLocation?.latitude
                        ?: 0.0, model.dropOffLocation?.longitude ?: 0.0
                )
            )
        )
            hideClientMapIcon()
        else
            showClientMapIcon()

    }

    private fun initOrderOnMap(orderModel: OrderModel?) {


        map ?: return

        orderModel ?: return

        if (orderModel.orderType == OrderType.INTEGRATION.type)
            addStoreMarker(orderModel, R.drawable.bask)
        else
            addStoreMarker(orderModel, R.drawable.bitmap_store_new)

        addUserMarker(orderModel)

        animateToAvailableMarkers()

    }

    private fun addStoreMarker(order: OrderModel?, icon: Int) {

        storeMarker?.remove()

        order ?: return

        val storeLatLng = ShgardiLatLng(
            order.pickupLocation?.latitude
                ?: 0.0, order.pickupLocation?.longitude ?: 0.0
        )


        if (!isShgardiLatLngEmpty(storeLatLng)) {
            val markerOptions = ShgardiMarketOption().position(storeLatLng)
            markerOptions.title(getString(R.string.pick_up))
            markerOptions.icon(icon, requireActivity())
            try {
                storeMarker = map?.addMarker(markerOptions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun addUserMarker(order: OrderModel?) {

        userMarker?.remove()

        order ?: return

        val userLatLng = ShgardiLatLng(
            order.dropOffLocation?.latitude
                ?: 0.0, order.dropOffLocation?.longitude ?: 0.0
        )

        if (!isShgardiLatLngEmpty(userLatLng)) {
            val markerOptions = ShgardiMarketOption().position(userLatLng)
            markerOptions.title(getString(R.string.drop_off))
            markerOptions.icon(R.drawable.bitmap_user, requireActivity())

            try {
                userMarker = map?.addMarker(markerOptions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun animateToAvailableMarkers() {

        getCurrentLocation {
            try {
                if (!isAdded || isDetached) return@getCurrentLocation
                it ?: return@getCurrentLocation
                val myLatLng = ShgardiLatLng(it.latitude, it.longitude)
                if (!isShgardiLatLngEmpty(myLatLng))
                    map?.animateCamera(myLatLng, 13f)

                // todo add latlng bounds
                /* if (!isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                 ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                         || !isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                 ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                         || !isLatLngEmptyOrNull(myLatLng))
                     map?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150))*/

            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }

    }

    private fun setStepNember(step: Int) {
        step_view_order_process.go(step, true)
    }


    private fun assignViews(order: OrderModel) {


        ibIssueInvoice.visibility = if (needInvoice()) View.VISIBLE else View.GONE

        if (order.orderType in listOf(
                OrderType.SYSTEM_INTEGRATION.type,
                OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
                OrderType.SYSTEM_INTEGRATION_CASH.type,
                OrderType.SYSTEM_INTEGRATION_SILENT.type
            )
        ) {

            include_normal.visibility = View.GONE
            include_system.visibility = View.VISIBLE
            setIntegrationDetails(order)
        }

        ib_chat_driver_order_process.visibility = if (order.orderType in listOf(
                OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
                OrderType.SYSTEM_INTEGRATION_SILENT.type
            )
        ) View.GONE else View.VISIBLE

        (activity as MainActivity).showOrHideNotificationButton(false)
        (activity as MainActivity).setToolbarTitle(
            order.orderNumber ?: "",
            18f
        )
        binding.includeNormal.tvOrderCostDriverProcess.text =
            if (order.orderType == OrderType.FOOD.type) order.getOrderFoodFees()
            else order.getFinalTotal(context)

        (order.priceR
            ?: 0.0) + (order.deliveryFeeR ?: 0.0) + (order.extraFeeR
            ?: 0.0) + (order.extraStoreFeeR ?: 0.0)

        tvLocationName.text = when (order.orderType) {
            OrderType.PHARMACY.type -> getString(R.string.order_from_nearest_pharmacy)
            OrderType.GROCERY.type -> getString(R.string.order_from_nearest_gorcery)
            else -> order.pickupLocationDetails
        }

        tv_order_number_order_process.text =
            "${getString(R.string.order_number)} ${order?.orderNumber}"
        binding.includeNormal.tvDriverNameProcessOrder.text = order.buyerInfo?.fullName

        if (!order.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext())
                .load(imageIdentityURL.plus(order.buyerInfo?.profilePictureUrl))
                .into(binding.includeNormal.ivSearchDriverLoading)


        if (order.isDelivered && !order.isOrderSysInteg())
            showClientConfirmed()
        else if (order.isPaid && order.paymentType != PaymentType.Cash && !order.isOrderSysInteg())
            showClientPaid(order)
    }

    private fun setIntegrationDetails(order: OrderModel?) {


        if (order?.orderType in listOf(
                OrderType.SYSTEM_INTEGRATION_SILENT.type,
                OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type
            )
        )
            binding.includeSystem.ivChatUser.visibility = View.GONE
        // user image
        if (!order?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext())
                .load(imageIdentityURL.plus(order?.buyerInfo?.profilePictureUrl))
                .into(binding.includeSystem.ivUserPhotoProcess)


        // store name
        if (!order?.store?.fullName.isNullOrEmpty())
            binding.includeSystem.tvStoreNameProcess.text = order?.store?.fullName

        // user name
        if (!order?.buyerInfo?.fullName.isNullOrEmpty())
            binding.includeSystem.tvUserNameProcess.text = order?.buyerInfo?.fullName

        // store image
        if (!order?.store?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext())
                .load(imageIdentityURL.plus(order?.store?.profilePictureUrl))
                .into(binding.includeSystem.ivStorePhotoProcess)

    }

    private fun showClientConfirmed() {
        includeOrderPayWalletStatus.visibility = View.GONE
        tvClientConfirmOrder.visibility = View.VISIBLE
        cv_info_process_order.visibility = View.GONE

        hideClientPaid()
    }

    private fun hideClientConfirmed() {
        tvClientConfirmOrder.visibility = View.GONE
    }

    private fun showClientPaid(order: OrderModel) {

        when (order.paymentType) {
            PaymentType.NWallet -> includeOrderPayWalletStatus.tvPaymentType.text =
                getString(R.string.client_pay_online_with_wallet)
            else -> includeOrderPayWalletStatus.tvPaymentType.text =
                getString(R.string.client_pay_online_with_bank)
        }

        includeOrderPayWalletStatus.visibility = View.VISIBLE
        cv_info_process_order.visibility = View.GONE

        hideClientConfirmed()
    }

    private fun hideClientPaid() {
        includeOrderPayWalletStatus.visibility = View.GONE
    }

    private fun initOrderItems(orderModel: OrderModel) {
        if (orderModel.items.isNullOrEmpty())
            return

        val orderItems: ArrayList<OrderItemModel> = ArrayList()
        val extraStoresItems: ArrayList<OrderItemModel> = ArrayList()

        for (i in 0 until (orderModel.items?.size ?: 0)) {
            if (orderModel.items?.get(i)?.isExtra == true)
                orderModel.items?.get(i)?.let { extraStoresItems.add(it) }
            else
                orderModel.items?.get(i)?.let { orderItems.add(it) }
        }
        initOrderDetailsList(orderItems, orderModel.orderType ?: OrderType.NORMAL.type)
        initExtraStoreOrderDetailsList(extraStoresItems)

        if (!shownUponFirstLaunch) {
            handleVisibilityRelatedToSlider()
            shownUponFirstLaunch = true
        }

    }

    private fun updateOrderStateView(it: AbstractOrderStep?) {
        Timber.e(it.toString())

        it ?: return

        if (it.orderModel == null) {
            showOrderNotFoundError()
            activity?.onBackPressed()
        }
        if (it.orderModel?.orderType == OrderType.INTEGRATION.type && it.orderModel?.orderStatus == OrderStateEnum.DELIVERING.status
            && isLatLngEmptyOrNull(
                LatLng(
                    it.orderModel?.dropOffLocation?.latitude
                        ?: 0.0, it.orderModel?.dropOffLocation?.longitude
                        ?: 0.0
                )
            )
        )
            LocationDeterminedLaterDialog(requireContext()).showDialog(requireContext().getString(R.string.ask_user_for_location))



        initializeOrderProcessView(it)
        it.updateView(orderStepsMap[it.getOrderStateEnum()], orderTypesMap[it.orderType])


        if (it.orderModel?.isOrderCompleted() == true)
            finishOrder(it.orderModel)
    }


    private fun observeLiveData() {

        orderProcessViewModel.orderStatusUpdateListener.observe(viewLifecycleOwner, Observer {

            MainActivity.sendRefreshCurrentOrdersBoradCast(context)

            if (it.data?.orderUpdateBySupport == true) {
                orderProcessViewModel.orderModel?.orderUpdateBySupport = false
                if (it.data?.isOrderCompleted() == true) {
                    finishOrder(it.data)
                    return@Observer
                }
                orderProcessViewModel.refreshOrder()

            }
        })

        orderProcessViewModel.initializeOrderRes.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {

                    if (it.data == null) {
                        showOrderNotFoundError()
                        activity?.onBackPressed()
                        return@Observer
                    }

                 //   checkIfInvoiceIssuedUpdateToPickUp(it?.data?.orderModel)

                    updateOrderStateView(it.data)


                    val orderId = it.data?.getOrder()?.id

                    chatUnreadMessagesEventSingle.registerUnReadMessages(
                        orderId,
                        viewLifecycleOwner
                    ) {


                        if (it == 0) {
                            tv_number_of_messages_chat_order_process.visibility = View.GONE
                            tv_number_of_messages_chat_order_process.text = null
                            return@registerUnReadMessages
                        }

                        tv_number_of_messages_chat_order_process.visibility = View.VISIBLE
                        tv_number_of_messages_chat_order_process.text = it.toString()

                    }

                }
                else -> {


                    if (it.message.isNullOrEmpty()) {
                        context?.let { it1 ->
                            doToast(
                                it1,
                                String.format(Locale.ENGLISH, getString(R.string.api_limit_msg), 10)
                            )
                        }
                        activity?.onBackPressed()
                        return@Observer
                    }

                    showSuccessMsgDialog(it.message) {
                        activity?.onBackPressed()
                    }
                }
            }
        })

        orderProcessViewModel.orderRefreshLivedata.observe(viewLifecycleOwner, {
            Timber.e("orderRefreshLivedata $it")
            orderProcessViewModel.refreshOrder()
        })



        orderProcessViewModel.orderStateChanged.observe(viewLifecycleOwner, {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                    updateOrderStateView(it.data)
                }

                Status.ERROR -> showErrorMsgDialog(it.message)

                else -> orderProcessViewModel.refreshOrder()
            }
        })

        orderProcessViewModel.invoiceIssued.observe(viewLifecycleOwner, Observer {


            when (it.status) {
                Status.SUCCESS -> {

                    orderProcessViewModel.refreshOrder()

//                    changeStatusBtnBahavoir = defaultChangeStatusBtnBahavoir
                    MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                }
                else -> {
                }
            }

        })

        orderProcessViewModel.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
            try {

                it ?: return@Observer

                orderProcessViewModel.refreshOrder()

            } catch (e: Exception) {
            }
        })

        orderProcessViewModel.orderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
            try {
                MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                updateOrderStateView(it)
            } catch (e: Exception) {
            }
        })

        orderProcessViewModel.isDriverChanged.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                orderProcessViewModel.orderModel?.let { order ->
                    if (order.id == it.orEmpty()) {
                        doToast(requireContext(), getString(R.string.driver_changed))
                        orderCenceled()
                    }
                }
            }
        })


        orderProcessViewModel.cancelOrderBySocket.observe(viewLifecycleOwner, Observer {
            if (!isAdded || isDetached) return@Observer
            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    doToast(requireContext(), getString(R.string.order_cancelled))
                    mainActivity?.mainFragmentModel?.setSelectedTab(0)
                    mainActivity?.onBackPressed()
                }

                else -> {

                    if (!checkInternet(requireContext())) {
                        mainActivity?.mainFragmentModel?.refresh()
                        mainActivity?.onBackPressed()
                        return@Observer
                    }

                    showConfirmMessagDialog(
                        it.message
                            ?: getString(R.string.poorConnectionPleaseTryAgain)
                    ) {
                        orderProcessViewModel.resubmitCancelOrder()
                    }
                }
            }
        })

        orderProcessViewModel.showUserConfirmedModelRes.observe(viewLifecycleOwner, {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                }

                else -> showConfirmMessagDialog(
                    it.message
                        ?: getString(R.string.poorConnectionPleaseTryAgain)
                ) {
                    orderProcessViewModel.resubmitUserConfirmation()
                }
            }
        })
    }

    @Synchronized
    private fun orderCenceled() {
        if (!isCanceld) {
            MainActivity.sendRefreshCurrentOrdersBoradCast(context)
            orderProcessViewModel.finishOrder()
            isCanceld = true
            mainActivity?.onBackPressed()

        }

    }

    val orderProcessViewModel by viewModel<OrderProcessViewModel>()

    private var isExpanded: Boolean = false
    private var currentLatLng: LatLng? = null

    val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()

    override val layoutRes: Int
        get() = R.layout.fragment_order_process


    override fun initUI(savedInstanceState: Bundle?) {
        confirmOrderFromPartnerDialog = ConfirmOrderFromPartnerDialog(requireContext())

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {

                orderProcessViewModel.refreshOrder()

            }

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Ger Order ID
        arguments ?: showOrderNotFoundError()

        val orderId = arguments?.getString(EXTRA_ORDER_ID)

        updateDriverLocationSingle.setOrderId(orderId)

        updateDriverLocationSingle.setOnUpdateLocationCallback {
            onChangeDriverLocation(it)
        }

        orderProcessViewModel.reset()
        orderProcessViewModel.reset()

    }

    private fun updateCourierMarker(myLatLng: Location?) {

        try {

            myLatLng ?: return

            map ?: return

            val shgardiLatLng = ShgardiLatLng(myLatLng.latitude, myLatLng.longitude)
            val markerOptions = ShgardiMarketOption().position(shgardiLatLng)
            markerOptions.title(getString(R.string.you))
            markerOptions.icon(R.drawable.ic_shgardi_current_location, requireActivity())


            nashmiMarker?.remove()
            nashmiMarker = map?.addMarker(markerOptions)
            map?.animateCamera(ShgardiLatLng(shgardiLatLng.latitude, shgardiLatLng.longitude), 15f)

        } catch (ex: Exception) {
            Timber.e("TestingMarker ${ex.localizedMessage}")

        }

    }


    override fun onInfoWindowClick(marker: Marker?) {
        when (marker?.tag) {
            PICKUP_LOCATION_MARKER -> {
                loadNavigationView(
                    "" + currentLatLng?.latitude,
                    "" + currentLatLng?.longitude,
                    "" + pickupItemLocation?.latitude,
                    "" + pickupItemLocation?.longitude,
                    requireActivity()
                )
            }

            DROP_OFF_LOCATION_MARKER -> {
                loadNavigationView(
                    "" + oldLocationLat,
                    "" + oldLocationLong,
                    "" + dropOffItemLocation!!.latitude,
                    "" + dropOffItemLocation!!.longitude,
                    requireActivity()
                )
            }
        }
    }


    override fun onClick(v: View?) {
        when (v) {

                package com.mnasat.nashmi.courier.presentation.orders.orderprocess


            import android.annotation.SuppressLint
                    import android.content.Context
                    import android.content.Intent
                    import android.location.Location
                    import android.os.Bundle
                    import android.view.View
                    import androidx.activity.result.ActivityResultLauncher
                    import androidx.activity.result.contract.ActivityResultContracts
                    import androidx.annotation.ColorRes
                    import androidx.core.content.ContextCompat
                    import androidx.lifecycle.Observer
                    import androidx.navigation.NavOptions
                    import androidx.navigation.Navigation
                    import androidx.recyclerview.widget.LinearLayoutManager
                    import androidx.recyclerview.widget.RecyclerView
                    import base.shgardi.basestructure.data_layer.Status
                    import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
                    import base.shgardi.basestructure.domain.entities.OtherSideLocation
                    import base.shgardi.basestructure.huawei.map_handler.*
                    import base.shgardi.basestructure.image_url.imageIdentityURL
                    import com.bumptech.glide.Glide
                    import com.google.android.gms.maps.GoogleMap
                    import com.google.android.gms.maps.model.LatLng
                    import com.google.android.gms.maps.model.Marker
                    import com.mnasat.nashmi.courier.R
                    import com.mnasat.nashmi.courier.databinding.FragmentOrderProcessBinding
                    import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
                    import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
                    import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
                    import com.mnasat.nashmi.courier.presentation.MainActivity
                    import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
                    import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
                    import com.mnasat.nashmi.courier.presentation.changedriverstatus.ChangeDriverStatusCustomDialog
                    import com.mnasat.nashmi.courier.presentation.dialog.ClientWalletInfoDialog
                    import com.mnasat.nashmi.courier.presentation.dialog.ConfirmOrderFromPartnerDialog
                    import com.mnasat.nashmi.courier.presentation.dialog.InfoDialog
                    import com.mnasat.nashmi.courier.presentation.dialog.OrderAlertConfirmOrderDialog
                    import com.mnasat.nashmi.courier.presentation.home.map.LocationDeterminedLaterDialog
                    import com.mnasat.nashmi.courier.presentation.listeners.ChangeStatusBtnBehavior
                    import com.mnasat.nashmi.courier.presentation.listeners.OrderStepViewHandler
                    import com.mnasat.nashmi.courier.presentation.listeners.OrderTypeView
                    import com.mnasat.nashmi.courier.presentation.models.*
                    import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
                    import com.mnasat.nashmi.courier.presentation.utiles.*
                    import com.mnasat.nashmi.courier.presentation.utiles.OrderType
                    import com.mnasat.nashmi.courier.utilis.*
                    import kotlinx.android.synthetic.main.fragment_order_process.*
                    import kotlinx.android.synthetic.main.layout_order_is_ready.*
                    import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
                    import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*
                    import kotlinx.android.synthetic.main.layout_recycler_order_details.*
                    import kotlinx.android.synthetic.main.normal_order_proccess_layout.*
                    import kotlinx.android.synthetic.main.order_process_courier_actions.*
                    import kotlinx.android.synthetic.main.order_process_details.*
                    import kotlinx.android.synthetic.main.order_process_direction.*
                    import kotlinx.android.synthetic.main.system_integration_order_proccess_layout.*
                    import kotlinx.coroutines.CoroutineScope
                    import kotlinx.coroutines.Dispatchers
                    import kotlinx.coroutines.launch
                    import kotlinx.coroutines.withContext
                    import org.koin.android.ext.android.inject
                    import org.koin.androidx.viewmodel.ext.android.viewModel
                    import timber.log.Timber
                    import java.util.*
                    import kotlin.collections.ArrayList
                    import kotlin.collections.HashMap

                    const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"
            const val PICKUP_LOCATION_MARKER = 2
            const val DROP_OFF_LOCATION_MARKER = 3
            const val CURRENT_LOCATION_MARKER = 1


                class OrderProcessFragment : CourierAppBaseAFragment<FragmentOrderProcessBinding>(),
        ShgardiOnMapReadyCallback, ChangeDriverStatusCustomDialog.ChangeStatusListener,
        View.OnClickListener, GoogleMap.OnInfoWindowClickListener {

            private var isCanceld: Boolean = false
            val chatUnreadMessagesEventSingle by inject<ChatUnreadMessagesEventSingle>()

            private var startForResult: ActivityResultLauncher<Intent>? = null
            private var map: IShgardiMap? = null
            private var oldLocationLat: Double? = null
            private var oldLocationLong: Double? = null
            private var pickupItemLocation: LatLng? = null
            private var dropOffItemLocation: LatLng? = null
            private var storeMarker: IShgardiMarker? = null
            private var userMarker: IShgardiMarker? = null
            private var nashmiMarker: IShgardiMarker? = null
            private var mainActivity: MainActivity? = null
            private var confirmOrderFromPartnerDialog: ConfirmOrderFromPartnerDialog? = null

            private var shownUponFirstLaunch = false

            /*------START ORDER STATE OBJECTS */
            /*Order Acceptance*/
            val orderAcceptanceViewHandler = object : OrderStepViewHandler {
                override fun update(order: OrderModel?) {
                    Timber.e("orderstatus ${order?.orderStatus}")
                    if (!isAdded || isDetached) return
                    //Set Step Number to 1
                    setStepNember(1)

                    changeStatusBtnBehavior = defaultChangeStatusBtnBehavior

                }
            }

            private fun checkIfInvoiceIssuedUpdateToPickUp(order: OrderModel?) {
                when (order?.orderType) {
                    OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                        if (order.priceR != -1.0) {
                            if (order.orderStatus ?: 0 < OrderStateEnum.PICKUP.status) {
                                orderProcessViewModel.changeState()
                            }
                        }
                    }
                }
            }

            fun checkIfCourierInRangeInFood(order: OrderModel?){

                if (GeneralConfig.instance?.foodRestriction == true && order?.orderStatus
                    == OrderStateEnum.DriverAssigned.status
                ) {
                    getCurrentLocation {
                        it ?: return@getCurrentLocation
                        if (!isDriverInRange(
                                it.latitude,
                                it.longitude,
                                order.pickupLocation?.latitude,
                                order.pickupLocation?.longitude,
                                GeneralConfig.instance?.distanceRange ?: 0
                            )
                        ) {
                            doToast(
                                requireContext(),
                                getString(R.string.you_re_still_out_of_range)
                            )
                            return@getCurrentLocation
                        }
                        orderProcessViewModel.changeState()

                    }
                    return
                }
                orderProcessViewModel.changeState()

            }

            /*Order Pickup 4*/
            val orderPickupViewHandler = object : OrderStepViewHandler {
                override fun update(order: OrderModel?) {

                    if (!isAdded || isDetached) return

                    Timber.e("orderstatus ${order?.orderStatus}")

//            showIssueInvoiceBtn(order)
                    hideCancelOrder()

                    hideFloatButton()
                    //Set Step Number to 2
                    setStepNember(2)

                    changeStatusBtnBehavior = object : ChangeStatusBtnBehavior {
                        override fun onClick() {

                            when (order?.orderType) {
                                OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                                    // todo check if invoice is needed and already issued or not and do toast
                                    if ((order.priceR ?: -1.0) > -1)
                                        defaultChangeStatusBtnBehavior?.onClick()
                                    else
                                        navigatToPutPriceFragment(order)

                                }
                                OrderType.FOOD.type -> {
                                    defaultChangeStatusBtnBehavior?.onClick()
                                }

                                else -> {
                                    defaultChangeStatusBtnBehavior?.onClick()

                                }
                            }
                        }

                    }
                }
            }

            private fun navigatToPutPriceFragment(order: OrderModel) {

                val activity = activity
                if (activity is MainActivity)
                    activity.navigateToPutPriceFragment(order.id, startForResult)
            }

            /*Order Delivering 5*/
            val orderDeliveringViewHandler = object : OrderStepViewHandler {
                override fun update(order: OrderModel?) {
                    Timber.e("orderstatus ${order?.orderStatus}")
                    if (!isAdded || isDetached) return
                    //Set Step Number to 3
                    setStepNember(3)

                    changeStatusBtnBehavior = object : ChangeStatusBtnBehavior {
                        override fun onClick() {

                            order?.id?.let {
                                orderProcessViewModel.orderRepo.callGerOrderDetails(it)
                                    .observe(viewLifecycleOwner, Observer {
                                        hideDialogLoading()

                                        it ?: return@Observer

                                        when (it.status) {
                                            Status.LOADING -> showDialogLoading()
                                            Status.SUCCESS -> {

                                                val order = it.data


                                                if (order?.isPaid == false && order.paymentType != PaymentType.Cash) {
                                                    doToast(
                                                        requireContext(),
                                                        getString(R.string.ask_customer_to_pay)
                                                    )
                                                    return@Observer
                                                }

                                                if (order?.isDelivered == false && order.paymentType != PaymentType.Cash) {
                                                    OrderAlertConfirmOrderDialog(requireContext()).showDialog(
                                                        object :
                                                            OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
                                                            override fun onDialogConfirmed() {
                                                                orderProcessViewModel.invokeShowUserConfirmed(
                                                                    order
                                                                )
                                                            }
                                                        })
                                                    return@Observer
                                                }


                                                // finish order in type integration
                                                if (order?.orderType == OrderType.INTEGRATION.type) {
                                                    defaultChangeStatusBtnBehavior?.onClick()
                                                    return@Observer
                                                }


                                                getCurrentLocation {
                                                    if (!isAdded || isDetached) return@getCurrentLocation
                                                    it ?: return@getCurrentLocation

                                                    if (isLatLngEmptyOrNull(
                                                            LatLng(
                                                                order?.dropOffLocation?.latitude
                                                                    ?: 0.0,
                                                                order?.dropOffLocation?.longitude
                                                                    ?: 0.0
                                                            )
                                                        )
                                                        || isLatLngEmptyOrNull(
                                                            LatLng(
                                                                order?.dropOffLocation?.latitude
                                                                    ?: 0.0,
                                                                order?.dropOffLocation?.longitude
                                                                    ?: 0.0
                                                            )
                                                        )
                                                        || isLatLngEmptyOrNull(
                                                            LatLng(
                                                                it.latitude,
                                                                it.longitude
                                                            )
                                                        )
                                                    )
                                                        return@getCurrentLocation

                                                    if (!isDriverInRange(
                                                            it.latitude,
                                                            it.longitude,
                                                            order?.dropOffLocation?.latitude,
                                                            order?.dropOffLocation?.longitude
                                                        )
                                                        && order?.orderType in listOf(
                                                            OrderType.SYSTEM_INTEGRATION.type,
                                                            OrderType.SYSTEM_INTEGRATION_CASH.type,
                                                            OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
                                                            OrderType.SYSTEM_INTEGRATION_SILENT.type
                                                        )
                                                    ) {
                                                        doToast(
                                                            requireActivity(),
                                                            getString(R.string.change_status_customer)
                                                        )
                                                        return@getCurrentLocation
                                                    }
                                                    defaultChangeStatusBtnBehavior?.onClick()
                                                }


                                            }
                                            else -> context?.let { it1 ->
                                                doToast(
                                                    it1,
                                                    it.message ?: getString(R.string.anErrorOccured)
                                                )
                                            }
                                        }

                                    })
                            }
                        }
                    }
                }
            }

            /*Order Delivering*/
            val orderDeliveredViewHandler = object : OrderStepViewHandler {
                override fun update(order: OrderModel?) {
                    if (!isAdded || isDetached) return
                    Timber.e("orderstatus ${order?.orderStatus}")

                    //Set Step Number to 4
                    setStepNember(4)


                }
            }

            /*----------END ORDER STATE OBJECTS*/

            /*ORDER TYPES */
            /*NORMAL*/
            val orderNormalViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")

                    //Set change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )
                }

            }

            /*PACKAGE*/
            val orderPackageViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")

                    //Set change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )

                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_international_orange_header,
                        R.drawable.cornered__international_yellow
                    )
                    setStepsColors(R.color.international_orange)

                }

            }

            /*SYSTEM INTEGRATION*/
            val orderSystemIntegrationViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )
                    setIntegrationColors()
                }

            }

            /* SYSTEM INTEGRATION SILENT*/
            val orderSystemIntegrationSilent = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )
                    setIntegrationColors()
                    ib_chat_driver_order_process.visibility = View.GONE

                }

            }
            /* SYSTEM INTEGRATION CASH SILENT*/

            val orderSystemIntegrationCashSilent = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )
                    setIntegrationColors()
                    ib_chat_driver_order_process.visibility = View.GONE


                }

            }

            /*SERVE*/
            val orderServeViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")


                    /*Init Orrder*/
                    setStepsColors(R.color.dark_pink)
                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_dark_pink_header,
                        R.drawable.cornered_darkpink
                    )


                    /*Change colors*/
                    orderItemsContainer.background = ContextCompat.getDrawable(
                        requireActivity(),
                        R.drawable.order_process_dark_pink_header
                    )
                    btnOrderDetails.background =
                        ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_darkpink)
                    setStepsColors(R.color.dark_pink)

                    /*Change order status text*/
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 2,
                        R.array.arr_order_service_steps,
                        R.array.btn_arr_order_service_steps
                    )

                }
            }

            /*SEARCH*/
            val orderSearchiewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")

                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_selective_yellow_header,
                        R.drawable.cornered_selective_yellow
                    )
                    setStepsColors(R.color.selective_yellow)
                    step_view_order_process.state.stepsNumber(2).commit()
                    ibIssueInvoice.visibility = View.INVISIBLE


                    //change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 2
                    )
                }

            }


            /*MERCHANT*/
            val orderMerchantViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    includeOrderReady.visibility = View.VISIBLE
                    setStepsColors(R.color.brightMaroon)
                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_merchant_header,
                        R.drawable.cornered_merchant
                    )
                    tvStoreReceivableOrderReady.text = if ((order?.storeReceivablesR
                            ?: 0.0) > 0.0
                    ) order?.storeReceivablesR?.toString() else "0"

                    //Set change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )

                }

            }


            /*GROCERY*/
            val orderGroceryViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")

                    cv_info_process_order.visibility =
                        if (order?.isPaid == true || order?.isDelivered == true) View.GONE else View.VISIBLE
                    tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)
                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_grocery_header,
                        R.drawable.cornered_gorcery
                    )
                    setStepsColors(R.color.dark_slate_blue)

                    //Set change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )

                    hideStoreMapIcon()
                }

            }


            /*PHARMACY*/
            val orderPharamacyViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")

                    cv_info_process_order.visibility =
                        if (order?.isPaid == true || order?.isDelivered == true) View.GONE else View.VISIBLE

                    tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)

                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_pharmacy_header,
                        R.drawable.cornered_pharmacy
                    )
                    setStepsColors(R.color.mountain_meadow)

                    //Set change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )

                    hideStoreMapIcon()
                }

            }

            /*INTEGRATION*/
            val orderIntegrationViewHandler = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    cv_info_process_order.visibility = View.GONE
                    ib_chat_driver_order_process.setImageResource(R.drawable.new_iv_whatsapp)
                    // tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)

                    // selectColorsBasedOnOrderType(R.drawable.order_process_selective_yellow_header, R.drawable.cornered_yellow_bg)
                    setIntegrationColors()
                    setStepsColors(R.color.yellow_orange)

                    //Set change btn text
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )


                }

            }


            val orderFoodViewHolder = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    selectColorsBasedOnOrderType(
                        R.drawable.order_process_jasper_header,
                        R.drawable.cornered_selective_yellow
                    )
                    binding.btnChangeStatus.background =
                        ContextCompat.getDrawable(requireContext(), R.drawable.process_order_bg_btn_orange)
                    setStepsColors(R.color.jasper_2)
                    setButtonAndContainerSteps(
                        (order?.orderStatus
                            ?: OrderStateEnum.DriverAssigned.status) - 3
                    )
                }

            }

            val orderSysIntegCash = object : OrderTypeView {
                override fun update(order: OrderModel?) {
                    Timber.e("ordersType ${order?.orderType}")
                    setIntegrationColors()
                }

            }


            private fun hideStoreMapIcon() {
                linearStoreGoogleMap?.visibility = View.GONE
            }

            private fun hideClientMapIcon() {
                linearClientGoogleMap?.visibility = View.GONE
            }

            private fun showClientMapIcon() {
                linearClientGoogleMap?.visibility = View.VISIBLE
            }


            val orderStepsMap = HashMap<OrderStateEnum, OrderStepViewHandler>().apply {
                put(OrderStateEnum.DriverAssigned, orderAcceptanceViewHandler)
                put(OrderStateEnum.PICKUP, orderPickupViewHandler)
                put(OrderStateEnum.DELIVERING, orderDeliveringViewHandler)
                put(OrderStateEnum.DELIVERED, orderDeliveredViewHandler)
            }

            val orderTypesMap = HashMap<OrderType, OrderTypeView>().apply {
                put(OrderType.NORMAL, orderNormalViewHandler)
                put(OrderType.PACKAGE, orderPackageViewHandler)
                put(OrderType.SERVE, orderServeViewHandler)
                put(OrderType.SYSTEM_INTEGRATION, orderSystemIntegrationViewHandler)
                put(OrderType.SEARCH, orderSearchiewHandler)
                put(OrderType.MERCHANT, orderMerchantViewHandler)
                put(OrderType.GROCERY, orderGroceryViewHandler)
                put(OrderType.PHARMACY, orderPharamacyViewHandler)
                put(OrderType.INTEGRATION, orderIntegrationViewHandler)
                put(OrderType.FOOD, orderFoodViewHolder)
                put(OrderType.SYSTEM_INTEGRATION_CASH, orderSysIntegCash)
                put(OrderType.SYSTEM_INTEGRATION_SILENT, orderSystemIntegrationSilent)
                put(OrderType.SYSTEM_INTEGRATION_CASH_SILENT, orderSystemIntegrationCashSilent)
            }

            private fun finishOrder(order: OrderModel?) {
                orderProcessViewModel.finishOrder()
                mainActivity?.showDialogRating(order)
                mainActivity?.onBackPressed()
            }


            private fun selectColorsBasedOnOrderType(containerBgColor: Int, btnBgColor: Int) {
                orderItemsContainer.background =
                    ContextCompat.getDrawable(requireActivity(), containerBgColor)
                btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), btnBgColor)
            }


            private fun setButtonAndContainerSteps(
                status: Int,
                arrStepRes: Int = R.array.arr_order_steps,
                arrBtnRes: Int = R.array.btn_arr_order_steps
            ) {

                try {
                    Timber.e("setChangeBtnTextBasedOnStatus $status")
                    tv_on_way_to_client.text =
                        requireContext().resources.getStringArray(arrStepRes)[status].toString()
                    btnChangeStatus.text =
                        requireContext().resources.getStringArray(arrBtnRes)[status].toString()
                } catch (ex: java.lang.Exception) {
                }

            }

            var defaultChangeStatusBtnBehavior: ChangeStatusBtnBehavior? =
                object : ChangeStatusBtnBehavior {
                    override fun onClick() {

                        val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

                        changeDriverStatusCustomDialog.showDialog(
                            requireActivity(),
                            object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                                override fun changeStatus(id: Int) {
                                    val order = orderProcessViewModel.orderModel

                                    if(order?.orderType == OrderType.FOOD.type && order?.orderStatus == OrderStatus.DRIVER_ASSIGNED){
                                        checkIfCourierInRangeInFood(order = order)
                                        return
                                    }

                                    orderProcessViewModel.changeState()
                                }

                                override fun onUpdateOrderCanceled() {}
                            })

                    }
                }

            /*Change status btn behavoir*/
            var changeStatusBtnBehavior: ChangeStatusBtnBehavior? = defaultChangeStatusBtnBehavior


            private fun initializeOrderProcessView(data: AbstractOrderStep?) {


                initOrderOnMap(data?.orderModel)

                data?.orderModel?.let { initOrderItems(it) }

                data?.orderModel?.let { assignViews(it) }

                data?.orderModel?.let { initFloatingLayout(it) }

            }

            private fun initFloatingLayout(model: OrderModel) {


                hideIssueInvoice()
                showCancelOrder()

                if (isLatLngEmptyOrNull(
                        LatLng(
                            model.dropOffLocation?.latitude
                                ?: 0.0, model.dropOffLocation?.longitude ?: 0.0
                        )
                    )
                )
                    hideClientMapIcon()
                else
                    showClientMapIcon()

                if (model.orderStatus ?: 0 >= OrderStateEnum.PICKUP.status || hideCancelBasedOnOrderType(
                        model
                    )
                ) {
                    hideCancelOrder()
//            if(needInvoice()) showIssueInvoice()
                }
            }

            private fun hideCancelBasedOnOrderType(order: OrderModel): Boolean {
                return when (order.orderType) {
                    OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                        order.price != -1.0
                    }
                    else -> false
                }
            }


            private fun hideCancelOrder() {
                CLcancelOrder?.visibility = View.GONE
            }

            private fun hideFloatButton() {
                ivFloatingButton?.visibility = View.INVISIBLE
            }

            private fun showCancelOrder() {
                CLcancelOrder?.visibility = View.VISIBLE
            }

            private fun hideIssueInvoice() {
                CLIssueIncoice?.visibility = View.GONE
            }

            private fun initOrderOnMap(orderModel: OrderModel?) {


                map ?: return

                orderModel ?: return

                if (orderModel.orderType == OrderType.INTEGRATION.type)
                    addStoreMarker(orderModel, R.drawable.bask)
                else
                    addStoreMarker(orderModel, R.drawable.bitmap_store_new)

                addUserMarker(orderModel)

                animateToAvailableMarkers()

            }

            private fun addStoreMarker(order: OrderModel?, icon: Int) {

                storeMarker?.remove()

                order ?: return

                val storeLatLng = ShgardiLatLng(
                    order.pickupLocation?.latitude
                        ?: 0.0, order.pickupLocation?.longitude ?: 0.0
                )


                if (!isShgardiLatLngEmpty(storeLatLng)) {
                    val markerOptions = ShgardiMarketOption().position(storeLatLng)
                    markerOptions.title(getString(R.string.pick_up))
                    markerOptions.icon(icon, requireActivity())
                    try {
                        storeMarker = map?.addMarker(markerOptions)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }


            private fun addUserMarker(order: OrderModel?) {

                userMarker?.remove()

                order ?: return

                val userLatLng = ShgardiLatLng(
                    order.dropOffLocation?.latitude
                        ?: 0.0, order.dropOffLocation?.longitude ?: 0.0
                )

                if (!isShgardiLatLngEmpty(userLatLng)) {
                    val markerOptions = ShgardiMarketOption().position(userLatLng)
                    markerOptions.title(getString(R.string.drop_off))
                    markerOptions.icon(R.drawable.bitmap_user, requireActivity())

                    try {
                        userMarker = map?.addMarker(markerOptions)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            private fun animateToAvailableMarkers() {

                getCurrentLocation {
                    try {
                        if (!isAdded || isDetached) return@getCurrentLocation
                        it ?: return@getCurrentLocation
                        val myLatLng = ShgardiLatLng(it.latitude, it.longitude)
                        if (!isShgardiLatLngEmpty(myLatLng))
                            map?.animateCamera(myLatLng, 13f)

                        // todo add latlng bounds
                        /* if (!isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                         ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                                 || !isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                         ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                                 || !isLatLngEmptyOrNull(myLatLng))
                             map?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150))*/

                    } catch (ex: Exception) {
                        ex.printStackTrace()
                    }
                }

            }

            private fun setStepNember(step: Int) {
                step_view_order_process.go(step, true)
            }


            private fun assignViews(order: OrderModel) {


                ibIssueInvoice.visibility = if (needInvoice()) View.VISIBLE else View.GONE

                if (order.orderType in listOf(
                        OrderType.SYSTEM_INTEGRATION.type,
                        OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
                        OrderType.SYSTEM_INTEGRATION_CASH.type,
                        OrderType.SYSTEM_INTEGRATION_SILENT.type
                    )
                ) {

                    include_normal.visibility = View.GONE
                    include_system.visibility = View.VISIBLE
                    setIntegrationDetails(order)
                }

                ib_chat_driver_order_process.visibility = if (order.orderType in listOf(
                        OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
                        OrderType.SYSTEM_INTEGRATION_SILENT.type
                    )
                ) View.GONE else View.VISIBLE

                (activity as MainActivity).showOrHideNotificationButton(false)
                (activity as MainActivity).setToolbarTitle(
                    order.orderNumber ?: "",
                    18f
                )
                binding.includeNormal.tvOrderCostDriverProcess.text =
                    if (order.orderType == OrderType.FOOD.type) order.getOrderFoodFees()
                    else order.getFinalTotal(context)

                (order.priceR
                    ?: 0.0) + (order.deliveryFeeR ?: 0.0) + (order.extraFeeR
                    ?: 0.0) + (order.extraStoreFeeR ?: 0.0)

                tvLocationName.text = when (order.orderType) {
                    OrderType.PHARMACY.type -> getString(R.string.order_from_nearest_pharmacy)
                    OrderType.GROCERY.type -> getString(R.string.order_from_nearest_gorcery)
                    else -> order.pickupLocationDetails
                }

                tv_order_number_order_process.text =
                    "${getString(R.string.order_number)} ${order?.orderNumber}"
                binding.includeNormal.tvDriverNameProcessOrder.text = order.buyerInfo?.fullName

                if (!order.buyerInfo?.profilePictureUrl.isNullOrEmpty())
                    Glide.with(requireContext())
                        .load(imageIdentityURL.plus(order.buyerInfo?.profilePictureUrl))
                        .into(binding.includeNormal.ivSearchDriverLoading)


                if (order.isDelivered && !order.isOrderSysInteg())
                    showClientConfirmed()
                else if (order.isPaid && order.paymentType != PaymentType.Cash && !order.isOrderSysInteg())
                    showClientPaid(order)
            }

            private fun setIntegrationDetails(order: OrderModel?) {


                if (order?.orderType in listOf(
                        OrderType.SYSTEM_INTEGRATION_SILENT.type,
                        OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type
                    )
                )
                    binding.includeSystem.ivChatUser.visibility = View.GONE
                // user image
                if (!order?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
                    Glide.with(requireContext())
                        .load(imageIdentityURL.plus(order?.buyerInfo?.profilePictureUrl))
                        .into(binding.includeSystem.ivUserPhotoProcess)


                // store name
                if (!order?.store?.fullName.isNullOrEmpty())
                    binding.includeSystem.tvStoreNameProcess.text = order?.store?.fullName

                // user name
                if (!order?.buyerInfo?.fullName.isNullOrEmpty())
                    binding.includeSystem.tvUserNameProcess.text = order?.buyerInfo?.fullName

                // store image
                if (!order?.store?.profilePictureUrl.isNullOrEmpty())
                    Glide.with(requireContext())
                        .load(imageIdentityURL.plus(order?.store?.profilePictureUrl))
                        .into(binding.includeSystem.ivStorePhotoProcess)

            }

            private fun showClientConfirmed() {
                includeOrderPayWalletStatus.visibility = View.GONE
                tvClientConfirmOrder.visibility = View.VISIBLE
                cv_info_process_order.visibility = View.GONE

                hideClientPaid()
            }

            private fun hideClientConfirmed() {
                tvClientConfirmOrder.visibility = View.GONE
            }

            private fun showClientPaid(order: OrderModel) {

                when (order.paymentType) {
                    PaymentType.NWallet -> includeOrderPayWalletStatus.tvPaymentType.text =
                        getString(R.string.client_pay_online_with_wallet)
                    else -> includeOrderPayWalletStatus.tvPaymentType.text =
                        getString(R.string.client_pay_online_with_bank)
                }

                includeOrderPayWalletStatus.visibility = View.VISIBLE
                cv_info_process_order.visibility = View.GONE

                hideClientConfirmed()
            }

            private fun hideClientPaid() {
                includeOrderPayWalletStatus.visibility = View.GONE
            }

            private fun initOrderItems(orderModel: OrderModel) {
                if (orderModel.items.isNullOrEmpty())
                    return

                val orderItems: ArrayList<OrderItemModel> = ArrayList()
                val extraStoresItems: ArrayList<OrderItemModel> = ArrayList()

                for (i in 0 until (orderModel.items?.size ?: 0)) {
                    if (orderModel.items?.get(i)?.isExtra == true)
                        orderModel.items?.get(i)?.let { extraStoresItems.add(it) }
                    else
                        orderModel.items?.get(i)?.let { orderItems.add(it) }
                }
                initOrderDetailsList(orderItems, orderModel.orderType ?: OrderType.NORMAL.type)
                initExtraStoreOrderDetailsList(extraStoresItems)

                if (!shownUponFirstLaunch) {
                    handleVisibilityRelatedToSlider()
                    shownUponFirstLaunch = true
                }

            }

            private fun updateOrderStateView(it: AbstractOrderStep?) {
                Timber.e(it.toString())

                it ?: return

                if (it.orderModel == null) {
                    showOrderNotFoundError()
                    activity?.onBackPressed()
                }
                if (it.orderModel?.orderType == OrderType.INTEGRATION.type && it.orderModel?.orderStatus == OrderStateEnum.DELIVERING.status
                    && isLatLngEmptyOrNull(
                        LatLng(
                            it.orderModel?.dropOffLocation?.latitude
                                ?: 0.0, it.orderModel?.dropOffLocation?.longitude
                                ?: 0.0
                        )
                    )
                )
                    LocationDeterminedLaterDialog(requireContext()).showDialog(requireContext().getString(R.string.ask_user_for_location))



                initializeOrderProcessView(it)
                it.updateView(orderStepsMap[it.getOrderStateEnum()], orderTypesMap[it.orderType])


                if (it.orderModel?.isOrderCompleted() == true)
                    finishOrder(it.orderModel)
            }


            private fun observeLiveData() {

                orderProcessViewModel.orderStatusUpdateListener.observe(viewLifecycleOwner, Observer {

                    MainActivity.sendRefreshCurrentOrdersBoradCast(context)

                    if (it.data?.orderUpdateBySupport == true) {
                        orderProcessViewModel.orderModel?.orderUpdateBySupport = false
                        if (it.data?.isOrderCompleted() == true) {
                            finishOrder(it.data)
                            return@Observer
                        }
                        orderProcessViewModel.refreshOrder()

                    }
                })

                orderProcessViewModel.storePickupConfirmationListener.observe(viewLifecycleOwner, {
                    orderProcessViewModel.refreshOrder()
                })

                orderProcessViewModel.storeNotConfirmedPickupListener.observe(viewLifecycleOwner, {
                    confirmOrderFromPartnerDialog?.showDialog(
                        object :
                            OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
                            override fun onDialogConfirmed() {
                                orderProcessViewModel.orderModel?.let { it1 ->

                                    orderProcessViewModel.invokePartnerUserConfirmed(
                                        it1
                                    )
                                    orderProcessViewModel.refreshOrder()
                                }
                            }
                        })
                })

                orderProcessViewModel.initializeOrderRes.observe(viewLifecycleOwner, Observer {

                    hideDialogLoading()

                    when (it.status) {
                        Status.LOADING -> showDialogLoading()
                        Status.SUCCESS -> {

                            if (it.data == null) {
                                showOrderNotFoundError()
                                activity?.onBackPressed()
                                return@Observer
                            }

                            checkIfInvoiceIssuedUpdateToPickUp(it?.data?.orderModel)

                            updateOrderStateView(it.data)


                            val orderId = it.data?.getOrder()?.id

                            chatUnreadMessagesEventSingle.registerUnReadMessages(
                                orderId,
                                viewLifecycleOwner
                            ) {


                                if (it == 0) {
                                    tv_number_of_messages_chat_order_process.visibility = View.GONE
                                    tv_number_of_messages_chat_order_process.text = null
                                    return@registerUnReadMessages
                                }

                                tv_number_of_messages_chat_order_process.visibility = View.VISIBLE
                                tv_number_of_messages_chat_order_process.text = it.toString()

                            }

                        }
                        else -> {


                            if (it.message.isNullOrEmpty()) {
                                context?.let { it1 ->
                                    doToast(
                                        it1,
                                        String.format(Locale.ENGLISH, getString(R.string.api_limit_msg), 10)
                                    )
                                }
                                activity?.onBackPressed()
                                return@Observer
                            }

                            showSuccessMsgDialog(it.message) {
                                activity?.onBackPressed()
                            }
                        }
                    }
                })

                orderProcessViewModel.orderRefreshLivedata.observe(viewLifecycleOwner, {
                    Timber.e("orderRefreshLivedata $it")
                    orderProcessViewModel.refreshOrder()
                })



                orderProcessViewModel.orderStateChanged.observe(viewLifecycleOwner, {

                    hideDialogLoading()

                    when (it.status) {

                        Status.LOADING -> showDialogLoading()

                        Status.SUCCESS -> {
                            MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                            updateOrderStateView(it.data)
                        }

                        Status.ERROR -> showErrorMsgDialog(it.message)

                        else -> orderProcessViewModel.refreshOrder()
                    }
                })

                orderProcessViewModel.invoiceIssued.observe(viewLifecycleOwner, Observer {


                    when (it.status) {
                        Status.SUCCESS -> {

                            orderProcessViewModel.refreshOrder()

//                    changeStatusBtnBahavoir = defaultChangeStatusBtnBahavoir
                            MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                        }
                        else -> {
                        }
                    }

                })

                orderProcessViewModel.orderDropOffUpdated.observe(viewLifecycleOwner, Observer {

                    MainActivity.sendRefreshCurrentOrdersBoradCast(context)

                    if (it == orderProcessViewModel.orderModel?.id) {
                        orderProcessViewModel.refreshOrder()
                    }
                })

                orderProcessViewModel.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
                    try {

                        it ?: return@Observer

                        orderProcessViewModel.refreshOrder()

                    } catch (e: Exception) {
                    }
                })

                orderProcessViewModel.orderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
                    try {
                        MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                        updateOrderStateView(it)
                    } catch (e: Exception) {
                    }
                })


                orderProcessViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
                    if (it != null) {
                        orderProcessViewModel.orderModel?.let { order ->
                            if (order.id == it) {
                                doToast(requireContext(), getString(R.string.order_cancelled))
                                orderCenceled()
                            }
                        }
                    }
                })

                orderProcessViewModel.isDriverChanged.observe(viewLifecycleOwner, Observer {
                    if (it != null) {
                        orderProcessViewModel.orderModel?.let { order ->
                            if (order.id == it.orEmpty()) {
                                doToast(requireContext(), getString(R.string.driver_changed))
                                orderCenceled()
                            }
                        }
                    }
                })

                orderProcessViewModel.isStoreCanceled.observe(viewLifecycleOwner, Observer {
                    if (it != null) {
                        orderProcessViewModel.orderModel?.let { order ->
                            if (order.id == it) {
                                doToast(requireContext(), getString(R.string.order_canceled_from_store))
                                orderCenceled()
                            }
                        }
                    }
                })


                orderProcessViewModel.closeOrderBySystem.observe(viewLifecycleOwner, Observer {
                    if (it != null) {
                        orderProcessViewModel.orderModel?.let { order ->
                            if (order.id == it) {
                                doToast(requireContext(), getString(R.string.order_cancelled_by_system))
                                finishOrder(order)
                            }
                        }
                    }
                })

                orderProcessViewModel.cancelOrderBySocket.observe(viewLifecycleOwner, Observer {
                    if (!isAdded || isDetached) return@Observer
                    hideDialogLoading()

                    when (it.status) {

                        Status.LOADING -> showDialogLoading()

                        Status.SUCCESS -> {
                            doToast(requireContext(), getString(R.string.order_cancelled))
                            mainActivity?.mainFragmentModel?.setSelectedTab(0)
                            mainActivity?.onBackPressed()
                        }

                        else -> {

                            if (!checkInternet(requireContext())) {
                                mainActivity?.mainFragmentModel?.refresh()
                                mainActivity?.onBackPressed()
                                return@Observer
                            }

                            showConfirmMessagDialog(
                                it.message
                                    ?: getString(R.string.poorConnectionPleaseTryAgain)
                            ) {
                                orderProcessViewModel.resubmitCancelOrder()
                            }
                        }
                    }
                })

                orderProcessViewModel.showUserConfirmedModelRes.observe(viewLifecycleOwner, {

                    hideDialogLoading()

                    when (it.status) {

                        Status.LOADING -> showDialogLoading()

                        Status.SUCCESS -> {
                        }

                        else -> showConfirmMessagDialog(
                            it.message
                                ?: getString(R.string.poorConnectionPleaseTryAgain)
                        ) {
                            orderProcessViewModel.resubmitUserConfirmation()
                        }
                    }
                })
            }

            @Synchronized
            private fun orderCenceled() {
                if (!isCanceld) {
                    MainActivity.sendRefreshCurrentOrdersBoradCast(context)
                    orderProcessViewModel.finishOrder()
                    isCanceld = true
                    mainActivity?.onBackPressed()

                }

            }

            val orderProcessViewModel by viewModel<OrderProcessViewModel>()

            private var isExpanded: Boolean = false
            private var currentLatLng: LatLng? = null

            val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()

            override val layoutRes: Int
            get() = R.layout.fragment_order_process


            override fun initUI(savedInstanceState: Bundle?) {
                confirmOrderFromPartnerDialog = ConfirmOrderFromPartnerDialog(requireContext())

                startForResult =
                    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {

                        orderProcessViewModel.refreshOrder()

                    }

            }

            override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                super.onViewCreated(view, savedInstanceState)

                assignOnClicks()


                //Ger Order ID
                arguments ?: showOrderNotFoundError()

                val orderId = arguments?.getString(EXTRA_ORDER_ID)

                updateDriverLocationSingle.setOrderId(orderId)

                updateDriverLocationSingle.setOnUpdateLocationCallback {
                    onChangeDriverLocation(it)
                }

                if (orderId != null) {
                    orderProcessViewModel.initializeOrder(orderId)
                } else {
                    showOrderNotFoundError()
                    activity?.onBackPressed()
                }


                val mapFragment =
                    childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? ShgardiMapFragment
                mapFragment?.getMapAsync(this)

                //observeLiveData()

                orderProcessViewModel.reset()
                orderProcessViewModel.reset()

            }

            private fun updateCourierMarker(myLatLng: Location?) {

                try {

                    myLatLng ?: return

                    map ?: return

                    val shgardiLatLng = ShgardiLatLng(myLatLng.latitude, myLatLng.longitude)
                    val markerOptions = ShgardiMarketOption().position(shgardiLatLng)
                    markerOptions.title(getString(R.string.you))
                    markerOptions.icon(R.drawable.ic_shgardi_current_location, requireActivity())


                    nashmiMarker?.remove()
                    nashmiMarker = map?.addMarker(markerOptions)
                    map?.animateCamera(ShgardiLatLng(shgardiLatLng.latitude, shgardiLatLng.longitude), 15f)

                } catch (ex: Exception) {
                    Timber.e("TestingMarker ${ex.localizedMessage}")

                }

            }


            private fun assignOnClicks() {
                ib_call_driver_order_process.setOnClickListener(this)
                btnOrderDetails.setOnClickListener(this)
                ibIssueInvoice.setOnClickListener(this)
                ib_chat_driver_order_process.setOnClickListener(this)
                order_process_courier_actions.setOnClickListener(this)
                btnChangeStatus.setOnClickListener(this)
                iv_search_driver_loading.setOnClickListener(this)
                btn_detect_location.setOnClickListener(this)
                tvLocationName.setOnClickListener(this)
                ivFloatingButton.setOnClickListener(this)
                btn_cancel_order_order_process.setOnClickListener(this)
                linearStoreGoogleMap.setOnClickListener(this)
                linearClientGoogleMap.setOnClickListener(this)
                CLcancelOrder.setOnClickListener(this)
                CLIssueIncoice.setOnClickListener(this)
                CLComplain.setOnClickListener(this)
                btn_complain.setOnClickListener(this)
                ivInfo.setOnClickListener(this)
                ivChatUser.setOnClickListener(this)
                ivCallUser.setOnClickListener(this)
                ivCallStore.setOnClickListener(this)

            }


            override fun onInfoWindowClick(marker: Marker?) {
                when (marker?.tag) {
                    PICKUP_LOCATION_MARKER -> {
                        loadNavigationView(
                            "" + currentLatLng?.latitude,
                            "" + currentLatLng?.longitude,
                            "" + pickupItemLocation?.latitude,
                            "" + pickupItemLocation?.longitude,
                            requireActivity()
                        )
                    }

                    DROP_OFF_LOCATION_MARKER -> {
                        loadNavigationView(
                            "" + oldLocationLat,
                            "" + oldLocationLong,
                            "" + dropOffItemLocation!!.latitude,
                            "" + dropOffItemLocation!!.longitude,
                            requireActivity()
                        )
                    }
                }
            }


            override fun onClick(v: View?) {
                when (v) {
                    ivInfo -> ClientWalletInfoDialog(requireContext()).showDialog()

                    btnChangeStatus -> {
                        onChangeBtnClick()
                    }
                    btnOrderDetails -> navigateToOrderDetailsActivity(orderProcessViewModel.orderModel?.id)
                    tvLocationName -> handleVisibilityRelatedToSlider()
                    ivFloatingButton -> {
                        handleSlider()
                        if (isExpanded)
                            handleVisibilityRelatedToSlider()
                    }

                    CLIssueIncoice -> {

                        if (!needInvoice())
                            navigateToOrderDetailsActivity(orderProcessViewModel.orderModel?.id)


                    }

                    CLcancelOrder -> {
                        val order = orderProcessViewModel.orderModel
                        cancelOrder(order)
                    }

                    ibIssueInvoice -> {
                        val order = orderProcessViewModel.orderModel
                        navigatToPutPriceFragment(order ?: return)
                    }

                    btn_detect_location -> animateToAvailableMarkers()

                    CLComplain -> {
                        try {
                            val order = orderProcessViewModel.orderModel
                            mainActivity?.navigateToComplainCurrentOrder(
                                order?.orderNumber,
                                order?.id,
                                order?.orderType
                            )
                        } catch (ex: KotlinNullPointerException) {
                            ex.printStackTrace()
                        }
                    }

                    iv_search_driver_loading, ivCallUser -> {
                        val order = orderProcessViewModel.orderModel

                        if (order?.buyerInfo != null)
                            showDialogCall(order.buyerInfo)

                    }

                    ivCallStore -> {
                        val order = orderProcessViewModel.orderModel

                        if (order?.store != null)
                            makeCallInFragment(
                                requireActivity(), order.store?.phoneNumber
                                    ?: "", this@OrderProcessFragment
                            )
                    }

                    ib_chat_driver_order_process, ivChatUser -> navigateToEitherWhatsappOrChat()

                    ib_call_driver_order_process -> {

                        val order = orderProcessViewModel.orderModel
                        makeCallInFragment(this.requireActivity(), "" + order?.buyerInfo?.phoneNumber, this)
                    }

                    linearClientGoogleMap -> {

                        val order = orderProcessViewModel.orderModel

                        loadNavigation(
                            order?.pickupLocation?.latitude,
                            order?.pickupLocation?.longitude,

                            order?.dropOffLocation?.latitude,
                            order?.dropOffLocation?.longitude
                        )
                    }

                    linearStoreGoogleMap -> {
                        val order = orderProcessViewModel.orderModel
                        getCurrentLocation {
                            if (!isAdded || isDetached) return@getCurrentLocation
                            it ?: return@getCurrentLocation

                            loadNavigation(
                                it.latitude,
                                it.longitude,
                                order?.pickupLocation?.latitude,
                                order?.pickupLocation?.longitude
                            )
                        }
                    }

                }
            }

            private fun navigateToEitherWhatsappOrChat() {
                val order = orderProcessViewModel.orderModel
                if (order?.orderType == OrderType.INTEGRATION.type) {
//            val number: String? = if (order.buyerInfo?.phoneNumber?.first() == '+')
//                order.buyerInfo?.phoneNumber?.substring(1) else order.buyerInfo?.phoneNumber
                    goToWhatsappIfNotInContacts(requireContext(), order.buyerInfo?.phoneNumber)
                } else
                    navigateToChat()
            }

            private fun navigateToOrderDetailsActivity(id: String?) {
//        if (orderProcessViewModel.orderModel?.orderType == OrderType.MERCHANT.type &&
//                orderProcessViewModel.orderModel?.deliveryFee == 0.0 &&
//                orderProcessViewModel.orderModel?.distance == 0.0) {
//            doToast(requireContext(), getString(R.string.invoice_available_after_adding_location))
//            return
//        }
                val activity = activity
                if (activity is MainActivity)
                    id?.let { activity.navigateToOrderDetailsActivity(it, true) }
            }

            private fun onChangeBtnClick() {
                checkInternetConnection {
                    changeStatusBtnBehavior?.onClick()
                }
            }

            private fun handleVisibilityRelatedToSlider() {

                val order = orderProcessViewModel.orderModel

                order ?: return

                if (isExpanded) {
                    include2.visibility = View.GONE
                    rvDetails.visibility = View.GONE
                    if (order.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                        setOrderDetailsVisibility(false)
                    }
                    isExpanded = false
                } else {
                    include2.visibility = View.VISIBLE
                    rvDetails.visibility = View.VISIBLE
                    if (order.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                        setOrderDetailsVisibility(true)
                    }
                    isExpanded = true

                    slideViewUpWithAlpha(order_process_courier_actions)//collapse floating btn
                }
            }

            private fun handleSlider() {
                when (order_process_courier_actions.visibility) {
                    View.GONE -> slideViewDownWithAlpha(order_process_courier_actions)
                    else -> slideViewUpWithAlpha(order_process_courier_actions)
                }
            }

            private fun needInvoice(): Boolean {

                val order = orderProcessViewModel.orderModel

                order ?: return false

//        if ((order.orderStatus
//                        ?: OrderStateEnum.ASSIGNING_DRIVER.status) < OrderStateEnum.DriverAssigned.status) {
//            doToast(requireActivity(), getString(R.string.cant_issue_invoice))
//            return false
//        }

                return when (order.orderType) {

                    OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type,OrderType.PACKAGE.type-> {
                        // todo check if invoice is needed and already issued or not and do toast
                        /*if (order.price != -1.0)
                                return false*/

                        ((order.orderStatus ?: 0) <= OrderStatus.DELIVERING) && !order.isPaid
                    }
                    else -> false
                }

            }

            private fun showDialogCall(user: BuyerInfoModel?) {

                try {
                    val callDialog = InfoDialog(this)
                    callDialog.user = user
                    callDialog.showDialog(requireContext(), object : InfoDialog.UserDialogListener {
                        override fun onDialogDismissed() {
                        }

                        override fun onDialogConfirmed(phoneNumber: String) {
                            makeCallInFragment(requireActivity(), phoneNumber, this@OrderProcessFragment)
                        }
                    })
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }


            }

            private fun setOrderDetailsVisibility(isVisible: Boolean) {
                rvDetails.background =
                    ContextCompat.getDrawable(requireActivity(), R.drawable.solid_white_bg)
                if (isVisible) {
                    extraStoreContainer.visibility = View.VISIBLE
                    rvExtraStoreItems.visibility = View.VISIBLE
                    tvProductsDummy.visibility = View.VISIBLE
                } else {
                    include2.visibility = View.GONE
                    extraStoreContainer.visibility = View.GONE
                    rvExtraStoreItems.visibility = View.GONE
                    tvProductsDummy.visibility = View.GONE
                }
            }

            private fun navigateToChat() {

                checkInternetConnection {
//            val bundle: Bundle =
//                Bundle().apply { putString(ORDER_ID, orderProcessViewModel.orderModel?.id) }
//            Navigation.findNavController(binding.root)
//                .navigate(R.id.chat_graph, bundle, NavOptions.Builder().build())

                    val order = orderProcessViewModel.orderModel
                    val chatOtherSideInfo = ChatOtherSideInfo(order?.buyerInfo?.fullName?:"",order?.buyerInfo?.phoneNumber?:"",
                        OtherSideLocation(order?.dropOffLocation?.latitude?:0.0,order?.dropOffLocation?.longitude)
                    )
                    base.shgardi.basestructure.presentation.chat.ChatActivity.start(requireActivity(),order?.id?:"",chatOtherSideInfo)
                }

            }

            private fun loadNavigation(
                pickupLat: Double?,
                pickupLong: Double?,
                dropOffLat: Double?,
                dropOffLng: Double?
            ) {

                checkInternetConnection {
                    try {
                        loadNavigationView(
                            "" + pickupLat,
                            "" + pickupLong,
                            "" + dropOffLat,
                            "" + dropOffLng, requireActivity()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            private fun cancelOrder(order: OrderModel?) {

                try {

                    if (order == null) {
                        doToast(requireContext(), getString(R.string.cant_cancel_order))
                        activity?.onBackPressed()
                        return
                    }

                    checkInternetConnection {
                        val cancelOrderDialog = CancelOrderDialog()
                        cancelOrderDialog.showDialog(
                            requireActivity(),
                            object : CancelOrderDialog.ConfirmOrderCanclationListener {

                                override fun onConfirm(reason: OrderCancelReason, extra: String?) {

                                    if (isAdded) {
                                        val cancelOrder = CancelOrderModel()
                                        cancelOrder.orderId = order.id
                                        if (!extra.isNullOrEmpty()) {
                                            cancelOrder.cancellationReasonDesc = extra
                                        }
                                        cancelOrder.cancellationReasonId = "" + reason.id

                                        orderProcessViewModel.sendCancelReason(cancelOrder)

                                    }
                                }
                            },
                            order.getOrderTypeEnum().type,
                            order.orderStatus
                        )

                    }

                } catch (ex: java.lang.Exception) {
                    ex.printStackTrace()
                    activity?.onBackPressed()
                }

            }


            private fun setStepsColors(@ColorRes colorId: Int) {
                step_view_order_process.state
                    .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
                    .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                    .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
                    .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                    .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
                    .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                    .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                    .commit()
            }

            private fun initOrderDetailsList(orderItems: ArrayList<OrderItemModel>, orderType: Int) {

                if (!orderItems.isNullOrEmpty()) {
                    if (orderType == OrderType.FOOD.type) {
                        CoroutineScope(Dispatchers.IO).launch {
                            val finalList = withContext(Dispatchers.IO) {
                                val mainList = mutableListOf<CustomItemHandler>()
                                orderItems.forEach { item ->
                                    val itemsModel: ItemDetailsModel? = item.itemDetailsModel
                                    val additions = mutableListOf<ItemModel>()
                                    additions.addAll(itemsModel?.additions ?: return@forEach)
                                    additions.addAll(itemsModel.options ?: return@forEach)

                                    mainList.add(
                                        CustomItemHandler(
                                            additions = additions,
                                            removals = itemsModel.removes,
                                            note = item.note,
                                            itemName = itemsModel.info?.getName(),
                                            quantity = item.quantity,
                                            sandwichPrice = itemsModel.skus?.get(0)?.price,
                                            totalPrice = itemsModel.price,
                                            image = handleImageUrl(item.imageUrl),
                                            sandSize = itemsModel.skus?.get(0)?.localizedName?.getName()
                                        )
                                    )
                                }
                                mainList
                            }
                            withContext(Dispatchers.Main) {
                                rvDetails?.layoutManager =
                                    LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
                                rvDetails?.adapter = FinalOrderDetailsAdapter(finalList, requireContext())
                            }
                        }
                    } else {
                        rvDetails?.layoutManager = LinearLayoutManager(context)
                        val orderDetailsAdapter =
                            OrderDetailsAdapter(orderItems, requireActivity(), orderType = orderType)
                        rvDetails?.adapter = orderDetailsAdapter
                    }

                }
            }

            private fun initExtraStoreOrderDetailsList(orderItems: ArrayList<OrderItemModel>) {
                if (!orderItems.isNullOrEmpty()) {
                    rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
                    rvExtraStoreItems?.setHasFixedSize(false)
                    val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(orderItems, requireContext())
                    rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
                }
            }


            fun resetChatBadgeMessages() {
                tv_number_of_messages_chat_order_process.visibility = View.GONE
                tv_number_of_messages_chat_order_process.text = "0"
            }

            override fun onAttach(activity: Context) {
                super.onAttach(activity)
                try {

                    if (activity is MainActivity)
                        mainActivity = activity
                    mainActivity?.hideNotificationIcon()

                } catch (e: ClassCastException) {
//            throw ClassCastException(activity.toString() + " must implement OnOrderProcessFragmentInteract")
                }
            }

            override fun onDetach() {
                super.onDetach()
                //  mainActivity?.showNotificationIcon()
            }


            @SuppressLint("MissingSuperCall")
            override fun onResume() {
                super.onResume()
                (activity as MainActivity).setToolbarTitle(
                    orderProcessViewModel.orderModel?.orderNumber ?: "",
                    18f
                )
                (activity as MainActivity).showOrHideNotificationButton(false)
                mainActivity?.hideNotificationIcon()
            }

            @SuppressLint("MissingSuperCall")
            override fun onPause() {
                // stop location updates (saves battery)
                super.onPause()
                resetChatBadgeMessages()

            }


            override fun onRequestPermissionsResult(
                requestCode: Int,
                permissions: Array<out String>,
                grantResults: IntArray
            ) {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)

                when (requestCode) {
                    REQUEST_CALL_PERMISSIONS -> orderProcessViewModel.orderModel?.buyerInfo?.phoneNumber?.let {
                        call(
                            requireActivity(),
                            it
                        )
                    }

                }
            }

            private fun onChangeDriverLocation(location: Location?) {

                Timber.e("onChangeDriverLocation ${location.toString()}")

                if (isAdded)
                    updateCourierMarker(location)
            }


            override fun onStop() {
                super.onStop()
                stopLocationUpdates()
            }

            override fun onDestroy() {
                super.onDestroy()
                stopLocationUpdates()
            }

            override fun changeStatus(id: Int) {

            }

            override fun onUpdateOrderCanceled() {
            }

            fun setIntegrationColors() {
                orderItemsContainer.background =
                    ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_blue_header)
                binding.btnChangeStatus.background =
                    ContextCompat.getDrawable(requireContext(), R.drawable.process_order_bg_btn_orange)
                setStepsColors(R.color.medium_persian_blue)
            }

            override fun onMapReady(iMyMap: IShgardiMap) {

                if (view == null) return

                map = iMyMap

                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)

                try {
                    viewLifecycleOwner.let {
                        observeLiveData()
                    }
                } catch (e: Exception) {
                }


                //todo add map style
                // setMapStyle(map, requireActivity(), TAG)


            }

        }


        }
    }


    private fun onChangeBtnClick() {
        checkInternetConnection {
            changeStatusBtnBehavior?.onClick()
        }
    }

    private fun handleVisibilityRelatedToSlider() {

        val order = orderProcessViewModel.orderModel

        order ?: return

        if (isExpanded) {
            include2.visibility = View.GONE
            rvDetails.visibility = View.GONE
            if (order.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                setOrderDetailsVisibility(false)
            }
            isExpanded = false
        } else {
            include2.visibility = View.VISIBLE
            rvDetails.visibility = View.VISIBLE
            if (order.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                setOrderDetailsVisibility(true)
            }
            isExpanded = true

            slideViewUpWithAlpha(order_process_courier_actions)//collapse floating btn
        }
    }

    private fun handleSlider() {
        when (order_process_courier_actions.visibility) {
            View.GONE -> slideViewDownWithAlpha(order_process_courier_actions)
            else -> slideViewUpWithAlpha(order_process_courier_actions)
        }
    }

    private fun needInvoice(): Boolean {

        val order = orderProcessViewModel.orderModel

        order ?: return false

//        if ((order.orderStatus
//                        ?: OrderStateEnum.ASSIGNING_DRIVER.status) < OrderStateEnum.DriverAssigned.status) {
//            doToast(requireActivity(), getString(R.string.cant_issue_invoice))
//            return false
//        }

        return when (order.orderType) {

            OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type,OrderType.PACKAGE.type-> {
                // todo check if invoice is needed and already issued or not and do toast
                /*if (order.price != -1.0)
                        return false*/

                ((order.orderStatus ?: 0) <= OrderStatus.DELIVERING) && !order.isPaid
            }
            else -> false
        }

    }

    private fun showDialogCall(user: BuyerInfoModel?) {

        try {
            val callDialog = InfoDialog(this)
            callDialog.user = user
            callDialog.showDialog(requireContext(), object : InfoDialog.UserDialogListener {
                override fun onDialogDismissed() {
                }

                override fun onDialogConfirmed(phoneNumber: String) {
                    makeCallInFragment(requireActivity(), phoneNumber, this@OrderProcessFragment)
                }
            })
        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    }

    private fun setOrderDetailsVisibility(isVisible: Boolean) {
        rvDetails.background =
            ContextCompat.getDrawable(requireActivity(), R.drawable.solid_white_bg)
        if (isVisible) {
            extraStoreContainer.visibility = View.VISIBLE
            rvExtraStoreItems.visibility = View.VISIBLE
            tvProductsDummy.visibility = View.VISIBLE
        } else {
            include2.visibility = View.GONE
            extraStoreContainer.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE
            tvProductsDummy.visibility = View.GONE
        }
    }


    private fun initOrderDetailsList(orderItems: ArrayList<OrderItemModel>, orderType: Int) {

        if (!orderItems.isNullOrEmpty()) {
            if (orderType == OrderType.FOOD.type) {
                CoroutineScope(Dispatchers.IO).launch {
                    val finalList = withContext(Dispatchers.IO) {
                        val mainList = mutableListOf<CustomItemHandler>()
                        orderItems.forEach { item ->
                            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
                            val additions = mutableListOf<ItemModel>()
                            additions.addAll(itemsModel?.additions ?: return@forEach)
                            additions.addAll(itemsModel.options ?: return@forEach)

                            mainList.add(
                                CustomItemHandler(
                                    additions = additions,
                                    removals = itemsModel.removes,
                                    note = item.note,
                                    itemName = itemsModel.info?.getName(),
                                    quantity = item.quantity,
                                    sandwichPrice = itemsModel.skus?.get(0)?.price,
                                    totalPrice = itemsModel.price,
                                    image = handleImageUrl(item.imageUrl),
                                    sandSize = itemsModel.skus?.get(0)?.localizedName?.getName()
                                )
                            )
                        }
                        mainList
                    }
                    withContext(Dispatchers.Main) {
                        rvDetails?.layoutManager =
                            LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
                        rvDetails?.adapter = FinalOrderDetailsAdapter(finalList, requireContext())
                    }
                }
            } else {
                rvDetails?.layoutManager = LinearLayoutManager(context)
                val orderDetailsAdapter =
                    OrderDetailsAdapter(orderItems, requireActivity(), orderType = orderType)
                rvDetails?.adapter = orderDetailsAdapter
            }

        }
    }

    private fun initExtraStoreOrderDetailsList(orderItems: ArrayList<OrderItemModel>) {
        if (!orderItems.isNullOrEmpty()) {
            rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
            rvExtraStoreItems?.setHasFixedSize(false)
            val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(orderItems, requireContext())
            rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
        }
    }


    fun resetChatBadgeMessages() {
        tv_number_of_messages_chat_order_process.visibility = View.GONE
        tv_number_of_messages_chat_order_process.text = "0"
    }


    @SuppressLint("MissingSuperCall")
    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(
            orderProcessViewModel.orderModel?.orderNumber ?: "",
            18f
        )
        (activity as MainActivity).showOrHideNotificationButton(false)
        mainActivity?.hideNotificationIcon()
    }

    @SuppressLint("MissingSuperCall")
    override fun onPause() {
        // stop location updates (saves battery)
        super.onPause()
        resetChatBadgeMessages()

    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            REQUEST_CALL_PERMISSIONS -> orderProcessViewModel.orderModel?.buyerInfo?.phoneNumber?.let {
                call(
                    requireActivity(),
                    it
                )
            }

        }
    }

    private fun onChangeDriverLocation(location: Location?) {

        Timber.e("onChangeDriverLocation ${location.toString()}")

        if (isAdded)
            updateCourierMarker(location)
    }


    override fun changeStatus(id: Int) {

    }

    override fun onUpdateOrderCanceled() {
    }

    override fun onMapReady(iMyMap: IShgardiMap) {

        if (view == null) return

        map = iMyMap

        map?.uiSettingsIsRotateGesturesEnabled = false
        map?.uiSettingsIsCompassEnabled(false)

        try {
            viewLifecycleOwner.let {
                observeLiveData()
            }
        } catch (e: Exception) {
        }


        //todo add map style
        // setMapStyle(map, requireActivity(), TAG)


    }

}
