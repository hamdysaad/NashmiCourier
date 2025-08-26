package com.mnasat.nashmi.courier.presentation.home.main


//import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdManager
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.IdRes
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import app.shgardi.generalconfig.GeneralConfigSingle
import base.shgardi.basestructure.presentation.dialogs.UnSuspendDialog
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.clean.domain.useCases.base.socket.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.clean.domain.useCases.base.socket.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.OrderProcessLauncher
import com.mnasat.nashmi.courier.databinding.CourierActivityMainBinding
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.notifyArriving.ArrivalNotifierSingle
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSingle
import com.mnasat.nashmi.courier.presentation.authentication.CourierActivatedDialog
import com.mnasat.nashmi.courier.presentation.authentication.suspension.TempSuspensionDialogWrapper
import com.mnasat.nashmi.courier.presentation.authentication.updateprofile.UpdateProfileActivity
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.dialog.UpdateProfileAlertDialog
import com.mnasat.nashmi.courier.presentation.dialogs.UpdateProfileDialog
import com.mnasat.nashmi.courier.presentation.home.containers.progress.ProgressContainerHandler
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.SharedViewModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.rate.OrderMapper
import com.mnasat.nashmi.courier.presentation.rate.RateDialog
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.settings.SettingsEvent
import com.mnasat.nashmi.courier.presentation.updatelocation.premiumprogram.ProgramShiftAdapter
import com.mnasat.nashmi.courier.presentation.utiles.ACCEPT_ORDER
import com.mnasat.nashmi.courier.presentation.utiles.BatteryUtils
import com.mnasat.nashmi.courier.presentation.utiles.CALL_US
import com.mnasat.nashmi.courier.presentation.utiles.CallHandler
import com.mnasat.nashmi.courier.presentation.utiles.DELIVERY_FEE_ORDER_INTEGRATION
import com.mnasat.nashmi.courier.presentation.utiles.FCM_NOTIFICATION_TYPE
import com.mnasat.nashmi.courier.presentation.utiles.IS_FCM_TOKEN_SENT
import com.mnasat.nashmi.courier.presentation.utiles.MyPrefs
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType.PAYMENT
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID_LIST_QUEUE
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_IS_FROM_QUEUE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.presentation.utiles.STATIC_URLS
import com.mnasat.nashmi.courier.presentation.utiles.UPDATED_LOCATION_LAT
import com.mnasat.nashmi.courier.presentation.utiles.UPDATED_LOCATION_LNG
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_LOCATION
import com.mnasat.nashmi.courier.presentation.utiles.USER_TYPE
import com.mnasat.nashmi.courier.presentation.utiles.cacheExpiration
import com.mnasat.nashmi.courier.presentation.utiles.initFireBaseRemoteConfig
import com.mnasat.nashmi.courier.presentation.utiles.restartApp
import com.mnasat.nashmi.courier.presentation.utiles.toFloat2DigitString
import com.mnasat.nashmi.courier.push_notification.Suspend
import com.shgardi.authentication.presentation.completeprofile.courier.waitforreviewdialog.CourierWaitingForReviewDialog
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.User
import com.shgardi.basecore.utils.AskNotificationPermission
import com.shgardi.basenavigation.ChatNavigator
import com.shgardi.gms_hms_location.base.DialogToOpenSetting
import com.shgardi.intercom.initIntercomUserData
import com.shgardi.intercom.logoutFromIntercom
import com.shgardi.intercom.registerIntercomUser
import com.shgardi.intercom.sendTokenToServer
import com.shgardi.intro.presentation.IntroActivity
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.rating.presentation.rate.RateOrderBottomSheetFragment
import com.shgardi.socket.foreground_service.SocketService
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.json.JSONObject
import shgardi.lib.wallet.WalletLibraryViewModel
import shgardi.order.chat.group.presentation.ChatInfo
import shgardi.order.chat.group.presentation.OtherSideLocation
import shgardi.order.chat.support.presentation.chat_support.floatingmessage.FloatingMessageViewHandler
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


@AndroidEntryPoint
open class MainActivity : CourierLocationBaseActivity<CourierActivityMainBinding>() {

