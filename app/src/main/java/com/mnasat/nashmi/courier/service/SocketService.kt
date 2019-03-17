package com.mnasat.nashmi.courier.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.smartarmenia.dotnetcoresignalrclientjava.*

open class SocketService : Service(), HubConnectionListener {

    private val myBinder = LocalBinder()
    private val connection: HubConnection =
            WebSocketHubConnectionP2(SERVER_URL, TOKEN) as HubConnection


    override fun onBind(intent: Intent): IBinder {
        return myBinder
    }

    override fun onDestroy() {
        super.onDestroy()
        if (connection.isConnected) {
            connection.disconnect()
        }
    }



    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val connect = connectSocket()
        Thread(connect).start()
        connection.addListener(this)
        return START_STICKY
    }

    fun sendMessage(event: String, parameters: Any) {
        try {
            connection.invoke(event, parameters)
        } catch (e: RuntimeException) {
            onError(e)

        }
    }


    override fun onConnected() {
        isRunning = true
        Log.d("Socket Service","connected")
    }

    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
        isRunning = false
        Log.d("Socket Service","disconnected")

    }

    override fun onError(exception: Exception?) {

        exception!!.printStackTrace()
    }

    internal inner class connectSocket : Runnable {
        override fun run() {
            connection.connect()
        }
    }

    fun subscribe(event: String, eventListener: HubEventListener) {
        connection.subscribeToEvent(event, eventListener)
    }

    inner class LocalBinder : Binder() {
        val service: SocketService
            get() {
                return this@SocketService

            }
    }

    companion object {


        var isRunning = false
        val SERVER_URL = "http://stage.nashmi.co/socket"
        val TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN,"")
    }


}