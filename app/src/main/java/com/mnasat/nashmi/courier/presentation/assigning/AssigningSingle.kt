package com.mnasat.nashmi.courier.presentation.assigning

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle

object AssigningSingle {
    private val orders: MutableList<AssigningOrder> = mutableListOf()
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
        onOrderAdded(orderId)
    }

    private fun onOrderAdded(orderId: String) {
        AssigningLog.e("newOrderLD" + " has order=" + hasOrder(orderId))

        if (isOrderDisplayed(orderId))
            return

        setOrderDisplayed(orderId)

        NashmiApplication.getAppInstance()?.mCurrentActivity?.let {
            AssigningLog.str(" AssigningActivity.start()")
            AssigningActivity.start(it, orderId)
        }
    }

    fun getOrder(orderId: String?): AssigningOrder? {
        return orders.firstOrNull { it.orderId == orderId }
    }

    private fun hasOrder(orderId: String?): Boolean {
        return orders.any { it.orderId == orderId }
    }

    private fun setOrderDisplayed(orderId: String?) {
        orders.firstOrNull { it.orderId == orderId }?.apply {
            isDisplayed = true
        }
    }

    private fun isOrderDisplayed(orderId: String?): Boolean {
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