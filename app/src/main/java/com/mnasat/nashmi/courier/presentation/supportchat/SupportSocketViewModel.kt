package com.mnasat.nashmi.courier.presentation.supportchat

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.socket.SupportCourierSignalRService
import com.mnasat.nashmi.courier.domain.models.requests.SendMessageRequest
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_NUMBER
import com.mnasat.nashmi.courier.presentation.utiles.SUPPORT_SEND_MESSAGE
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers


class SupportSocketViewModel : ViewModel() {

    val receivedMessage = MutableLiveData<JsonObject>()
    val closedSession = MutableLiveData<String>()

    var supportSocketInstance = SupportCourierSignalRService.getInstance()

    fun listenReceiveMessage() {
        supportSocketInstance?.supportReceiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    receivedMessage.postValue(it)

                })

    }

    fun sendMessage(request: SendMessageRequest) {
        request.connectionId = supportSocketInstance?.getConnId()
//        if (OrderStatePrefs.hasOrder()) {
        request.orderId = FastSave.getInstance().getString(ORDER_ID, "")
        request.orderNumber = FastSave.getInstance().getString(ORDER_NUMBER, "")
//        }
        supportSocketInstance?.invokeMethod(SUPPORT_SEND_MESSAGE, request, {}, {})
    }


    fun listenCloseSession() {
        supportSocketInstance?.closedMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val sessionId = it!!.get("id").asString
                    closedSession.postValue(sessionId)
                })
    }
}