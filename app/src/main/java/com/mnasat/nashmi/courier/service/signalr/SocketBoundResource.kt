package com.mnasat.nashmi.courier.service.signalr

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.socket.SEND_MESSAGE_GROUP
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


abstract class SocketBoundResource<ResponseType>
constructor(private val contextProviders: ContextProviders, val signalRService: SignalRService) {

    var itemsData: ResponseType? = null

    private val result = MediatorLiveData<Resource<ResponseType>>()


    init {


        result.postValue(Resource.loading(null))


        val counter = object : CountDownTimer(10 * 1000, 1 * 1000) {
            override fun onFinish() {
                result.postValue(Resource.error<ResponseType>(null, null))
            }

            override fun onTick(millisUntilFinished: Long) {}
        }


        result.postValue(Resource.loading(null))


        signalRService.invokeMethod(event = getEvent(), parameters = getParameter(), onSuccess = {

            counter.cancel()
            counter.start()

            if(getMethodConfirm() == null){
                counter.cancel()
                result.postValue(Resource.success(null))
                onInvokeSuccess()
                return@invokeMethod
            }

            getMethodConfirm()?.let {
                result.removeSource(it)
            }

            getMethodConfirm()?.let { methodConfirm ->
                result.addSource(methodConfirm) {
                    counter.cancel()
                    result.removeSource(methodConfirm)

                    if (it.status == Status.SUCCESS) {
                        result.postValue(Resource.success(it.data))
                        onMethodConfirmSuccess(it)
                    } else
                        result.postValue(Resource.error("Error "))

                }
            }

        }, onError = {
            result.postValue(Resource.error(it))
            onInvokeError(it)
            counter.cancel()
        })
    }

    abstract fun onInvokeSuccess()

    abstract fun onInvokeError(it: String?)

    open fun onMethodConfirmSuccess(it: Resource<ResponseType>){}

    open fun getMethodConfirm(): LiveData<Resource<ResponseType>>? = null

    abstract fun getParameter(): Any

    abstract fun getEvent(): String


    fun asLiveData() = result as LiveData<Resource<ResponseType>>


}