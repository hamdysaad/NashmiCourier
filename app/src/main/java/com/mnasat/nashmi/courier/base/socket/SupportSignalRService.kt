package com.mnasat.nashmi.courier.base.socket

import android.util.Log
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.presentation.utiles.ChatSocketMethodListener
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_TAG
import io.reactivex.subjects.PublishSubject
import timber.log.Timber

class SupportSignalRService private constructor() : SignalRService() {

    val supportReceiveMessage by lazy { PublishSubject.create<JsonObject>() }
    val closedMessage by lazy { PublishSubject.create<JsonObject>() }

    companion object {
        var myIntstance: SupportSignalRService? = null
        var mConnectionId: String? = ""

        @Synchronized
        fun getInstance(): SupportSignalRService? {
            if (myIntstance == null) {
                Timber.e("getInstance")
                myIntstance = SupportSignalRService()
                myIntstance?.reconnect()
            }
            return myIntstance
        }
    }

    override fun listenMethods() {
        subscribeConnectionInfo()
        supportReceiveMessage()
        closedMessage()
    }

    override fun getConnId(): String? {
        return mConnectionId
    }

    private fun subscribeConnectionInfo() {

        subscribe(ChatSocketMethodListener.CONNECTION_INFO.method, Action1 { infoObject: JsonObject ->
            Log.e(SOCKET_TAG, "$infoObject")
            mConnectionId = infoObject.get("connectionId")!!.asString

            Log.d("TestingConnectionId ", "support id = " + mConnectionId)
        })

    }

    private fun supportReceiveMessage() {
        subscribe(ChatSocketMethodListener.SUPPORT_RECEIVE_MESSAGE.method, Action1 { infoObject: JsonObject ->
            Log.e(SOCKET_TAG, "$infoObject")
            supportReceiveMessage.onNext(infoObject)

        })

    }

    private fun closedMessage() {

        subscribe(ChatSocketMethodListener.SUPPORT_CLOSE_MESSAGE.method, Action1 { infoObject: JsonObject ->
            Log.e(SOCKET_TAG, "$infoObject")
            closedMessage.onNext(infoObject)
        })

    }

    override fun getSocketUrl(): String? {
        return ApiUrlsConstants.SUPPORT_SOCKET_URL
    }


}