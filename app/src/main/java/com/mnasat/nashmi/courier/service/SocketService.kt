package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Point
import android.location.Location
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.util.AndroidRuntimeException
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.lifecycle.*
import androidx.lifecycle.Observer
import com.andremion.counterfab.CounterFab
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.fcm.MyFirebaseMessagingService.Companion.NOTIFICATION_CHANNEL_ID
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.service.locationUpdates.LocationUpdatesBroadcastReceiver
import com.mnasat.nashmi.courier.service.utilites.Globals
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.socket.SocketTypes
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.isAppInForeground
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import com.smartarmenia.dotnetcoresignalrclientjava.*
import org.java_websocket.exceptions.WebsocketNotConnectedException
import tyrantgit.explosionfield.ExplosionField
import java.util.*


const val SERVICE_NOTIFICATION_ID = "8953"
val NOTIFICATION_ID = 1337


class SocketService : LifecycleService(), HubConnectionListener, LifecycleObserver {


    lateinit var locationRequest: LocationRequest

    lateinit var fusedLocationClient: FusedLocationProviderClient
//    var fusedLocationClient = LocationServices.getFusedLocationProviderClient(NashmiApplication.instance!!.applicationContext)
//    var locationCallback = object : LocationCallback() {
//        @SuppressLint("LongLogTag")
//        override fun onLocationResult(p0: LocationResult) {
//            super.onLocationResult(p0)
//            Log.d("TestingLocation", "onLocationResult = " + p0.lastLocation)
//            Log.d("TestingLocation", "FINAL LOOCATION RESULT "+p0.toString())
//            Log.d("TestingLocation", "FINAL LOOCATION IN CHANGED "+p0.lastLocation)
//            location = p0.lastLocation
//
//
//            if(locationRequest != null){
//                Log.d("TestingLocation", "getting prio form onLocationResult "+locationRequest.priority.toString())
//
//            }else {
//                Log.d("TestingLocation", "cant get prio cos request is null")
//            }
//
//
//            if (lastKnownLocation == null) {
//                Log.d("TestingLocation", "LastKnwonLocation is null")
//
//                lastKnownLocation = p0.lastLocation
//            }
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
//                            if (fn_update(location!!)) {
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
//            if (location != null)
//                onLocationUpdated(location!!)
//        }
//
//
//        override fun onLocationAvailability(p0: LocationAvailability?) {
//            super.onLocationAvailability(p0)
//            if(!p0?.isLocationAvailable!!){
//                Log.d("TestingLocation", "onLocationAvailability = " + p0.toString())
////                fn_getlocation()
//            }
//            else
//                Log.d("TestingLocation", "onLocationAvailability = " + p0.toString())
//
//
//        }
//    }


    var mCurrentService: SocketService? = null


    var notificationSound: Uri? = null
    private var isServiceFinished: Boolean = false
    private val TAG = SocketService::class.java.simpleName
    private val myBinder = LocalBinder()
    var connection: HubConnection? = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
    var trackingConnection: HubConnection? = WebSocketHubConnectionP2(TRACKING_URL, TOKEN)

    private var event: String? = null
    private var parameters: Any? = null
    var isFirstLaunch: Int = 0
    var firstLocationUpdate = false
    var location: Location? = null
    var lastKnownLocation: Location? = null
    private val mHandler = Handler()
    private var mTimer: Timer? = null
    private lateinit var connectivityReceiver: ConnectivityReceiver
    private lateinit var batteryReceiver: BatteryReceiver
    val locationUpdatesBroadcastReceiver = LocationUpdatesBroadcastReceiver()
    val LOOPER = Looper.getMainLooper()
    val TIMER_DELAY = 60000L
    val RECONNECT_DELAY = 3000L
    val SEND_MESSAGE_DELAY = 500L
    val LOCATION_CHANGE_DELAY = 1000L
    val RESET_COUNTER = 0
    val mNotificationId = 560
    var notificationBuilder: NotificationCompat.Builder? = null
    var ivDelete: ImageView? = null
    private var mWindowManager: WindowManager? = null
    private var mDeleteWindowManager: WindowManager? = null
    var firstUpdate = false
    private var mOverlayView: View? = null
    private var mDeleteOverlayView: View? = null
    internal var counterFab: CounterFab? = null
    var mWidth: Int? = null
    var fbCount = 0
    var isOrderRecievedLiveData = MutableLiveData<Boolean>()
    private var mExplosionField: ExplosionField? = null
    var counter = 0

