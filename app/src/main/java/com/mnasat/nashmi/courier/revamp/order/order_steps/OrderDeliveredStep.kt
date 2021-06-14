package com.mnasat.nashmi.courier.revamp.order.order_steps

import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.revamp.order.*


class OrderDeliveredStep(orderModel: OrderModel?, orderPref: OrderRepo) : AbstractOrderStep(orderModel,  orderPref){


    override fun getOrder(): OrderModel?  = orderModel

    override fun getOrderStateEnum(): OrderStateEnum? = OrderStateEnum.DELIVERED


    override fun getNextStep(orderModel: OrderModel?): AbstractOrderStep? = OrderFinishedStep(orderModel , orderRepo)


}