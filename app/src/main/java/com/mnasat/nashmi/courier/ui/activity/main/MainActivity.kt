package com.mnasat.nashmi.courier.ui.activity.main


//import io.intercom.android.sdk.Intercom
//import io.intercom.android.sdk.push.IntercomPushClient
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.IdRes
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.GravityCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.observe
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import base.shgardi.basestructure.base.FusedLocation
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.intercom.sendTokenToServer
import base.shgardi.basestructure.intercom.startIntercom
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.PolygonUtils
import base.shgardi.basestructure.wallet.WalletVM
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.navigation.NavigationView
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.GeneralConfig
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.WaitingForReviewDialog
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile.NewestCourierUpdateProfileActivity
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.langauge.LanguageRequest
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.newInvoice.NewInvoiceActivity
import com.mnasat.nashmi.courier.newest_login.dialogs.ReviewSuccessDialog
import com.mnasat.nashmi.courier.newest_login.dialogs.UpdateProfileDialog
import com.mnasat.nashmi.courier.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.revamp.ConnectivityLiveData
import com.mnasat.nashmi.courier.revamp.base_integration.EventLiveDataSingle
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.revamp.home.map.MapHomeFragment
import com.mnasat.nashmi.courier.revamp.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderPanelFragment
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderPanelViewModel
import com.mnasat.nashmi.courier.revamp.order.OrderContants
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessFragment
import com.mnasat.nashmi.courier.revamp.order.put_price.IssueInvoiceActivity
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.ui.NOTIFICATION_ACTIVITY_REQUEST_CODE
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.bank.CreateBankAccount
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.isAppInForeground
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.ui.activity.suggest_complain.SuggestAndComplainActivity
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.dialogs.identityDialog.IdentityDialog
import com.mnasat.nashmi.courier.ui.dialogs.rate.RateDialog
import com.mnasat.nashmi.courier.ui.fragment.balance.BalanceFragment
import com.mnasat.nashmi.courier.ui.fragment.balance.BalancePerDayFragment
import com.mnasat.nashmi.courier.ui.fragment.balance.BalancePerWeekFragment
import com.mnasat.nashmi.courier.ui.fragment.bank_accounts.BankAccountsFragment
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatFragment
import com.mnasat.nashmi.courier.ui.fragment.complain_current_order.ComplainRunningOrder
import com.mnasat.nashmi.courier.ui.fragment.faq.FaqFragment
import com.mnasat.nashmi.courier.ui.fragment.home.HomeViewModel
import com.mnasat.nashmi.courier.ui.fragment.legal.LegalFragment
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersFragment
import com.mnasat.nashmi.courier.ui.fragment.notifications.NotificationsFragment
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingsFragment
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrdersFragment
import com.mnasat.nashmi.courier.ui.supportChat.model.FloatingButtonObserver
import com.mnasat.nashmi.courier.ui.supportChat.model.LauncherType
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.startSupportChat
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.NotificationType.PAYMENT
import kotlinx.android.synthetic.main.courier_activity_main.*
import kotlinx.android.synthetic.main.custom_toolbar.*
import kotlinx.android.synthetic.main.layout_floating_support_button.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import org.json.JSONObject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.nikartm.support.ImageBadgeView
import timber.log.Timber
import kotlin.coroutines.CoroutineContext


const val MENU_MY_BALANCE = 4
const val APPLY_TAWAKKALNA_URL = "https://permit.shgardi.app/"


