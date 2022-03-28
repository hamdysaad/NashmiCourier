package com.mnasat.nashmi.courier.presentation.assigning

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle

object AssigningSingle {
    private val orders: MutableList<AssigningOrder> = mutableListOf()

    val newOrderLD = MutableLiveData<String?>()

    fun addOrder(orderId: String?) {
        orderId ?: return

        if (hasOrder(orderId))
            return

        orders.add(AssigningOrder().apply {
            this.orderId = orderId
            this.counter = AssigningCounter()
            this.isDisplayed = false
        })

        AssigningLog.e("order=$orderId")
        newOrderLD.postValue(orderId)
    }

    fun getOrder(orderId: String?): AssigningOrder? {
        return orders.firstOrNull { it.orderId == orderId }
    }

    fun hasOrder(orderId: String?): Boolean {
        return orders.any { it.orderId == orderId }
    }

    fun setOrderDisplayed(orderId: String?) {
        orders.firstOrNull { it.orderId == orderId }?.apply {
            isDisplayed = true
        }
    }

    fun isOrderDisplayed(orderId: String?): Boolean {
        return orders.firstOrNull { it.orderId == orderId }?.isDisplayed ?: false

    }

    fun rejectOrder(orderId: String?) {
        AssigningLog.e("rejectOrder=$orderId")
        orders.firstOrNull()?.apply {
            isDisplayed = true
            counter?.stopCounter()
        }
    }
}