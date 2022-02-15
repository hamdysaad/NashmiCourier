package com.mnasat.nashmi.courier.presentation.orders.orderacceptence

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object AssigningSingle {
    private val orders = mutableMapOf<String, AssigningCounter>()

    val newOrderLD = MutableLiveData<String?>()

    fun addOrder(orderId: String?) {
        orderId ?: return

        if (orders.containsKey(orderId))
            return

        orders[orderId] = AssigningCounter()

        Log.e("Assigning", "orderAdded" + orderId)
        newOrderLD.postValue(orderId)
    }

    fun getOrder(orderId: String?): AssigningCounter? {
        return orders[orderId]
    }

    fun hasOrder(orderId: String) = orders[orderId]?.isCounting() == true
}


class AssigningCounter {
    private var count: Int = acceptTime()
    val counterLD = MutableLiveData<Int>()

    init {
        startCount()
    }

    private fun startCount() {
        CoroutineScope(Dispatchers.IO).launch {
            repeat(acceptTime()) {
                delay(1000)
                count--
                Log.e("Assigning", "repeat=" + count)
                counterLD.postValue(count)
            }
        }
    }

    private fun acceptTime() = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0

    fun isCounting() = count > 0
}