package com.mnasat.nashmi.courier.revamp.order.order_steps

import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.revamp.order.AbstractOrderStep
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderPref
import com.mnasat.nashmi.courier.revamp.order.OrderStateEnum


class OrderAcceptanceStep(private val order: OrderModel?, asJsonObject: JsonObject, orderPref: OrderPref) : AbstractOrderStep(orderPref){


    override fun getOrder(): OrderModel? {
        TODO("Not yet implemented")
    }


    override fun getOrderStateEnum(): OrderStateEnum? {
        return OrderStateEnum.ACCEPTANCE
    }

    override fun getNextStep(): AbstractOrderStep {
        TODO("Not yet implemented")
    }


}