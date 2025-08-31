package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.add
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import base.coreresource.BaseDrawables
import com.example.recipient_info.RecipientInfoChatInterface
import com.example.recipient_info.RecipientInfoFragment
import com.example.recipient_info.RecipientInfoFragmentArgument
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.MapHandler
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.ReassignStatus
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.beforesubmit.BeforeSubmitReassignRequestDialogFragment
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.reasonslist.ReassignReasonsViewModel
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.underproccessing.RequestApprovedDialogFragment
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.underproccessing.RequestRejectedDialogFragment
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.underproccessing.RequestUnderProcessingDialogFragment
import com.mnasat.nashmi.courier.databinding.ActivityFinalOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.changedriverstatus.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.presentation.confirmOrderWasReady.NewConfirmOrderWasReadyDialogFragment
import com.mnasat.nashmi.courier.presentation.dialog.DialogTipsHint
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.order_cancellation.OrderCancellationMessage
import com.mnasat.nashmi.courier.presentation.rate.OrderMapper
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_TYPE
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_FINISHED
import com.mnasat.nashmi.courier.presentation.utiles.ShgardiMapUtils
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.isDriverInRange
import com.mnasat.nashmi.courier.visible
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.data.utils.images.imageCatalogUrl
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basenavigation.ChatNavigator
import com.shgardi.rating.presentation.rate.RateOrderBottomSheetFragment
import com.shgardi.rating.presentation.rate.RateOrderListener
import com.shgardi.shgardimap.IShgardiMap
import com.shgardi.shgardimap.ShgardiMapFragment
import com.shgardi.shgardimap.ShgardiMapLatLng
import com.shgardi.shgardimap.ShgardiOnMapReadyCallback
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes
import kotlinx.coroutines.flow.collectLatest
import shgardi.order.chat.group.presentation.ChatInfo
import shgardi.order.chat.group.presentation.OtherSideLocation
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
open class NewOrderProcessActivity :
    CourierLocationBaseActivity<ActivityFinalOrderProcessBinding>(),
    RecipientInfoChatInterface,
    NewConfirmOrderWasReadyDialogFragment.ConfirmOrderWasReadyInterface {

    @Inject
    lateinit var chatNavigator: ChatNavigator

    private var myOrderId: String? = null
    private var confirmOrderWasReadyDialogFragment: NewConfirmOrderWasReadyDialogFragment? = null
    private val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
    private var map: IShgardiMap? = null
    private var behavior: BottomSheetBehavior<*>? = null
    private val orderProcessViewModel by viewModels<NewOrderProcessViewModel>()
    private val reassignReasonsViewModel by viewModels<ReassignReasonsViewModel>()
    private var startForResult: ActivityResultLauncher<Intent>? = null
    private var startForCancelResult: ActivityResultLauncher<Intent>? = null
    private val chatActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        }
    val orderModel: OrderModel? get() = orderProcessViewModel.orderModelLD.value

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        changeLangIntercom()
        initLayout()
        initMap()
        setUi()
        initVars()
        observeOrderDetails()
        collectChannelEvents()
        initListeners()
    }

    private fun changeLangIntercom() {
        //  parseRemoteConfigStaticUrls()
        Intercom.client().updateUser(
            UserAttributes.Builder().withLanguageOverride(
                when (Locale.getDefault().language) {
                    "en" -> "en-US"
                    else -> "ar-SA"
                }
            ).build()
        )

    }

    private fun initListeners() {
        binding.includeFinalActivityLayout.orderPaymentInfoContainer.diamondContainer.setOnClickListener {
            DialogTipsHint().showDialog(this)
        }
    }


    private fun initOrderTypeInfo(orderType: Int) {
        ////set order type info
        val orderTypeTheme = OrderTypeTheme(orderType)
        binding.layoutToolbar.tvOrderType.text = getString(orderTypeTheme.stringText)
        binding.layoutToolbar.cardviewOrderType.background =
            (AppCompatResources.getDrawable(this, orderTypeTheme.normalBackGround))
        binding.layoutToolbar.orderTypeIcon.setImageResource(orderTypeTheme.drawableStart)

    }

    override fun onRestart() {
        super.onRestart()
        refreshApi()
    }


    open fun getToolBarVisibility() = View.VISIBLE

    private fun initLayout() {
        val window = this.window
        window.statusBarColor = ContextCompat.getColor(this@NewOrderProcessActivity, R.color.white)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

    }

    private fun setUi() {
        behavior = BottomSheetBehavior.from(
            binding.includeFinalActivityLayout.root
        ).apply {
            binding.includeFinalActivityLayout.collapseFrame.post {
                peekHeight = getScrollHeight()
                state = BottomSheetBehavior.STATE_EXPANDED
            }

        }
    }

    // protected fun getScrollHeight() = (getScreenHeight() * 0.19).toInt()
    protected fun getScrollHeight() = binding.includeFinalActivityLayout.collapseFrame.height

    private fun initVars() {
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK) refreshApi()
            }

        startForCancelResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK) finish()
            }
    }

    private fun collectChannelEvents() {

        lifecycleScope.launchWhenResumed {
            orderProcessViewModel.channel.collectLatest { event ->
                Timber.e("channel $event")
                try {
                    when (event) {
                        is NewOrderProcessViewModel.OrderProcessEvent.OrderFinished -> {
                            finishOrder()
                        }

                        is NewOrderProcessViewModel.OrderProcessEvent.OrderCanceled -> onOrderCancelled(
                            event
                        )

                        is NewOrderProcessViewModel.OrderProcessEvent.HandleLoading -> {
                            if (event.isLoading) showDialogLoading() else hideDialogLoading()
                        }

                        is NewOrderProcessViewModel.OrderProcessEvent.StoreNotConfirmedPickup -> DialogHandler.showStoreReceiveDialog(
                            this@NewOrderProcessActivity
                        ) {
                            orderModel?.let { it1 ->
                                orderProcessViewModel.invokePartnerUserConfirmed(it1)
                            }
                        }

                        else -> refreshApi()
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
        val orderType: String? = intent?.getStringExtra(EXTRA_ORDER_TYPE)


        orderProcessViewModel.getOrderDetails(myOrderId)

        orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity) {
            Timber.e("orderModelLD fired ${it.toString()}")
            if (checkOrderIsNull()) return@observe
            onOrderModelFetched(it)
            visibilityRecipientInfoFragment(it)
        }

        orderProcessViewModel.unreadMessagesCount.observe(this) {
            val count = it ?: 0
            binding.includeFinalActivityLayout.includeOrderUserInfo.tvNumberOfMessagesChatOrderProcess.apply {
                isVisible = count > 0
                text = count.toString()
            }
        }

    }

    open fun onOrderModelFetched(it: OrderModel?) {

        initOrderTypeInfo(it?.orderType ?: OrderType.FOOD)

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


    private fun finishOrder() {
        Timber.e("finishOrder")
        hideDialogLoading()
        finish()
        goToRateUserScreen()
        this.sendBroadcast(Intent(ORDER_FINISHED))
    }

    private fun goToRateUserScreen() {
        Timber.e("goToRateUserScreen")
        orderModel?.run {
            //Here we created RateUserActivity as holder for RateOrderBottomSheet fragment, because this activity will be closed.
            OrderMapper.mapOrderModelToUnratedOrderModel(orderModel!!)?.let {
                RateOrderBottomSheetFragment.show(
                    supportFragmentManager,
                    false,
                    it,
                    object : RateOrderListener {
                        override fun onFragmentDismissed() {
                            super.onFragmentDismissed()
                            goToMainActivity()
                        }

                        override fun onOrderRated() {
                            super.onOrderRated()
                            goToMainActivity()
                        }
                    })
            }
        }
    }

    private fun goToMainActivity() {
        Timber.e("goToMainActivity")
//        MainActivity.start(this)
        finish()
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


    open fun navigateTo(latLng: ShgardiMapLatLng) {
        ShgardiMapUtils.openGoogleMap(latLng, this)
    }

    protected fun collapseScroll() {
        behavior?.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    protected fun expandScroll() {
        behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    protected fun hideToolBar() {
        binding.layoutToolbar.root.gone()
    }

    protected fun showToolBar() {
        binding.layoutToolbar.root.visible()
    }

    fun navigateToUser() {
        ClickUtills.canClick {
            orderModel?.dropOffLocation?.let {
                navigateTo(ShgardiMapLatLng(it.latitude ?: return@let, it.longitude ?: return@let))
            }
        }
    }

    fun navigateToStore() {
        ClickUtills.canClick {
            orderModel?.pickupLocation?.let {
                navigateTo(ShgardiMapLatLng(it.latitude, it.longitude))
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
            hideDialogLoading()
            finish()
            return true
        }
        if (orderModel?.orderStatus !in OrderStatus.DRIVER_ASSIGNED..OrderStatus.DELIVERING) {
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
        checkInternetConnection(action = {
            lifecycleScope.launchWhenResumed {
                orderProcessViewModel.getChatOtherSideInfo().collectLatest {
                    NavigationHandler.navigateToChat(
                        this@NewOrderProcessActivity,
                        chatActivityResult,
                        orderModel?.id ?: "",
                        orderModel?.orderType ?: -1,
                        chatOtherSideInfo = it.toJson()
                    )
                }
            }
        })
    }

    fun navigateToIssueInvoice() {
        navigateToPutPriceFragment()
    }


    fun updateOrderStatus() {
        ClickUtills.canClick {
            when (orderModel?.orderStatus) {
                OrderStatus.DRIVER_ASSIGNED -> {
                    if (orderModel?.orderType == OrderType.FOOD && isFoodRestriction()) {
                        orderModel?.checkIfCourierInRangeInFood(
                            this@NewOrderProcessActivity,
                            orderProcessViewModel.getGeneralConfigModel().getDistanceRange()
                        ) {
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


    private fun isFoodRestriction(): Boolean = orderProcessViewModel.isFoodRestriction()

    private fun showConfirmOrderWasReadyDialog() {
        confirmOrderWasReadyDialogFragment = NewConfirmOrderWasReadyDialogFragment.start(this, this)
    }

    private fun showConfirmDialogAndInvokeUpdateOrderStatus() {
        changeDriverStatusCustomDialog.showDialog(
            this@NewOrderProcessActivity,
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


    private fun refreshApi() = orderProcessViewModel.getOrderDetails(orderModel?.id)

    fun navigateToVideoTutorial() = ClickUtills.canClick {
        NavigationHandler.navigateToVideTutorial(
            this@NewOrderProcessActivity,
            getVideoTutorialUrl()
        )
    }

    private fun getVideoTutorialUrl(): String? {
        return orderProcessViewModel.getVideoTutorialUrl()
    }

    fun navigateToCustomerSupport() = ClickUtills.canClick {
        chatNavigator.openChatSessions(this)
    }

    fun reassign() = ClickUtills.canClick {

        showDialogLoading()
        reassignReasonsViewModel.checkReassignDriver(orderModel?.id) {
            hideDialogLoading()

            when (it?.requestStatus) {
                ReassignStatus.NONE.value -> {
                    BeforeSubmitReassignRequestDialogFragment.show(supportFragmentManager)
                }

                ReassignStatus.NEW.value -> {
                    RequestUnderProcessingDialogFragment.show(supportFragmentManager)
                }

                ReassignStatus.Approved.value -> {
                    RequestApprovedDialogFragment.show(supportFragmentManager)
                }

                ReassignStatus.REJECTED.value -> {
                    RequestRejectedDialogFragment.show(supportFragmentManager)
                }

                else -> {}
            }

        }
    }


    private fun isUseIntercomeChat(): Boolean {
        return orderProcessViewModel.isUseIntercomeChat() ?: true
    }

    fun navigateToComplaint() = NavigationHandler.navigateToComplaintRunningOrder(
        this@NewOrderProcessActivity, orderModel?.id, orderModel?.orderType, orderModel?.orderNumber
    )

    private fun callUser() =
        DialogHandler.showCallUserDialog(orderModel?.buyerInfo, this@NewOrderProcessActivity)

    fun navigateToCustomerProfileActivity() = NavigationHandler.navigateToCustomerProfileActivity(
        this@NewOrderProcessActivity, orderModel?.id
    )


    // implement ConfirmOrderWasReadyInterface
    override fun onSubmitClicked(reasondId: String) {
        orderProcessViewModel.createOrderCourierWaitingTime(reasondId, myOrderId)
        confirmOrderWasReadyDialogFragment?.dismiss()
        orderProcessViewModel.invokeOrderUpdateStatus()
    }

    override fun skip() {
        confirmOrderWasReadyDialogFragment?.dismiss()
        orderProcessViewModel.invokeOrderUpdateStatus()
    }

    private fun visibilityRecipientInfoFragment(order: OrderModel?) {
        val isVisible = order?.orderType in setOf(OrderType.Logistic, OrderType.ShipmentServes)
        if (isVisible) {
            showRecipientInfoFragment(order)
            binding.includeFinalActivityLayout.includeOrderUserInfo.root.visibility = View.GONE
        } else hideRecipientInfoFragment()
    }

    private fun hideRecipientInfoFragment() {
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            supportFragmentManager.findFragmentByTag(RecipientInfoFragment.TAG)
                ?.let { fragment ->
                    remove(fragment)
                }
        }
    }

    private fun showRecipientInfoFragment(order: OrderModel?) {
        if (order == null) return

        val orderType = order.orderType ?: OrderType.Logistic
        val orderStatus = order.orderStatus ?: OrderStatus.SUBMITTED
        val isCommunicationInfoDimmed = OrderModel.isUserInfoDimmed(orderType, orderStatus)
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            val user = orderProcessViewModel.getOrderUserInfo()
            add<RecipientInfoFragment>(
                R.id.recipienContainerView,
                RecipientInfoFragment.TAG,
                RecipientInfoFragment.getBundle(
                    orderId = order.id ?: "",
                    orderType = orderType,
                    firstRecipient = RecipientInfoFragmentArgument.User(
                        label = getString(R.string.label_customer_name),
                        name = user.userName ?: "",
                        phone = user.userPhone ?: "",
                        isCommunicationInfoDimmed = isCommunicationInfoDimmed,
                        imageUrl = user.userImage.let { imageIdentityURL.plus(it) },
                        callIcon = BaseDrawables.ic_call_selector,

                        ),
                    secondRecipient = RecipientInfoFragmentArgument.User(
                        label = getString(R.string.label_store_name),
                        name = order.store?.fullName ?: "",
                        phone = order.store?.phoneNumber ?: "",
                        imageUrl = order.store?.profilePictureUrl.let { imageCatalogUrl.plus(it) },
                        callIcon = BaseDrawables.ic_call_selector,
                        isCommunicationInfoDimmed = false
                    ),
                    senderType = UserType.DRIVER.typeId,
                    userLocation = OtherSideLocation(
                        order.dropOffLocation?.latitude ?: 0.0, order.dropOffLocation?.longitude
                    ),
                    chatIcon = BaseDrawables.ic_chat_selector,
                    countIcon = BaseDrawables.orange_oval_chat_message
                )
            )
        }
    }

    override fun openChat(
        orderId: String,
        orderType: Int,
        firstUserName: String?,
        secondUserName: String?,
        phoneNumber: String?,
        receiverLocation: OtherSideLocation
    ) {
        val chatOtherSideInfo = ChatInfo(
            senderName = firstUserName ?: "",
            receiverName = secondUserName ?: "",
            receiverPhone = phoneNumber ?: "",
            receiverLocation = receiverLocation
        )
        CourierChatActivity.start(this, orderId ?: "", orderType, chatOtherSideInfo)
    }

}