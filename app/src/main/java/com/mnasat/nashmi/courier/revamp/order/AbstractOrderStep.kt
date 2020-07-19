package com.mnasat.nashmi.courier.revamp.order

import com.mnasat.nashmi.courier.revamp.order.order_step_view.StepViewHandler


abstract class AbstractOrderStep(val orderPref: OrderPref) {

    fun updateState(){

    }

    fun updateView(stepViewHandler : StepViewHandler?){
        stepViewHandler?.update(getOrder())
    }

    abstract fun getOrder() : OrderModel?


    abstract fun getOrderStateEnum() : OrderStateEnum?

    abstract fun getNextStep(): AbstractOrderStep
}