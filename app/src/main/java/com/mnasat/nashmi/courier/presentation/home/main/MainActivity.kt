package com.mnasat.nashmi.courier.presentation.home.main


import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.IdRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Status.ERROR
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.intercom.sendTokenToServer
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.waitforreviewdialog.CourierWaitingForReviewDialog
import base.shgardi.basestructure.presentation.dialogs.UnSuspendDialog
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import base.shgardi.basestructure.utils.PolygonUtils
import base.shgardi.basestructure.wallet.WalletVM
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.isAppInForeground
import com.mnasat.nashmi.courier.base.socket.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.base.socket.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSingle
import com.mnasat.nashmi.courier.presentation.authentication.CourierActivatedDialog
import com.mnasat.nashmi.courier.presentation.authentication.suspension.TempSuspensionDialogWrapper
import com.mnasat.nashmi.courier.presentation.authentication.updateprofile.UpdateProfileActivity
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.dialog.IdentityDialog
import com.mnasat.nashmi.courier.presentation.dialogs.UpdateProfileDialog
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelFragment
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details.OrderDetailsRunningActivity
import com.mnasat.nashmi.courier.presentation.models.LauncherType
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.SharedViewModel
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdManager
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.rate.OrderMapper
import com.mnasat.nashmi.courier.presentation.rate.RateDialog
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.settings.SettingsEvent
import com.mnasat.nashmi.courier.presentation.supportchat.startSupportChat
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler.Companion.REFRESH_UNREAD_MESSAGES_COUNT_ACTION
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType.PAYMENT
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes
import kotlinx.android.synthetic.main.main_toolbar.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext


@AndroidEntryPoint
open class MainActivity : BaseActivity(), CoroutineScope {

    private var callUsHandler: CallHandler? = null
    var orderPanelFragment: OrderPanelFragment? = null
    val sharedViewModel by viewModels<SharedViewModel>()
    val mainActivityViewModel: MainActivityViewModel by viewModels()
    val mainFragmentModel by viewModels<MainFragmentViewModel>()
    val walletVM by viewModels<WalletVM>()
    val homeViewModel by viewModels<HomeViewModel>()
    private val runningOrderVM by viewModels<RunningOrderViewModel>()
    private val orderPanelVM by viewModels<OrderPanelViewModel>()
    lateinit var navController: NavController

    @Inject
    lateinit var profilePref: ProfilePref
    @Inject
    lateinit var odrdManager: OdrdManager

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle
    var user: User = User()
    private var job: Job? = null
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
    private fun waitingForReviewDialog(): CourierWaitingForReviewDialog {
        if (waitingForReviewDialog == null) waitingForReviewDialog =
            CourierWaitingForReviewDialog(this)
        return waitingForReviewDialog!!
    }

    private var activeDialog: CourierActivatedDialog? = null
    private fun activeDialog(): CourierActivatedDialog {
        if (activeDialog == null) activeDialog = CourierActivatedDialog(this)
        return activeDialog!!
    }

