package com.mnasat.nashmi.courier.presentation


import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.IdRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.GravityCompat
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.observe
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import base.shgardi.basestructure.base.FusedLocation
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.Status.*
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.image_url.imageOrderingURL
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.intercom.sendTokenToServer
import base.shgardi.basestructure.intercom.startIntercom
import base.shgardi.basestructure.presentation.chat.ChatActivity
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.PolygonUtils
import base.shgardi.basestructure.wallet.WalletVM
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.navigation.NavigationView
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.isAppInForeground
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.base.socket.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.base.socket.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.data.local.prefrences.MultipleOrderPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.requests.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile.NewestCourierUpdateProfileActivity
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.addbankaccount.CreateBankAccountActivity
import com.mnasat.nashmi.courier.presentation.authentications.AuthViewModel
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.base.EventLiveDataSingle
import com.mnasat.nashmi.courier.presentation.chat.ChatFragment
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.dialog.IdentityDialog
import com.mnasat.nashmi.courier.presentation.dialogs.ReviewSuccessDialog
import com.mnasat.nashmi.courier.presentation.dialogs.UpdateProfileDialog
import com.mnasat.nashmi.courier.presentation.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.presentation.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelFragment
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.invoiceorder.OrderDetailsRunningActivity
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.rate.CheckUnratedOrdersService
import com.mnasat.nashmi.courier.presentation.rate.RateActivity
import com.mnasat.nashmi.courier.presentation.rate.RateDialog
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.settings.SettingsFragment
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity
import com.mnasat.nashmi.courier.presentation.supportchat.startSupportChat
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.Config.GENERAL_CONFIG_TIME
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType.PAYMENT
import com.mnasat.nashmi.courier.presentation.waitforreview.WaitingForReviewDialog
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.extentions.setSafeOnClickListener
import kotlinx.android.synthetic.main.courier_activity_main.*
import kotlinx.android.synthetic.main.layout_floating_support_button.*
import kotlinx.android.synthetic.main.main_toolbar.*
import kotlinx.coroutines.*
import org.json.JSONObject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.nikartm.support.ImageBadgeView
import timber.log.Timber
import kotlin.coroutines.CoroutineContext