open class MainActivity : BaseActivity(),
    SettingsFragment.OnSettingsFragmentInteract,
    FaqFragment.OnFaqFragmentInteract,
    ChatFragment.OnChatFragmentInteract,
    OrderProcessFragment.OnOrderProcessFragmentInteract,
    BalancePerWeekFragment.OnBalancePerWeekInteractionListener,
    BalanceFragment.OnBalanceInteractionListener,
    BalancePerDayFragment.OnBalancePerDayInteractionListener,
    MyOrdersFragment.OnMyOrdersFragmentInteractionListener,
    LegalFragment.OnLegalFragmentInteractionListener,
    NotificationsFragment.OnNotificationsFragmentInteractionListener,
    BankAccountsFragment.OnBankAccountsFragmentInteractionListener,
    ComplainRunningOrder.OnComplainRunningOrderInteractionListener,
    CoroutineScope, View.OnClickListener, NavigationView.OnNavigationItemSelectedListener {


    var runningOrderFragment: RunningOrdersFragment? = null
    private var fusedLocation: FusedLocation? = null
    var mapHomeFragment: MapHomeFragment? = null
    var orderPanelFragment: OrderPanelFragment? = null
    val model by viewModel<HomeViewModel>()
    val sharedViewModel by viewModel<SharedViewModel>()
    val authViewModel by viewModel<AuthViewModel>()
    val mainActivityViewModel: MainActivityViewModel by viewModel()
    val orderProcessViewModel: OrderProcessViewModel by viewModel()
    val mainFragmentModel by viewModel<MainFragmentViewModel>()
    val walletVM by viewModel<WalletVM>()

    val runningOrderVM by viewModel<RunningOrderVM>()
    private val orderPanelVM by viewModel<OrderPanelViewModel>()
    val mapOrderDetailsViewModel by viewModel<MapOrderDetailsViewModel>()
    val eventLiveDataSingle by inject<EventLiveDataSingle>()


    val profilePref by inject<ProfilePref>()

    var user: User = User()

    private var counter = 0
    private var orderId: String? = ""
    private var userId: String? = ""
    private var TAG = MainActivity::class.java.simpleName
    private var job: Job? = null
    lateinit var navOptions: NavOptions
    var navController: NavController? = null
    lateinit var drawerLayout: androidx.drawerlayout.widget.DrawerLayout
    lateinit var navigationView: NavigationView
    private lateinit var headerView: View

    lateinit var mDrawerToggle: ActionBarDrawerToggle
    var language = ""
    private var lastLocation: Location? = null
    private var callUs: String? = null
    var isConnected: Boolean = false
    var statusLiveDate = MutableLiveData<Boolean>()
    private var remoteConfig: FirebaseRemoteConfig? = null
    private var mListener: MainActivityListener? = null
    private var orderDetails: Response? = null
    var ivProfilePicture: ImageView? = null
    var ClPPReviewed: ConstraintLayout? = null
    var ivProfilePictureReviewed: ImageView? = null
    var rateDialog: RateDialog? = null
    private lateinit var connectivityReceiver: ConnectivityReceiver


    var runningOrders = 0
    var hasOrder = false
    var currentLatLng: LatLng? = null

    private lateinit var batteryReceiver: BatteryReceiver

    var btnOpenIdentity: Button? = null
    var tvUserName: TextView? = null
    var clChangeLang: ConstraintLayout? = null
    var clNameHeader: ConstraintLayout? = null
    var badge_update: ImageBadgeView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        user = profilePref.getUserInfo()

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
//        initIntercomUserData()
        initNavOptions()
        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getUser()
            observeProfileInfo()
        }
        setFloatingButtonVisibility(false)
        runOnUiThread {
            initSideMenuDirectionAndBg()
            setupNavigation()
            customizeSideMenu() //Todo George
            initSideMenuAnimation()
//            prepareLoggedInMenuItems("")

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

        fbOrderReceived.setOnClickListener(this)
        ib_menu_main_fragment.setOnClickListener(this)
        ibNotification.setOnClickListener(this)
        ibBack.setOnClickListener(this)


        refreshCurrentOrders()


    }

    private var walletValue: String = "0.0"
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job!!

    override fun onMyOrdersFragmentInteraction(type: String, orderId: String) {
        when (type) {
            DRIVER_HAS_ORDER_ASSIGNED ->
                Navigation.findNavController(this, R.id.my_nav_host_fragment)
                    .navigate(R.id.orderProcessFragment, null, navOptions)

            DRIVER_DOESNT_HAVE_ORDER -> navigateToOrderDetailsActivity(orderId, false)

        }
    }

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

        Timber.e("checkNotification ${intent?.getStringExtra(ORDER_ID)}")

        if (FastSave.getInstance().getString(NOTIFICATION_TYPE, "") == "")
            return

        if (NotificationPrefs.getNotificationType() == NotificationType.CHAT_SUPPORT_MESSAGE
            && SupportChatPrefs.isLaunchFromNotification()
        ) {
            startSupportChat(this, LauncherType.NOTIFICATION)
            NotificationPrefs.clear()
            return
        }

        if (NotificationPrefs.getNotificationType() == NotificationType.COMPENSATION_REQUEST) {
            startActivity(Intent(this, CompensationActivity::class.java))
            NotificationPrefs.setNotificationType("")
            return
        }

        try {
            val notificationType = FastSave.getInstance().getString(NOTIFICATION_TYPE, "")

            Handler(Looper.getMainLooper()).postDelayed({
                when (notificationType) {
                    NotificationType.CHAT_MESSAGE -> {

                        val orderId = intent?.getStringExtra(ORDER_ID)

                        if (!orderId.isNullOrEmpty()) {
                            isNotificationChat = true
                            val args = Bundle().apply {
                                putString(ORDER_ID, orderId)
                            }
                            args.putSerializable(
                                NOTIFICATION_TYPE,
                                FastSave.getInstance().getString(NOTIFICATION_TYPE, "")
                            )
                            Navigation.findNavController(this, R.id.my_nav_host_fragment)
                                .navigate(R.id.chatFragment, args, null)
                        }
                    }

                    /*NotificationType.INTERCOM_NOTIFICATION -> {
                        Intercom.client().displayMessenger()
                        FastSave.getInstance().deleteValue(NOTIFICATION_TYPE)
                    }*/
                }
            }, 200)

        } catch (e: Exception) {

        } finally {
            /*  FastSave.getInstance().deleteValue(NOTIFICATION_TYPE)*/
        }


    }


    override fun onBalanceFragmentInteraction(dateFrom: String, dateTo: String) {
        val args = Bundle()
        args.putString(ORDER_PER_WEEK_DATE_FROM, dateFrom)
        args.putString(ORDER_PER_WEEK_DATE_TO, dateTo)
        Navigation.findNavController(this, R.id.my_nav_host_fragment)
            .navigate(R.id.balancePerWeekFragment, args, navOptions)
    }

    override fun onBalancePerWeekFragmentInteraction(orderDate: String) {
        val args = Bundle()
        args.putString(ORDER_DATE, orderDate)
        Navigation.findNavController(this, R.id.my_nav_host_fragment)
            .navigate(R.id.balancePerDayFragment, args, navOptions)
    }

    override fun onBalancePerDayFragmentInteraction() {

    }


    override fun onSettingsFragmentInteract(type: String) {
        when (type) {
            NAVIGATE_TO_FAQ ->
                Navigation.findNavController(this, R.id.my_nav_host_fragment)
                    .navigate(R.id.faqFragment, null, navOptions)

            NAVIGATE_TO_LEGAL ->
                Navigation.findNavController(this, R.id.my_nav_host_fragment)
                    .navigate(R.id.legalFragment, null, navOptions)

            else -> startActivity(Intent(this, SuggestAndComplainActivity::class.java))
        }
    }


    override fun onNotificationsFragmentInteraction(type: Int) {
        when (type) {
            BACK -> popUpFragment()
        }
    }


    override fun onOrderProcessFragmentInteract() {
        sharedViewModel.orderCancelledBySystemLiveData.value = false
        restartOrderCycle()
    }

    override fun onOrderProcessFragmentInteract(userData: Response) {
        val args = Bundle()
        args.putSerializable(ARG_COURIER, userData)
        Navigation.findNavController(this, R.id.my_nav_host_fragment)
            .navigate(R.id.chatFragment, args/*, navOptions*/)
    }

    override fun onOrderProcessFragmentInteract(
        orderNumber: String,
        orderId: String,
        orderType: Int
    ) {
        navigateToComplainCurrentOrder(orderNumber, orderId, orderType)
    }


    override fun onOrderProcessFragmentInteractRate(
        orderId: String,
        userId: String,
        userName: String,
        userProfileImage: String
    ) {
        // to check if has running order or not after finish order

        checkInternetConnection {
            this.orderId = orderId
            this.userId = userId
            rateDialog = RateDialog()
            counter++
            if (counter < 2)
                rateDialog?.showDialog(
                    this,
                    userName,
                    userProfileImage,
                    object : RateDialog.RateDialogListener {
                        override fun onSendRate(rateInfo: RateInfo) {
                            callRateUser(rateInfo)
                        }
                    })
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Timber.e("onNewIntent")
    }


    override fun onComplainRunningOrderInteraction() {

    }


    override fun onChatFragmentInteract() {
//        launchService()
        //      launchServiceThroughBroadcast()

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
                        .putExtra(PHOTO_URL, orderingURL.plus(imgPath))
                )
            }
        }
    }


    override fun onBankAccountsFragmentInteraction() {
        popUpFragment()
    }

    override fun onFaqFragmentInteract() {
        popUpFragment()
    }

    override fun onLegalFragmentInteraction() {
        popUpFragment()
    }


    private fun onUpdateLocation(it: Location?) {

        Timber.e("onUpdateLocation ${it.toString()}")
        //doToast(this , "onUpdateLocation ${it.toString()}")
        eventLiveDataSingle.updateLocation(it)
    }

    private fun checkIfUserActivated() {


        getCurrentLocation { currentLatLng ->

            Timber.e("getCurrentLocation : ${currentLatLng.toString()}")

            mapOrderDetailsViewModel.currentLocation.postValue(currentLatLng)
            orderPanelVM.currentLocation.postValue(currentLatLng)

            if (profilePref.newUserWaitForReview == true) {
                showWaitingForReviewDialog()
                orderPanelVM.statusLiveDate.postValue(Resource.success(false))
                return@getCurrentLocation
            }

            orderPanelVM.getDriverStatusLD().observe(this) {

                orderPanelVM.statusLiveDate.postValue(it)

                if (it.status != Status.LOADING && it.data == false && profilePref.getUserInfo().isActivated == true && profilePref.newUserWaitForReview == false) {

                    orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                        isOnline = true
                        latitude = currentLatLng?.latitude
                        longitude = currentLatLng?.longitude
                    })

                }
            }

            Handler(Looper.getMainLooper()).postDelayed({
                requestUpdateLocation {
                    Timber.e("TestingUpdateUpdate ${it?.latitude} ${it?.longitude}")
                    onUpdateLocation(it)
                }
            }, 2000)

            fetchOrderQueue()
        }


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
            startActivity(Intent(this@MainActivity, NewestCourierUpdateProfileActivity::class.java))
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

        getCurrentLocation {

            if (it == null) {
                doToast(this, getString(R.string.need_open_location))
            }

            orderPanelVM.currentLocaton = it

            val latLng = it.let { it?.latitude?.let { it1 -> LatLng(it1, it?.longitude) } }

            orderPanelVM.getOrderQueue(latLng, filter)
        }
    }

    private fun addObserve() {

        mainFragmentModel.isDriverActiveLiveData.observe(this@MainActivity, Observer {
            if (it == null) return@Observer
            if (it.response == null) return@Observer
            IdentityDialog().showDialog(this, it.response.isActive)
        })

        mainFragmentModel.isDriveActiveError.observe(this@MainActivity, Observer {
            doToast(this@MainActivity, getString(it))
        })

        orderProcessViewModel.rateStatusCode.observe(this, Observer {
            if (it == null)
                return@Observer
            Toast.makeText(this, getString(R.string.thank_you_for_rating), Toast.LENGTH_SHORT)
                .show()

        })
    }

    private fun loadInitialAPI() {

        //general config
        val model = HomeViewModel()
        model.getGeneralConfiguration()
        model.getGeneralConfigLiveData.observe(this, Observer {

            it.response ?: return@Observer

            GeneralConfig.instance = it.response

            Timber.e("loadInitialAPI: ${it.response.compensationFeature}")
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
            compensationFeatureMenuItem.isVisible = it.response.compensationFeature ?: false


        })

        //polygon points
        model.getPolygonsGeometry()

        model.getPolygonsLiveData.observe(this, Observer { it ->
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

            val model = SettingViewModel()
            model.changeServerLanguage(LanguageRequest(getAppLanguage()))
            model.changeLanguageStatus.observe(this, androidx.lifecycle.Observer {
                if (it == "Success") {
                    FCMManager.subscribeMainTopic()
                    restartApp(this)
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


    fun setNotificationIcon(drawable: Int) {
        ibNotification.setImageResource(drawable)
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
            registerCurrentOrdersBroadcast(true)

            registerBroadcastUpdateWallet()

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

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        if (isOrderFinished) {
            setFloatingButtonVisibility(false)
        }
    }

    override fun onStop() {
        super.onStop()
        isAppInForeground = false
    }

    private val mSocketLocationUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            counter = 0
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

            val isActivie = intent.getBooleanExtra("isActivated", false)

            if (isActivie) {
                WaitingForReviewDialog.dialog?.dismiss()
                if (ReviewSuccessDialog.dialog?.isShowing != true)
                    ReviewSuccessDialog.showDialog(
                        this@MainActivity, name = profilePref.getUserInfo().name,
                        image = profilePref.getUserInfo().profilePictureUrl
                    )
            } else
                showWaitingForReviewDialog()

            getCurrentLocation { currentLatLng ->
                orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
                    isOnline = isActivie
                    latitude = currentLatLng?.latitude
                    longitude = currentLatLng?.longitude
                })
            }

            if (user.isActivated == true && user.isComplete == true)
                ivProfilePicture?.visibility = View.INVISIBLE
            else
                ClPPReviewed?.visibility = View.INVISIBLE

        }
    }
    private val mSocketOrderReceived = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            counter = 0
            val orderDetails = intent.getStringExtra(NOTIFICATION_DATA)
            Timber.d("Received Order")

            rateDialog?.dismissRateDialog()
            checkFloatingButtonVisibility(orderDetails)
        }
    }

    private fun checkFloatingButtonVisibility(orderDetails: String?) {
        val navHost = supportFragmentManager.findFragmentById(R.id.my_nav_host_fragment)
        navHost?.let { navFragment ->
            if (navFragment.childFragmentManager.primaryNavigationFragment is MapHomeFragment) {
                navFragment.childFragmentManager.primaryNavigationFragment?.let { fragment ->
                    if (!isOrderFinished)
                        setFloatingButtonVisibility(false)
                    mListener?.onMainActivityInteract(orderDetails!!)
                }
            } else {
                if (!isOrderFinished) {
                    setFloatingButtonVisibility(true)
                } else {
                    setFloatingButtonVisibility(false)
                }
            }

        }
    }

    private fun callRateUser(rateInfo: RateInfo) {
        val rateUserModel = RateUserModel()
        rateUserModel.let {
            it.value = rateInfo.rate
            it.comment = rateInfo.notes
            it.orderId = orderId
            it.userId = userId

        }.apply {
            orderProcessViewModel.rateUser(rateUserModel)
            counter = 0
        }

    }

    override fun onClick(v: View?) {
        when (v) {
            fbOrderReceived -> {
                if (NetworkingUtils.isNetworkConnected) {
                    Navigation.findNavController(this, R.id.my_nav_host_fragment)
                        .navigate(R.id.mainFragment, null, navOptions)
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.no_internet_connection),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            ib_menu_main_fragment -> {
                if (drawerLayout.isDrawerOpen(GravityCompat.START))
                    drawerLayout.closeDrawer(GravityCompat.START)
                else {
                    drawerLayout.openDrawer(GravityCompat.START)
                }
            }
            ibNotification ->
                if (isBankAccountFragment) {
                    startActivity(Intent(this, CreateBankAccount::class.java))
                } else {
                    Navigation.findNavController(this, R.id.my_nav_host_fragment)
                        .navigate(R.id.notificationsFragment, null, navOptions)
                }

            ibBack -> onBackPressed()

        }

    }


    private fun initSideMenuDirectionAndBg() {
        drawer_layout.layoutDirection = setAppViewDirection()
        when (getAppLanguage()) {
            "en-US" -> {
                language = "en-US"
                ib_menu_main_fragment.rotationY = -180f
                nav_view.setBackgroundResource(R.drawable.ic_side_menu_right_bg)
            }
            "ar-SA" -> {
                language = "ar-SA"
                ib_menu_main_fragment.rotationY = 180f
                nav_view.setBackgroundResource(R.drawable.ic_side_menu_left_bg)
//                sideMenuHeader.setBackgroundResource(R.drawable.top_curved_left_header)
            }
        }
    }


    fun setFloatingButtonVisibility(isVisible: Boolean) {
        if (isVisible) fbOrderReceived.visibility = View.VISIBLE else fbOrderReceived.visibility =
            View.GONE
    }


    override fun onPause() {
        super.onPause()

        registerRefreshOrderPanelBroadcast(false)
        registerCurrentOrdersBroadcast(false)
        registerBroadcastUpdateWallet(false)

        try {

            checkFloatingButtonOverlayPermission()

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


    private fun checkFloatingButtonOverlayPermission() {
        // To prevent starting the service if the required permission is NOT granted.
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                //Permission is not available. Display error text.
                //    Toast.makeText(this, "Permission is not granted", Toast.LENGTH_SHORT).show()
            }
        } /*else {
            super.onActivityResult(requestCode, resultCode, data)
        }*/
    }

    private fun restartOrderCycle() {
        mainActivityViewModel.mLDDriverStateResponse.postValue(null)
        navigateToHome()
        enableOrDisableToolbarMenuButton(true)
        showOrHideToolbarButtonsButton(true)
    }

    fun addFragment(fragment: androidx.fragment.app.Fragment) {
        normalFragContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction().add(R.id.normalFragContainer, fragment)
            .addToBackStack("").commit()
    }


    fun addFragmentWithMargin(fragment: androidx.fragment.app.Fragment) {
        emptyView.visibility = View.VISIBLE
        normalFragContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction().add(R.id.normalFragContainer, fragment)
            .addToBackStack("").commit()
    }

    fun removeFragment(fragment: androidx.fragment.app.Fragment) {
        normalFragContainer.visibility = View.GONE
        supportFragmentManager.beginTransaction().remove(fragment).addToBackStack("").commit()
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

    public fun navigateToHome() {
        navController?.popBackStack()
        navController?.navigate(R.id.mainFragment, Bundle().apply {
            putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
        })
    }


    private fun popUpFragment() {
        navController?.popBackStack()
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

    private fun registerNetworkBroadcastReceiver(b: Boolean = true) {

        if (!b) {

            this.unregisterReceiver(connectivityReceiver)

            return
        }

        this.registerReceiver(
            connectivityReceiver,
            IntentFilter(ConnectivityReceiver.ConnectivityAction)
        )


        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->

            if (isConnect == true) {
                startActivity(Intent(this, NoInternetConnection::class.java))
            }
        })


    }


    private fun startSupportTelegram() {
        try {
            val telegramIntent = Intent(Intent.ACTION_VIEW)
            telegramIntent.data = Uri.parse("http://telegram.me/shgardibot")
            startActivity(telegramIntent)
        } catch (e: java.lang.Exception) {
            // show error message
            showErrorToast(this, getString(R.string.cantOpenTelegram))
        }
    }


    private fun customizeSideMenu() {
        ivProfilePicture = headerView.findViewById<ImageView>(R.id.iv_profile_picture_menu)
        ClPPReviewed = headerView.findViewById<ConstraintLayout>(R.id.cl_pp_reviewd)
        ivProfilePictureReviewed = headerView.findViewById<ImageView>(R.id.iv_courier_image)
        btnOpenIdentity = headerView.findViewById<Button>(R.id.btnOpenIdentity)
        clChangeLang =
            headerView.findViewById<ConstraintLayout>(R.id.cl_change_language_menu_header)
        clNameHeader = headerView.findViewById<ConstraintLayout>(R.id.clNameHeader) //Todo() George
        badge_update = headerView.findViewById<ImageBadgeView>(R.id.badge_update) //Todo() George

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
//        profi.profilePicturePath.observe(this, Observer {
//            setImage(user.profilePicturePath, ivProfilePicture!!, applicationContext)
//        })
        setImage(user.profilePictureUrl, ivProfilePicture!!, applicationContext)
        setImage(user.profilePictureUrl, ivProfilePictureReviewed!!, applicationContext)
        tvUserName = headerView.findViewById<TextView>(R.id.tv_menu_header_user_name)
        tvUserName?.text = FastSave.getInstance().getString(USER_NAME, "")

        if (user.isActivated == true && user.isComplete == true) ivProfilePicture?.visibility =
            View.INVISIBLE else ClPPReviewed?.visibility = View.INVISIBLE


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
        NavigationUI.setupWithNavController(navigationView, navController!!)
        navigationView.setNavigationItemSelectedListener(this)//Todo George
    }

    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS)
        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        callUs = staticUrlsJsonObject.get(CALL_US).toString()
    }


    private fun observeProfileInfo() {
        mainActivityViewModel.profileInfo.observe(this, Observer {
            if (it != null) {
                FastSave.getInstance().saveString(USER_NAME, it.fullName)
                FastSave.getInstance().saveString(USER_EMAIL, it.email)
//                FastSave.getInstance().saveString(USER_PHONE_NUMBER, it.phoneNumber)
                FastSave.getInstance().saveString(DRIVER_PHONE_NUMBER, it.phoneNumber)
                FastSave.getInstance().saveString(USER_IMAGE, it.profilePictureUrl)
                setImage(identityURL + it.profilePictureUrl, ivProfilePicture!!, applicationContext)
                setImage(
                    identityURL + it.profilePictureUrl,
                    ivProfilePictureReviewed!!,
                    applicationContext
                )
                tvUserName?.text = it.fullName
                saveLocale(it)
                initIntercom(it)

                checkPhoneNumberWithPassword(it.phoneNumber)
                observeCheckPhoneNumberLiveData(it.phoneNumber)
            } //Todo George
        })
    }

    private fun initIntercom(profile: ProfileResponse.ProfileInfo) {

        logoutFromIntercom()
        base.shgardi.basestructure.intercom.registerIntercomUser(
            "${USER_TYPE}_${profilePref.getUserInfo().phoneNumber}_2" ?: return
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


    private fun observeCheckPhoneNumberLiveData(phoneNumber: String) {
        /* authViewModel.checkPhoneNumberLiveData.observe(this, Observer {
             if (it?.response == null) return@Observer

             if (!it.response!!.hasPassword!!) {
                 startActivity(Intent(this, CreatePasswordActivity::class.java)
                         .putExtra(FROM_MAIN_ACTIVITY, FROM_MAIN_ACTIVITY)
                         .putExtra(USER_PHONE_NUMBER, phoneNumber))
                 return@Observer
             }

         })*/
    }

    private fun isOrderRunning() {
        if (!isOrderFinished) {
            fbOrderReceived.visibility = View.VISIBLE
        } else
            fbOrderReceived.visibility = View.GONE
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
        return NavigationUI.navigateUp(this.navController!!, drawerLayout)
    }

    private fun setFragmentDestination(@IdRes resId: Int, bundle: Bundle?) {
        runOnUiThread {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            }
            navController?.navigate(resId, bundle, navOptions)
        }

    }

    private fun setFragmentDestinationWithNoTransition(@IdRes resId: Int, bundle: Bundle?) {
        runOnUiThread {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            }
            navController!!.navigate(resId, bundle, null)
        }

    }


    fun removeMarginBetweenToolbarAndFrag() {
        emptyView.visibility = View.GONE
    }


    fun setMarginBetweenToolbarAndFrag() {
        emptyView.visibility = View.VISIBLE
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

    fun enableOrDisableToolbarMenuButton(isEnabled: Boolean) {
        ib_menu_main_fragment.isEnabled = isEnabled
        when {
            isEnabled -> drawerLayout.setDrawerLockMode(androidx.drawerlayout.widget.DrawerLayout.LOCK_MODE_UNLOCKED)
            else -> drawerLayout.setDrawerLockMode(androidx.drawerlayout.widget.DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        }
    }


    fun setToolbarTitle(title: String, fontSize: Float = 20f) {
        tvCustomToolbarText?.text = title
        tvCustomToolbarText?.textSize = fontSize
    }


    fun showOrHideToolbar(show: Boolean) {
        if (show)
            appToolbar?.visibility = View.VISIBLE
        else
            appToolbar?.visibility = View.GONE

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

        stopLocationUpdates()


        if (ServiceUtils.getStopService(applicationContext)) {
            //stopService()
        } else {
            //        stopWithoutKillingService()

        }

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

    private fun saveLocale(it: ProfileResponse.ProfileInfo?) {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            name = it?.fullName
            email = it?.email
            id = it?.id
            gender = it?.gender
            profilePictureUrl = identityURL + it?.profilePictureUrl
            nationalId = it?.nationalId


            natilonalityWithProfileImage = identityURL + it?.photoWithIdImageURL
            licenseNumber = identityURL + it?.licenseNumber
            nationalIdImageUrl = identityURL + it?.nationalIdImageUrl
            id = it?.id
            licenseNumberPicture = identityURL + it?.licenseNumberPicture
            profilePicturePath = identityURL + it?.profilePictureUrl
        })
    }

    fun navigateToOrderProcessFragment(orderId: String?) {
        navController?.navigate(R.id.orderProcessFragment, Bundle().apply {

            putString(OrderContants.EXTRA_ORDER_ID, orderId)

        })
    }

    fun navigateToMapOrderDetailsFragment(orderId: String, integrationDeliveryFee: Double?) {
//        navController?.popBackStack()
        navController?.navigate(R.id.homeFragment, Bundle().apply {
            putString(ORDER_ID_LIST_QUEUE, orderId)
            putDouble(DELIVERY_FEE_ORDER_INTEGRATION, integrationDeliveryFee ?: 0.0)
            putBoolean(ORDER_IS_FROM_QUEUE, true)
        })
    }

    fun showDialogRating(order: OrderModel?) {
        checkInternetConnection {

            val rateDialog = RateDialog()

            val username = order?.buyerInfo?.fullName

            val userProfileImage = order?.buyerInfo?.profilePictureUrl

            /* username?.let {
                 userProfileImage?.let { it1 ->*/
            rateDialog.showDialog(this, username ?: "", userProfileImage
                ?: "", object : RateDialog.RateDialogListener {
                override fun onSendRate(rateInfo: RateInfo) {
                    callRateUser(rateInfo)
                }
            })
            /*  }
          }*/

        }
    }

    fun navigateToChat(id: String) {
        navController?.navigate(R.id.chatFragment, Bundle().apply {
            putString(ORDER_ID, id)
        })
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {

        when (item.itemId) {

            R.id.nav_home -> {
                navController?.popBackStack()
                navController?.navigate(R.id.mainFragment)
            }
//                    ORDERS_PANEL -> {
//                        if (!checkInternet(this@MainActivity))
//                            return false
//
//                        setToolbarTitle(getString(R.string.orders_panel))
//                        setFragmentDestination(R.id.orderPanelFragment, null)
//                    }
//                    PERSONAL_PROFILE -> {
//                        if (!checkInternet(this@MainActivity))
//                            return false
//
//                        setFragmentDestination(R.id.personalProfileFragment, null)
//                    }
            R.id.nav_my_orders -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.myOrdersFragment, null)
                    isOrderRunning()
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }

            MENU_MY_BALANCE -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.blanceFragment, null)
                    isOrderRunning()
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
                    isOrderRunning()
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

            /* R.id.nav_telegram -> {
                 startSupportTelegram()
             }*/

            R.id.nav_compensation -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    return false
                }

                startActivity(Intent(this, CompensationActivity::class.java))

            }