    private var askNotificationPermission: AskNotificationPermission? = null
    private var callUsHandler: CallHandler? = null
    var orderPanelFragment: OrderPanelFragment? = null
    val sharedViewModel by viewModels<SharedViewModel>()
    val mainActivityViewModel: MainActivityViewModel by viewModels()
    val walletViewModel by viewModels<WalletLibraryViewModel>()
    private val runningOrderVM by viewModels<RunningOrderViewModel>()
    lateinit var navController: NavController

    @Inject
    lateinit var profilePref: ProfilePref

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle

    @Inject
    lateinit var assigningSingle: AssigningSingle

    @Inject
    lateinit var generalConfigSingle: GeneralConfigSingle

    @Inject
    lateinit var floatingMessageViewHandler: FloatingMessageViewHandler

    @Inject
    lateinit var programShiftAdapter: ProgramShiftAdapter

    @Inject
    lateinit var arrivalNotifierSingle: ArrivalNotifierSingle

//    @Inject
//    lateinit var odrdManager: OdrdManager

    @Inject
    lateinit var orderProcessLauncher: OrderProcessLauncher

    @Inject
    lateinit var progressContainerHandler: ProgressContainerHandler

    @Inject
    lateinit var chatNavigator: ChatNavigator

    var user: User = User()
    lateinit var navOptions: NavOptions
    var language = ""
    private var callUs: String? = null
    private var remoteConfig: FirebaseRemoteConfig? = null
    var rateDialog: RateDialog? = null
    private lateinit var connectivityReceiver: ConnectivityReceiver
    private lateinit var batteryReceiver: BatteryReceiver
    private var startForResult: ActivityResultLauncher<Intent>? = null
    private var unSuspendDialog: UnSuspendDialog? = null
    private var waitingForReviewDialog: CourierWaitingForReviewDialog? = null
    private var activeDialog: CourierActivatedDialog? = null
    private val settingViewModel: SettingViewModel by viewModels()