open class MainActivity : BaseActivity(),
        ChatFragment.OnChatFragmentInteract,
        CoroutineScope, View.OnClickListener, NavigationView.OnNavigationItemSelectedListener {

    val updateDriverLocationSingle  by inject<UpdateDriverLocationSingle>()
    private var fusedLocation: FusedLocation? = null
    var orderPanelFragment: OrderPanelFragment? = null
    val model by viewModel<HomeViewModel>()
    val sharedViewModel by viewModel<SharedViewModel>()
    val authViewModel by viewModel<AuthViewModel>()
    val mainActivityViewModel: MainActivityViewModel by viewModel()
    val mainFragmentModel by viewModel<MainFragmentViewModel>()
    val walletVM by viewModel<WalletVM>()
    val homeViewModel by viewModel<HomeViewModel>()

    private val runningOrderVM by viewModel<RunningOrderViewModel>()
    private val orderPanelVM by viewModel<OrderPanelViewModel>()
    val mapOrderDetailsViewModel by viewModel<MapOrderDetailsViewModel>()
    val eventLiveDataSingle by inject<EventLiveDataSingle>()
    private val settingViewModel: SettingViewModel by viewModel()

    lateinit var navController: NavController

    val profilePref by inject<ProfilePref>()

    var user: User = User()
    private var job: Job? = null
    lateinit var navOptions: NavOptions
    lateinit var drawerLayout: DrawerLayout
    lateinit var navigationView: NavigationView
    private lateinit var headerView: View

    lateinit var mDrawerToggle: ActionBarDrawerToggle
    var language = ""
    private var callUs: String? = null
    var isConnected: Boolean = false
    var statusLiveDate = MutableLiveData<Boolean>()
    private var remoteConfig: FirebaseRemoteConfig? = null
    var ivProfilePicture: ImageView? = null
    var ClPPReviewed: ConstraintLayout? = null
    var ivProfilePictureReviewed: ImageView? = null
    var rateDialog: RateDialog? = null
    private lateinit var connectivityReceiver: ConnectivityReceiver


    private lateinit var batteryReceiver: BatteryReceiver

    var btnOpenIdentity: Button? = null
    var tvUserName: TextView? = null
    var clChangeLang: ConstraintLayout? = null
    var clNameHeader: ConstraintLayout? = null
    var badge_update: ImageBadgeView? = null


    private var startForResult: ActivityResultLauncher<Intent>? = null


    private val navigationListener =
            NavController.OnDestinationChangedListener { controller, destination, arguments ->
                tvCustomToolbarText.text = destination.label.toString()

                if (destination.id == R.id.mainFragment) {
                    ib_menu_back.visibility = View.GONE
                    ib_menu_main_fragment.visibility = View.VISIBLE
                } else {
                    ib_menu_back.visibility = View.VISIBLE
                    ib_menu_main_fragment.visibility = View.GONE
                }

                if (destination.id == R.id.bankAccountsFragment)
                    ibNotification.setImageResource(R.drawable.ic_add_bank_account)
                else
                    ibNotification.setImageResource(R.drawable.ic_nav_bell)

                if (destination.id in listOf(
                                R.id.myOrdersFragment,
                                R.id.walletFragment,
                                R.id.settingsFragment,
                                R.id.faqFragment,
                                R.id.legalFragment
                        )
                )
                    ibNotification.visibility = View.GONE
                else
                    ibNotification.visibility = View.VISIBLE
            }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        user = profilePref.getUserInfo()

        val window = this.window
        window.statusBarColor = ContextCompat.getColor(this, R.color.white)
//        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        loadInitialAPI()
        checkIfUserActivated()

        ConnectivityLiveData(this).observe(this, Observer {
            if (!it.isConnected) {
                startActivity(Intent(this, NoInternetConnection::class.java))
            } else
                SignalRService.getInstance()?.reconnect()
        })

        setContentView(R.layout.courier_activity_main)
        instance = this

        job = Job()

        connectivityReceiver = ConnectivityReceiver()
        batteryReceiver = BatteryReceiver()

        remoteConfig = initFireBaseRemoteConfig()
        parseRemoteConfigStaticUrls()
        initNavOptions()
        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getUser()
            observeProfileInfo()
        }
        runOnUiThread {
            setupNavigation()
            customizeSideMenu() //Todo George
            initSideMenuAnimation()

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

        try {
            LocalBroadcastManager
                    .getInstance(this)
                    .registerReceiver(
                            userActivatedReceived, IntentFilter(NotificationType.USER_ACTIVATED)
                    )
        } catch (e: Exception) {

        }

        checkNotification()
        observeSupportNotifications()
        addSideMenuListeners()

        addObserve()

        ib_menu_main_fragment.setOnClickListener(this)
        ibNotification.setOnClickListener(this)
        ibBack.setOnClickListener(this)

        refreshCurrentOrders()
        checkLastUnratedOrder()

        ib_menu_back.setSafeOnClickListener {
            navController.popBackStack()
        }
        startForResult =
                registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    refreshCurrentOrders()
                }

        initUpdateLocation()

    }

    private fun initUpdateLocation() {
        getLocationBuilder()?.addOnPermissionDeny {
            initUpdateLocation()
        }?.addOnSuccess {
            updateDriverLocationSingle.onDriverLocationChange(it)
        }?.requestUpdateLocation()
    }

    private fun checkLastUnratedOrder() {
        CheckUnratedOrdersService(this)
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


    private fun dismissDialogs() {
        try {
            WaitingForReviewDialog.dialog?.dismiss()
            ReviewSuccessDialog.dialog?.dismiss()
            WaitingForReviewDialog.isShowingDismiss()
            ReviewSuccessDialog.isShowingDismiss()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }

    private fun checkNotification() {
        Timber.e("checkNotification ${intent?.getStringExtra(orderId)} ${intent?.getStringExtra("notificationType")}")

        val notificationType = intent?.getStringExtra("notificationType")

        if (notificationType == NotificationType.CHAT_SUPPORT_MESSAGE
                && SupportChatPrefs.isLaunchFromNotification()
        ) {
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
                MultipleOrderPrefs.removeItemFromMap(orderId)
                ChatActivity.start(this, orderId, ChatOtherSideInfo())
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

    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Timber.e("onNewIntent")
    }


    override fun onChatPinIconClick(orderId: String?, type: Int) {

        when (type) {
            BACK -> {
                popUpFragment()
                navigateToOrderProcessFragment(orderId)
            }

            CANCEL_ORDER -> {
                restartOrderCycle()
            }

            PUSH_NOTIFICATION_BACK -> {
                navigateToOrderProcessFragment(orderId)
            }

            ORDER_CANCELLED -> {
                popUpFragment()
                navigateToOrderProcessFragment(orderId)
            }
        }
    }

    override fun onChatFragmentInteract(orderNumber: String, orderId: String, orderType: Int) {
        navigateToComplainCurrentOrder(orderNumber, orderId, orderType)
    }


    override fun onChatFragmentInteract(type: Int, imgPath: String) {
        when (type) {
            PHOTO_VIEW -> {
                startActivity(
                        Intent(this@MainActivity, PhotoViewActivity::class.java)
                                .putExtra(PHOTO_URL, imageOrderingURL.plus(imgPath))
                )
            }
        }
    }


    private fun onUpdateLocation(it: Location?) {
        Timber.e("onUpdateLocation ${it.toString()}")
        //doToast(this , "onUpdateLocation ${it.toString()}")
        eventLiveDataSingle.updateLocation(it)
    }

    private fun checkIfUserActivated() {

        Timber.e("checkIfUserActivated")


        getLocationBuilder()
                ?.addOnSuccess { currentLatLng ->

                    Timber.e("getCurrentLocation onSuccess : ${currentLatLng.toString()}")

                    mapOrderDetailsViewModel.currentLocation.postValue(currentLatLng)
                    orderPanelVM.currentLocation.postValue(currentLatLng)

                    if (profilePref.newUserWaitForReview == true) {
                        showWaitingForReviewDialog()
                        orderPanelVM.statusLiveDate.postValue(Resource.success(false))
                        return@addOnSuccess
                    }

                    orderPanelVM.getDriverStatusLD().observe(this) {

                        orderPanelVM.statusLiveDate.postValue(it)

                        if (it.status != LOADING && it.data == false && profilePref.getUserInfo().isActivated == true && profilePref.newUserWaitForReview == false) {

                            orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                                isOnline = it.data
                                latitude = currentLatLng?.latitude
                                longitude = currentLatLng?.longitude
                            })
                        }
                    }

                    fetchOrderQueue()
                }?.getLocation()


        if (profilePref.oldUserNeedUpdate == false && profilePref.newUserWaitForReview == false && !CompleteProfilePrefs.getStatus().isSeen) {
            showReviewSuccess()
        }
    }

    private fun showReviewSuccess() {
        try {
            dismissDialogs()
            ReviewSuccessDialog.showDialog(
                    this, name = profilePref.getUserInfo().name,
                    image = profilePref.getUserInfo().profilePictureUrl
            )
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun showUpdateProfileDialog() {
        dismissDialogs()
        UpdateProfileDialog.showDialog(
                this@MainActivity,
                GeneralConfig.instance?.forceUpdateDriverProfile
        ) {
            startActivity(
                    Intent(
                            this@MainActivity,
                            NewestCourierUpdateProfileActivity::class.java
                    )
            )
        }
    }

    fun showWaitingForReviewDialog() {
        Handler(Looper.getMainLooper()).post {
            try {
                dismissDialogs()
                WaitingForReviewDialog.showDialog(this@MainActivity)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    fun fetchOrderQueue(filter: Int = OrdersFilter.NEARBY) {

        Timber.e("fetchOrderQueue")

        getLocationBuilder()
                ?.addOnSuccess {
                    Timber.e("fetchOrderQueue addOnSuccess")
                    if (it == null) {
                        doToast(this, getString(R.string.need_open_location))
                    }
                    orderPanelVM.currentLocaton = it
                    val latLng = it.let { it?.latitude?.let { it1 -> LatLng(it1, it.longitude) } }
                    orderPanelVM.getOrderQueue(latLng, filter)
                }?.getLocation()
    }

    private fun addObserve() {

        mainFragmentModel.isDriverActiveLiveData.observe(this@MainActivity, Observer {
            if (it == null) return@Observer
            IdentityDialog().showDialog(this, it.response.isActive)
        })

        mainFragmentModel.isDriveActiveError.observe(this@MainActivity, Observer {
            doToast(this@MainActivity, getString(it))
        })

        mainActivityViewModel.rateStatusCode.observe(this, Observer {
            if (it == null)
                return@Observer
            Toast.makeText(this, getString(R.string.thank_you_for_rating), Toast.LENGTH_SHORT)
                    .show()

        })

        mainActivityViewModel.isSuspended.observe(this, Observer {isCourierSuspended->
            if (isCourierSuspended?.isSuspend == true) {
                val intent = Intent(NashmiApplication.context, PendingActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                NashmiApplication.context.startActivity(intent)
            }
        })

    }


    private fun loadInitialAPI() {

        //general config
        lifecycleScope.launch {
            while (true) {
                homeViewModel.getGeneralConfiguration()
                delay(GENERAL_CONFIG_TIME)
            }
        }

        homeViewModel.getGeneralConfigLiveData.observe(this, Observer {
            GeneralConfig.instance = it.response

            Timber.e("loadInitialAPI: ${it.response?.compensationFeature}")
            if (profilePref.oldUserNeedUpdate == true) {
                showUpdateProfileDialog()
            }
            //For testing if it true
//            it.response.compensationFeature = true


            //Getting the main nav header menu
            val mainNavMenu: Menu = nav_view.menu
            //Getting the compensationFeature menu item
            val compensationFeatureMenuItem: MenuItem = mainNavMenu.findItem(R.id.nav_compensation)
            //Setting the visibility of the menu item
            compensationFeatureMenuItem.isVisible = it.response?.compensationFeature ?: false


        })
        //polygon points
        homeViewModel.getPolygonsGeometry()

        homeViewModel.getPolygonsLiveData.observe(this, Observer { it ->
            PolygonUtils.saveGeometries(it)
        })

    }

    private fun addSideMenuListeners() {
        clChangeLang?.setOnClickListener {
            changeAppLang(this)

            if (!isInternetConnected(this)) {
                restartApp(this)
                return@setOnClickListener
            }

            settingViewModel.changeServerLanguage(LanguageRequest(getAppLanguage()))
            settingViewModel.changeLanguageLiveData.observe(this, androidx.lifecycle.Observer {
                when (it.status) {
                    Status.SUCCESS -> {
                        FCMManager.subscribeMainTopic()
                        restartApp(this)
                    }
                    ERROR -> {
                        doToast(
                                baseContext,
                                getText(R.string.server_error).toString(),
                                Toast.LENGTH_SHORT
                        )
                    }
                    else -> {
                        // TODO: 6/23/2021  add loading
                    }
                }

            })

        }
    }

    private fun observeSupportNotifications() {
        if (SupportChatPrefs.getFloatingButtonCounter() > 0) {
            include_floating_support.visibility = View.VISIBLE
            tv_counter_support_floating.text =
                    SupportChatPrefs.getFloatingButtonCounter().toString()
        }

        FloatingButtonObserver.isVisible.observe(this, Observer { isVisible ->
            include_floating_support.visibility = if (isVisible) View.VISIBLE else View.GONE
        })

        FloatingButtonObserver.notificationCount.observe(this, Observer { counter ->
            tv_counter_support_floating.text = counter.toString()
            SupportChatPrefs.setFloatingButtonCounter(counter)
        })

        ib_floating_support.setOnClickListener {
            startSupportChat(this, LauncherType.NOTIFICATION)
        }
    }

    fun observeWalletValue() {

        walletVM.onWalletValueRes.observe(this, Observer {
            Timber.d("TestingWalletValue main %s", it.data?.response?.balance ?: "0")
            walletValue = it.data?.response?.balance?.toDouble()?.toFloat2DigitString() ?: "0.0"
            navigationView.menu.findItem(R.id.nav_wallet).title = getString(R.string.wallet)
                    .plus("  ")
                    .plus(walletValue)
                    .plus(" ")
                    .plus(getString(R.string.currency_unit))
        })
    }


    override fun onResume() {
        super.onResume()

        try {

            registerRefreshOrderPanelBroadcast(true)
            registerShowDialogRating(true)
            registerCurrentOrdersBroadcast(true)

            registerBroadcastUpdateWallet()
            navController.addOnDestinationChangedListener(navigationListener)

            isAppInForeground = true

            LocalBroadcastManager
                    .getInstance(this)
                    .registerReceiver(
                            mSocketOrderReceived, IntentFilter(ORDER_DETAILS)
                    )

            LocalBroadcastManager
                    .getInstance(this)
                    .registerReceiver(
                            mSocketLocationUpdated, IntentFilter(UPDATE_LOCATION)
                    )

            requestLocationUpdate()

        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun requestLocationUpdate() {
        Handler(Looper.getMainLooper()).postDelayed({
            getLocationBuilder()?.addOnSuccess {
                Timber.e("TestingUpdateUpdate ${it?.latitude} ${it?.longitude}")
                onUpdateLocation(it)
            }?.getLocation()
        }, 2000)
    }

    private fun registerShowDialogRating(b: Boolean) {

        try {

            if (b)
                registerReceiver(showDialogRatingBroadcast, IntentFilter(showDialogRatingAction))
            else
                unregisterReceiver(showDialogRatingBroadcast)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }

    override fun onStop() {
        super.onStop()
        isAppInForeground = false
    }

    private val mSocketLocationUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val locationLat = intent.getStringExtra(UPDATED_LOCATION_LAT)
            val locationLng = intent.getStringExtra(UPDATED_LOCATION_LNG)
            locationLat?.let {
                locationLng?.let { it1 ->
                    sharedViewModel.locationUpdated(
                            it,
                            it1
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

    private val userActivatedReceived = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {

            Timber.e("userActivatedReceived onReceive")

            try {
                val isActivated = intent.getBooleanExtra("isActivated", false)

                if (isActivated) {
                    WaitingForReviewDialog.isShowingDismiss()
                    if (ReviewSuccessDialog.dialog?.isShowing != true)
                        ReviewSuccessDialog.showDialog(
                                this@MainActivity, name = profilePref.getUserInfo().name,
                                image = profilePref.getUserInfo().profilePictureUrl
                        )
                } else
                    showWaitingForReviewDialog()

                getLocationBuilder()?.addOnSuccess { currentLatLng ->
                    Timber.e("userActivatedReceived addOnSuccess")
                    orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                        isOnline = isActivated
                        latitude = currentLatLng?.latitude
                        longitude = currentLatLng?.longitude
                    })
                }?.getLocation()

                if (user.isActivated == true && user.isComplete == true)
                    ivProfilePicture?.visibility = View.INVISIBLE
                else
                    ClPPReviewed?.visibility = View.INVISIBLE

            } catch (e: java.lang.Exception) {
                Timber.d("isActivated $e")
            }
        }
    }
    private val mSocketOrderReceived = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            Timber.d("Received Order")

            rateDialog?.dismissRateDialog()
        }
    }


    override fun onClick(v: View?) {
        when (v) {
            ib_menu_main_fragment -> {
                if (drawerLayout.isDrawerOpen(GravityCompat.START))
                    drawerLayout.closeDrawer(GravityCompat.START)
                else {
                    drawerLayout.openDrawer(GravityCompat.START)
                }
            }
            ibNotification -> {
                if (navController.currentDestination?.id == R.id.bankAccountsFragment) {
                    startActivity(Intent(this, CreateBankAccountActivity::class.java))
                } else {
                    Navigation.findNavController(this, R.id.my_nav_host_fragment)
                            .navigate(R.id.notificationsFragment, null, navOptions)
                }
            }
            ibBack -> onBackPressed()

        }
    }


    override fun onPause() {
        super.onPause()
        navController.removeOnDestinationChangedListener(navigationListener)
        registerRefreshOrderPanelBroadcast(false)
        registerCurrentOrdersBroadcast(false)
        registerBroadcastUpdateWallet(false)
        try {
            rateDialog = null
            if (mSocketOrderReceived.isOrderedBroadcast)
                unregisterReceiver(mSocketOrderReceived)
            if (userActivatedReceived.isOrderedBroadcast)
                unregisterReceiver(userActivatedReceived)
            if (mSocketLocationUpdated.isOrderedBroadcast)
                unregisterReceiver(mSocketLocationUpdated)
            if (mFCMWalletUpdated.isOrderedBroadcast)
                unregisterReceiver(mFCMWalletUpdated)
            if (BatteryUtils.mBatInfoReceiver.isOrderedBroadcast)
                unregisterReceiver(BatteryUtils.mBatInfoReceiver)
        } catch (e: RuntimeException) {
            e.printStackTrace()
        }
    }


    @SuppressLint("NullSafeMutableLiveData")
    private fun restartOrderCycle() {
        mainActivityViewModel.mLDDriverStateResponse.postValue(null)
        navigateToHome()
        enableOrDisableToolbarMenuButton(true)
        showOrHideToolbarButtonsButton(true)
    }


    private fun initSideMenuAnimation() {
        mDrawerToggle = object :
                ActionBarDrawerToggle(this, drawerLayout, null, R.string.app_name, R.string.app_name) {
            override fun onDrawerClosed(view: View) {
            }

            override fun onDrawerOpened(drawerView: View) {
                try {
//                    SocketService.instance!!.fn_update()
                } catch (e: Exception) {
                }
            }

            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                super.onDrawerSlide(drawerView, slideOffset)
                if (language == "ar-SA") {
                    mainView.translationX = -(slideOffset * drawerView.width)
                } else {
                    mainView.translationX = slideOffset * drawerView.width
                }
                drawerLayout.bringChildToFront(drawerView)
                drawerLayout.requestLayout()
            }
        }
        drawerLayout.addDrawerListener(mDrawerToggle)
    }

    private fun initNavOptions() {
        navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.nothing)
                .setExitAnim(R.anim.nothing)
                .setPopEnterAnim(R.anim.nothing)
                .setPopExitAnim(R.anim.nothing)
                .build()
    }

    fun navigateToHome() {
        navController.popBackStack()
        navController.navigate(R.id.mainFragment, Bundle().apply {
            putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
        })
    }


    private fun popUpFragment() {
        navController.popBackStack()
    }

    fun navigateToComplainCurrentOrder(orderNumber: String?, orderId: String?, orderType: Int?) {
        val args = Bundle()
        args.putSerializable(ORDER_NUMBER, orderNumber)
        args.putSerializable(ORDER_ID, orderId)
        args.putSerializable(ORDER_TYPE, orderType)
        args.putSerializable(PHONE_NUMBER, callUs)
        Navigation.findNavController(this, R.id.my_nav_host_fragment)
                .navigate(R.id.complainRunningOrderFragment, args, navOptions)
    }


    private fun registerBroadcastUpdateWallet(b: Boolean = true) {
        if (!b) {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(mFCMWalletUpdated)
            return
        }

        LocalBroadcastManager.getInstance(this)
                .registerReceiver(
                        mFCMWalletUpdated, IntentFilter(PAYMENT)
                )
    }


    private fun customizeSideMenu() {
        ivProfilePicture = headerView.findViewById(R.id.iv_profile_picture_menu)
        ClPPReviewed = headerView.findViewById(R.id.cl_pp_reviewd)
        ivProfilePictureReviewed = headerView.findViewById(R.id.iv_courier_image)
        btnOpenIdentity = headerView.findViewById(R.id.btnOpenIdentity)
        clChangeLang = headerView.findViewById(R.id.cl_change_language_menu_header)
        clNameHeader = headerView.findViewById(R.id.clNameHeader) //Todo() George
        badge_update = headerView.findViewById(R.id.badge_update) //Todo() George
        badge_update?.visibility =
                if (profilePref.oldUserNeedUpdate == true) View.VISIBLE else View.GONE

        btnOpenIdentity?.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START))
                drawerLayout.closeDrawer(GravityCompat.START)
            mainFragmentModel.isDriverActive()
        }

        ivProfilePicture?.setOnClickListener {
            navigateToEitherUpdateOrProfileFragment()
        }

        ClPPReviewed?.setOnClickListener {
            navigateToEitherUpdateOrProfileFragment()
        }
        clNameHeader?.setOnClickListener {
            navigateToEitherUpdateOrProfileFragment()
        }

        val user = profilePref.getUserInfo()
        setImage(user.profilePictureUrl, ivProfilePicture!!, applicationContext)
        setImage(user.profilePictureUrl, ivProfilePictureReviewed!!, applicationContext)
        tvUserName = headerView.findViewById(R.id.tv_menu_header_user_name)

        if (user.isActivated == true && user.isComplete == true) ivProfilePicture?.visibility =
                View.INVISIBLE else ClPPReviewed?.visibility = View.INVISIBLE


        GeneralConfig.instance?.hotlineAppearance?.let {
            navigationView.menu.findItem(R.id.nav_call_us).setVisible(it)
        }

    }

    private fun navigateToEitherUpdateOrProfileFragment() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        if (profilePref.oldUserNeedUpdate == true)
            showUpdateProfileDialog()
        else
            setFragmentDestination(R.id.newPersonalProfileFragment, null)
    }

    private fun setupNavigation() {
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        headerView = navigationView.getHeaderView(0)
        navController = Navigation.findNavController(this, R.id.my_nav_host_fragment)
        NavigationUI.setupWithNavController(navigationView, navController)
        navigationView.setNavigationItemSelectedListener(this)
    }

    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS)
        val staticUrlsJsonObject = staticUrlsString?.let { JSONObject(it) }
        callUs = staticUrlsJsonObject?.get(CALL_US).toString()
    }


    private fun observeProfileInfo() {
        mainActivityViewModel.profileInfoLiveData.observe(this, Observer {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { it1 -> updateUi(it1) }
                    it.data?.let { it1 -> saveLocale(it1) }
                    it.data?.let { it1 -> initIntercom(it1) }
                    //it.data?.phoneNumber?.let { it1 -> checkPhoneNumberWithPassword(it1) }
                }
                ERROR -> {
                    doToast(this, getText(R.string.anErrorOccured).toString(), Toast.LENGTH_SHORT)
                }
                LOADING -> {

                }
                EMPTY -> TODO()
            }
        })
    }

    private fun updateUi(data: ProfileResponse) {
        setImage(imageIdentityURL + data?.profilePictureUrl, ivProfilePicture!!, applicationContext)
        setImage(
                imageIdentityURL + data?.profilePictureUrl,
                ivProfilePictureReviewed!!,
                applicationContext
        )
        tvUserName?.text = data?.fullName
    }

    private fun initIntercom(profile: ProfileResponse) {

        logoutFromIntercom()
        base.shgardi.basestructure.intercom.registerIntercomUser(
                "${USER_TYPE}_${profilePref.getUserInfo().phoneNumber}_2"
        )

        base.shgardi.basestructure.intercom.initIntercomUserData(
                userId = profilePref.getUserInfo().id.orEmpty(),
                name = profilePref.getUserInfo().name,
                email = profile.email,
                phoneNumber = profile.phoneNumber,
                orderId = "",
                userType = USER_TYPE
        )
        FCMManager.prepareFCMToken(this@MainActivity) {
            sendTokenToServer(
                    application, if (it.contains("fcmTokenProvider"))
                it.removeSuffix("/fcmTokenProvider_2")
            else it
            )
        }

    }


    private fun checkPhoneNumberWithPassword(phoneNumber: String) {
        CheckPhoneNumberWithPasswordModel().apply {
            this.phoneNumber = phoneNumber
            userType = USER_TYPE
            authViewModel.checkPhoneNumberWithPassword(this)
        }
    }


    override fun onBackPressed() {
        try {

            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
                return
            }
            super.onBackPressed()
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == DRAW_OVER_OTHER_APP_PERMISSION) {
            restartApplication(this)
        }

        if (requestCode == NOTIFICATION_ACTIVITY_REQUEST_CODE && resultCode == RESULT_OK) {
            val result: Boolean? = data?.getBooleanExtra("notification_result", false)
            if (result == true) SettingsFragment.instance?.removeNotificationIcon()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(this.navController, drawerLayout)
    }

    private fun setFragmentDestination(@IdRes resId: Int, bundle: Bundle?) {
        runOnUiThread {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            }
            navController.navigate(resId, bundle, navOptions)
        }

    }


    fun showOrHideToolbarButtonsButton(isShow: Boolean) {
        when {
            isShow -> {
                ib_menu_main_fragment?.visibility = View.VISIBLE
                ibNotification?.visibility = View.VISIBLE
                ibBack?.visibility = View.GONE
            }
            else -> {
                ib_menu_main_fragment?.visibility = View.GONE
                ibNotification?.visibility = View.GONE
                ibBack?.visibility = View.VISIBLE
            }
        }
    }

    private fun enableOrDisableToolbarMenuButton(isEnabled: Boolean) {
        ib_menu_main_fragment.isEnabled = isEnabled
        when {
            isEnabled -> drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
            else -> drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        }
    }


    fun setToolbarTitle(title: String, fontSize: Float = 20f) {
        tvCustomToolbarText?.text = title
        tvCustomToolbarText?.textSize = fontSize
    }

    fun setDelimiterLineVisibility(isVisible : Boolean) {
        line.isVisible = isVisible
    }

    fun showOrHideToolbar(show: Boolean) {
        appToolbar?.isVisible = show
    }

    fun showOrHideNotificationButton(isShow: Boolean) {
        when {
            isShow -> ibNotification?.visibility = View.VISIBLE
            else -> ibNotification?.visibility = View.GONE
        }
    }

    fun isNotificationNavigationEnabled(isEnabled: Boolean) {
        when {
            isEnabled -> ibNotification.isEnabled = true
            else -> ibNotification.isEnabled = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (connectivityReceiver.isOrderedBroadcast)
                unregisterReceiver(connectivityReceiver)

            if (batteryReceiver.isOrderedBroadcast)
                unregisterReceiver(batteryReceiver)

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

        /*navController.navigate(R.id.order_process_graph, Bundle().apply {

            putString(EXTRA_ORDER_ID, orderId)

        })*/
    }

    fun navigateToMapOrderDetailsFragment(orderId: String, integrationDeliveryFee: Double?) {
//        navController?.popBackStack()
        navController.navigate(R.id.acceptOrder, Bundle().apply {
            putString(ORDER_ID_LIST_QUEUE, orderId)
            putDouble(DELIVERY_FEE_ORDER_INTEGRATION, integrationDeliveryFee ?: 0.0)
            putBoolean(ORDER_IS_FROM_QUEUE, true)
        })
    }

    fun showDialogRating(order: OrderModel?) {

        RateActivity.start(this, order)
    }

    fun navigateToChat(order: RunningOrdersResponse) {

        val chatOtherSideInfo = ChatOtherSideInfo(
            name = profilePref.getUserInfo().name ?: "",
            phone = profilePref.getUserInfo().phoneNumber ?: "",
            userType = UserType.DRIVER,
            otherSideLocation = OtherSideLocation(order.dropOffLocation?.latitude?:0.0,order.dropOffLocation?.longitude?:0.0)
        )
        MultipleOrderPrefs.removeItemFromMap(order.id?:"")
        ChatActivity.start(this, order.id?:"", chatOtherSideInfo)

    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {

        when (item.itemId) {

            R.id.nav_home -> {
                navController.popBackStack()
                navController.navigate(R.id.mainFragment)
            }

            R.id.nav_my_orders -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.myOrdersFragment, null)
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }

            R.id.nav_wallet -> {
                val bundle = Bundle()
                setFragmentDestination(R.id.walletFragment, bundle)

            }
            R.id.nav_bank -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.bankAccountsFragment, null)
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))

            }

            //Support
            R.id.nav_support -> {
                if (GeneralConfig.instance?.useIntercomeChat == true) {
                    startIntercom()
                } else
                    startSupportChat(this@MainActivity, LauncherType.HOME_MENU)
            }

            R.id.nav_compensation -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    return false
                }

                startActivity(Intent(this, CompensationActivity::class.java))

            }

            R.id.nav_call_us -> {
                if (NetworkingUtils.isNetworkConnected) {
                    callUs?.let { makeCall(this, it) }
                    cacheExpiration?.let { remoteConfig?.fetch(it) }
                    remoteConfig?.activate()
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }
            R.id.nav_settings -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.settings_graph, null)
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }

            R.id.nav_how_open_bank_account -> {
                when {
                    NetworkingUtils.isNetworkConnected -> openWebViewActivity(
                            VIDEO_OPEN_AHLY_BANK_ACCOUNT_TUTORIAL,
                            getString(R.string.how_open_bank_account),
                            this
                    )
                    else -> Toast.makeText(
                            this,
                            getString(R.string.no_internet),
                            Toast.LENGTH_SHORT
                    ).show()
                }
            }

            R.id.nav_open_bank_account_online -> {
//                val intent = Intent(Intent.ACTION_VIEW)
//                intent.data = Uri.parse(CREATE_AHLY_BANK_ACCOUNT_ONLINE)
//                startActivity(intent)
                when {
                    NetworkingUtils.isNetworkConnected -> openWebViewActivity(
                            CREATE_AHLY_BANK_ACCOUNT_ONLINE,
                            getString(R.string.open_bank_account),
                            this
                    )
                    else -> Toast.makeText(
                            this,
                            getString(R.string.no_internet),
                            Toast.LENGTH_SHORT
                    ).show()
                }
            }


            R.id.nav_use_application -> {
                when {
                    NetworkingUtils.isNetworkConnected -> openWebViewActivity(
                            VIDEO_TUTORIAL_URL,
                            getString(R.string.video_tutorial),
                            this
                    )
                    else -> Toast.makeText(
                            this,
                            getString(R.string.no_internet),
                            Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        drawer_layout.closeDrawer(GravityCompat.START)
        return true
    }

    fun navigateToOrderDetailsActivity(id: String, isRunning: Boolean) {
        OrderDetailsRunningActivity.start(this, id, isRunning)
    }

    fun navigateToPutPriceFragment(id: String?, startForResult: ActivityResultLauncher<Intent>?) {

        //IssueInvoiceActivity.navigateToPutPriceFragment(startForResult, this, id)
    }

    fun hideNotificationIcon() {
        ibNotification?.visibility = View.GONE
    }

    fun showNotificationIcon() {
        ibNotification?.visibility = View.VISIBLE
    }

    override fun onRequestPermissionsResult(
            requestCode: Int,
            permissions: Array<out String>,
            grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        fusedLocation?.onRequestPermissionsResult(requestCode, permissions, grantResults)
        orderPanelFragment?.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    fun makeCallUs() {
        if (NetworkingUtils.isNetworkConnected) {
            callUs?.let { makeCall(this, it) }
            cacheExpiration?.let { remoteConfig?.fetch(it) }
            remoteConfig?.activate()
        } else
            startActivity(Intent(this, NoInternetConnection::class.java))
    }


    val refreshOrderPanelBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            Timber.e("onReceive ${p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)}")
            val filter = p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)
                    ?: OrdersFilter.NEARBY
            fetchOrderQueue(filter)
        }
    }
    val showDialogRatingBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            Timber.e("onReceive ${p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)}")
            val order: OrderModel? = p1?.extras?.get(orderModel) as OrderModel?
            showDialogRating(order)
        }
    }
    val refreshCurrentOrdersBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            refreshCurrentOrders()
        }
    }

    private fun refreshCurrentOrders() {
        runningOrderVM.refreshRunningOrders()
    }

    fun registerRefreshOrderPanelBroadcast(b: Boolean) {

        Timber.e("registerRefreshOrderPanelBroadcast $b")

        try {
            if (b)
                registerReceiver(refreshOrderPanelBroadcast, IntentFilter(refreshOrderPanelAction))
            else
                unregisterReceiver(refreshOrderPanelBroadcast)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun registerCurrentOrdersBroadcast(b: Boolean) {
        Timber.e("registerCurrentOrdersBroadcast $b")
        try {
            if (b)
                registerReceiver(
                        refreshCurrentOrdersBroadcast,
                        IntentFilter(refreshCurrentOrdersAction)
                )
            else
                unregisterReceiver(refreshCurrentOrdersBroadcast)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun getHeaderContainer(): View? {
        return headerContainer
    }

    fun getHeaderContent(): View? {
        return cl_custom_header_main
    }

    companion object {

        var isFcmSent = false
        var isNotificationChat = false
        var isOrderFinished = true
        var isBankAccountFragment = false
        var instance: MainActivity? = null

        const val refreshCurrentOrdersAction = "refresh_current_orders__action"
        const val refreshOrderPanelAction = "refresh_order_panel_action"
        const val showDialogRatingAction = "show_dialog_rating_action"
        const val orderModel = "order_model"
        const val EXTRA_ORDER_FILTER = "extra_order_filter"

        fun sendRefreshOrderPanelBoradCast(
                context: Context?,
                orderFilter: Int = OrdersFilter.NEARBY
        ) {
            context?.sendBroadcast(Intent(refreshOrderPanelAction).apply {
                putExtra(EXTRA_ORDER_FILTER, orderFilter)
            })
        }

        fun sendShowDialogRatingAction(
                context: Context?,
                order: OrderModel?
        ) {
            context?.sendBroadcast(Intent(showDialogRatingAction).apply {
                putExtras(bundleOf(orderModel to order))
            })
        }

        fun sendRefreshCurrentOrdersBoradCast(context: Context?) {
            context?.sendBroadcast(Intent(refreshCurrentOrdersAction).apply {})
        }

        fun start(context: Context?) {
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            context?.startActivity(intent)
        }
    }
}


interface ResponseListener {
    fun onSuccess(response: retrofit2.Response<*>)
    fun onFailure(response: retrofit2.Response<*>)
    fun onFailure()
}
