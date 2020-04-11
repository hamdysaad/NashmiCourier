package com.mnasat.nashmi.courier.ui.activity.main

/*import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes*/
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.IdRes
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.material.navigation.NavigationView
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.SideMenuAdapter
import com.mnasat.nashmi.courier.data.GeneralConfig
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.langauge.LanguageRequest
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.side_menu.MenuModel
import com.mnasat.nashmi.courier.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.service.ProcessMainClass
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.service.restarter.JobService
import com.mnasat.nashmi.courier.service.restarter.RestartServiceBroadcastReceiver
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.bank.CreateBankAccount
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.isAppInForeground
import com.mnasat.nashmi.courier.ui.activity.newLogin.createPassword.CreatePasswordActivity2
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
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
import com.mnasat.nashmi.courier.ui.fragment.home.HomeFragment
import com.mnasat.nashmi.courier.ui.fragment.home.HomeViewModel
import com.mnasat.nashmi.courier.ui.fragment.legal.LegalFragment
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersFragment
import com.mnasat.nashmi.courier.ui.fragment.nearby_orders.NearbyOrdersFragment
import com.mnasat.nashmi.courier.ui.fragment.notifications.NotificationsFragment
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessFragment
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.PersonalProfileFragment
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationFragment
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingsFragment
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.ui.supportChat.model.FloatingButtonObserver
import com.mnasat.nashmi.courier.ui.supportChat.model.LauncherType
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.startSupportChat
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.NotificationType.ORDER_CANCELED_BY_SYSTEM
import com.mnasat.nashmi.courier.utilis.NotificationType.PAYMENT
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.custom_toolbar.*
import kotlinx.android.synthetic.main.layout_floating_support_button.*
import kotlinx.android.synthetic.main.nav_header_main.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import org.json.JSONObject
import java.util.*
import kotlin.coroutines.CoroutineContext


const val MENU_HOME = 0
const val ORDERS_PANEL = 1
const val PERSONAL_PROFILE = 2
const val MENU_MY_ORDERS = 3
const val MENU_MY_BALANCE = 4
const val MENU_MY_WALLET = 5
const val MENU_BANK_ACCOUNT = 6
const val MENU_LIVE_SUPPORT = 7
const val MENU_CALL_US = 8
const val COMPENSATION = 9
const val SHGRADI_SERVICE = 10
const val MENU_SETTINGS = 11
const val MENU_VIDEO_TUTORIAL = 12
const val VIDEO_TUTORIAL_URL = "https://www.youtube.com/embed/qQdKN0T-hEo?rel=0"


