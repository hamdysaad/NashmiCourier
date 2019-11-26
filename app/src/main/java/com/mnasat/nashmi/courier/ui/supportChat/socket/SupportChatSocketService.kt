package com.mnasat.nashmi.courier.ui.supportChat.socket

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.net.ConnectivityManager
import android.os.Binder
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.recievers.SocketConnectivityReceiver
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SUPPORT_SOCKET_URL
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.utilis.CONNECTION_INFO
import com.mnasat.nashmi.courier.utilis.SoundUtils
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.smartarmenia.dotnetcoresignalrclientjava.*

//const val SUPPORT_CHAT_NOTIFICATION_ID = "support_chat_notification_id"
class SupportChatSocketService : LifecycleService(), HubConnectionListener {


    private lateinit var connectivityReceiver: SocketConnectivityReceiver
    private val myBinder = LocalBinder()
    private var isConnected: Boolean = false
    private var event: String = ""
    private lateinit var parameters: Any


    companion object {
        private lateinit var connection: HubConnection
        var instance: SupportChatSocketService? = null
        var connectionId: String = ""
        val mConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                instance = (service as LocalBinder).service
            }

            override fun onServiceDisconnected(name: ComponentName) {
                instance = null
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        connectivityReceiver = SocketConnectivityReceiver()

    }


    @SuppressLint("MissingSuperCall")
    override fun onBind(intent: Intent): IBinder {
        return myBinder
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            connection.disconnect()
        } catch (e: Exception) {
        }


        Log.e(SOCKET_TAG, "service destroyed")

        unregisterReceiver(connectivityReceiver)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        doConnectSocket()

        //listen on internet connectivity
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->
            if (!isConnect!!) {
                doConnectSocket()
            }
        })

        return START_NOT_STICKY
    }

    fun sendMessage(event: String, parameters: Any) {
        this.event = event
        this.parameters = parameters

        try {
            connection.invoke(event, parameters)
            SoundUtils.playSendChatMessageSound()
            Log.e(SOCKET_TAG, "invoke Successfully")
        } catch (e: RuntimeException) {
            onInvokeError(e)
        }
    }

    private fun onInvokeError(e: RuntimeException) {
        e.printStackTrace()
        Log.e(SOCKET_TAG, "invoke failed")
        doConnectSocket()
    }


    override fun onConnected() {
        isConnected = true
        Log.e(SOCKET_TAG, "socket connected")
    }

    override fun onMessage(message: HubMessage?) {
        message!!.arguments
    }

    override fun onDisconnected() {
        isConnected = false
        Log.e(SOCKET_TAG, "socket disConnected")

    }

    override fun onError(exception: Exception?) {
        exception!!.cause
        //  Log.e(SOCKET_TAG, exception.message)

    }


    internal inner class SocketConnection : Runnable {
        override fun run() {
            connection.connect()
        }
    }


    fun subscribe(event: String, eventListener: HubEventListener) {
        connection.subscribeToEvent(event, eventListener)
    }


    inner class LocalBinder : Binder() {
        val service: SupportChatSocketService
            get() {
                return this@SupportChatSocketService

            }
    }

    private fun doConnectSocket() {
        if (!isConnected) {
            connection = WebSocketHubConnectionP2(SUPPORT_SOCKET_URL, "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN,""))
            val connect = SocketConnection()
            Thread(connect).start()
            connection.addListener(this)
            subscribeConnectionInfo()
            isConnected = true
        }
    }

    private fun subscribeConnectionInfo() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            connectionId = infoObject!!.get("connectionId").asString
            Log.e(SOCKET_TAG, "connectionId=$connectionId")


        }
        connection.subscribeToEvent(CONNECTION_INFO, eventListener)
    }

    private fun reconnect() {
        Log.e(SOCKET_TAG, "reconnect")
        isConnected = false
        doConnectSocket()

        if (event != "")
            sendMessage(event, parameters)

    }


/*
    private fun startForegroundNotification() {
        val intent = Intent()
        val pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(intent), 0)
        try {
            val notificationBuilder = NotificationCompat.Builder(this, SUPPORT_CHAT_NOTIFICATION_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(getString(R.string.nasmi_service))
                    .setContentText(getString(R.string.nashmi_service_running))
                    .setAutoCancel(false)
                    .setLights(Color.RED, 1000, 1000)
                    .setDefaults(0)
                    .setContentIntent(pendingIntent)

            val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                val importance = NotificationManager.IMPORTANCE_LOW
                val notificationChannel = NotificationChannel(SERVICE_NOTIFICATION_ID, getString(R.string.app_name2), importance)
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.setSound(null, null)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                assert(notificationManager != null)
                notificationBuilder.setChannelId(SERVICE_NOTIFICATION_ID)
                notificationManager.createNotificationChannel(notificationChannel)
            }

            notificationManager.notify(mNotificationId, notificationBuilder.build())
            startForeground(mNotificationId, notificationBuilder.build())
        } catch (e: Exception) {

        }
    }
*/
}


//start service from any activity
fun startSupportChatSocketService(activity: Activity) {
    val socketServiceIntent = Intent(activity, SupportChatSocketService::class.java)
    ContextCompat.startForegroundService(activity, socketServiceIntent)
    activity.startService(socketServiceIntent)
    activity.bindService(socketServiceIntent, SupportChatSocketService.mConnection, Context.BIND_AUTO_CREATE)
}