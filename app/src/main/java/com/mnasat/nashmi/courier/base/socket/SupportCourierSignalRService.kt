package com.mnasat.nashmi.courier.base.socket

import android.util.Log
import base.shgardi.basestructure.App
import base.shgardi.basestructure.socket.BaseSocket
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.presentation.utiles.ChatSocketMethodListener
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_TAG
import io.reactivex.subjects.PublishSubject

class SupportCourierSignalRService private constructor(val app: App?) : BaseSocket() {

    companion object {
        var myIntstance: SupportCourierSignalRService?  = null
        var mConnectionId: String? = ""

        @Synchronized
        fun getInstance(app: App): SupportCourierSignalRService = myIntstance ?: SupportCourierSignalRService(app)

    }

   /* val supportReceiveMessage by lazy { PublishSubject.create<JsonObject>() }
    val closedMessage by lazy { PublishSubject.create<JsonObject>() }



    override fun listenMethods() {
        subscribeConnectionInfo()
        supportReceiveMessage()
        closedMessage()
    }

    fun getConnId(): String? {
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
    }*/

}