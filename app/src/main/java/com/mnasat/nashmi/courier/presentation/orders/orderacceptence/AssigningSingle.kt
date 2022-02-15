package com.mnasat.nashmi.courier.presentation.orders.orderacceptence

import android.util.Log
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object AssigningSingle {
    private val orders = mutableMapOf<String, AssigningCounter>()

    fun addOrder(orderId: String?) {
        orderId ?: return

        if (orders.containsKey(orderId))
            return

        orders[orderId] = AssigningCounter()
    }


    fun hasOrder(orderId: String) = orders[orderId]?.isCounting() == true
}


class AssigningCounter {
    private var count: Int = 0

    init {
        startCount()
    }

    private fun startCount() {
        CoroutineScope(Dispatchers.IO).launch {
            repeat(acceptTime()) {
                delay(1000)
                count--
            }
        }
    }

    private fun acceptTime() = GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0

    fun isCounting() = count > 0
}