    override val layoutRes: Int
        get() = R.layout.courier_activity_main


    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        initUserInfo()
        initNavContriller()
        loadInitialAPI()
        changeLangIntercom()
        initUpdateLocation()
        initDriverStatus()
        handleUnTempSuspendDialogShowIng()
        instance = this
        initConnectivityReceiver()
        initBatteryReceiver()
        initFirebaseRemoteConfig()
        parseRemoteConfigStaticUrls()
        initNavOptions()
        observeWalletValue()
        addObserve()
        checkLastUnratedOrder()
        initStartOrderProcessForResult()
        initCallUs()
        callActivePremiumShifts()
        observeSettingsViewModelState()
        initAskNotificationPermission()
        initOdrd()
        startFloatingMesageViewService()
        addScreenOnFlag()
        startSocketService()
        initArrivalNotifierSingle()
        onNewIntent(intent)
        initProgressContainerHandler()
//        setSystemBarAppearance(BaseColors.white)
    }

    private fun initProgressContainerHandler(){
        progressContainerHandler.init()
    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        checkNotification(intent)
    }


    private fun initArrivalNotifierSingle() {
        arrivalNotifierSingle.init()
        initStackHolder()
    }

    private fun initStackHolder() {
        lifecycleScope.launch {
            programShiftAdapter.init()
        }
    }

    private fun startSocketService() {
        SocketService.startService(this)
    }

    private fun stopSocketService() {
        SocketService.stopService(this)
    }

    private fun initUserInfo() {
        user = profilePref.getUserInfo()
    }

    private fun initNavContriller() {
        navController = Navigation.findNavController(this, R.id.my_nav_host_fragment)
    }

    private fun initConnectivityReceiver() {
        connectivityReceiver = ConnectivityReceiver()
    }

    private fun initBatteryReceiver() {
        batteryReceiver = BatteryReceiver()
    }

    private fun initFirebaseRemoteConfig() {
        remoteConfig = initFireBaseRemoteConfig()
    }

    private fun initStartOrderProcessForResult() {
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    }


    private fun addScreenOnFlag() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun startFloatingMesageViewService() {
        floatingMessageViewHandler.init()
    }

    @SuppressLint("BatteryLife")
    private fun initAskBatteryOptimizationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = getSystemService(POWER_SERVICE) as PowerManager
            val isOptimized = powerManager.isIgnoringBatteryOptimizations(packageName).not()
            if (isOptimized) DialogToOpenSetting.getInstance()
                .showDialogToDisableBatteryOptimization(this) {
                    val batteryIntent = Intent()
                    batteryIntent.action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                    batteryIntent.data = Uri.parse("package:$packageName")
                    startActivity(batteryIntent)
                }
        }
    }

    /*Check Notification permission For Android 13*/
    private fun initAskNotificationPermission() {
        askNotificationPermission = AskNotificationPermission(this)
        val observLocation = object : Observer<NetworkResource<Location?>> {
            override fun onChanged(it: NetworkResource<Location?>) {
                Timber.e("initAskNotificationPermission $it")
                if (it?.data != null) {
                    askNotificationPermission?.checkAskNotificationPermission()
                    askNotificationPermission?.setOnRequestPermissionFinished {
                        Timber.e("initAskNotificationPermission approved")
                        initAskBatteryOptimizationPermission()
                    }
                    askNotificationPermission?.checkAskNotificationPermission()
                    updateDriverLocationSingle.lastLocationLD.removeObserver(this)
                }
            }
        }
        updateDriverLocationSingle.lastLocationLD.observeForever(observLocation)
    }


    private fun handleUnTempSuspendDialogShowIng() {
        lifecycleScope.launchWhenResumed {
            mainActivityViewModel.unTempSuspendDialogShowing.collect {
                it ?: return@collect
                showUnSuspendDialog()
                mainActivityViewModel.unTempSuspendDialogShowing.value = null
            }
        }
    }

    private fun initOdrd() {
//        odrdManager.with(this).initialize() // todo will be uncommented when enable odrd
    }

    private fun waitingForReviewDialog(): CourierWaitingForReviewDialog {
        if (waitingForReviewDialog == null) waitingForReviewDialog =
            CourierWaitingForReviewDialog(this)
        return waitingForReviewDialog!!
    }

    private fun activeDialog(): CourierActivatedDialog {
        if (activeDialog == null) activeDialog = CourierActivatedDialog(this)
        return activeDialog!!
    }

    private fun initDriverStatus() {
        lifecycleScope.launch {
            mainActivityViewModel.driverStatusState.collectLatest {
                Timber.e("driverStatusState.collectLatest $it")
                when (it.status) {
                    Status.LOADING -> showDriverStatusLoading()
                    Status.SUCCESS -> {
                        hideDriverStatusLoading()
                        handleDriverStatus(it.data)
                    }

                    else -> {
                        hideDriverStatusLoading()
                        toast(R.string.anErrorOccured)
                    }
                }
            }
        }
    }

    private fun hideDriverStatusLoading() {

    }

    private fun handleDriverStatus(driverStatus: DriverStatusUiState.DriverStatus?) {
        driverStatus ?: return

        /*if courier not active*/
        if (driverStatus.isActive.not()) {
            showWaitingForReviewDialog()
            return
        }

        if (driverStatus.isActive && driverStatus.isWatchedIntro.not()) {
            showIntro()
            driverStatus.isWatchedIntro = true
            return
        }

        /*If courier suspended*/
        if (driverStatus.isTempSuspended) {
            showTempSuspendDialog(driverStatus)

            return
        }
        /* check if courier updated vehicle info */
        if (!driverStatus.hasVehicleInfo){
            showUpdateCourierProfileDialog()
            return
        }
    }

    private fun showUpdateCourierProfileDialog() {
        val hasVehicleTimer = profilePref.getUserInfo().hasVehicleInfoTimer
        if (hasVehicleTimer == 0.toLong()) {
            handleProfileUpdateLogic()
        } else {
            val twentyFourHoursInMillis = 24 * 60 * 60 * 1000
            if (System.currentTimeMillis() - hasVehicleTimer >= twentyFourHoursInMillis){
                handleProfileUpdateLogic()
            }
        }
    }

    private fun handleProfileUpdateLogic() {
        UpdateProfileAlertDialog().showDialog(this,
            onAccept = {
                profilePref.setUserInfo(
                    profilePref.getUserInfo().copy(
                        hasVehicleInfoTimer = System.currentTimeMillis()
                    )
                )
            }, onDismiss = {
                profilePref.setUserInfo(
                    profilePref.getUserInfo().copy(
                        hasVehicleInfoTimer = System.currentTimeMillis()
                    )
                )
            })
    }

    private fun showIntro() {
        if (MyPrefs.getMainState() == 0) {
            val introActivityIntent = Intent(this, IntroActivity::class.java)
            startActivity(introActivityIntent)
        }
    }

    private fun showTempSuspendDialog(driverStatus: DriverStatusUiState.DriverStatus?) {
        lifecycleScope.launchWhenResumed {
            TempSuspensionDialogWrapper.getInstance()
                .showDialog(context = this@MainActivity,
                    reason = driverStatus?.reason ?: "",
                    suspensionTime = driverStatus?.suspensionTime ?: 0L,
                    onContactUsClicked = {
                        openChatSupport()
                    },
                    onTimerFinished = {
                        onSuspensionTimeFinished()
                    })
        }
    }

    private fun openChatSupport() {
        chatNavigator.openChatSessions(this)

    }

    private fun onSuspensionTimeFinished() {
        val isCourierSuspended = profilePref.getUserInfo().isSuspended ?: false
        if (isCourierSuspended.not()) return

        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            isSuspended = false
        })
    }

    private fun showWaitingForReviewDialog() {
        lifecycleScope.launch(Dispatchers.Main) {
            if (waitingForReviewDialog().dialog.isShowing) return@launch
            dismissDialogs()
            delay(500)
            waitingForReviewDialog().showDialog { waitingForReviewDialog = null }
        }
    }

    private fun showUnSuspendDialog() {
        lifecycleScope.launchWhenResumed {
            unSuspendDialog = UnSuspendDialog(this@MainActivity)
            unSuspendDialog?.showDialog {
                unSuspendDialog = null
            }
        }
    }

    private fun showDriverStatusLoading() {
//        TODO("Not yet implemented")
    }

    private fun initUpdateLocation() {
        updateDriverLocationSingle.initLocationUpdate(this)
    }

    private fun observeSettingsViewModelState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                settingViewModel.loadingState().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }


        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                settingViewModel.errorState().collectLatest {
                    toast(it.first ?: getString(it.second))
                }
            }
        }

        settingViewModel.event.observe(this) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is SettingsEvent.RestartTheApp -> {
                        FCMManager.subscribeMainTopic()
                        restartApp(this)
                    }
                }
            }
        }

    }

    private fun initIntercom(user: User?) {

        user ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            logoutFromIntercom()
            registerIntercomUser("${USER_TYPE}_${user?.phoneNumber}_2")
            initIntercomUserData(
                userId = user.id.orEmpty(),
                name = user.name,
                email = user.email,
                phoneNumber = user.phoneNumber,
                orderId = "",
                userType = USER_TYPE
            )

            FCMManager.prepareFCMToken(this@MainActivity) {
                sendTokenToServer(
                    application,
                    if (it.contains("fcmTokenProvider")) it.removeSuffix("/fcmTokenProvider_2")
                    else it
                )
            }
        }
    }


    private fun callActivePremiumShifts() {
        assigningSingle.initObservers()
    }

    private fun initCallUs() {
        callUsHandler = CallHandler(activity = this, phone = callUs)
        cacheExpiration?.let { remoteConfig?.fetch(it) }
        remoteConfig?.activate()
    }

    fun callUs() {
        callUsHandler?.makeCall()
    }

    private fun checkLastUnratedOrder() {
        mainActivityViewModel.checkLastUnratedOrder {
            lifecycleScope.launchWhenResumed {
                RateOrderBottomSheetFragment.show(
                    supportFragmentManager,
                    false,
                    it,
                    null
                )
            }
        }
    }

    fun popStackThenNavigateToNewOrderProcess(orderId: String?) {
        navController.popBackStack()
        navigateToOrderProcess(orderId)
    }

    fun navigateToOrderProcess(id: String?) {
        orderProcessLauncher.from(this)
            .orderId(id)
            .result(startForResult)
            .start()
    }

    private var walletValue: String = "0.0"

    private fun checkNotification(intent: Intent?) {
        val type = intent?.getStringExtra(FCM_NOTIFICATION_TYPE)
        val orderType = intent?.getStringExtra("orderType")
        val orderId = intent?.getStringExtra("orderId")
        val notificationType = intent?.getStringExtra("notificationType")
        Timber.e("checkNotification $orderId")
        Timber.e("checkNotification notificationType $notificationType")
        if (intent != null) {
            if (intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)) {
                isFcmSent = intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)
            } else if (intent.getStringExtra(ACCEPT_ORDER) == ACCEPT_ORDER) {
                sharedViewModel.acceptOrderAutomatically(true)
            }
        }

        if (notificationType == NotificationType.COMPENSATION_REQUEST) {
            startActivity(Intent(this, CompensationActivity::class.java))
            return
        }

        if (type == NotificationType.CHAT_MESSAGE) {
            openOrderingChatByOrderId(orderId , orderType?.toInt() ?: -1)
            return
        }

        if (notificationType == NotificationType.NEW_ORDER) {
            if (!orderId.isNullOrEmpty()) {
                navigateToMapOrderDetailsFragment(orderId, 0.0)
            }
            return
        }

        if (notificationType == NotificationType.COURIER_DOCUMENTS_UPDATED) {
            navController.navigate(R.id.editDocumentsFragment)
            return
        }
    }

    private fun openOrderingChatByOrderId(orderId: String? , orderType: Int) {
        orderId ?: return
        lifecycleScope.launchWhenResumed {
            mainActivityViewModel.getChatInfoByOrderId(orderId).collectLatest {
                val chatInfo = it.data ?: return@collectLatest
                openChatActivity(orderId, chatInfo, orderType)
            }
        }
    }


    private fun openChatActivity(orderId: String, chatInfo: ChatInfo , orderType: Int) {
        CourierChatActivity.start(this@MainActivity, orderId, orderType, chatInfo)
    }

    private fun showUpdateProfileDialog() {
        UpdateProfileDialog.showDialog(
            this@MainActivity,
            generalConfigSingle.getGeneralConfigModel().isForceUpdateDriverProfile()
        ) {
            UpdateProfileActivity.start(this)
        }
    }

    private fun addObserve() {

        mainActivityViewModel.rateStatusCode.observe(this, Observer {
            if (it == null) return@Observer
            Toast.makeText(this, getString(R.string.thank_you_for_rating), Toast.LENGTH_SHORT)
                .show()
        })

    }


    private fun loadInitialAPI() {
        if (profilePref.oldUserNeedUpdate == true) {
            showUpdateProfileDialog()
        }
    }

    private fun changeLangIntercom() {
        parseRemoteConfigStaticUrls()
        Intercom.client().updateUser(
            UserAttributes.Builder().withLanguageOverride(
                when (Locale.getDefault().language) {
                    "en" -> "en-US"
                    else -> "ar-SA"
                }
            ).build()
        )

    }

    private fun observeWalletValue() {
        lifecycleScope.launchWhenResumed {
            walletViewModel.amountFlowState.collectLatest {
                walletValue = it.data?.toDouble()?.toFloat2DigitString() ?: "0.0"
            }
        }
    }


    override fun onResume() {
        super.onResume()

        try {
            registerCurrentOrdersBroadcast(true)
            registerBroadcastUpdateWallet()

            LocalBroadcastManager.getInstance(this).registerReceiver(
                mSocketOrderReceived, IntentFilter(ORDER_DETAILS)
            )

            LocalBroadcastManager.getInstance(this).registerReceiver(
                mSocketLocationUpdated, IntentFilter(UPDATE_LOCATION)
            )

        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    override fun onStop() {
        super.onStop()
    }

    private val mSocketLocationUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val locationLat = intent.getStringExtra(UPDATED_LOCATION_LAT)
            val locationLng = intent.getStringExtra(UPDATED_LOCATION_LNG)
            locationLat?.let {
                locationLng?.let { it1 ->
                    sharedViewModel.locationUpdated(
                        it, it1
                    )
                }
            }
            Timber.d("location updated")
        }
    }


    private val mFCMWalletUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateWalletValue()
        }
    }

    private fun updateWalletValue() {
        walletViewModel.fetchWalletValue()
    }


    private val mSocketOrderReceived = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            Timber.d("Received Order")

            rateDialog?.dismissRateDialog()
        }
    }

    private fun dismissDialogs() {
        unSuspendDialog?.dismiss()
        waitingForReviewDialog?.dismiss()
        activeDialog?.dismiss()
        TempSuspensionDialogWrapper.getInstance().dismiss()
    }

    override fun onPause() {
        super.onPause()
        registerCurrentOrdersBroadcast(false)
        registerBroadcastUpdateWallet(false)

        dismissDialogs()

        try {
            rateDialog = null
            if (mSocketOrderReceived.isOrderedBroadcast) unregisterReceiver(mSocketOrderReceived)
            if (mSocketLocationUpdated.isOrderedBroadcast) unregisterReceiver(
                mSocketLocationUpdated
            )
            if (mFCMWalletUpdated.isOrderedBroadcast) unregisterReceiver(mFCMWalletUpdated)
            if (BatteryUtils.mBatInfoReceiver.isOrderedBroadcast) unregisterReceiver(
                BatteryUtils.mBatInfoReceiver
            )
        } catch (e: RuntimeException) {
            e.printStackTrace()
        }
    }


    private fun initNavOptions() {
        navOptions =
            NavOptions.Builder().setEnterAnim(R.anim.nothing).setExitAnim(R.anim.nothing)
                .setPopEnterAnim(R.anim.nothing).setPopExitAnim(R.anim.nothing).build()
    }


    private fun registerBroadcastUpdateWallet(b: Boolean = true) {
        if (!b) {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(mFCMWalletUpdated)
            return
        }

        LocalBroadcastManager.getInstance(this).registerReceiver(
            mFCMWalletUpdated, IntentFilter(PAYMENT)
        )
    }


    fun navigateToEitherUpdateOrProfileFragment() {
        if (profilePref.oldUserNeedUpdate == true) showUpdateProfileDialog()
        else setFragmentDestination(R.id.newPersonalProfileFragment, null)
    }


    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS)
        val staticUrlsJsonObject = staticUrlsString?.let { JSONObject(it) }
        callUs = staticUrlsJsonObject?.get(CALL_US).toString()
    }

    override fun onBackPressed() {
        try {
            super.onBackPressed()
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

    }


    private fun setFragmentDestination(@IdRes resId: Int, bundle: Bundle?) {
        runOnUiThread {
            navController.navigate(resId, bundle, navOptions)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        stopSocketService()
        updateDriverLocationSingle.release()
        floatingMessageViewHandler.dismiss()
        try {
            if (connectivityReceiver.isOrderedBroadcast) unregisterReceiver(connectivityReceiver)

            if (batteryReceiver.isOrderedBroadcast) unregisterReceiver(batteryReceiver)

        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
        MyPrefs.setMainState(0)
//        odrdManager.clear()
    }


    private fun saveLocale(it: ProfileResponse) {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            name = it.fullName
            email = it.email
            id = it.id
            gender = it.gender
            profilePictureUrl = imageIdentityURL + it.profilePictureUrl
            nationalId = it.nationalId
            natilonalityWithProfileImage = imageIdentityURL + it.photoWithIdImageURL
            licenseNumber = imageIdentityURL + it.licenseNumber
            nationalIdImageUrl = imageIdentityURL + it.nationalIdImageUrl
            id = it?.id
            licenseNumberPicture = imageIdentityURL + it?.licenseNumberPicture
            profilePicturePath = imageIdentityURL + it?.profilePictureUrl
            vehicleRegistrationImageURL = imageIdentityURL + it.vehicleRegistrationImageURL
        })
    }


    fun navigateToMapOrderDetailsFragment(orderId: String, integrationDeliveryFee: Double?) {
        if (this::navController.isInitialized) {
            navController.navigate(R.id.acceptOrder, Bundle().apply {
                putString(ORDER_ID_LIST_QUEUE, orderId)
                putDouble(DELIVERY_FEE_ORDER_INTEGRATION, integrationDeliveryFee ?: 0.0)
                putBoolean(ORDER_IS_FROM_QUEUE, true)
            })
        }
    }

    fun showDialogRating(order: OrderModel?) {

        try {
            order?.run {
                supportFragmentManager.executePendingTransactions()
                OrderMapper.mapOrderModelToUnratedOrderModel(order)?.let {
                    RateOrderBottomSheetFragment.show(
                        supportFragmentManager, true, it, null
                    )
                }
            }

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }

    fun navigateToChat(order: RunningOrdersResponse) {
        val chatOtherSideInfo = ChatInfo(
            senderName = profilePref.getUserInfo().name ?: "",
            receiverName = order.name.toString(),
            receiverPhone = order.phoneNumber ?: "",
            receiverLocation = OtherSideLocation(
                order.dropOffLocation?.latitude ?: 0.0, order.dropOffLocation?.longitude ?: 0.0
            )
        )
        CourierChatActivity.start(this, order.id ?: "", order.orderType ?: -1, chatOtherSideInfo)
    }

    private val showDialogRatingBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            Timber.e("onReceive ${p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)}")
            val order: OrderModel? = p1?.extras?.get(orderModel) as OrderModel?
            showDialogRating(order)
        }
    }
    private val refreshCurrentOrdersBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            refreshCurrentOrders()
        }
    }

    private fun refreshCurrentOrders() {
        //Every time we will refresh the orders from main activity we need to refresh the orders count
        runningOrderVM.refreshRunningOrders(true)
    }

    private fun registerCurrentOrdersBroadcast(b: Boolean) {
        Timber.e("registerCurrentOrdersBroadcast $b")
        try {
            if (b)
                LocalBroadcastManager.getInstance(this)
                    .registerReceiver(refreshCurrentOrdersBroadcast, IntentFilter(refreshCurrentOrdersAction))
            else unregisterReceiver(refreshCurrentOrdersBroadcast)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    }


    companion object {

        var isFcmSent = false
        var isShowTempSuspendDialog = true
        var isNotificationChat = false
        var isOrderFinished = true
        var isBankAccountFragment = false
        var instance: MainActivity? = null


        //Intent fitlers
        const val USER_ACTIVATED_INTENT_FILTER = "user_activated_filter"
        const val IS_ACTIVE_TAG = "is_active"

        const val SHOW_WAITING_FOR_REVIEW_DIALOG_FILTER = "show_waiting_for_review_dialog"
        const val ON_SUSPENSION_TIME_FINISHED = "on_suspension_time_finished"

        const val refreshCurrentOrdersAction = "refresh_current_orders__action"
        const val showDialogRatingAction = "show_dialog_rating_action"
        const val orderModel = "order_model"
        const val EXTRA_ORDER_FILTER = "extra_order_filter"


        const val SHOW_UNSUSPENDED_DIALOG = "show_unsuspended_dialog"

        const val SHOW_TEMP_SUSPENDED_DIALOG = "show_temp_suspended_dialog"
        const val TEMP_SUSPENSION_OBJECT = "temp_suspension_object"


        fun start(
            context: Context?,
            showTempSuspendDialog: Boolean = false,
            showUnsuspendedDialog: Boolean = false,
            tempSuspensionObject: Suspend? = null
        ) {
            val intent = Intent(context, MainActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            or Intent.FLAG_ACTIVITY_CLEAR_TASK
                )
                putExtra(SHOW_UNSUSPENDED_DIALOG, showUnsuspendedDialog)
                putExtra(SHOW_TEMP_SUSPENDED_DIALOG, showTempSuspendDialog)
                putExtra(TEMP_SUSPENSION_OBJECT, tempSuspensionObject)
            }
            context?.startActivity(intent)
        }
    }
}


interface ResponseListener {
    fun onSuccess(response: retrofit2.Response<*>)
    fun onFailure(response: retrofit2.Response<*>)
    fun onFailure()
}
