package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.utilis.SingleLiveEvent

class EventLiveDataSingle private constructor(val context: Context, val ordersRepo: OrderRepo) {


    val dispatchedOrderLD = SingleLiveEvent<String>()
    val orderDeliveredLD = MutableLiveData<String?>()
    val orderCanceledLD = SingleLiveEvent<String>()
    val eventLiveData = SingleLiveEvent<Any>()
    val socketLiveData = SingleLiveEvent<JsonObject>()
    val notificationLiveData = SingleLiveEvent<RemoteMessage>()
    val suspendUserLiveData = SingleLiveEvent<String>()


    val suspendUserObserver = Observer<String> {



    }

    val orderDeliveredObserver = Observer<String?> {

    }


    val dispatchedOrderObserver = Observer<String> {
    }

    val eventLiveDataObserver = Observer<Any> { event ->

    }


    init {
        registerObservers()
    }


    //on foreground state
    fun registerObservers() {

        try {
            eventLiveData.observeForever(eventLiveDataObserver)
            dispatchedOrderLD.observeForever(dispatchedOrderObserver)
            orderDeliveredLD.observeForever(orderDeliveredObserver)
            suspendUserLiveData.observeForever(suspendUserObserver)
        } catch (ex: Exception) {
        }


    }

    //on background state
    fun unRegisterObservers() {
        eventLiveData.removeObserver(eventLiveDataObserver)
        dispatchedOrderLD.removeObserver(dispatchedOrderObserver)
        orderDeliveredLD.removeObserver(orderDeliveredObserver)
        suspendUserLiveData.removeObserver(suspendUserObserver)
    }




    companion object {
        private var instance: EventLiveDataSingle? = null

        @Synchronized
        fun getInstance(context: Context, ordersRepo: OrderRepo): EventLiveDataSingle? {
            if (instance == null)
                instance = EventLiveDataSingle(context, ordersRepo)

            return instance
        }


    }
}