    private val settingViewModel: SettingViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission is granted, thanks.
        } else {
            //Ohh shit
        }
    }


    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //unsuspended dialog
        checkIfShouldShowAnyDialogs()

        user = profilePref.getUserInfo()
        initIntercom(user)
        setContentView(R.layout.courier_activity_main)
        navController = Navigation.findNavController(this, R.id.my_nav_host_fragment)
        loadInitialAPI()
        checkIfUserActivated()
        //intercom
        changeLangIntercom()

        updateDriverLocationSingle.requestLocationUpdate(this)

        instance = this

        job = Job()

        connectivityReceiver = ConnectivityReceiver()
        batteryReceiver = BatteryReceiver()

        remoteConfig = initFireBaseRemoteConfig()
        parseRemoteConfigStaticUrls()
        initNavOptions()
        runOnUiThread {
            val intent = intent
            if (intent != null) {
                if (intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)) {
                    isFcmSent = intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)
                } else if (intent.getStringExtra(ACCEPT_ORDER) == ACCEPT_ORDER) {
                    sharedViewModel.acceptOrderAutomatically(true)
                }
            }
        }

        observeWalletValue()

        checkNotification()
        addObserve()

        checkLastUnratedOrder()

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                //refreshCurrentOrders()
            }

        initCallUs()
        callActivePremiumShifts()

        observeSettingsViewModelState()

        initOdrd()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            checkNotificationPermission()
    }

    private fun initOdrd() {
        odrdManager.with(this).initialize()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkNotificationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED -> {
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) -> {
                AlertDialog.Builder(this).setTitle(getString(R.string.title_enable_notifications))
                    .setMessage(getString(R.string.message_enable_notifications))
                    .setPositiveButton(getString(R.string.btn_settings)) { _, _ ->
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        val uri: Uri = Uri.fromParts("package", packageName, null)
                        intent.data = uri
                        startActivity(intent)
                    }.setNegativeButton(getString(R.string.btn_not_now)) { _, _ ->

                    }.show()
            }
            else -> {
                requestPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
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
            base.shgardi.basestructure.intercom.registerIntercomUser("${USER_TYPE}_${user?.phoneNumber}_2")
            base.shgardi.basestructure.intercom.initIntercomUserData(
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

    private fun checkIfShouldShowAnyDialogs() {
        val showUnsuspendedDialog = intent.getBooleanExtra(SHOW_UNSUSPENDED_DIALOG, false)
        val showTempSuspendDialog = intent.getBooleanExtra(SHOW_TEMP_SUSPENDED_DIALOG, false)
        val suspensionObject = intent.getParcelableExtra<Suspend>(TEMP_SUSPENSION_OBJECT)

        when {
            showTempSuspendDialog && suspensionObject != null -> {
                if (suspensionObject.suspendedTill > 0) TempSuspensionDialogWrapper.getInstance()
                    .showDialog(context = this,
                        reason = suspensionObject.reason,
                        suspensionTime = suspensionObject.suspendedTill,
                        onContactUsClicked = {
                            NavigationHandler.navigateToCustomerSupport(this)
                        },
                        onTimerFinished = {
                            onSuspensionTimeFinished()
                        })
            }
            showUnsuspendedDialog -> {
                showUnSuspendDialog()
            }
            profilePref.getUserInfo().isActivated == false -> {
                showWaitingForReviewDialog()
            }
        }
    }

    private fun callActivePremiumShifts() {
        AssigningSingle.initObservers()
        runningShiftSingle.loadActiveShifts()
    }

    override fun onStart() {
        super.onStart()

        matchDriverConnectionStatusWithServer()

        refreshCurrentOrders()

        registerReceiver(userStatusReceiver, IntentFilter().apply {
            addAction(USER_ACTIVATED_INTENT_FILTER)
            addAction(SHOW_WAITING_FOR_REVIEW_DIALOG_FILTER)
            addAction(SHOW_TEMP_SUSPENDED_DIALOG)
            addAction(SHOW_UNSUSPENDED_DIALOG)
        })

    }

    private fun initCallUs() {
        callUsHandler = CallHandler(activity = this, phone = callUs)
        cacheExpiration?.let { remoteConfig?.fetch(it) }
        remoteConfig?.activate()
    }

    fun callUs() {
        callUsHandler?.makeCall()
    }


    //TODO to be deleted
    @Inject
    lateinit var apiServices: ApiServices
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
        runBlocking {
            navController.popBackStack()
            navigateToOrderProcess(orderId)
        }
    }


    fun navigateToOrderProcess(id: String?) {
        NewOrderProcessActivity.start(this@MainActivity, startForResult, id)
    }

    private var walletValue: String = "0.0"
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job!!


    private fun checkNotification() {
        Timber.e("checkNotification ${intent?.getStringExtra(orderId)} ${intent?.getStringExtra("notificationType")}")

        val notificationType = intent?.getStringExtra("notificationType")

        if (notificationType == NotificationType.CHAT_SUPPORT_MESSAGE && SupportChatPrefs.isLaunchFromNotification()) {
            startSupportChat(this, LauncherType.NOTIFICATION)
            return
        }

        if (notificationType == NotificationType.COMPENSATION_REQUEST) {
            startActivity(Intent(this, CompensationActivity::class.java))
            return
        }

        if (notificationType == NotificationType.CHAT_MESSAGE) {
            val orderId = intent?.getStringExtra(orderId)
            if (!orderId.isNullOrEmpty()) {
                isNotificationChat = true
                CourierChatActivity.start(this, orderId, ChatOtherSideInfo())
            }
            return
        }

        if (notificationType == NotificationType.NEW_ORDER) {
            val orderId = intent?.getStringExtra(orderId)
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

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Timber.e("onNewIntent")
    }

    private fun matchDriverConnectionStatusWithServer() {
        lifecycleScope.launch {
            getCurrentLocation { location ->
                orderPanelVM.getDriverStatus(onSuccess = {
                    if (it.driverStatus?.canFetchOrdered() == true) {
                        fetchOrderQueue()
                    }
                    orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                        isOnline = it.driverStatus?.isOn ?: false
                        latitude = location.data?.latitude
                        longitude = location.data?.longitude
                    })
                }, onError = {
                    toast(it ?: getString(R.string.anErrorOccured))
                })
            }
        }
    }


    private fun checkIfUserActivated() {
        updateDriverLocationSingle.lastLocationLD.observe(this) {
            if (it.status == ERROR || it.data == null) {
                showErrorMsgDialog(getString(R.string.need_open_location))
            }
        }
    }

    private fun showUpdateProfileDialog() {
        UpdateProfileDialog.showDialog(
            this@MainActivity, GeneralConfig.instance?.forceUpdateDriverProfile
        ) {
            UpdateProfileActivity.start(this)
        }
    }


    fun fetchOrderQueue(filter: Int = OrdersFilter.NEARBY) {
        Timber.e("fetchOrderQueue")
        getCurrentLocation {
            orderPanelVM.getOrderQueue(it.data, filter)
        }
    }

    private fun addObserve() {

        mainFragmentModel.isDriverActiveLiveData.observe(this@MainActivity, Observer {
            if (it == null) return@Observer
            IdentityDialog(profilePref).showDialog(this, it.response.isActive)
        })

        mainFragmentModel.isDriveActiveError.observe(this@MainActivity, Observer {
            doToast(this@MainActivity, getString(it))
        })

        mainActivityViewModel.rateStatusCode.observe(this, Observer {
            if (it == null) return@Observer
            Toast.makeText(this, getString(R.string.thank_you_for_rating), Toast.LENGTH_SHORT)
                .show()
        })

    }


    private fun loadInitialAPI() {

        //general config
        lifecycleScope.launch {
            homeViewModel.getGeneralConfiguration()
        }

        homeViewModel.getGeneralConfigLiveData.observe(this, Observer {
            GeneralConfig.instance = it.response

            Timber.e("loadInitialAPI: ${it.response?.compensationFeature}")
            if (profilePref.oldUserNeedUpdate == true) {
                showUpdateProfileDialog()
            }

        })
        //polygon points
        homeViewModel.getPolygonsGeometry()

        homeViewModel.getPolygonsLiveData.observe(this, Observer { it ->
            PolygonUtils.saveGeometries(it)
        })

    }

    private fun changeLangIntercom() {
        Intercom.client().updateUser(
            UserAttributes.Builder().withLanguageOverride(
                getAppLanguage()
            ).build()
        )
    }

    private fun observeWalletValue() {
        walletVM.onWalletValueRes.observe(this, Observer {
            Timber.d("TestingWalletValue main %s", it.data?.response?.balance ?: "0")
            walletValue = it.data?.response?.balance?.toDouble()?.toFloat2DigitString() ?: "0.0"
        })
    }


    override fun onResume() {
        super.onResume()

        try {

            registerRefreshOrderPanelBroadcast(true)
            registerShowDialogRating(true)
            registerCurrentOrdersBroadcast(true)

            registerBroadcastUpdateWallet()

            isAppInForeground = true

            LocalBroadcastManager.getInstance(this).registerReceiver(
                mSocketOrderReceived, IntentFilter(ORDER_DETAILS)
            )

            LocalBroadcastManager.getInstance(this).registerReceiver(
                mSocketLocationUpdated, IntentFilter(UPDATE_LOCATION)
            )


            registerReceiver(
                runningOrderVM.refreshUnreadMessagesCountReceiver,
                IntentFilter(REFRESH_UNREAD_MESSAGES_COUNT_ACTION)
            )

        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }


    private fun registerShowDialogRating(b: Boolean) {

        try {

            if (b) registerReceiver(showDialogRatingBroadcast, IntentFilter(showDialogRatingAction))
            else unregisterReceiver(showDialogRatingBroadcast)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }

    override fun onStop() {
        super.onStop()
        isAppInForeground = false

        unregisterReceiver(userStatusReceiver)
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
        walletVM.updateWalletValue()
    }

    private val userStatusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                USER_ACTIVATED_INTENT_FILTER -> {
                    val isActive = intent.getBooleanExtra(IS_ACTIVE_TAG, false)
                    if (isActive) {
                        dismissDialogs()
                        activeDialog().showDialog { activeDialog = null }
                    } else {
                        showWaitingForReviewDialog()
                    }

                    getLocationBuilder()?.addOnSuccess { currentLatLng ->
                        orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                            isOnline = isActive
                            latitude = currentLatLng?.latitude
                            longitude = currentLatLng?.longitude
                        })
                    }?.getLocation()
                }
                SHOW_WAITING_FOR_REVIEW_DIALOG_FILTER -> {
                    showWaitingForReviewDialog()
                }
                SHOW_TEMP_SUSPENDED_DIALOG -> {
                    val suspensionObject =
                        intent.getParcelableExtra<Suspend>(TEMP_SUSPENSION_OBJECT)
                    if ((suspensionObject?.suspendedTill ?: 0) > 0) {
                        lifecycleScope.launch(Dispatchers.Main) {
                            delay(500)
                            TempSuspensionDialogWrapper.getInstance()
                                .showDialog(context = this@MainActivity,
                                    reason = suspensionObject?.reason ?: "",
                                    suspensionTime = suspensionObject?.suspendedTill ?: 0,
                                    onContactUsClicked = {
                                        NavigationHandler.navigateToCustomerSupport(this@MainActivity)
                                    },
                                    onTimerFinished = {
                                        onSuspensionTimeFinished()
                                    })
                        }
                    }
                }
                ON_SUSPENSION_TIME_FINISHED -> {
                    onSuspensionTimeFinished()
                }
                SHOW_UNSUSPENDED_DIALOG -> {
                    showUnSuspendDialog()
                }
            }

        }
    }

    @Synchronized
    private fun onSuspensionTimeFinished() {
        val isCourierSuspended = profilePref.getUserInfo().isSuspended ?: false
        if (isCourierSuspended.not()) return

        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            isSuspended = false
        })
        getLocationBuilder()?.addOnSuccess { currentLatLng ->
            orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                isOnline = isActive
                latitude = currentLatLng?.latitude
                longitude = currentLatLng?.longitude
            }) {
                if (it.driverStatus?.isActive == true) showUnSuspendDialog()
            }
        }?.getLocation()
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
        unSuspendDialog = UnSuspendDialog(this)
        unSuspendDialog?.showDialog {
            unSuspendDialog = null
        }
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
        registerRefreshOrderPanelBroadcast(false)
        registerCurrentOrdersBroadcast(false)
        registerBroadcastUpdateWallet(false)

        unregisterReceiver(runningOrderVM.refreshUnreadMessagesCountReceiver)

        dismissDialogs()

        try {
            rateDialog = null
            if (mSocketOrderReceived.isOrderedBroadcast) unregisterReceiver(mSocketOrderReceived)
            if (mSocketLocationUpdated.isOrderedBroadcast) unregisterReceiver(mSocketLocationUpdated)
            if (mFCMWalletUpdated.isOrderedBroadcast) unregisterReceiver(mFCMWalletUpdated)
            if (BatteryUtils.mBatInfoReceiver.isOrderedBroadcast) unregisterReceiver(BatteryUtils.mBatInfoReceiver)
        } catch (e: RuntimeException) {
            e.printStackTrace()
        }
    }


    private fun initNavOptions() {
        navOptions = NavOptions.Builder().setEnterAnim(R.anim.nothing).setExitAnim(R.anim.nothing)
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


    fun setDelimiterLineVisibility(isVisible: Boolean) {
        line.isVisible = isVisible
    }


    override fun onDestroy() {
        super.onDestroy()
        try {
            if (connectivityReceiver.isOrderedBroadcast) unregisterReceiver(connectivityReceiver)

            if (batteryReceiver.isOrderedBroadcast) unregisterReceiver(batteryReceiver)

        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
        job?.cancel()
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

    fun navigateToOrderProcessFragment(orderId: String?) {
        NewOrderProcessActivity.start(this@MainActivity, startForResult, orderId)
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

        val chatOtherSideInfo = ChatOtherSideInfo(
            name = (if (order.orderType == OrderType.FOOD.type) order.name + " & " + order.pickup_Details
            else order.name).toString(),
            phone = order.phoneNumber ?: "",
            userType = UserType.USER.typeId,
            otherSideLocation = OtherSideLocation(
                order.dropOffLocation?.latitude ?: 0.0, order.dropOffLocation?.longitude ?: 0.0
            )
        )
        CourierChatActivity.start(this, order.id ?: "", chatOtherSideInfo)
    }

    fun navigateToOrderDetailsActivity(id: String, isRunning: Boolean) {
        OrderDetailsRunningActivity.start(this, id, isRunning)
    }

    fun navigateToPutPriceFragment(id: String?, startForResult: ActivityResultLauncher<Intent>?) {

        //IssueInvoiceActivity.navigateToPutPriceFragment(startForResult, this, id)
    }


    private val refreshOrderPanelBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            Timber.e("onReceive ${p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)}")
            val filter =
                p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY) ?: OrdersFilter.NEARBY
            fetchOrderQueue(filter)
        }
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

    private fun registerRefreshOrderPanelBroadcast(b: Boolean) {

        Timber.e("registerRefreshOrderPanelBroadcast $b")

        try {
            if (b) registerReceiver(
                refreshOrderPanelBroadcast, IntentFilter(refreshOrderPanelAction)
            )
            else unregisterReceiver(refreshOrderPanelBroadcast)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun registerCurrentOrdersBroadcast(b: Boolean) {
        Timber.e("registerCurrentOrdersBroadcast $b")
        try {
            if (b) registerReceiver(
                refreshCurrentOrdersBroadcast, IntentFilter(refreshCurrentOrdersAction)
            )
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
        const val refreshOrderPanelAction = "refresh_order_panel_action"
        const val showDialogRatingAction = "show_dialog_rating_action"
        const val orderModel = "order_model"
        const val EXTRA_ORDER_FILTER = "extra_order_filter"


        const val SHOW_UNSUSPENDED_DIALOG = "show_unsuspended_dialog"

        const val SHOW_TEMP_SUSPENDED_DIALOG = "show_temp_suspended_dialog"
        const val TEMP_SUSPENSION_OBJECT = "temp_suspension_object"


        fun sendRefreshOrderPanelBoradCast(
            context: Context?, orderFilter: Int = OrdersFilter.NEARBY
        ) {
            context?.sendBroadcast(Intent(refreshOrderPanelAction).apply {
                putExtra(EXTRA_ORDER_FILTER, orderFilter)
            })
        }


        fun sendRefreshCurrentOrdersBoradCast(context: Context?) {
            context?.sendBroadcast(Intent(refreshCurrentOrdersAction).apply {})
        }

        fun start(
            context: Context?,
            showTempSuspendDialog: Boolean = false,
            showUnsuspendedDialog: Boolean = false,
            tempSuspensionObject: Suspend? = null
        ) {
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK
            )
            intent.putExtra(SHOW_UNSUSPENDED_DIALOG, showUnsuspendedDialog)
            intent.putExtra(SHOW_TEMP_SUSPENDED_DIALOG, showTempSuspendDialog)
            intent.putExtra(TEMP_SUSPENSION_OBJECT, tempSuspensionObject)
            context?.startActivity(intent)
        }


    }
}


interface ResponseListener {
    fun onSuccess(response: retrofit2.Response<*>)
    fun onFailure(response: retrofit2.Response<*>)
    fun onFailure()
}
