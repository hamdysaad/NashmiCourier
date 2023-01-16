package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.huawei.map_handler.IShgardiMap
import base.shgardi.basestructure.huawei.map_handler.ShgardiMapFragment
import base.shgardi.basestructure.huawei.map_handler.ShgardiOnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.MapHandler
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.databinding.ActivityFinalOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.changedriverstatus.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.presentation.confirmOrderWasReady.ConfirmOrderWasReadyDialogFragment
import com.mnasat.nashmi.courier.presentation.dialog.DialogTipsHint
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.odrd.custom.NavArguments
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdNavFragment
import com.mnasat.nashmi.courier.presentation.order_cancellation.OrderCancellationMessage
import com.mnasat.nashmi.courier.presentation.rate.OrderMapper
import com.mnasat.nashmi.courier.presentation.rate.rateuser.RateUserActivity
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.shgardi.network.Status
import com.shgardi.rating.presentation.rate.RateOrderBottomSheetFragment
import com.shgardi.rating.presentation.rate.RateOrderListener
import com.shgardi.shgardimap.IShgardiMap
import com.shgardi.shgardimap.ShgardiMapFragment
import com.shgardi.shgardimap.ShgardiOnMapReadyCallback
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_accept_order.*
import kotlinx.android.synthetic.main.new_order_payment_info.*
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class NewOrderProcessActivity : CourierLocationBaseActivity<ActivityFinalOrderProcessBinding>(),
    NewConfirmOrderWasReadyDialogFragment.ConfirmOrderWasReadyInterface {
    private var myOrderId: String? = null
    private var confirmOrderWasReadyDialogFragment: ConfirmOrderWasReadyDialogFragment? = null
    private val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
    private var map: IShgardiMap? = null
    private var behavior: BottomSheetBehavior<*>? = null
    private val orderProcessViewModel by viewModels<NewOrderProcessViewModel>()
    private var startForResult: ActivityResultLauncher<Intent>? = null
    private var startForCancelResult: ActivityResultLauncher<Intent>? = null
    private val chatActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            orderProcessViewModel.clearUnreadMessagesCount()
        }
    val orderModel: OrderModel? get() = orderProcessViewModel.orderModelLD.value


    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        initLayout()
        initMap()
        setUi()
        initVars()
        observeOrderDetails()
        collectChannelEvents()
        initListeners()
    }

    private fun initListeners() {
        binding.includeFinalActivityLayout.orderPaymentInfoContainer.diamondContainer.setOnClickListener {
            DialogTipsHint().showDialog(this)
        }
    }

    override fun onRestart() {
        super.onRestart()
        callDriverStateAPI()
    }

    override fun onResume() {
        super.onResume()
        registerBroadCasts()
    }

    private fun registerBroadCasts() {
        try {
            registerReceiver(
                orderProcessViewModel.refreshUnreadMessagesCountReceiver,
                IntentFilter(MyCustomNotificationHandler.REFRESH_UNREAD_MESSAGES_COUNT_ACTION)
            )
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(orderProcessViewModel.refreshUnreadMessagesCountReceiver)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun setUi() {
        behavior = BottomSheetBehavior.from(
            binding.includeFinalActivityLayout.root
        ).apply {
            peekHeight = (getScreenHeight() * 0.17).toInt()
            state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    private fun initVars() {
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK)
                    callDriverStateAPI()
            }

        startForCancelResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK)
                    finish()
            }
    }

    private fun collectChannelEvents() {
        lifecycleScope.launchWhenStarted {
            orderProcessViewModel.channel.collectLatest { event ->
                Timber.e("channel $event")
                try {
                    when (event) {
                        is NewOrderProcessViewModel.OrderProcessEvent.OrderFinished -> {
                            finishOrder()
                        }

                        is NewOrderProcessViewModel.OrderProcessEvent.OrderCanceled -> onOrderCancelled(event)


                        is NewOrderProcessViewModel.OrderProcessEvent.OrderReAssignedBySupport -> {
                            MainActivity.sendRefreshCurrentOrdersBoradCast(baseContext)
                            doToast(baseContext, getString(R.string.order_reassigned_by_support))
                            hideDialogLoading()
                            finish()
                        }

                        is NewOrderProcessViewModel.OrderProcessEvent.HandleLoading -> {
                            if (event.isLoading) showDialogLoading() else hideDialogLoading()
                        }

                        is NewOrderProcessViewModel.OrderProcessEvent.StoreNotConfirmedPickup -> DialogHandler.showStoreReceiveDialog(
                            baseContext
                        ) {
                            orderModel?.let { it1 ->
                                orderProcessViewModel.invokePartnerUserConfirmed(it1)
                            }
                        }
                        else -> callDriverStateAPI()
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }

            }
        }
    }

    private fun onOrderCancelled(event: NewOrderProcessViewModel.OrderProcessEvent.OrderCanceled) {
        showInfoMsgDialog(OrderCancellationMessage().getCancelMessage(event.orderCancellationStatus))
        hideDialogLoading()
        finish()
    }

    private fun observeOrderDetails() {
        myOrderId = intent?.getStringExtra(EXTRA_ORDER_ID)
        updateDriverLocationSingle.setOrderId(myOrderId)
        orderProcessViewModel.getOrderDetails(myOrderId)

        orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity) {
            initOrderTypeInfo(it?.orderType ?: OrderType.FOOD)


            if (checkOrderIsNull()) return@observe

            if (map != null) addMarkersAndAnimate(it)
            else {
                initMap()
                addMarkersAndAnimate(it)
            }

            binding.activity = this@NewOrderProcessActivity
            binding.viewModel = orderProcessViewModel
            binding.includeFinalActivityLayout.includeOrderUserInfo.onChatClickListener =
                View.OnClickListener { navigateToChat() }
            binding.includeFinalActivityLayout.includeOrderUserInfo.onCallClickListener =
                View.OnClickListener { callUser() }

            binding.includeFinalActivityLayout.orderPaymentInfoContainer.apply {
                orderProcessViewModel.getOrderPaymentInfo().controlVisibilityContainers(
                    binding.includeFinalActivityLayout.orderPaymentInfoContainer.cashFromUserContainer2,
                    binding.includeFinalActivityLayout.orderPaymentInfoContainer.cashToStoreContainer2,
                    binding.includeFinalActivityLayout.orderPaymentInfoContainer.estimatedCostContainer2
                )
            }
        }

        orderProcessViewModel.unreadMessagesCount.observe(this) {
            binding.includeFinalActivityLayout.includeOrderUserInfo.tvNumberOfMessagesChatOrderProcess.apply {
                isVisible = it != 0
                text = if (it == 0) null else it.toString()
            }
        }

    }

    private fun initOrderTypeInfo(orderType: Int) {
        val orderTypeTheme = OrderTypeTheme(orderType)
        binding.layoutToolbar.tvOrderType.text = getString(orderTypeTheme.stringText)
        binding.layoutToolbar.cardviewOrderType.background =
            (AppCompatResources.getDrawable(this, orderTypeTheme.normalBackGround))
        binding.layoutToolbar.orderTypeIcon.setImageResource(orderTypeTheme.drawableStart)

    }


    private fun finishOrder() {
        hideDialogLoading()
        finish()
        updateDriverLocationSingle.setOrderId(null)
        goToRateUserScreen()
        this.sendBroadcast(Intent(ORDER_FINISHED))
    }

    private fun goToRateUserScreen() {
        orderModel?.run {
            OrderMapper.mapOrderModelToUnratedOrderModel(orderModel!!)?.let {
                RateOrderBottomSheetFragment.show(
                    supportFragmentManager,
                    true,
                    it,
                    object : RateOrderListener {
                        override fun onFragmentDismissed() {
                            super.onFragmentDismissed()
                            MainActivity.start(this@NewOrderProcessActivity)
                        }

                        override fun onOrderRated() {
                            super.onOrderRated()
                            MainActivity.start(this@NewOrderProcessActivity)
                        }
                    })

            }
        }
    }

    private fun startNavigation(latLng: LatLng) {
        val fragment = OdrdNavFragment()
        fragment.arguments = Bundle().apply {
            putParcelable(NavArguments.key, NavArguments(latLng))
        }

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.navFragment, fragment, null)
            .setReorderingAllowed(true)
            .commit()

        behavior?.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    private fun initMap() {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {
                map = iMyMap
                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)
            }
        })
    }

    private fun addMarkersAndAnimate(orderModel: OrderModel?) {
        MapHandler.addMarkersAndAnimate(this@NewOrderProcessActivity, map, orderModel)
    }

    override val layoutRes: Int
        get() = R.layout.activity_final_order_process


    fun navigateToUser() {
        ClickUtills.canClick {
            orderModel?.dropOffLocation?.let {
                startNavigation(LatLng(it.latitude ?: return@let, it.longitude ?: return@let))
            }
        }
    }

    fun navigateToStore() {
        ClickUtills.canClick {
            orderModel?.pickupLocation?.let {
                startNavigation(LatLng(it.latitude, it.longitude))
            }
        }
    }

    fun cancelOrder() {
        ClickUtills.canClick {
            if (checkOrderIsNull()) return@canClick
            checkInternetConnection(action = {
                CancellationOrderActivity.start(
                    this,
                    startForCancelResult!!,
                    orderModel?.id,
                    orderModel?.orderType ?: 0,
                    orderModel?.orderStatus ?: 0
                )
            })
        }
    }

    private fun checkOrderIsNull(): Boolean {
        if (orderModel == null) {
            doToast(baseContext, getString(R.string.something_went_wrong))
            hideDialogLoading()
            finish()
            return true
        }
        if (orderModel?.orderStatus !in OrderStatus.DRIVER_ASSIGNED..OrderStatus.DELIVERING) {
            doToast(baseContext, getString(R.string.something_went_wrong))
            hideDialogLoading()
            finish()
            return true
        }
        return false
    }

    fun navigateToOrderDetails() {
        ClickUtills.canClick {
            NavigationHandler.navigateToOrderDetails(this@NewOrderProcessActivity, orderModel?.id)
        }
    }

    private fun navigateToPutPriceFragment() {
        ClickUtills.canClick {
            NavigationHandler.navigateToPutPriceFragment(
                startForResult, this@NewOrderProcessActivity, orderModel?.id
            )
        }
    }

    private fun navigateToChat() {
        checkInternetConnection {
            val chatOtherSideInfo =
                orderProcessViewModel.getChatOtherSideInfo(orderModel?.getOrderTitle(this))
            NavigationHandler.navigateToChat(
                this, chatActivityResult, orderModel?.id ?: "", chatOtherSideInfo
            )
        })

    }

    fun navigateToIssueInvoice() {
        navigateToPutPriceFragment()
    }


    fun updateOrderStatus() {
        ClickUtills.canClick {
            when (orderModel?.orderStatus) {
                OrderStatus.DRIVER_ASSIGNED -> {
                    if (orderModel?.orderType == OrderType.FOOD && GeneralConfig.instance?.foodRestriction == true) {
                        orderModel?.checkIfCourierInRangeInFood(this@NewOrderProcessActivity) {
                            if (!it) {
                                doToast(
                                    this@NewOrderProcessActivity,
                                    getString(R.string.you_re_still_out_of_range)
                                )
                                return@checkIfCourierInRangeInFood
                            }
                            showConfirmDialogAndInvokeUpdateOrderStatus()
                            return@checkIfCourierInRangeInFood
                        }
                        return@canClick
                    }
                    showConfirmDialogAndInvokeUpdateOrderStatus()

                }
                OrderStatus.PICKING_UP -> {
                    if (orderModel?.needInvoice() == true) {
                        NavigationHandler.navigateToPutPriceFragment(
                            startForResult, this@NewOrderProcessActivity, orderModel?.id
                        )
                        return@canClick
                    }
                    showConfirmDialogAndInvokeUpdateOrderStatus()
                }
                OrderStatus.DELIVERING -> {
                    if (orderModel?.clientShouldPay() == true) {
                        DialogHandler.showClientPayDialog(this@NewOrderProcessActivity) {
                            orderProcessViewModel.askUserToPay(orderModel)
                        }
                        return@canClick
                    }

                    if (orderModel?.clientShouldConfirmPickup() == true) {
                        DialogHandler.showConfirmReceivedOrderDialog(this@NewOrderProcessActivity) {
                            orderProcessViewModel.showUserConfirmedMode()
                        }
                        return@canClick
                    }


                    if (orderModel?.orderType in listOf(

                            OrderType.SYSTEM_INTEGRATION,
                            OrderType.SYSTEM_INTEGRATION_CASH,
                            OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
                            OrderType.SYSTEM_INTEGRATION_SILENT
                        )
                    ) {
                        getLocationBuilder()?.addOnLoading {
                            showDialogLoading()
                        }?.addOnDismissLoading {
                            hideDialogLoading()
                        }?.addOnSuccess {
                            it ?: return@addOnSuccess
                            if (!isDriverInRange(
                                    it.latitude,
                                    it.longitude,
                                    orderModel?.dropOffLocation?.latitude,
                                    orderModel?.dropOffLocation?.longitude
                                )
                            ) {
                                doToast(
                                    this@NewOrderProcessActivity,
                                    getString(R.string.change_status_customer)
                                )
                                return@addOnSuccess
                            }
                            showConfirmDialogAndInvokeUpdateOrderStatus()
                        }?.getLocation()
                        return@canClick
                    }
                    showConfirmDialogAndInvokeUpdateOrderStatus()
                }
                else -> showConfirmDialogAndInvokeUpdateOrderStatus()
            }
        }
    }

    private fun showConfirmOrderWasReadyDialog() {
        confirmOrderWasReadyDialogFragment = ConfirmOrderWasReadyDialogFragment.start(this, this)
    }

    private fun showConfirmDialogAndInvokeUpdateOrderStatus() {
        changeDriverStatusCustomDialog.showDialog(this@NewOrderProcessActivity,
            object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                override fun changeStatus(id: Int) {
                    val status = orderProcessViewModel.orderModelLD.value?.getNextOrderStep(
                        orderProcessViewModel.orderModelLD.value?.orderStatus ?: 0
                    )
                    if (status == OrderStatus.DELIVERED && orderProcessViewModel.orderModelLD.value?.orderType == OrderType.FOOD) {
                        showConfirmOrderWasReadyDialog()
                    } else orderProcessViewModel.invokeOrderUpdateStatus()
                }
            })
    }

    private fun callDriverStateAPI() = orderProcessViewModel.getOrderDetails(orderModel?.id)

    fun navigateToVideoTutorial() = ClickUtills.canClick {
        NavigationHandler.navigateToVideTutorial(this@NewOrderProcessActivity)
    }

    fun navigateToCustomerSupport() = ClickUtills.canClick {
        NavigationHandler.navigateToCustomerSupport(this@NewOrderProcessActivity)
    }

    fun navigateToComplaint() = NavigationHandler.navigateToComplaintRunningOrder(
        this@NewOrderProcessActivity, orderModel?.id, orderModel?.orderType, orderModel?.orderNumber
    )

    private fun callUser() =
        DialogHandler.showCallUserDialog(orderModel?.buyerInfo, this@NewOrderProcessActivity)

    fun navigateToCustomerProfileActivity() = NavigationHandler.navigateToCustomerProfileActivity(
        this@NewOrderProcessActivity, orderModel?.id
    )

    override fun onYesClicked() {
        orderProcessViewModel.setOrderIsReady(true, myOrderId)
        confirmOrderWasReadyDialogFragment?.dismiss()
        orderProcessViewModel.invokeOrderUpdateStatus()
    }

    override fun onNoClicked() {
        orderProcessViewModel.setOrderIsReady(false, myOrderId)
        confirmOrderWasReadyDialogFragment?.dismiss()
        orderProcessViewModel.invokeOrderUpdateStatus()
    }

    override fun skip() {
        confirmOrderWasReadyDialogFragment?.dismiss()
        orderProcessViewModel.invokeOrderUpdateStatus()
    }

    companion object {

        fun start(context: Context?, orderId: String?) {
            context?.startActivity(Intent(context, NewOrderProcessActivity::class.java).apply {
                putExtra(EXTRA_ORDER_ID, orderId)
            })
        }

        fun start(
            activity: Activity,
            startForResult: ActivityResultLauncher<Intent>?,
            orderId: String?
        ) {

            startForResult?.launch(
                Intent(activity, NewOrderProcessActivity::class.java).putExtra(
                    EXTRA_ORDER_ID, orderId
                )
            )
        }
    }

}