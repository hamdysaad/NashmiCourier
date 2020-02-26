//@file:JvmName("SocketServiceKt")
//
//package com.mnasat.nashmi.courier.service
//
//import android.annotation.SuppressLint
//import android.app.Notification
//import android.app.NotificationChannel
//import android.app.NotificationManager
//import android.app.PendingIntent
//import android.content.*
//import android.graphics.BitmapFactory
//import android.graphics.Color
//import android.graphics.PixelFormat
//import android.graphics.Point
//import android.location.Location
//import android.location.LocationListener
//import android.location.LocationManager
//import android.media.AudioAttributes
//import android.media.RingtoneManager
//import android.net.ConnectivityManager
//import android.net.Uri
//import android.os.*
//import android.provider.Settings
//import android.util.AndroidRuntimeException
//import android.util.Log
//import android.view.*
//import android.widget.ImageView
//import android.widget.RelativeLayout
//import android.widget.Toast
//import androidx.core.app.NotificationCompat
//import androidx.lifecycle.*
//import androidx.lifecycle.Observer
//import com.andremion.counterfab.CounterFab
//import com.appizona.yehiahd.fastsave.FastSave
//import com.google.android.gms.location.*
//import com.google.gson.JsonObject
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.fcm.MyFirebaseMessagingService.Companion.NOTIFICATION_CHANNEL_ID
//import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
//import com.mnasat.nashmi.courier.recievers.BatteryReceiver
//import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
//import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
//import com.mnasat.nashmi.courier.service.utilites.Globals
//import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
//import com.mnasat.nashmi.courier.socket.SocketTypes
//import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.isAppInForeground
//import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
//import com.mnasat.nashmi.courier.utilis.*
//import com.smartarmenia.dotnetcoresignalrclientjava.*
//import org.java_websocket.exceptions.WebsocketNotConnectedException
//import tyrantgit.explosionfield.ExplosionField
//import java.util.*
//
//
//const val SERVICE_NOTIFICATION_ID = "8953"
//val NOTIFICATION_ID = 1337
//
//
//class SocketService : LifecycleService(), HubConnectionListener, LifecycleObserver {
//
//    var locationRequest = LocationRequest()
//
//
//    var fusedLocationClient = LocationServices.getFusedLocationProviderClient(NashmiApplication.instance!!.applicationContext)
//    var locationCallback = object : LocationCallback() {
//        @SuppressLint("LongLogTag")
//        override fun onLocationResult(p0: LocationResult) {
//            super.onLocationResult(p0)
//            Log.d("TestingLocation", "onLocationResult = " + p0.lastLocation)
//            location = p0.lastLocation
//
//            if (location != null)
//                onLocationUpdated(location!!)
//
//            if (location != null && lastKnownLocation != null) {
//                val distance = location?.distanceTo(lastKnownLocation)
//                Log.d("TestingLocation - onLocationResult - distance", distance.toString())
//                Log.d("TestingLocation - onLocationResult - lastKnownLocation before lat ", lastKnownLocation?.latitude.toString() + " long " + lastKnownLocation?.longitude.toString())
//
//
//                if (isSocketConnected && distance!! >= 200f) {
//                    Handler(LOOPER).postDelayed({
//                        Log.d("TestingLocation", "Trying to Update driver location from location changed")
//                        try {
//                            if(fn_update(location!!)){
//                                lastKnownLocation = location
//                                Log.d("TestingLocation - onLocationChanged - lastKnownLocation after lat ", lastKnownLocation?.latitude.toString() + " long " + lastKnownLocation?.longitude.toString())
//                            }
//
//                        } catch (e: WebsocketNotConnectedException) {
//                            e.printStackTrace()
//                        }
//                    }, LOCATION_CHANGE_DELAY)
//
//
//                }
//
//
//            }
//
//
//        }
//
//        override fun onLocationAvailability(p0: LocationAvailability?) {
//            super.onLocationAvailability(p0)
//            Log.d("TestingLocation", "onLocationAvailability = " + p0.toString())
//
//        }
//    }
//
//
//    var mCurrentService: SocketService? = null
//
//
//    var notificationSound: Uri? = null
//    private var isServiceFinished: Boolean = false
//    private val TAG = SocketService::class.java.simpleName
//    private val myBinder = LocalBinder()
//    var connection: HubConnection? = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
//    var trackingConnection: HubConnection? = WebSocketHubConnectionP2(TRACKING_URL, TOKEN)
//    //   var trackingConnection: HubConnection? = WebSocketHubConnectionP2("http://10.1.10.110/trackcourier", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIrMjAxMjkwMDAwOTk5LTUiLCJqdGkiOiI3NTVkOTYzNy02MzJhLTRjYTQtYmQ5Mi03OGJlYmQ1ODAyMjMiLCJVc2VyTmFtZSI6IisyMDEyOTAwMDA5OTktNSIsIlVzZXJJZCI6IjNiZDhhNzg1LWI4MTItNDg5Zi1iMTZmLTE2N2RjNzk2NWUyYSIsIlVzZXJUeXBlIjoiNSIsIlVzZXJMYW5ndWFnZSI6ImFyLVNBIiwiUGhvbmVOdW1iZXIiOiIrMjAxMjkwMDAwOTk5IiwiQ29tcGxldGVkUHJvZmlsZSI6IkZhbHNlIiwiRmNtVG9rZW4iOiIiLCJIYXNQYXNzd29yZCI6IkZhbHNlIiwibmJmIjoxNTgyNTM5MjE3LCJleHAiOjE1ODI1NDI4MTcsImlzcyI6Imh0dHA6Ly9zdGFnZS5uYXNobWkuY28vIiwiYXVkIjoiaHR0cDovL3N0YWdlLm5hc2htaS5jby8ifQ.O84afk7dYy3jsoK9ZJRqVJUamHl5GcibCR-l-uzNmyg")
//
//    private var event: String? = null
//    private var parameters: Any? = null
//    var isFirstLaunch: Int = 0
//    var locationManager: LocationManager? = null
//    var location: Location? = null
//    var lastKnownLocation: Location? = null
//    private val mHandler = Handler()
//    private var mTimer: Timer? = null
//    var notify_interval: Long = 60000
//    //    var isGPSEnable = false
//    private lateinit var connectivityReceiver: ConnectivityReceiver
//    val LOOPER = Looper.getMainLooper()
//    val TIMER_DELAY = 60000L
//    val RECONNECT_DELAY = 3000L
//    val SEND_MESSAGE_DELAY = 500L
//    val LOCATION_CHANGE_DELAY = 1000L
//    val RESET_COUNTER = 0
//    val mNotificationId = 560
//    var notificationBuilder: NotificationCompat.Builder? = null
//    var ivDelete: ImageView? = null
//    private var mWindowManager: WindowManager? = null
//    private var mDeleteWindowManager: WindowManager? = null
//
//
//    private var mOverlayView: View? = null
//    private var mDeleteOverlayView: View? = null
//    internal var counterFab: CounterFab? = null
//    var mWidth: Int? = null
//    var fbCount = 0
//    var isOrderRecievedLiveData = MutableLiveData<Boolean>()
//    private var mExplosionField: ExplosionField? = null
//    var counter = 0
//
//    //    val cm = Camera.open()
//    companion object {
//        var connectionId: String = ""
//        var isSocketConnected = false
//        //        val SERVER_URL = "https://api.nashmi.co/socket"
//        val SERVER_URL = ApiUrls.BASE_URL + "socket"
//        val TRACKING_URL = ApiUrls.BASE_URL + "trackcourier"
//        var TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
//        var instance: SocketService? = null
//
//        val mConnection = object : ServiceConnection {
//            override fun onServiceConnected(name: ComponentName, service: IBinder) {
//                instance = (service as LocalBinder).getService()
//            }
//
//            override fun onServiceDisconnected(name: ComponentName) {
//                instance?.cancelTimer()
//                instance = null
//            }
//        }
//    }
//
//    fun subscribe(event: String, eventListener: HubEventListener) {
//        connection?.subscribeToEvent(event, eventListener)
//    }
//
//    fun sendMessage(event: String?, parameters: Any?, socketType: Int = SocketTypes.NORMAL) {
//        this.event = event
//        this.parameters = parameters
//        try {
//            when (socketType) {
//                SocketTypes.NORMAL -> connection?.invoke(this.event, this.parameters)
//                SocketTypes.TRACKING -> trackingConnection?.invoke(this.event, this.parameters)
//            }
//
//            Log.d(TAG, "" + event)
//        } catch (e: RuntimeException) {
//            e.printStackTrace()
//            if (NetworkingUtils.isNetworkConnected && e.message!!.trim() == "Notconnected")
//                doConnectSocket()
//        } catch (e: OutOfMemoryError) {
//            e.printStackTrace()
//        } catch (e: WebsocketNotConnectedException) {
//
//        }
//    }
//
//    @SuppressLint("MissingPermission")
//    override fun onConnected() {
//        Log.d("TestingLocation", "onConnected")
//        // get last known location -> if location - lastknownlocation = 200 Meters -> call socket and update
////        if(locationManager != null)
////            detectAndRemoveMock(NashmiApplication.instance!!.baseContext, locationManager!!)
//
////        if (locationManager != null && lastKnownLocation == null)
////            lastKnownLocation = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
//
////        if(locationRequest == null){
//        createLocationRequest()
////        }
//
//        if (locationRequest != null && lastKnownLocation == null) {
//
////            lastKnownLocation = fusedLocationClient.lastLocation.result
//            fusedLocationClient.lastLocation.addOnSuccessListener {
//                if (it == null) return@addOnSuccessListener
//                lastKnownLocation = it
//                Log.d("TestingLocation", lastKnownLocation!!.latitude.toString())
//                Log.d("TestingLocation", lastKnownLocation!!.longitude.toString())
//            }
//        }
//
//
//
//        isSocketConnected = true
//        isFirstLaunch++
//
//        subscribeToReceivedOrder()
//        subscribeToConnectionInfo()
//
//        try {
//            Handler(LOOPER).postDelayed({
//                if (event != null && parameters != null)
//                    sendMessage(event, parameters)
//            }, SEND_MESSAGE_DELAY)
//
//        } catch (e: WebsocketNotConnectedException) {
//
//        }
//
//        if (mTimer == null)
//            mTimer = Timer()
//
//
//        Handler(LOOPER).postDelayed({
//            try {
//                mTimer?.schedule(TimerTaskToGetLocation(), TIMER_DELAY, notify_interval)
//            } catch (e: IllegalStateException) {
//                e.printStackTrace()
//            } catch (e: NullPointerException) {
//                e.printStackTrace()
//            } catch (e: Exception) {
//            }
//        }, SEND_MESSAGE_DELAY)
//
//        subscribeSocketError()
//    }
//
//    private fun createLocationRequest() {
//        Log.d("TestingLocation", "calling create location request")
//
//        if (!isLocationServiceEnabled(NashmiApplication.instance!!.applicationContext)) {
//            Toast.makeText(NashmiApplication.instance!!.applicationContext, "please open GPS", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//
//        val batteryLevel = BatteryReceiver.percentage.value
//
//        when (batteryLevel) {
//            in 90..100 -> {
//                locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
//            }
//            in 70..89 -> {
//                locationRequest.priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
//            }
//            else -> {
//                locationRequest.priority = LocationRequest.PRIORITY_LOW_POWER
//            }
//        }
//
//        locationRequest.interval = 10000
//        locationRequest.fastestInterval = 5000
//
//        val builder = LocationSettingsRequest.Builder()
//                .addLocationRequest(locationRequest)
//
//        val client = LocationServices.getSettingsClient(NashmiApplication.instance!!.baseContext)
//        val task = client.checkLocationSettings(builder.build())
//
//        task.addOnSuccessListener {
//            //            if (ActivityCompat.checkSelfPermission(NashmiApplication.instance!!.baseContext,
////                            android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
////                ActivityCompat.requestPermissions(activity,
////                        arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
////                        1)
////            }
//            Log.d("TestingLocation", "calling request Location updates")
//            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
//        }
//    }
//
//    override fun onMessage(message: HubMessage?) {
//    }
//
//    override fun onDisconnected() {
//        cancelTimer()
//        isSocketConnected = false
//        isFirstLaunch = RESET_COUNTER
//        Log.d("Socket Service", "disconnected")
//
//        if (!isServiceFinished && !isSocketConnected) {
//            try {
//                Handler(LOOPER).postDelayed({
//                    if (NetworkingUtils.isNetworkConnected) {
//                        doConnectSocket()
//                    }
//
//                }, RECONNECT_DELAY)
//            } catch (e: InterruptedException) {
//            }
//        }
//    }
//
//    override fun onError(exception: Exception?) {
//        Log.e(TAG, "onError :Socket Exception Error")
//        exception!!.printStackTrace()
//        isSocketConnected = false
//
//        if ((!isServiceFinished && !isSocketConnected) || exception is java.lang.RuntimeException) {
//            try {
//                Handler(LOOPER).postDelayed({
//                    if (NetworkingUtils.isNetworkConnected) {
//                        doConnectSocket()
//                    }
//                }, RECONNECT_DELAY)
//            } catch (e: InterruptedException) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    inner class LocalBinder : Binder() {
//        fun getService(): SocketService {
//            return this@SocketService
//        }
//    }
//
//    @SuppressLint("MissingSuperCall")
//    override fun onBind(intent: Intent): IBinder {
//        return myBinder
//    }
//
//    var sendDriverLocationModel = SendDriverLocationModel()
//
//
//    override fun onCreate() {
//        super.onCreate()
////        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
////            startForegroundNotification()
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            restartForeground()
//        }
//        mCurrentService = this
//
//
//        if (MainActivity.instance != null)
//            mExplosionField = ExplosionField.attach2Window(MainActivity.instance)
//
//
////        if (locationManager != null)
////            detectAndRemoveMock(NashmiApplication.instance!!.baseContext, locationManager!!)
//        connectivityReceiver = ConnectivityReceiver()
//        fn_getlocation()
//        connection!!.connect()
//        trackingConnection!!.connect()
//        connection?.addListener(this)
//
//        //for first connection
//        isFirstLaunch = RESET_COUNTER
//        //for network connection
//        var socketConnectionCounter = RESET_COUNTER
//        //listen on internet connectivity
//        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
//        registerReceiver(connectivityReceiver, filter)
//        connectivityReceiver.isConnect.observe(this, androidx.lifecycle.Observer {
//            if (!it!!) {
//                Handler(LOOPER).postDelayed({
//                    if (!isSocketConnected && isFirstLaunch == RESET_COUNTER && socketConnectionCounter == RESET_COUNTER) {
//                        doConnectSocket()
//                        socketConnectionCounter++
//                    }
//                }, SEND_MESSAGE_DELAY)
//            } else {
//                isFirstLaunch = RESET_COUNTER
//                socketConnectionCounter = RESET_COUNTER
//            }
//        })
//
//
//        setTheme(R.style.AppTheme)
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            if (Settings.canDrawOverlays(this.applicationContext)) {
//                setDeleteOverlay()
//                setFloatingButtonOverlay()
//            }
//        } else {
//            setDeleteOverlay()
//            setFloatingButtonOverlay()
//        }
//
//
//        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
//        onAppForegrounded()
//        onAppBackgrounded()
//    }
//
//
//    @SuppressLint("RestrictedApi")
//    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
//    fun onAppBackgrounded() {
//        //App in background
//        if (fbCount > 0) {
//            counterFab?.visibility = View.VISIBLE
//
//            isOrderRecievedLiveData.observe(this, Observer {
//                if (it && !isAppInForeground) {
//                    Log.d(TAG, "App in background")
//                    startMainActivity(false)
//                }
//                isOrderRecievedLiveData.postValue(false)
//            })
//
//        }
//        fbCount++
//    }
//
//    @SuppressLint("RestrictedApi")
//    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
//    fun onAppForegrounded() {
//        // App in foreground
//        counterFab?.visibility = View.GONE
//        ivDelete?.visibility = View.GONE
//        isOrderRecievedLiveData.postValue(false)
//    }
//
//
//    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
//        super.onStartCommand(intent, flags, startId)
//
////        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
////            startForegroundNotification()
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            restartForeground()
//        }
//        mCurrentService = this
//        return START_NOT_STICKY
//    }
//
//
//    private fun startForegroundNotification() {
//        val intent = Intent()
//        val pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(intent), 0)
//        try {
//            val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
//                    .setSmallIcon(R.drawable.ic_notification)
//                    .setContentTitle(getString(R.string.nasmi_service))
//                    .setContentText(getString(R.string.nashmi_service_running))
//                    .setAutoCancel(false)
//                    .setLights(Color.RED, 1000, 1000)
//                    .setDefaults(0)
//                    .setContentIntent(pendingIntent)
//
//            val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//
//                val importance = NotificationManager.IMPORTANCE_LOW
//                val notificationChannel = NotificationChannel(SERVICE_NOTIFICATION_ID, getString(R.string.app_name2), importance)
//                notificationChannel.enableLights(true)
//                notificationChannel.lightColor = Color.RED
//                notificationChannel.enableVibration(true)
//                notificationChannel.setSound(null, null)
//                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
//                assert(notificationManager != null)
//                notificationBuilder.setChannelId(SERVICE_NOTIFICATION_ID)
//                notificationManager.createNotificationChannel(notificationChannel)
//            }
//
//            notificationManager.notify(mNotificationId, notificationBuilder.build())
//            startForeground(mNotificationId, notificationBuilder.build())
//        } catch (e: Exception) {
//
//        }
//    }
//
//
//    private fun subscribeSocketError() {
//        val eventListener = HubEventListener {
//            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
//            val errorType = infoObject!!.get("errorType").asInt
//            val message = infoObject.get("message").asString
//            Log.e(TAG, "errorType=$errorType")
//            Log.e(TAG, "message=$message")
//            if (errorType == UNAUTHORIZED /*|| errorType == DISALLOWED_OPERATION*/) {
//                try {
//                    syncRefreshToken()
//
//                    try {
//                        Handler(LOOPER).postDelayed({
//                            if (isSocketConnected && event != null && parameters != null) {
//                                sendMessage(event!!, parameters!!)
//                            }
//                        }, SEND_MESSAGE_DELAY)
//
//                    } catch (e: WebsocketNotConnectedException) {
//
//                    }
//                } catch (e: InterruptedException) {
//                    e.printStackTrace()
//                }
//            }
//        }
//        subscribe(SOCKET_ERROR, eventListener)
//    }
//
//
//    private fun doConnectSocket() {
//        if (!isSocketConnected) {
//            TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
//            connection = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
//            trackingConnection = WebSocketHubConnectionP2(TRACKING_URL, TOKEN)
//            //          trackingConnection = WebSocketHubConnectionP2("http://10.1.10.110/trackcourier", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIrMjAxMjkwMDAwOTk5LTUiLCJqdGkiOiI3NTVkOTYzNy02MzJhLTRjYTQtYmQ5Mi03OGJlYmQ1ODAyMjMiLCJVc2VyTmFtZSI6IisyMDEyOTAwMDA5OTktNSIsIlVzZXJJZCI6IjNiZDhhNzg1LWI4MTItNDg5Zi1iMTZmLTE2N2RjNzk2NWUyYSIsIlVzZXJUeXBlIjoiNSIsIlVzZXJMYW5ndWFnZSI6ImFyLVNBIiwiUGhvbmVOdW1iZXIiOiIrMjAxMjkwMDAwOTk5IiwiQ29tcGxldGVkUHJvZmlsZSI6IkZhbHNlIiwiRmNtVG9rZW4iOiIiLCJIYXNQYXNzd29yZCI6IkZhbHNlIiwibmJmIjoxNTgyNTM5MjE3LCJleHAiOjE1ODI1NDI4MTcsImlzcyI6Imh0dHA6Ly9zdGFnZS5uYXNobWkuY28vIiwiYXVkIjoiaHR0cDovL3N0YWdlLm5hc2htaS5jby8ifQ.O84afk7dYy3jsoK9ZJRqVJUamHl5GcibCR-l-uzNmyg")
//            connection!!.connect()
//            trackingConnection!!.connect()
//            connection?.addListener(this)
//        }
//    }
//
//    @SuppressLint("InvalidWakeLockTag")
//    private fun subscribeToReceivedOrder() {
//        val receiveMessageListner = HubEventListener {
//            val jsonData = it!!.arguments[0]
//            val jsonObject: JsonObject? = jsonData.asJsonObject
//            Log.d(TAG, "Order received")
//            onOrderReceived(jsonObject.toString())
//
//            playNewOrderSound()
//            VibrationUtils.playVibration(baseContext, 2000)
////            playLight()
////            stopLight()
//
//
//            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
//            if (!isAppInForeground) {
//                Log.d(TAG, "Order received in background")
//                isOrderRecievedLiveData.postValue(true)
//
//                if (!pm.isScreenOn) {
//                    val wl = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "My Tag")
//                    wl.acquire()
//                    setHeadUpNotification()
//                    wl.release()
//                }
//            }
//
//        }
//        subscribe(RECEIVED_ORDER, receiveMessageListner)
//    }
//
//
//    //    private fun playLight() {
////
////        if( applicationContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)){
////            val p = cm.parameters
////            p.flashMode = Camera.Parameters.FLASH_MODE_TORCH
////            cm.parameters = p
////            cm.startPreview()
////        }
////
////    }
////
////    private fun stopLight(){
////        cm.stopPreview()
////        cm.release()
////    }
//
//
//    private fun playNewOrderSound() {
//        notificationSound = Uri.parse("android.resource://" +
//                applicationContext.packageName +
//                "/" + R.raw.newest_order_sound)
//
//        val ringTone = RingtoneManager.getRingtone(this, notificationSound)
//        ringTone.play()
//    }
//
//
//    private fun onOrderReceived(orderDetails: String) {
//        val mainActivityIntent = Intent(ORDER_DETAILS)
//        mainActivityIntent.putExtra(NOTIFICATION_DATA, orderDetails)
//        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
//    }
//
//    //to update map
//    private fun onLocationUpdated(location: Location) {
//        val mainActivityIntent = Intent(UPDATE_LOCATION)
//        mainActivityIntent.putExtra(UPDATED_LOCATION_LAT, location.latitude.toString())
//        mainActivityIntent.putExtra(UPDATED_LOCATION_LNG, location.longitude.toString())
//        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
//    }
//
//
//    private fun subscribeToConnectionInfo() {
//        val connectionListner = HubEventListener {
//            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
//            connectionId = infoObject!!.get("connectionId").asString
//            Log.e(TAG, "connectionId=$connectionId")
//        }
//        subscribe(CONNECTION_INFO, connectionListner)
//    }
//
//
//    fun disConnectSocket() {
//        if (connection != null) {
//            connection!!.disconnect()
//            Log.d("TestingLocation", "disconnect Socket")
//        }
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//
//
//        if (ServiceUtils.getStopService(applicationContext)) {
//
//            stoptimertask()
//
//
//            isServiceFinished = true
//            isFirstLaunch = RESET_COUNTER
//            try {
//                connection!!.disconnect()
//                trackingConnection!!.disconnect()
//                connection!!.removeListener(this)
//                isSocketConnected = false
//                Log.d("TestingLocation", "Connection is closed")
//            } catch (e: Exception) {
//                e.printStackTrace()
//                Log.e("TestingLocation", "connection is null")
//            }
//            cancelTimer()
////            locationManager?.removeUpdates(this)
//            fusedLocationClient.removeLocationUpdates(locationCallback)
//            unregisterReceiver(connectivityReceiver)
//
//            //to make sure that stopSelf and StopForeground gets called after notification is shown
//            stopForeground(true)
////        stopSelf()
//            Log.d("TestingLocation", "OnDestroy : Service is destroyed")
//
//
//            if (mOverlayView != null)
//                mWindowManager?.removeView(mOverlayView)
//
//            if (mDeleteOverlayView != null) {
//                mDeleteWindowManager?.removeView(mDeleteOverlayView)
//            }
//            ServiceUtils.setStopService(false, applicationContext)
//        } else {
//            Log.i("TestingLocation", "onDestroy called")
//            // restart the never ending service
//            val broadcastIntent = Intent(Globals.RESTART_INTENT)
//            sendBroadcast(broadcastIntent)
//            stoptimertask()
//        }
//
//
//
//    }
//
//    private fun cancelTimer() {
//        mTimer?.cancel()
//        mTimer?.purge()
//        mTimer = null
//    }
//
//
//    fun updateDriverLocation(latitude: Double, longitude: Double) {
//        Log.d("TestingLocation ", "Finally updating location")
//
//        val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
//        location.latitude = latitude
//        location.longitude = longitude
//        sendDriverLocationModel.location = location
//        sendDriverLocationModel.orderId = FastSave.getInstance().getString(ORDER_ID, "")
//
//        try {
//            if (sendDriverLocationModel.orderId.isEmpty()) {
//                sendMessage(UPDATE_DRIVER_LOCATION, sendDriverLocationModel.location, SocketTypes.TRACKING)
//            } else {
//                sendMessage(UPDATE_DRIVER_LOCATION, sendDriverLocationModel, SocketTypes.NORMAL)
//            }
//
//        } catch (e: WebsocketNotConnectedException) {
//
//        }
//    }
//
//
//    @SuppressLint("MissingPermission")
//    private fun fn_getlocation() {
//        Log.d("TestingLocation", "gettingLocationForFirstTime")
//        locationManager = applicationContext.getSystemService(LOCATION_SERVICE) as LocationManager
//        Log.d("TestingLocation", "gettingLocationForFirstTime " + locationManager.toString())
//
////        if (locationManager != null)
////            detectAndRemoveMock(NashmiApplication.instance!!.baseContext, locationManager!!)
//
////        isGPSEnable = locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)
//
//        try {
////            if (isGPSEnable) {
////                location = null
////                locationManager!!.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 50f, this)
////
////                if(locationRequest == null)
////                    createLocationRequest()
//
////                if (locationManager != null) {
////                    location = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
////
////                    if (location != null) {
////                        Log.e("latitude", location!!.getLatitude().toString() + "")
////                        Log.e("longitude", location!!.getLongitude().toString() + "")
////                    }
////                }
//
////            if (locationRequest != null)
//            createLocationRequest()
//            if (locationRequest != null && lastKnownLocation == null) {
//                fusedLocationClient.lastLocation.addOnSuccessListener {
//                    if (it == null) return@addOnSuccessListener
//                    lastKnownLocation = it
//                    Log.d("TestingLocation", lastKnownLocation!!.latitude.toString())
//                    Log.d("TestingLocation", lastKnownLocation!!.longitude.toString())
//                }
//            }
////            }
//        } catch (e: RuntimeException) {
//            e.printStackTrace()
//        }
//
//    }
//
//
//    private inner class TimerTaskToGetLocation : TimerTask() {
//        @SuppressLint("MissingPermission", "LongLogTag")
//        override fun run() {
//
//
////            this.location = location
////
////
////            // get last known location -> if location - lastknownlocation = 200 Meters -> call socket and update
//
////
////            if (locationManager != null && lastKnownLocation == null )
////                lastKnownLocation = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
////
////            val distance = location?.distanceTo(lastKnownLocation)
////            Log.d("TestingLocation - onLocationChanged - distance", distance.toString())
////            Log.d("TestingLocation - onLocationChanged - lastKnownLocation before lat ", lastKnownLocation?.latitude.toString() + " long "+lastKnownLocation?.longitude.toString())
////
////            doToast(NashmiApplication.instance!!.baseContext, "onLocationChanged - distance" + distance.toString())
////
////            if (isSocketConnected && distance!! >= 200f){
////                Handler(LOOPER).postDelayed({
////                    Log.d("TestingLocation", "Update driver location from location changed")
////                    try {
////                        fn_update(location!!)
////                        lastKnownLocation = location
////                        Log.d("TestingLocation - onLocationChanged - lastKnownLocation before lat ", lastKnownLocation?.latitude.toString() + " long "+lastKnownLocation?.longitude.toString())
////                    } catch (e: WebsocketNotConnectedException) {
////                        e.printStackTrace()
////                    }
////                }, LOCATION_CHANGE_DELAY)
//
//
////                if (location == null)
//            try {
//
////                if(locationRequest == null)
//                createLocationRequest()
//                if (locationRequest != null && lastKnownLocation == null) {
//                    fusedLocationClient.lastLocation.addOnSuccessListener {
//                        if (it == null) return@addOnSuccessListener
//                        lastKnownLocation = it
//                    }
//                }
//
//                if (locationRequest != null && location == null) {
//                    fusedLocationClient.lastLocation.addOnSuccessListener {
//                        if (it == null) return@addOnSuccessListener
//                        location = it
//                        Log.d("TestingLocation", lastKnownLocation!!.latitude.toString())
//                        Log.d("TestingLocation", lastKnownLocation!!.longitude.toString())
//                    }
//                }
//
//
////                if (locationManager != null && location == null)
////                    location = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
//
//
////                Log.d("TestingLocation - TimerTask - location lat ", location?.latitude.toString() + " long " + location?.longitude.toString())
//
//
////                if (locationManager != null && lastKnownLocation == null)
////                    lastKnownLocation = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
//
//                val distance = location?.distanceTo(lastKnownLocation)
////                Log.d("TestingLocation - TimerTask - distance", distance.toString())
////                Log.d("TestingLocation - TimerTask - lastKnownLocation before lat ", lastKnownLocation?.latitude.toString() + " long " + lastKnownLocation?.longitude.toString())
//
//
//                if (isSocketConnected && distance!! >= 200f)
//                    mHandler.post {
//                        //                        Log.d("TestingLocation - TimerTask ", "Update driver location from timer")
//                        if (location != null) {
//                            try {
//                                fn_update(location!!)
//                                lastKnownLocation = location
////                                Log.d("TestingLocation - TimerTask - lastKnownLocation after lat ", lastKnownLocation?.latitude.toString() + " long " + lastKnownLocation?.longitude.toString())
//
//                            } catch (e: WebsocketNotConnectedException) {
//                                e.printStackTrace()
//                            }
//                            onLocationUpdated(location!!)
//                        }
//
//                    }
//            } catch (e: NullPointerException) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    fun fn_update(location: Location = this.location!!): Boolean {
//        if (isSocketConnected && !isMockLocation(location)) {
//            Log.d("TestingLocation", "isFromMock " + isMockLocation(location).toString())
//            updateDriverLocation(location.latitude, location.longitude)
//
//            return true
//        }
//
//        Log.d("TestingLocation", "isFromMock " + isMockLocation(location).toString())
//
//        doToast(NashmiApplication.instance!!.applicationContext, "Location is Mocked " + isMockLocation(location).toString())
//        return false
//    }
//
//
//    private fun setDeleteOverlay() {
//        mDeleteOverlayView = LayoutInflater.from(this).inflate(R.layout.delete_floating_button_overlay_layout, null)
//
//        val params: WindowManager.LayoutParams = when {
//            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> WindowManager.LayoutParams(
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
//                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
//                    PixelFormat.TRANSLUCENT)
//            else -> WindowManager.LayoutParams(
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.TYPE_PHONE,
//                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
//                    PixelFormat.TRANSLUCENT)
//        }
//
//        //Specify the view position
//        params.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL        //Initially view will be added to top-left corner
//
//        ivDelete = mDeleteOverlayView!!.findViewById(R.id.ivDelete) as ImageView
//
//        mDeleteWindowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
//        mDeleteWindowManager!!.addView(mDeleteOverlayView, params)
//
//
//    }
//
//    private fun setFloatingButtonOverlay() {
//        mOverlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null)
//
//        val params: WindowManager.LayoutParams = when {
//            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> WindowManager.LayoutParams(
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
//                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
//                    PixelFormat.TRANSLUCENT)
//            else -> WindowManager.LayoutParams(
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.WRAP_CONTENT,
//                    WindowManager.LayoutParams.TYPE_PHONE,
//                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
//                    PixelFormat.TRANSLUCENT)
//        }
//
//
//        //Specify the view position
//        params.gravity = Gravity.TOP or Gravity.START        //Initially view will be added to top-left corner
//        params.x = 0
//        params.y = 100
//
//
//        mWindowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
//        mWindowManager!!.addView(mOverlayView, params)
//
//        val display = mWindowManager!!.getDefaultDisplay()
//        val size = Point()
//        display.getSize(size)
//        val maxYCoords = size.y
//
//
//        counterFab = mOverlayView!!.findViewById(R.id.fabHead) as CounterFab
//
//
//        val layout = mOverlayView!!.findViewById(R.id.layout) as RelativeLayout
//        val vto = layout.viewTreeObserver
//        vto.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
//            override fun onGlobalLayout() {
//                layout.viewTreeObserver.removeOnGlobalLayoutListener(this)
//                val width = layout.measuredWidth
//
//                //To get the accurate middle of the screen we subtract the width of the floating widget.
//                mWidth = size.x - width
//            }
//        })
//
//
//        counterFab!!.setOnTouchListener(object : View.OnTouchListener {
//            private var initialX: Int = 0
//            private var initialY: Int = 0
//            private var initialTouchX: Float = 0.toFloat()
//            private var initialTouchY: Float = 0.toFloat()
//
//            @SuppressLint("RestrictedApi")
//            override fun onTouch(v: View, event: MotionEvent): Boolean {
//                when (event.action) {
//                    MotionEvent.ACTION_DOWN -> {
//
//                        //remember the initial position.
//                        initialX = params.x
//                        initialY = params.y
//
//
//                        //get the touch location
//                        initialTouchX = event.rawX
//                        initialTouchY = event.rawY
//
//
//                        return true
//                    }
//                    MotionEvent.ACTION_UP -> {
//
//
//                        val xDiff = event.rawX - initialTouchX
//                        val yDiff = event.rawY - initialTouchY
//
//                        //floating button is pressed
//                        if (Math.abs(xDiff) < 5 && Math.abs(yDiff) < 5) {
//                            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
//                                startMainActivity(false)
//                            } else {
//                                val intent = Intent(this@SocketService, LoginActivity::class.java)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
//                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                                startActivity(intent)
//                            }
//                        }
//
//                        //Logic to auto-position the widget based on where it is positioned currently w.r.t middle of the screen.
//                        val middle = mWidth?.div(2)
//                        val nearestXWall = (if (params.x >= middle!!) mWidth else 0)!!.toFloat()
//                        params.x = nearestXWall.toInt()
//
//
//                        mWindowManager!!.updateViewLayout(mOverlayView, params)
//
//
//                        return true
//                    }
//                    MotionEvent.ACTION_MOVE -> {
//
//
//                        val xDiff = Math.round(event.rawX - initialTouchX)
//                        val yDiff = Math.round(event.rawY - initialTouchY)
//
//                        //Calculate the X and Y coordinates of the view.
//                        params.x = initialX + xDiff
//                        params.y = initialY + yDiff
//
//                        //Update the layout with new X & Y coordinates
//                        mWindowManager!!.updateViewLayout(mOverlayView, params)
//
//                        Log.d(TAG, "Action Move: " + "X: " + params.x + " Y:" + params.y)
//                        Log.d(TAG, "Max Y Coord:" + "Y:" + maxYCoords)
//                        Log.d(TAG, "Max X Coord:" + "X:" + mWidth!!.div(2))
//
//
//
//                        if ((params.y >= maxYCoords - 450)
//                                //fab x coordinates around the center
//                                && ((params.x >= (mWidth!!.div(2) - 100)) && (params.x <= (mWidth!!.div(2) + 100)))
//                        ) {
//                            ivDelete?.setImageResource(R.drawable.ic_delete)
//                            if (ivDelete?.visibility == View.GONE)
//                                ivDelete!!.visibility = View.VISIBLE
//
//
//                            ivDelete?.setImageResource(R.drawable.ic_delete_red)
//
//                            Handler().postDelayed({
//                                counterFab!!.visibility = View.GONE
//                                ivDelete!!.visibility = View.GONE
//                            }, 500)
//
//                        } else {
//                            if (ivDelete!!.visibility == View.VISIBLE)
//                                ivDelete!!.visibility = View.GONE
//                        }
//
//
//                        return true
//                    }
//                }
//                return false
//            }
//        })
//
//    }
//
//    private fun startMainActivity(isSendData: Boolean) {
//        try {
//            val intent = Intent(this@SocketService, MainActivity::class.java)
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
//            if (isSendData)
//                intent.putExtra(ACCEPT_ORDER, ACCEPT_ORDER)
//            startActivity(intent)
//        } catch (e: AndroidRuntimeException) {
//            e.printStackTrace()
//        }
//    }
//
//
//    @SuppressLint("ResourceAsColor", "WrongConstant")
//    private fun setHeadUpNotification() {
//        val intent = Intent(this, MainActivity::class.java)
//        val pendingIntent: PendingIntent
//        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
//        pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT/*Flag indicating that this PendingIntent can be used only once.*/)
//
//        notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID2)
//                .setSmallIcon(R.drawable.ic_notification)
//                .setLargeIcon(BitmapFactory.decodeResource(this.resources,
//                        R.mipmap.ic_launcher))
//                .setContentTitle(getString(R.string.new_order_title_fcm))
//                .setContentText(getString(R.string.new_order_body))
//                .setAutoCancel(true)
//                .setOngoing(false)
//                .setLights(Color.RED, 1000, 1000)
//                .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
//                .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
//                .setContentIntent(pendingIntent)
//                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
//                .setPriority(NotificationCompat.PRIORITY_MAX)
//                .setColorized(true)
//                .setColor(R.color.white)
//                .setStyle(androidx.media.app.NotificationCompat.MediaStyle())
//
//        try {
//
//            val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                val attributes = AudioAttributes.Builder()
//                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
//                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
//                        .build()
//
//                val importance = NotificationManager.IMPORTANCE_MAX
//                val notificationChannel = NotificationChannel(NOTIFICATION_CHANNEL_ID, getString(R.string.app_name2), importance)
//                notificationChannel.enableLights(true)
//                notificationChannel.lightColor = Color.RED
//                notificationChannel.enableVibration(true)
//                notificationChannel.setSound(notificationSound, attributes)
//                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
//                notificationChannel.vibrationPattern = longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
//                assert(notificationManager != null)
//
//                notificationBuilder!!.setChannelId(NOTIFICATION_CHANNEL_ID)
//                notificationBuilder!!.build().flags = NotificationCompat.PRIORITY_HIGH
//                notificationManager.createNotificationChannel(notificationChannel)
//
//            }
//
//            notificationManager.notify(mNotificationId, notificationBuilder!!.build())
//
//
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//
//    fun restartForeground() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            Log.i(TAG, "restarting foreground")
//            try {
//                val notification = com.mnasat.nashmi.courier.service.utilites.Notification()
//                startForeground(NOTIFICATION_ID, notification.setNotification(this, "Shagardia", "Listening to orders...", R.drawable.ic_notification))
//                Log.i(TAG, "restarting foreground successful")
//                startTimer()
//            } catch (e: Exception) {
//                Log.e(TAG, "Error in notification " + e.message)
//            }
//        }
//    }
//
//
//    /**
//     * this is called when the process is killed by Android
//     *
//     * @param rootIntent
//     */
//    override fun onTaskRemoved(rootIntent: Intent?) {
//        super.onTaskRemoved(rootIntent)
//        Log.i(TAG, "onTaskRemoved called")
//        // restart the never ending service
//        val broadcastIntent = Intent(Globals.RESTART_INTENT)
//        sendBroadcast(broadcastIntent)
//        // do not call stoptimertask because on some phones it is called asynchronously
//// after you swipe out the app and therefore sometimes
//// it will stop the timer after it was restarted
//// stoptimertask();
//    }
//
//
//    /**
//     * static to avoid multiple timers to be created when the service is called several times
//     */
//    var timer: Timer? = null
//    var timerTask: TimerTask? = null
//    val oldTime: Long = 0
//
//
//    /**
//     * it sets the timer to print the counter every x seconds
//     */
//    fun initializeTimerTask() {
//        Log.i(TAG, "initialising TimerTask")
//        timerTask = object : TimerTask() {
//            override fun run() {
////                Log.i("in timer", "in timer ++++  " + counter++)
//            }
//        }
//    }
//
//    /**
//     * not needed
//     */
//    fun stoptimertask() { //stop the timer, if it's not already null
//        if (timer != null) {
//            timer!!.cancel()
//            timer = null
//        }
//    }
//
//    fun getmCurrentService(): SocketService? {
//        return mCurrentService
//    }
//
//    fun setmCurrentService(mCurrentService: SocketService?) {
//        this.mCurrentService = mCurrentService
//    }
//
//    fun startTimer() {
//        Log.i(TAG, "Starting timer")
//        //set a new Timer - if one is already running, cancel it to avoid two running at the same time
//        stoptimertask()
//        timer = Timer()
//        //initialize the TimerTask's job
//        initializeTimerTask()
//        Log.i(TAG, "Scheduling...")
//        //schedule the timer, to wake up every 1 second
//        timer!!.schedule(timerTask, 1000, 1000) //
//    }
//
//
//
//}