open class MainActivity : BaseActivity(), SideMenuAdapter.MenuItemCallback,
        SettingsFragment.OnSettingsFragmentInteract,
        FaqFragment.OnFaqFragmentInteract,
        ChatFragment.OnChatFragmentInteract,
        OrderProcessFragment.OnOrderProcessFragmentInteract,
        PickupLocationFragment.OnPickupLocationFragmentInteract,
        BalancePerWeekFragment.OnBalancePerWeekInteractionListener,
        BalanceFragment.OnBalanceInteractionListener,
        BalancePerDayFragment.OnBalancePerDayInteractionListener,
        MyOrdersFragment.OnMyOrdersFragmentInteractionListener,
        LegalFragment.OnLegalFragmentInteractionListener,
        NotificationsFragment.OnNotificationsFragmentInteractionListener,
        BankAccountsFragment.OnBankAccountsFragmentInteractionListener,
        ComplainRunningOrder.OnComplainRunningOrderInteractionListener,
        NearbyOrdersFragment.OnNearbyOrdersFragmentInteractionListener,
        PersonalProfileFragment.OnPersonalProfileInteractionListener,
        CoroutineScope, View.OnClickListener {

    override fun onPersonalProfileFragmentInteraction(user: User) {
        setImage(user.profilePictureUrl, ivProfilePicture!!, applicationContext)
        tvName.text = user.name
    }


    private var walletValue: Double = 0.0
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job!!


    override fun onMyOrdersFragmentInteraction(type: String, orderId: String) {
        when (type) {
            DRIVER_HAS_ORDER_ASSIGNED ->
                Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.orderProcessFragment, null, navOptions)

            DRIVER_DOESNT_HAVE_ORDER ->
                startActivity(Intent(this, OrderDetailsActivity::class.java)
                        .putExtra(ORDER_ID, orderId))
        }
    }


    private fun checkNotification() {
        if (FastSave.getInstance().getString(NOTIFICATION_TYPE, "") == "")
            return

        if (NotificationPrefs.getNotificationType() == NotificationType.CHAT_SUPPORT_MESSAGE
                && SupportChatPrefs.isLaunchFromNotification()) {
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

//            launchService()
            launchServiceThroughBroadcast()

            Handler().postDelayed({
                when (notificationType) {
                    NotificationType.CHAT_MESSAGE -> {
                        isNotificationChat = true
                        val args = Bundle()
                        args.putSerializable(NOTIFICATION_TYPE, FastSave.getInstance().getString(NOTIFICATION_TYPE, ""))
                        Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.chatFragment, args, null)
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
        Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.balancePerWeekFragment, args, navOptions)
    }

    override fun onBalancePerWeekFragmentInteraction(orderDate: String) {
        val args = Bundle()
        args.putString(ORDER_DATE, orderDate)
        Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.balancePerDayFragment, args, navOptions)
    }

    override fun onBalancePerDayFragmentInteraction() {

    }


    override fun onSettingsFragmentInteract(type: String) {
        when (type) {
            NAVIGATE_TO_FAQ ->
                Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.faqFragment, null, navOptions)

            NAVIGATE_TO_LEGAL ->
                Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.legalFragment, null, navOptions)

            else -> startActivity(Intent(this, SuggestAndComplainActivity::class.java))
        }
    }

    override fun onPickupLocationFragmentInteract(isOnline: Boolean, lastLocation: Location?) {
        if (lastLocation != null)
            this.lastLocation = lastLocation
        if (isOnline) {
            Handler().postDelayed({
                //                launchService()
                launchServiceThroughBroadcast()


            }, 2000)
        } else {
            isOrderFinished = true
//            stopService()
            stopWithoutKillingService()
        }
    }

    override fun onPickupLocationFragmentInteract(orderDetails: Response/*, lastLocation: Location*/) {

        try {
            if (SocketService.instance == null) {
//                launchService()
                launchServiceThroughBroadcast()

            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }

        this.orderDetails = orderDetails

        Handler().postDelayed({
            try {
                Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.orderProcessFragment, null, navOptions)
                mainActivityViewModel.mLDDriverStateResponse.postValue(null)
            } catch (e: NullPointerException) {

            }

        }, 100)
    }


    override fun onOrderPanelInterAction() {
        Navigation
                .findNavController(this, R.id.my_nav_host_fragment)
                .navigate(R.id.nearbyOrdersFragment, null, navOptions)

    }


    override fun onNearbyOrdersFragmentInteraction(listQueueOrderDetails: Response) {
        val args = Bundle()
        args.putBoolean(ORDER_FROM_LIST_QUEUE, true)
        args.putSerializable(LIST_QUEUE_ORDER_DETAILS, listQueueOrderDetails)
        Navigation
                .findNavController(this, R.id.my_nav_host_fragment)
                .navigate(R.id.homeFragment, args, navOptions)
    }

    override fun onNotificationsFragmentInteraction(type: Int) {
        when (type) {
            BACK -> popUpFragment()
        }
    }


    override fun onOrderAccepted(orderDetails: Response) {
        val args = Bundle()
        args.putSerializable(LOCATION, orderDetails)
        Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.orderProcessFragment, args, navOptions)
    }

    override fun onOrderProcessFragmentInteract() {
        sharedViewModel.orderCancelledBySystemLiveData.value = false
        restartOrderCycle()
    }

    override fun onOrderProcessFragmentInteract(userData: Response) {
        val args = Bundle()
        args.putSerializable(ARG_COURIER, userData)
        Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.chatFragment, args/*, navOptions*/)
    }

    override fun onOrderProcessFragmentInteract(orderNumber: String, orderId: String, orderType: Int) {
        navigateToComplainCurrentOrder(orderNumber, orderId, orderType)
    }


    override fun onOrderProcessFragmentInteractRate(orderId: String, userId: String, userName: String, userProfileImage: String) {
        if (NetworkingUtils.isNetworkConnected) {
            this.orderId = orderId
            this.userId = userId
            rateDialog = RateDialog()
            counter++
            if (counter < 2)
                rateDialog?.showDialog(this, userName, userProfileImage, object : RateDialog.RateDialogListener {
                    override fun onSendRate(rateInfo: RateInfo) {
                        callRateUser(rateInfo)
                    }
                })

        } else {
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }

    }


    override fun onComplainRunningOrderInteraction() {

    }


    override fun onChatFragmentInteract() {
//        launchService()
        launchServiceThroughBroadcast()

    }

    override fun onChatFragmentInteract(type: Int) {
        when (type) {
            BACK -> {
                popUpFragment()
                Navigation
                        .findNavController(this, R.id.my_nav_host_fragment)
                        .navigate(R.id.orderProcessFragment)
            }

            CANCEL_ORDER -> {
                restartOrderCycle()
            }

            PUSH_NOTIFICATION_BACK -> {
                Navigation
                        .findNavController(this, R.id.my_nav_host_fragment)
                        .navigate(R.id.orderProcessFragment)
            }

            ORDER_CANCELLED -> {
                popUpFragment()
                Navigation
                        .findNavController(this, R.id.my_nav_host_fragment)
                        .navigate(R.id.mainFragment)
            }
        }
    }

    override fun onChatFragmentInteract(orderNumber: String, orderId: String, orderType: Int) {
        navigateToComplainCurrentOrder(orderNumber, orderId, orderType)
    }


    override fun onChatFragmentInteract(type: Int, imgPath: String) {
        when (type) {
            PHOTO_VIEW -> {
                startActivity(Intent(this@MainActivity, PhotoViewActivity::class.java)
                        .putExtra(PHOTO_URL, imgPath))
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

    companion object {
        var isUpdateLocationOn = false
        var isFcmSent = false
        var isNotificationChat = false
        var isOrderFinished = true
        var isBankAccountFragment = false
        var instance: MainActivity? = null
    }

    var user: User = User()

    private var counter = 0
    private var orderId = ""
    private var userId = ""
    private var TAG = MainActivity::class.java.simpleName
    private var job: Job? = null
    lateinit var navOptions: NavOptions
    var navController: NavController? = null
    lateinit var drawerLayout: androidx.drawerlayout.widget.DrawerLayout
    lateinit var navigationView: NavigationView
    internal var menuList = ArrayList<MenuModel>()
    lateinit var mDrawerToggle: ActionBarDrawerToggle
    private var oldPosition: Int = 0
    private var selectedItemPos: Int = 0
    var language = ""
    var socketServiceIntent: Intent? = null
    private var lastLocation: Location? = null
    private var callUs: String? = null
    var isConnected: Boolean = false
    var statusLiveDate = MutableLiveData<Boolean>()
    private lateinit var remoteConfig: FirebaseRemoteConfig
    private var mListener: MainActivityListener? = null
    private var orderDetails: Response? = null
    lateinit var mainActivityViewModel: MainActivityViewModel
    lateinit var orderProcessViewModel: OrderProcessViewModel
    var ivProfilePicture: ImageView? = null
    var rateDialog: RateDialog? = null
    private lateinit var connectivityReceiver: ConnectivityReceiver
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var authViewModel: AuthViewModel

    private lateinit var batteryReceiver: BatteryReceiver

    var btnOpenIdentity: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        instance = this
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)
        orderProcessViewModel = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)
        sharedViewModel = ViewModelProviders.of(this).get(SharedViewModel::class.java)
        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)

        job = Job()

        remoteConfig = initFireBaseRemoteConfig()
        parseRemoteConfigStaticUrls()