    companion object {
        var connectionId: String = ""
        var isSocketConnected = false
        val SERVER_URL = ApiUrls.BASE_URL + "socket"
        val TRACKING_URL = ApiUrls.BASE_URL + "trackcourier"
        var TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        var instance: SocketService? = null

        val mConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                instance = (service as LocalBinder).getService()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                instance?.cancelTimer()
                instance = null
            }
        }
    }

    fun subscribe(event: String, eventListener: HubEventListener) {
        connection?.subscribeToEvent(event, eventListener)
    }

    fun sendMessage(event: String?, parameters: Any?, socketType: Int = SocketTypes.NORMAL) {
        this.event = event
        this.parameters = parameters
        try {
            when (socketType) {
                SocketTypes.NORMAL -> connection?.invoke(this.event, this.parameters)
                SocketTypes.TRACKING -> trackingConnection?.invoke(this.event, this.parameters)
            }

            Log.d(TAG, "" + event)
        } catch (e: RuntimeException) {
            e.printStackTrace()
            if (NetworkingUtils.isNetworkConnected && e.message!!.trim() == "Notconnected")
                doConnectSocket()
        } catch (e: OutOfMemoryError) {
            e.printStackTrace()
        } catch (e: WebsocketNotConnectedException) {

        }
    }

    @SuppressLint("MissingPermission", "LongLogTag")
    override fun onConnected() {
        Log.d("TestingLocation", "onConnected")


        isSocketConnected = true
        isFirstLaunch++

        fusedLocationClient.requestLocationUpdates(locationRequest, getPendingIntent())

        if (lastKnownLocation == null) {
            Log.d("TestingLocation", "LastKnwonLocation is null")

            getLastLocation()
        }
        Log.d("TestingLocation", "location = " + location.toString())

//        Handler(LOOPER).post {
//            BatteryReceiver.percentage.observe(this, Observer {
//                Log.d("TestingLocation", "Calling check battery " + it.toString())
//                when (it) {
//                    in 90..100 -> {
//                        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
//                        Log.d("TestingLocation", "changing priority to High " + locationRequest.priority.toString())
//                    }
//                    in 70..89 -> {
//                        locationRequest.priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
//                        Log.d("TestingLocation", "changing priority to balanced " + locationRequest.priority.toString())
//
//                    }
//                    in 69 downTo 0 -> {
//                        locationRequest.priority = LocationRequest.PRIORITY_LOW_POWER
//                        Log.d("TestingLocation", "changing priority to low " + locationRequest.priority.toString())
//
//                    }
//                }
//            })
//        }


        Handler(LOOPER).post {
            LocationUpdatesBroadcastReceiver.locationLiveData.observe(this, androidx.lifecycle.Observer {
                location = it
                Log.d("TestingLocation", "Finishing Location " + location)

                if(!firstUpdate && location != null){
                    var updated = fn_update()
                    if(updated){
                        firstUpdate = true
                    }
                }


//                if (isFirstLaunch == 1 && location != null && firstLocationUpdate == false) {
//                    Log.d("TestingLocation", "updating for firstTime counter" + isFirstLaunch.toString() + " update is " + fn_update().toString())
//                    doToast(baseContext, "Updating location for first time")
//                    if(fn_update()){
//                        firstLocationUpdate = true
//                    }
//                    if (location != null)
//                        onLocationUpdated(location!!)
//
//                }

                var maxDistance = if (FastSave.getInstance().getString(ORDER_ID, "").isEmpty()) 200f else 50f

                if (location != null && lastKnownLocation != null) {
                    val distance = location?.distanceTo(lastKnownLocation)
                    doToast(baseContext, "distance = "+distance.toString())
                    Log.d("TestingLocation - onLocationResult - distance", distance.toString())
                    Log.d("TestingLocation - onLocationResult - lastKnownLocation before lat ", lastKnownLocation?.latitude.toString() + " long " + lastKnownLocation?.longitude.toString())


                    if (isSocketConnected && distance!! >= maxDistance) {
                        Handler(LOOPER).postDelayed({
                            Log.d("TestingLocation", "Trying to Update driver location from location changed")
                            try {
                                if (fn_update(location!!)) {
                                    lastKnownLocation = location
                                    Log.d("TestingLocation - onLocationChanged - lastKnownLocation after lat ", lastKnownLocation?.latitude.toString() + " long " + lastKnownLocation?.longitude.toString())
                                }

                            } catch (e: WebsocketNotConnectedException) {
                                e.printStackTrace()
                            }
                        }, LOCATION_CHANGE_DELAY)


                    }


                }


                if (location != null)
                    onLocationUpdated(location!!)
            })
        }

//        Log.d("FinalTest", "location = "+location.toString()+" isFirstLaunch = "+isFirstLaunch.toString())

//        fn_getlocation()


        subscribeToReceivedOrder()
        subscribeToConnectionInfo()

        try {
            Handler(LOOPER).postDelayed({
                if (event != null && parameters != null)
                    sendMessage(event, parameters)
            }, SEND_MESSAGE_DELAY)

        } catch (e: WebsocketNotConnectedException) {

        }

        if (mTimer == null)
            mTimer = Timer()




        subscribeSocketError()
    }

    private fun init() {
        Log.d("TestingLocation", "calling create location request")
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(NashmiApplication.instance!!.applicationContext)
        locationRequest = LocationRequest()
        if (!isLocationServiceEnabled(NashmiApplication.instance!!.applicationContext)) {
            Toast.makeText(NashmiApplication.instance!!.applicationContext, "please open GPS", Toast.LENGTH_SHORT).show()
            return
        }

        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000
        locationRequest.priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY

        val batteryLevel = BatteryReceiver.percentage.value
        when (batteryLevel) {
            in 90..100 -> {
                locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                Log.d("TestingLocation", "changing priority to High " + locationRequest.priority.toString())

            }
            in 70..89 -> {
                locationRequest.priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
                Log.d("TestingLocation", "changing priority to balanced " + locationRequest.priority.toString())

            }
            else-> {
                locationRequest.priority = LocationRequest.PRIORITY_LOW_POWER
                Log.d("TestingLocation", "changing priority to low " + locationRequest.priority.toString())

            }
        }



//        BatteryReceiver.percentage.observe(this, Observer {
//
//        })




        val builder = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(NashmiApplication.instance!!.baseContext)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            if (ActivityCompat.checkSelfPermission(NashmiApplication.instance!!.baseContext,
                            android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(NashmiApplication.instance!!.baseContext as Activity,
                        arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                        1)
            }
            Log.d("TestingLocation", "MOST IMPORTANT REQUESTING LOCATION UPDATES")

//            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)


        }
    }

    fun getLastLocation() {
//        lastKnownLocation = fusedLocationClient.lastLocation.result
//        Log.d("TestingLocation", "gettingLastKnownLocation ")

        fusedLocationClient.lastLocation.addOnSuccessListener {
            if (it == null) {
//                Log.d("TestingLocation", "lastknownlocation it = null")
                return@addOnSuccessListener
            }
            lastKnownLocation = it
//            Log.d("TestingLocation", "gettingLastKnownLocation - Success ")


        }
    }


    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
        cancelTimer()
        fusedLocationClient.removeLocationUpdates(getPendingIntent())
        isSocketConnected = false
        isFirstLaunch = RESET_COUNTER
        Log.d("Socket Service", "disconnected")

        if (!isServiceFinished && !isSocketConnected) {
            try {
                Handler(LOOPER).postDelayed({
                    if (NetworkingUtils.isNetworkConnected) {
                        doConnectSocket()
                    }

                }, RECONNECT_DELAY)
            } catch (e: InterruptedException) {
            }
        }
    }

    override fun onError(exception: Exception?) {
        Log.e(TAG, "onError :Socket Exception Error")
        exception!!.printStackTrace()
        isSocketConnected = false

        if ((!isServiceFinished && !isSocketConnected) || exception is java.lang.RuntimeException) {
            try {
                Handler(LOOPER).postDelayed({
                    if (NetworkingUtils.isNetworkConnected) {
                        doConnectSocket()
                    }
                }, RECONNECT_DELAY)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    inner class LocalBinder : Binder() {
        fun getService(): SocketService {
            return this@SocketService
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onBind(intent: Intent): IBinder {
        return myBinder
    }

    var sendDriverLocationModel = SendDriverLocationModel()


    @SuppressLint("LongLogTag")
    override fun onCreate() {
        super.onCreate()





        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            restartForeground()
        }
        mCurrentService = this


        if (MainActivity.instance != null)
            mExplosionField = ExplosionField.attach2Window(MainActivity.instance)


        connectivityReceiver = ConnectivityReceiver()
        batteryReceiver = BatteryReceiver()
        observeLocationRequestPriority()
        connection!!.connect()
        trackingConnection!!.connect()
        connection?.addListener(this)

        //for first connection
        isFirstLaunch = RESET_COUNTER
        //for network connection
        var socketConnectionCounter = RESET_COUNTER
        //listen on internet connectivity
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, androidx.lifecycle.Observer {
            if (!it!!) {
                Handler(LOOPER).postDelayed({
                    if (!isSocketConnected && isFirstLaunch == RESET_COUNTER && socketConnectionCounter == RESET_COUNTER) {
                        doConnectSocket()
                        socketConnectionCounter++
                    }
                }, SEND_MESSAGE_DELAY)
            } else {
                isFirstLaunch = RESET_COUNTER
                socketConnectionCounter = RESET_COUNTER
            }
        })

        val level = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, level)

        BatteryReceiver.percentage.observe(this, Observer {
            when (it) {
                in 90..100 -> {
                    locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                    Log.d("TestingLocation", "changing priority to High "+locationRequest.priority.toString())
                }
                in 70..89 -> {
                    locationRequest.priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
                    Log.d("TestingLocation", "changing priority to balanced "+locationRequest.priority.toString())

                }
                in 69 downTo 0 -> {
                    locationRequest.priority = LocationRequest.PRIORITY_LOW_POWER
                    Log.d("TestingLocation", "changing priority to low "+locationRequest.priority.toString())

                }
            }
        })


//        val level = IntentFilter(BatteryManager.EXTRA_LEVEL)


//        Handler(LOOPER).post{


//        }


        setTheme(R.style.AppTheme)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.canDrawOverlays(this.applicationContext)) {
                setDeleteOverlay()
                setFloatingButtonOverlay()
            }
        } else {
            setDeleteOverlay()
            setFloatingButtonOverlay()
        }


        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        onAppForegrounded()
        onAppBackgrounded()

        init()


//        fn_getlocation()
    }

    private fun getPendingIntent(): PendingIntent? {
        val intent = Intent(this, LocationUpdatesBroadcastReceiver::class.java)
        intent.setAction(locationUpdatesBroadcastReceiver.ACTION_PROCESS_UPDATES)
        return PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
    }


    @SuppressLint("RestrictedApi")
    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onAppBackgrounded() {
        //App in background
        if (fbCount > 0) {
            counterFab?.visibility = View.VISIBLE

            isOrderRecievedLiveData.observe(this, Observer {
                if (it && !isAppInForeground) {
                    Log.d(TAG, "App in background")
                    startMainActivity(false)
                }
                isOrderRecievedLiveData.postValue(false)
            })

        }
        fbCount++
    }

    @SuppressLint("RestrictedApi")
    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onAppForegrounded() {
        // App in foreground
        counterFab?.visibility = View.GONE
        ivDelete?.visibility = View.GONE
        isOrderRecievedLiveData.postValue(false)
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            restartForeground()
        }
        mCurrentService = this
        return START_NOT_STICKY
    }


    private fun subscribeSocketError() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorType = infoObject!!.get("errorType").asInt
            val message = infoObject.get("message").asString
            Log.e(TAG, "errorType=$errorType")
            Log.e(TAG, "message=$message")
            if (errorType == UNAUTHORIZED /*|| errorType == DISALLOWED_OPERATION*/) {
                try {
                    syncRefreshToken()

                    try {
                        Handler(LOOPER).postDelayed({
                            if (isSocketConnected && event != null && parameters != null) {
                                sendMessage(event!!, parameters!!)
                            }
                        }, SEND_MESSAGE_DELAY)

                    } catch (e: WebsocketNotConnectedException) {

                    }
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }
        subscribe(SOCKET_ERROR, eventListener)
    }


    private fun doConnectSocket() {
        if (!isSocketConnected) {
            TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
            connection = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
            trackingConnection = WebSocketHubConnectionP2(TRACKING_URL, TOKEN)
            //          trackingConnection = WebSocketHubConnectionP2("http://10.1.10.110/trackcourier", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIrMjAxMjkwMDAwOTk5LTUiLCJqdGkiOiI3NTVkOTYzNy02MzJhLTRjYTQtYmQ5Mi03OGJlYmQ1ODAyMjMiLCJVc2VyTmFtZSI6IisyMDEyOTAwMDA5OTktNSIsIlVzZXJJZCI6IjNiZDhhNzg1LWI4MTItNDg5Zi1iMTZmLTE2N2RjNzk2NWUyYSIsIlVzZXJUeXBlIjoiNSIsIlVzZXJMYW5ndWFnZSI6ImFyLVNBIiwiUGhvbmVOdW1iZXIiOiIrMjAxMjkwMDAwOTk5IiwiQ29tcGxldGVkUHJvZmlsZSI6IkZhbHNlIiwiRmNtVG9rZW4iOiIiLCJIYXNQYXNzd29yZCI6IkZhbHNlIiwibmJmIjoxNTgyNTM5MjE3LCJleHAiOjE1ODI1NDI4MTcsImlzcyI6Imh0dHA6Ly9zdGFnZS5uYXNobWkuY28vIiwiYXVkIjoiaHR0cDovL3N0YWdlLm5hc2htaS5jby8ifQ.O84afk7dYy3jsoK9ZJRqVJUamHl5GcibCR-l-uzNmyg")
            connection!!.connect()
            trackingConnection!!.connect()
            connection?.addListener(this)
        }
    }

    @SuppressLint("InvalidWakeLockTag")
    private fun subscribeToReceivedOrder() {
        val receiveMessageListner = HubEventListener {
            val jsonData = it!!.arguments[0]
            val jsonObject: JsonObject? = jsonData.asJsonObject
            Log.d(TAG, "Order received")
            onOrderReceived(jsonObject.toString())

            playNewOrderSound()
            VibrationUtils.playVibration(baseContext, 2000)
//            playLight()
//            stopLight()


            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!isAppInForeground) {
                Log.d(TAG, "Order received in background")
                isOrderRecievedLiveData.postValue(true)

                if (!pm.isScreenOn) {
                    val wl = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "My Tag")
                    wl.acquire()
                    setHeadUpNotification()
                    wl.release()
                }
            }

        }
        subscribe(RECEIVED_ORDER, receiveMessageListner)
    }


    private fun playNewOrderSound() {
        notificationSound = Uri.parse("android.resource://" +
                applicationContext.packageName +
                "/" + R.raw.newest_order_sound)

        val ringTone = RingtoneManager.getRingtone(this, notificationSound)
        ringTone.play()
    }


    private fun onOrderReceived(orderDetails: String) {
        val mainActivityIntent = Intent(ORDER_DETAILS)
        mainActivityIntent.putExtra(NOTIFICATION_DATA, orderDetails)
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    //to update map
    private fun onLocationUpdated(location: Location) {
        val mainActivityIntent = Intent(UPDATE_LOCATION)
        mainActivityIntent.putExtra(UPDATED_LOCATION_LAT, location.latitude.toString())
        mainActivityIntent.putExtra(UPDATED_LOCATION_LNG, location.longitude.toString())
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }


    private fun subscribeToConnectionInfo() {
        val connectionListner = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            connectionId = infoObject!!.get("connectionId").asString
            Log.e(TAG, "connectionId=$connectionId")
        }
        subscribe(CONNECTION_INFO, connectionListner)
    }


    fun disConnectSocket() {
        if (connection != null) {
            connection!!.disconnect()
            Log.d("TestingLocation", "disconnect Socket")
        }
    }

    override fun onDestroy() {
        super.onDestroy()


        if (ServiceUtils.getStopService(applicationContext)) {

            stoptimertask()

            isServiceFinished = true
            isFirstLaunch = RESET_COUNTER
            try {
                connection!!.disconnect()
                trackingConnection!!.disconnect()
                connection!!.removeListener(this)
                isSocketConnected = false
                Log.d("TestingLocation", "Connection is closed")
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("TestingLocation", "connection is null")
            }
            cancelTimer()
//            locationManager?.removeUpdates(this)
            fusedLocationClient.removeLocationUpdates(getPendingIntent())
            unregisterReceiver(connectivityReceiver)
            unregisterReceiver(batteryReceiver)

            //to make sure that stopSelf and StopForeground gets called after notification is shown
            stopForeground(true)
//        stopSelf()
            Log.d("TestingLocation", "OnDestroy : Service is destroyed")


            if (mOverlayView != null)
                mWindowManager?.removeView(mOverlayView)

            if (mDeleteOverlayView != null) {
                mDeleteWindowManager?.removeView(mDeleteOverlayView)
            }
            ServiceUtils.setStopService(false, applicationContext)
        } else {
            Log.i("TestingLocation", "onDestroy called")
            // restart the never ending service
            val broadcastIntent = Intent(Globals.RESTART_INTENT)
            sendBroadcast(broadcastIntent)
            stoptimertask()
        }


    }

    private fun cancelTimer() {
        mTimer?.cancel()
        mTimer?.purge()
        mTimer = null
    }


    fun updateDriverLocation(latitude: Double, longitude: Double) {
        Log.d("TestingLocation ", "Finally updating location")

        doToast(baseContext, "Location is Updated")
        val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
        location.latitude = latitude
        location.longitude = longitude
        sendDriverLocationModel.location = location
        sendDriverLocationModel.orderId = FastSave.getInstance().getString(ORDER_ID, "")

        try {
            if (sendDriverLocationModel.orderId.isEmpty()) {
                sendMessage(UPDATE_DRIVER_LOCATION, sendDriverLocationModel.location, SocketTypes.TRACKING)
            } else {
                sendMessage(UPDATE_DRIVER_LOCATION, sendDriverLocationModel, SocketTypes.NORMAL)
            }

        } catch (e: WebsocketNotConnectedException) {

        }
    }


    @SuppressLint("MissingPermission")
    private fun fn_getlocation() {
        Log.d("TestingLocation", "gettingLocationForFirstTime")

        try {

//            createLocationRequest()

        } catch (e: RuntimeException) {
            e.printStackTrace()
        }

    }


    fun fn_update(location: Location = this.location!!): Boolean {


        if (isSocketConnected && !isMockLocation(location)) {
            Log.d("TestingLocation", "isFromMock " + isMockLocation(location).toString())
            updateDriverLocation(location.latitude, location.longitude)

            return true
        }

        Log.d("TestingLocation", "isFromMock " + isMockLocation(location).toString())

//        doToast(NashmiApplication.instance!!.applicationContext, "Location is Mocked " + isMockLocation(location).toString())
        return false
    }


    private fun setDeleteOverlay() {
        mDeleteOverlayView = LayoutInflater.from(this).inflate(R.layout.delete_floating_button_overlay_layout, null)

        val params: WindowManager.LayoutParams = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT)
            else -> WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT)
        }

        //Specify the view position
        params.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL        //Initially view will be added to top-left corner

        ivDelete = mDeleteOverlayView!!.findViewById(R.id.ivDelete) as ImageView

        mDeleteWindowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        mDeleteWindowManager!!.addView(mDeleteOverlayView, params)


    }

    private fun setFloatingButtonOverlay() {
        mOverlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null)

        val params: WindowManager.LayoutParams = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT)
            else -> WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT)
        }


        //Specify the view position
        params.gravity = Gravity.TOP or Gravity.START        //Initially view will be added to top-left corner
        params.x = 0
        params.y = 100


        mWindowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        mWindowManager!!.addView(mOverlayView, params)

        val display = mWindowManager!!.getDefaultDisplay()
        val size = Point()
        display.getSize(size)
        val maxYCoords = size.y


        counterFab = mOverlayView!!.findViewById(R.id.fabHead) as CounterFab


        val layout = mOverlayView!!.findViewById(R.id.layout) as RelativeLayout
        val vto = layout.viewTreeObserver
        vto.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                layout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                val width = layout.measuredWidth

                //To get the accurate middle of the screen we subtract the width of the floating widget.
                mWidth = size.x - width
            }
        })


        counterFab!!.setOnTouchListener(object : View.OnTouchListener {
            private var initialX: Int = 0
            private var initialY: Int = 0
            private var initialTouchX: Float = 0.toFloat()
            private var initialTouchY: Float = 0.toFloat()

            @SuppressLint("RestrictedApi")
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {

                        //remember the initial position.
                        initialX = params.x
                        initialY = params.y


                        //get the touch location
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY


                        return true
                    }
                    MotionEvent.ACTION_UP -> {


                        val xDiff = event.rawX - initialTouchX
                        val yDiff = event.rawY - initialTouchY

                        //floating button is pressed
                        if (Math.abs(xDiff) < 5 && Math.abs(yDiff) < 5) {
                            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                                startMainActivity(false)
                            } else {
                                val intent = Intent(this@SocketService, LoginActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                startActivity(intent)
                            }
                        }

                        //Logic to auto-position the widget based on where it is positioned currently w.r.t middle of the screen.
                        val middle = mWidth?.div(2)
                        val nearestXWall = (if (params.x >= middle!!) mWidth else 0)!!.toFloat()
                        params.x = nearestXWall.toInt()


                        mWindowManager!!.updateViewLayout(mOverlayView, params)


                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {


                        val xDiff = Math.round(event.rawX - initialTouchX)
                        val yDiff = Math.round(event.rawY - initialTouchY)

                        //Calculate the X and Y coordinates of the view.
                        params.x = initialX + xDiff
                        params.y = initialY + yDiff

                        //Update the layout with new X & Y coordinates
                        mWindowManager!!.updateViewLayout(mOverlayView, params)

                        Log.d(TAG, "Action Move: " + "X: " + params.x + " Y:" + params.y)
                        Log.d(TAG, "Max Y Coord:" + "Y:" + maxYCoords)
                        Log.d(TAG, "Max X Coord:" + "X:" + mWidth!!.div(2))



                        if ((params.y >= maxYCoords - 450)
                                //fab x coordinates around the center
                                && ((params.x >= (mWidth!!.div(2) - 100)) && (params.x <= (mWidth!!.div(2) + 100)))
                        ) {
                            ivDelete?.setImageResource(R.drawable.ic_delete)
                            if (ivDelete?.visibility == View.GONE)
                                ivDelete!!.visibility = View.VISIBLE


                            ivDelete?.setImageResource(R.drawable.ic_delete_red)

                            Handler().postDelayed({
                                counterFab!!.visibility = View.GONE
                                ivDelete!!.visibility = View.GONE
                            }, 500)

                        } else {
                            if (ivDelete!!.visibility == View.VISIBLE)
                                ivDelete!!.visibility = View.GONE
                        }


                        return true
                    }
                }
                return false
            }
        })

    }

    private fun startMainActivity(isSendData: Boolean) {
        try {
            val intent = Intent(this@SocketService, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            if (isSendData)
                intent.putExtra(ACCEPT_ORDER, ACCEPT_ORDER)
            startActivity(intent)
        } catch (e: AndroidRuntimeException) {
            e.printStackTrace()
        }
    }


    @SuppressLint("ResourceAsColor", "WrongConstant")
    private fun setHeadUpNotification() {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent: PendingIntent
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT/*Flag indicating that this PendingIntent can be used only once.*/)

        notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID2)
                .setSmallIcon(R.drawable.ic_notification)
                .setLargeIcon(BitmapFactory.decodeResource(this.resources,
                        R.mipmap.ic_launcher))
                .setContentTitle(getString(R.string.new_order_title_fcm))
                .setContentText(getString(R.string.new_order_body))
                .setAutoCancel(true)
                .setOngoing(false)
                .setLights(Color.RED, 1000, 1000)
                .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
                .setContentIntent(pendingIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setColorized(true)
                .setColor(R.color.white)
                .setStyle(androidx.media.app.NotificationCompat.MediaStyle())

        try {

            val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()

                val importance = NotificationManager.IMPORTANCE_MAX
                val notificationChannel = NotificationChannel(NOTIFICATION_CHANNEL_ID, getString(R.string.app_name2), importance)
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.setSound(notificationSound, attributes)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                notificationChannel.vibrationPattern = longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
                assert(notificationManager != null)

                notificationBuilder!!.setChannelId(NOTIFICATION_CHANNEL_ID)
                notificationBuilder!!.build().flags = NotificationCompat.PRIORITY_HIGH
                notificationManager.createNotificationChannel(notificationChannel)

            }

            notificationManager.notify(mNotificationId, notificationBuilder!!.build())


        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun restartForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Log.i(TAG, "restarting foreground")
            try {
                val notification = com.mnasat.nashmi.courier.service.utilites.Notification()
                startForeground(NOTIFICATION_ID, notification.setNotification(this, "Shagardia", "Listening to orders...", R.drawable.ic_notification))
                Log.i(TAG, "restarting foreground successful")
                startTimer()
            } catch (e: Exception) {
                Log.e(TAG, "Error in notification " + e.message)
            }
        }
    }


    /**
     * this is called when the process is killed by Android
     *
     * @param rootIntent
     */
    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Log.i(TAG, "onTaskRemoved called")
        // restart the never ending service
        val broadcastIntent = Intent(Globals.RESTART_INTENT)
        sendBroadcast(broadcastIntent)
        // do not call stoptimertask because on some phones it is called asynchronously
