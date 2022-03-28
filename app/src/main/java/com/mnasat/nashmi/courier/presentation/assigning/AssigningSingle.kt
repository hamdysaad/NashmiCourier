package com.mnasat.nashmi.courier.presentation.assigning

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle

object AssigningSingle {
    private val orders = mutableMapOf<String, AssigningCounter>()

    val newOrderLD = MutableLiveData<String?>()

    fun addOrder(orderId: String?) {
        orderId ?: return

        if (orders.containsKey(orderId))
            return

        orders[orderId] = AssigningCounter()

        AssigningLog.e("order=$orderId")
        newOrderLD.postValue(orderId)
    }

    fun getOrder(orderId: String?): AssigningCounter? {
        return orders[orderId]
    }

    fun hasOrder(orderId: String?): Boolean {
        return orders.containsKey(orderId)
    }

    fun rejectOrder(orderId: String?) {
        RunningShiftSingle.getActiveShifts()
        AssigningLog.e("rejectOrder=$orderId")
        orders[orderId]?.stopCounter()
    }
}