//        initIntercomUserData()
        initNavOptions()
        customizeSideMenu()
        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getUser()
            observeProfileInfo()
        }
        setFloatingButtonVisibility(false)
        runOnUiThread {
            initSideMenuDirectionAndBg()
            setupNavigation()
            initSideMenuAnimation()
            prepareLoggedInMenuItems("")

            val intent = intent
            if (intent != null) {
                if (intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)) {
                    isFcmSent = intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)
                } else if (intent.getStringExtra(ACCEPT_ORDER) == ACCEPT_ORDER) {
                    sharedViewModel.acceptOrderAutomatically(true)
                }
            }
        }

        getDriverBalance()
        checkNotification()
        registerBroadcastReceiver()
        observeSupportNotifications()
        addSideMenuListeners()
        loadInitialAPI()

        //TODO()register broadcast here
//        context!!.registerReceiver(BatteryUtils.mBatInfoReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))


        orderProcessViewModel.rateStatusCode.observe(this, Observer {
            if (it == null)
                return@Observer
            Toast.makeText(this, getString(R.string.thank_you_for_rating), Toast.LENGTH_SHORT).show()

        })


        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this).registerReceiver(
                mFCMOrderCancelledBySystem, IntentFilter(ORDER_CANCELED_BY_SYSTEM))

        fbOrderReceived.setOnClickListener(this)
        ib_menu_main_fragment.setOnClickListener(this)
        ibNotification.setOnClickListener(this)

        launchServiceThroughBroadcast()

    }

    private fun loadInitialAPI() {

        //general config
        val model = HomeViewModel()
        model.getGeneralConfiguration()
        model.getGeneralConfigLiveData.observe(this, Observer {
            GeneralConfig.instance = it.response!!

        })

        //polygon points
        model.getPolygonsGeometry()
        model.getPolygonsLiveData.observe(this, Observer { it ->
            PolygonUtils.saveGeometricPolygon(it.response?.geometries!!)
        })

        //driverStatus
        val mainFragmentModel = MainFragmentViewModel()
        mainFragmentModel.getDriverStatus()
        mainFragmentModel.getDriverStatusLiveData.observe(this, Observer {
            if (it.response == null)
                return@Observer

            instance!!.isConnected = it.response.isOnline
            SocketService.instance!!.updateForegroundService(it.response.isOnline)
            statusLiveDate.postValue(it.response.isOnline)
        })
    }

    private fun addSideMenuListeners() {
        cl_change_language_menu_header.setOnClickListener {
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
            tv_counter_support_floating.text = SupportChatPrefs.getFloatingButtonCounter().toString()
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


    fun getDriverBalance() {
        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getBalance()
            mainActivityViewModel.balanceResponseLiveData.observe(this, Observer {
                if (it.response != null) {
                    prepareLoggedInMenuItems(it.response.balance.toString().plus(" ").plus(getString(R.string.sar)))
                    walletValue = it.response.balance
                    sharedViewModel.updateWalletValue(walletValue = walletValue)
                }
            })
        }
    }

    fun passOrderDetails(mListener: MainActivityListener) {
        this.mListener = mListener
    }


    override fun onResume() {
        super.onResume()
        isAppInForeground = true
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this).registerReceiver(
                mSocketOrderReceived, IntentFilter(ORDER_DETAILS))

        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this).registerReceiver(
                mSocketLocationUpdated, IntentFilter(UPDATE_LOCATION))

        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this).registerReceiver(
                mFCMWalletUpdated, IntentFilter(PAYMENT))
