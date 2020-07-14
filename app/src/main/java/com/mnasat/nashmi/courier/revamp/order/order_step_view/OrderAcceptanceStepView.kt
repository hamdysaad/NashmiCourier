package com.mnasat.nashmi.courier.revamp.order.order_step_view

import com.mnasat.nashmi.courier.revamp.order.OrderModel

class OrderAcceptanceStepView(val order : OrderModel?) : IOrderStepView {


    override fun updateView(handler: StepViewHandler) {
        handler.update(order)
    }


}