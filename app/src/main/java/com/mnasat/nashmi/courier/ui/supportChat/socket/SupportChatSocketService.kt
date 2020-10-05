//package com.mnasat.nashmi.courier.ui.supportChat.socket
//
//import android.annotation.SuppressLint
//import android.content.Intent
//import android.os.IBinder
//import android.util.Log
//import androidx.lifecycle.LifecycleService
//import androidx.lifecycle.MutableLiveData
//import base.shgardi.basestructure.App_base.auth.Auth
//import com.appizona.yehiahd.fastsave.FastSave
//import com.google.gson.JsonObject
//import com.microsoft.signalr.Action1
//import com.microsoft.signalr.HubConnectionBuilder
//
//import com.mnasat.nashmi.courier.recievers.SocketConnectivityReceiver
//import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
//import com.mnasat.nashmi.courier.service.FailedMessage
//import com.mnasat.nashmi.courier.ui.supportChat.socket.extenstions.initialListener
//import com.mnasat.nashmi.courier.socket.SOCKET_TAG
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
//import com.mnasat.nashmi.courier.utilis.SoundUtils
//import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
//import io.reactivex.Single
//import io.reactivex.subjects.PublishSubject
//import org.koin.core.KoinComponent
//import org.koin.core.inject
//
//@SuppressLint("Registered")
//class SupportChatSocketService : LifecycleService() , KoinComponent {
//
//    val auth by inject<Auth>()
//
//
//    private lateinit var connection: com.microsoft.signalr.HubConnection
//    val supportReceiveMessage by lazy { PublishSubject.create<JsonObject>() }
//    val closedMessage by lazy { PublishSubject.create<JsonObject>() }
//
//    companion object {
//        var instance: SupportChatSocketService? = null
//        val connected = MutableLiveData<Boolean>()
//        var connectionId: String = ""
//    }
//
//
//    @SuppressLint("MissingSuperCall")
//    override fun onBind(intent: Intent): IBinder? {
//        return null
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        try {
//            connection.stop()
//        } catch (e: Exception) {
//        }
//        Log.e(SOCKET_TAG, "service destroyed")
//
//        //
//    }
//
//    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
//        super.onStartCommand(intent, flags, startId)
//
//        instance = this
//        openSocket()
//        return START_NOT_STICKY
//    }
//
//    fun sendMessage(event: String, parameters: Any) {
//        FailedMessage.event = event
//        FailedMessage.parameters = parameters
//
//        try {
//            connection.invoke(event, parameters)
//            SoundUtils.playSendChatMessageSound()
//            Log.e(SOCKET_TAG, "invoke Successfully")
//        } catch (e: RuntimeException) {
//            onInvokeError(e)
//        }
//    }
//
//    private fun onInvokeError(e: RuntimeException) {
//        e.printStackTrace()
//        Log.e(SOCKET_TAG, "invoke failed")
//        restartService()
//    }
//
//
//
//
//    fun subscribe(event: String, eventListener: Action1<JsonObject>) {
//        connection.on(event, eventListener, JsonObject::class.java)
//    }
//
//
//    @Synchronized
//    private fun openSocket() {
//        connection = HubConnectionBuilder.create(ApiUrls.SUPPORT_SOCKET_URL)
//                .withAccessTokenProvider(Single.just(auth.getAccessToken()))
//                .build()
//
//
//        connection.keepAliveInterval = 10000000  // 1000 seconds
//        connection.serverTimeout = 10000000      // 1000 seconds
//
//        try {
//            connection.start().blockingAwait()
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//
//        connection.onClosed {
//            Log.e(SOCKET_TAG, "connection closed")
//            openSocket()
//            connected.postValue(false)
//        }
//        connected.postValue(true)
//        initialListener(auth)
//        Log.e(SOCKET_TAG, "socket connected")
//
//    }
//
//
//    fun restartService() {
//        stopSelf()
//        startSupportChatSocketService()
//    }
//}
//
////start service from any activity
//fun startSupportChatSocketService() {
//    val socketServiceIntent = Intent(context, SupportChatSocketService::class.java)
//    context.startService(socketServiceIntent)
//}