//        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(this).registerReceiver(
//                BatteryUtils.mBatInfoReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))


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
            sharedViewModel.locationUpdated(locationLat, locationLng)
            Log.d(TAG, "location updated")
        }
    }


    private val mFCMWalletUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (NetworkingUtils.isNetworkConnected) {
                getDriverBalance()
                Log.d(TAG, "Wallet updated")
            }
        }
    }


    private val mFCMOrderCancelledBySystem = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (NetworkingUtils.isNetworkConnected) {
                sharedViewModel.orderCancelledBySystem(true)
                Log.d(TAG, "Order Cancelled by system")
            }
        }
    }

    private val mSocketOrderReceived = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            counter = 0
            val orderDetails = intent.getStringExtra(NOTIFICATION_DATA)
            Log.d(TAG, "Received Order")

            rateDialog?.dismissRateDialog()
            checkFloatingButtonVisibility(orderDetails)
        }
    }

    private fun checkFloatingButtonVisibility(orderDetails: String?) {
        val navHost = supportFragmentManager.findFragmentById(R.id.my_nav_host_fragment)
        navHost?.let { navFragment ->
            if (navFragment.childFragmentManager.primaryNavigationFragment is HomeFragment) {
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
                    Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.mainFragment, null, navOptions)
                } else {
                    Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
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
                    Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.notificationsFragment, null, navOptions)
                }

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
                sideMenuHeader.setBackgroundResource(R.drawable.top_curved_left_header)
            }
        }
    }


    fun setFloatingButtonVisibility(isVisible: Boolean) {
        if (isVisible) fbOrderReceived.visibility = View.VISIBLE else fbOrderReceived.visibility = View.GONE
    }

    override fun onPause() {
        super.onPause()
        try {

            checkFloatingButtonOverlayPermission()

            rateDialog = null
            unregisterReceiver(mSocketOrderReceived)
            unregisterReceiver(mSocketLocationUpdated)
            unregisterReceiver(mFCMWalletUpdated)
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
        supportFragmentManager.beginTransaction().add(R.id.normalFragContainer, fragment).addToBackStack("").commit()
    }


    fun addFragmentWithMargin(fragment: androidx.fragment.app.Fragment) {
        emptyView.visibility = View.VISIBLE
        normalFragContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction().add(R.id.normalFragContainer, fragment).addToBackStack("").commit()
    }

    fun removeFragment(fragment: androidx.fragment.app.Fragment) {
        normalFragContainer.visibility = View.GONE
        supportFragmentManager.beginTransaction().remove(fragment).addToBackStack("").commit()
    }

    private fun initSideMenuAnimation() {
        mDrawerToggle = object : ActionBarDrawerToggle(this, drawerLayout, null, R.string.app_name, R.string.app_name) {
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

    private fun navigateToHome() {
        navController?.popBackStack()
        navController?.navigate(R.id.mainFragment, Bundle().apply {
            putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
        })
    }

    private fun popUpFragment() {
        navController?.popBackStack()
    }

    private fun navigateToComplainCurrentOrder(orderNumber: String, orderId: String, orderType: Int) {
        val args = Bundle()
        args.putSerializable(ORDER_NUMBER, orderNumber)
        args.putSerializable(ORDER_ID, orderId)
        args.putSerializable(ORDER_TYPE, orderType)
        args.putSerializable(PHONE_NUMBER, callUs)
        Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.complainRunningOrderFragment, args, navOptions)
    }

    private fun prepareLoggedInMenuItems(driverBalance: String) {
        menuList.clear()
        menuList.add(MenuModel(getString(R.string.home), R.drawable.ic_menu_0, ""))
        menuList.add(MenuModel(getString(R.string.orders_panel), R.drawable.ic_orders_panel, ""))
        menuList.add(MenuModel(getString(R.string.personal_profile), R.drawable.ic_menu_1, ""))
        menuList.add(MenuModel(getString(R.string.menu_my_orders), R.drawable.ic_menu_2, ""))
        menuList.add(MenuModel(getString(R.string.menu_my_balance), R.drawable.ic_menu_4, ""))
        menuList.add(MenuModel(getString(R.string.my_wallet).plus("      ").plus(driverBalance), R.drawable.ic_menu_5, ""))
        menuList.add(MenuModel(getString(R.string.bank_account), R.drawable.icon_payment_card, ""))
        menuList.add(MenuModel(getString(R.string.live_support), R.drawable.live_chat, ""))
        menuList.add(MenuModel(getString(R.string.call_us), R.drawable.ic_setting_2, ""))
        menuList.add(MenuModel(getString(R.string.request_compensation), R.drawable.ic_compensation_menu, ""))
        menuList.add(MenuModel(getString(R.string.shgardi_service), R.drawable.ic_shgardi_service_vector, ""))
        menuList.add(MenuModel(getString(R.string.menu_settings), R.drawable.ic_menu_6, ""))
        menuList.add(MenuModel(getString(R.string.video_tutorial), R.drawable.ic_video, ""))


        val layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        menuRv.layoutManager = layoutManager
        menuRv.setHasFixedSize(true)
        menuRv.adapter = SideMenuAdapter(this, menuList, R.layout.menu_list_item, this@MainActivity)
    }


    private fun registerBroadcastReceiver() {
        connectivityReceiver = ConnectivityReceiver()
        batteryReceiver = BatteryReceiver()

        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->

            if (isConnect!!) {
                startActivity(Intent(this, NoInternetConnection::class.java))
            }
        })


    }


    override fun menuItemClicked(position: Int) {
        when (position) {
            MENU_HOME -> {
                if (NetworkingUtils.isNetworkConnected) {
                    if (navController!!.graph.startDestination != navController!!.currentDestination?.id) {
                        setFragmentDestination(R.id.homeFragment, null)
                        setFloatingButtonVisibility(false)
                    }
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }
            ORDERS_PANEL -> {
                if (!checkInternet(this))
                    return

                setFragmentDestination(R.id.nearbyOrdersFragment, null)
            }
            PERSONAL_PROFILE -> {
                if (!checkInternet(this))
                    return

                setFragmentDestination(R.id.personalProfileFragment, null)
            }
            MENU_MY_ORDERS -> {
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

            MENU_MY_WALLET -> {

                val bundle = Bundle()
                bundle.putDouble(ARG_WALLET_VALUE, walletValue)
                setFragmentDestination(R.id.walletFragment, bundle)


            }
            MENU_BANK_ACCOUNT -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.bankAccountsFragment, null)
                    isOrderRunning()
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))

            }
            MENU_LIVE_SUPPORT -> {
                if (NetworkingUtils.isNetworkConnected) {
//                    Intercom.client().displayMessenger()
                    startSupportChat(this, LauncherType.HOME_MENU)
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))

            }

            COMPENSATION -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    return
                }

                startActivity(Intent(this, CompensationActivity::class.java))

            }

            SHGRADI_SERVICE -> {
                askForSystemOverlayPermission(this)
            }

            MENU_CALL_US -> {
                if (NetworkingUtils.isNetworkConnected) {
                    makeCall(this, callUs!!)
                    remoteConfig.fetch(cacheExpiration!!)
                    remoteConfig.activateFetched()
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }
            MENU_SETTINGS -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setFragmentDestination(R.id.settingsFragment, null)
                    isOrderRunning()
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }

            MENU_VIDEO_TUTORIAL -> {
                when {
                    NetworkingUtils.isNetworkConnected -> openWebViewActivity(VIDEO_TUTORIAL_URL, getString(R.string.video_tutorial), this)
                    else -> Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }

        }
        selectedItemPos = position
        menuList[oldPosition].isSelected = false
        menuRv.adapter?.notifyItemChanged(oldPosition)
        menuList[position].isSelected = true
        menuRv.adapter?.notifyItemChanged(position)
        oldPosition = position
        drawer_layout.closeDrawer(GravityCompat.START)
    }

    fun clearSelectedMenuItem() {
        if (menuRv.adapter != null) {
            val holder = menuRv.findViewHolderForAdapterPosition(selectedItemPos) as SideMenuAdapter.SideMenuViewHolder?
            holder?.itemLayout?.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        }
    }

    private fun customizeSideMenu() {
        ivProfilePicture = findViewById(R.id.iv_profile_picture_menu)
        btnOpenIdentity = findViewById(R.id.btnOpenIdentity)

        btnOpenIdentity!!.setOnClickListener {
            IdentityDialog().showDialog(this)

        }

        val user = PrefsUtils.getUserInfo(context = baseContext)
        PrefsUtils.profilePicturePath.observe(this, Observer {
            setImage(user.profilePicturePath, ivProfilePicture!!, applicationContext)
        })
        setImage(user.profilePicturePath, ivProfilePicture!!, applicationContext)
        tvName.text = FastSave.getInstance().getString(USER_NAME, "")
    }

    private fun setupNavigation() {
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        navController = Navigation.findNavController(this, R.id.my_nav_host_fragment)
        NavigationUI.setupWithNavController(navigationView, navController!!)
    }

    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig.getString(STATIC_URLS)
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
                setImage(it.profilePictureUrl, ivProfilePicture!!, applicationContext)
                tvName.text = it.fullName
