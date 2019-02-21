package com.mnasat.nashmi.courier.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.smartarmenia.dotnetcoresignalrclientjava.*

class SocketService : Service(), HubConnectionListener {

    private val myBinder = LocalBinder()
    private val connection: HubConnection =
            WebSocketHubConnectionP2(SERVER_URL, TOKEN)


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
    }

    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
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
        val SERVER_URL = "http://stage.nashmi.co/socket"
        val TOKEN = "Bearer " + "a4628304fad4f50b2b08726274e20584fcad7772def44ec3430495acf6a65292"
    }


}