//
//                    SHGRADI_SERVICE -> {
//                        askForSystemOverlayPermission(this)
//                    }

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
                    setFragmentDestination(R.id.settingsFragment, null)
                    isOrderRunning()
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }

            R.id.nav_use_application -> {
                when {

                    NetworkingUtils.isNetworkConnected ->
                        openWebViewActivity(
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

//                    APPLY_TAWAKKALNA -> {
//                        when {
//                            NetworkingUtils.isNetworkConnected -> openWebViewActivity(APPLY_TAWAKKALNA_URL, getString(R.string.apply_tawakkalna), this)
//                            else -> Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
//                        }
//                    }
//
//                    PERMESSION_TAWAKKALNA -> {
//                        when {
//                            NetworkingUtils.isNetworkConnected -> openWebViewActivity(PERMESSION_TAWAKKALNA_URL, getString(R.string.permission_tawakkalna), this)
//                            else -> Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
//                        }
//                    }


        }
        drawer_layout.closeDrawer(GravityCompat.START)
        return true
    }

    fun navigateToOrderDetailsActivity(id: String, isRunning: Boolean) {
        startActivity(
            Intent(this, NewInvoiceActivity::class.java).putExtra(ORDER_ID, id)
                .putExtra(IS_RUNNING, isRunning)
        )
    }

    fun navigateToPutPriceFragment(id: String?, startForResult: ActivityResultLauncher<Intent>?) {

        IssueInvoiceActivity.navigateToPutPriceFragment(startForResult, this, id)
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
        mapHomeFragment?.onRequestPermissionsResult(requestCode, permissions, grantResults)

    }

    val refreshOrderPanelBroadcast = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            Timber.e("onReceive ${p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)}")
            val filter = p1?.getIntExtra(EXTRA_ORDER_FILTER, OrdersFilter.NEARBY)
                ?: OrdersFilter.NEARBY
            fetchOrderQueue(filter)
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

    companion object {

        var isFcmSent = false
        var isNotificationChat = false
        var isOrderFinished = true
        var isBankAccountFragment = false
        var instance: MainActivity? = null

        const val refreshCurrentOrdersAction = "refresh_current_orders__action"
        const val refreshOrderPanelAction = "refresh_order_panel_action"
        const val EXTRA_ORDER_ID = "extra_order_id"
        const val EXTRA_ORDER_FILTER = "extra_order_filter"

        fun sendRefreshOrderPanelBoradCast(
            context: Context?,
            orderFilter: Int = OrdersFilter.NEARBY
        ) {
            context?.sendBroadcast(Intent(refreshOrderPanelAction).apply {
                putExtra(EXTRA_ORDER_FILTER, orderFilter)
            })
        }

        fun sendRefreshCurrentOrdersBoradCast(context: Context?) {
            context?.sendBroadcast(Intent(refreshCurrentOrdersAction).apply {})
        }

        fun start(context: Context?) {

            context?.startActivity(Intent(context, MainActivity::class.java))
        }
    }
}


interface ResponseListener {
    fun onSuccess(response: retrofit2.Response<*>)
    fun onFailure(response: retrofit2.Response<*>)
    fun onFailure()
}

interface MainActivityListener {
    fun onMainActivityInteract(orderDetails: String)
}