// after you swipe out the app and therefore sometimes
// it will stop the timer after it was restarted
// stoptimertask();
    }


    /**
     * static to avoid multiple timers to be created when the service is called several times
     */
    var timer: Timer? = null
    var timerTask: TimerTask? = null
    val oldTime: Long = 0


    /**
     * it sets the timer to print the counter every x seconds
     */
    fun initializeTimerTask() {
        Log.i(TAG, "initialising TimerTask")
        timerTask = object : TimerTask() {
            override fun run() {
//                Log.i("in timer", "in timer ++++  " + counter++)
            }
        }
    }

    /**
     * not needed
     */
    fun stoptimertask() { //stop the timer, if it's not already null
        if (timer != null) {
            timer!!.cancel()
            timer = null
        }
    }

    fun getmCurrentService(): SocketService? {
        return mCurrentService
    }

    fun setmCurrentService(mCurrentService: SocketService?) {
        this.mCurrentService = mCurrentService
    }

    fun startTimer() {
        Log.i(TAG, "Starting timer")
        //set a new Timer - if one is already running, cancel it to avoid two running at the same time
        stoptimertask()
        timer = Timer()
        //initialize the TimerTask's job
        initializeTimerTask()
        Log.i(TAG, "Scheduling...")
        //schedule the timer, to wake up every 1 second
        timer!!.schedule(timerTask, 1000, 1000) //
    }


    @SuppressLint("LongLogTag")
    fun observeLocationRequestPriority(){
        BatteryReceiver.percentage.observe(this, Observer {
            when (it) {
                in 90..100 -> {
                    locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                    Log.d("TestingLocation", "changing priority to High " + locationRequest.priority.toString())

                }
                in 70..89-> {
                    locationRequest.setPriority( LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY)
                    Log.d("TestingLocation", "changing priority to balanced " + locationRequest.priority.toString())

                }
                else -> {
                    locationRequest.setPriority(LocationRequest.PRIORITY_LOW_POWER)
                    Log.d("TestingLocation", "changing priority to low " + locationRequest.priority.toString())

                }
            }
        })
    }

}