//                initIntercomUserData()
                saveLocale(it)
                checkPhoneNumberWithPassword(it.phoneNumber)
                observeCheckPhoneNumberLiveData(it.phoneNumber)
            }
        })
    }


    private fun checkPhoneNumberWithPassword(phoneNumber: String) {
        CheckPhoneNumberWithPasswordModel().apply {
            this.phoneNumber = phoneNumber
            userType = USER_TYPE
            authViewModel.checkPhoneNumberWithPassword(this)
        }

    }

    private fun observeCheckPhoneNumberLiveData(phoneNumber: String) {
        authViewModel.checkPhoneNumberLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            if (!it.response!!.hasPassword!!) {
                startActivity(Intent(this, CreatePasswordActivity2::class.java)
                        .putExtra(FROM_MAIN_ACTIVITY, FROM_MAIN_ACTIVITY)
                        .putExtra(USER_PHONE_NUMBER, phoneNumber))
                return@Observer
            }

        })
    }


/*
    private fun initIntercomUserData() {
        val userAttributes = UserAttributes.Builder()
                .withName(FastSave.getInstance().getString(USER_NAME, ""))
                .withEmail(FastSave.getInstance().getString(USER_EMAIL, ""))
                .withPhone(FastSave.getInstance().getString(USER_PHONE_NUMBER, ""))
                .withCustomAttribute(INTERCOM_ORDER_ID, FastSave.getInstance().getString(ORDER_ID, ""))
                .withCustomAttribute(INTERCOM_USER_TYPE, USER_TYPE)
                .build()
        Intercom.client().updateUser(userAttributes)
        Intercom.client().handlePushMessage()
    }
*/


    private fun isOrderRunning() {
        if (!isOrderFinished) {
            fbOrderReceived.visibility = View.VISIBLE
        } else
            fbOrderReceived.visibility = View.GONE
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            //if back pressed from home fragment then finish
            val navHost = supportFragmentManager.findFragmentById(R.id.my_nav_host_fragment)
            navHost?.let { navFragment ->
                if (navFragment.childFragmentManager.primaryNavigationFragment is HomeFragment) {
                    navFragment.childFragmentManager.primaryNavigationFragment?.let { fragment ->
                        try {
                            this.finishAffinity()
                        } catch (e: IllegalStateException) {
                            e.printStackTrace()
                        }
                    }
                } else {
                    super.onBackPressed()
                }
            }
        }
    }


    fun launchService() {
        try {
            if (NetworkingUtils.isNetworkConnected) {
                socketServiceIntent = Intent(this, SocketService::class.java)
                ContextCompat.startForegroundService(this, socketServiceIntent!!)
                //for taking an object from service
                bindService(socketServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
                setOnErrorFailedExceptionHandler()
            } else {
                isUpdateLocationOn = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun launchServiceThroughBroadcast() {

        socketServiceIntent = Intent(this, SocketService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            RestartServiceBroadcastReceiver.scheduleJob(this)
            Log.d(TAG, "schedule job")

        } else {
            val bck = ProcessMainClass()
            bck.launchService(this)
            Log.d(TAG, "launch from main")

        }
        bindService(socketServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
    }

    @SuppressLint("LongLogTag")
    private fun stopWithoutKillingService() {
        Log.d("TestingServiceUtils - main - onDestroy", "calling stop without killing")

//        isUpdateLocationOn = false
//        if ((SocketService.instance != null)/* && SocketService?.instance?.connection!!.isConnected*/) {
//            SocketService.instance?.connection?.disconnect()
//            SocketService.instance?.disConnectSocket()
//        }

        try {
//            val intent = Intent(this, SocketService::class.java)
//            stopService(intent)
            if (SocketService.mConnection != null)
                unbindService(SocketService.mConnection)
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

    }


    fun stopService() {
        isUpdateLocationOn = false
        if ((SocketService.instance != null)/* && SocketService?.instance?.connection!!.isConnected*/) {
            SocketService.instance?.disConnectSocket()
        }

        try {
            JobService.stopJob(this)
            val intent = Intent(this, SocketService::class.java)
            stopService(intent)
            unbindService(SocketService.mConnection)
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == DRAW_OVER_OTHER_APP_PERMISSION) {
            restartApplication(this)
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
            navController!!.navigate(resId, bundle, navOptions)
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
                ib_menu_main_fragment.visibility = View.VISIBLE
                ibNotification.visibility = View.VISIBLE
            }
            else -> {
                ib_menu_main_fragment.visibility = View.GONE
                ibNotification.visibility = View.GONE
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


    fun setToolbarTitle(title: String) {
        tvCustomToolbarText.text = title
    }


    fun showOrHideToolbar(show: Boolean) {
        if (show)
            appToolbar.visibility = View.VISIBLE
        else
            appToolbar.visibility = View.GONE

    }

    fun showOrHideNotificationButton(isShow: Boolean) {
        when {
            isShow -> ibNotification.visibility = View.VISIBLE
            else -> ibNotification.visibility = View.GONE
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
//        stopService()
        if (ServiceUtils.getStopService(applicationContext)) {
            //stopService()
        } else {
            stopWithoutKillingService()

        }

        try {
            unregisterReceiver(connectivityReceiver)
            unregisterReceiver(mFCMOrderCancelledBySystem)
            unregisterReceiver(batteryReceiver)
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
        job?.cancel()
    }

    private fun saveLocale(it: ProfileResponse.ProfileInfo?) {
        user = PrefsUtils.getUserInfo(this!!)
        user.name = it!!.fullName
        user.email = it.email
        if (it.gender != null)
            user.gender = it.gender
        user.profilePictureUrl = it.profilePictureUrl
        user.nationalId = it.nationalId
        PrefsUtils.setUserInfo(user, this!!)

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