package com.mnasat.nashmi.courier.base.signalr

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


abstract class SocketBoundResource<ResponseType> constructor(private val contextProviders: ContextProviders, val courierSignalRService: CourierSignalRService) {

    var itemsData: ResponseType? = null

    private val result = MediatorLiveData<Resource<ResponseType>>()

    init {

        var counter: CountDownTimer? = null


        GlobalScope.launch(contextProviders.IO) {


            GlobalScope.launch(contextProviders.Main) {

                counter = object : CountDownTimer(10 * 1000, 1 * 1000) {
                    override fun onFinish() {
                        result.postValue(Resource.error<ResponseType>(null, null))
                    }

                    override fun onTick(millisUntilFinished: Long) {}
                }
            }


            result.postValue(Resource.loading(null))


            courierSignalRService.invokeMethod(event = getEvent(), parameters = getParameter(), onSuccess = {

                counter?.cancel()

                if (getMethodConfirm() == null) {
                    result.postValue(Resource.success(getSuccessData()))
                    onInvokeSuccess(null)
                }
                else {

                    GlobalScope.launch(contextProviders.Main) {
                        result.removeSource(getMethodConfirm()!!)
                        result.addSource(getMethodConfirm()!!) {
                            counter?.cancel()
                            result.removeSource(getMethodConfirm()!!)
                            if (it.status == Status.SUCCESS) {
                                result.postValue(Resource.success(it.data))
                                onInvokeSuccess(it.data)
                            } else
                                result.postValue(Resource.error<ResponseType>(null, null))
                        }
                    }
                }

            }, onError = {
                result.postValue(Resource.error(it))
                onInvokeError(it)
                counter?.cancel()
            })

        }
    }

    open fun getSuccessData(): ResponseType ? = null

    abstract fun onInvokeSuccess(data :  ResponseType?)

    abstract fun onInvokeError(it: String?)

    open fun onMethodConfirmSuccess(it: Resource<ResponseType>) {}

    open fun getMethodConfirm(): LiveData<Resource<ResponseType>>? = null

    abstract fun getParameter(): Any

    abstract fun getEvent(): String


    fun asLiveData() = result as LiveData<Resource<ResponseType>>


}