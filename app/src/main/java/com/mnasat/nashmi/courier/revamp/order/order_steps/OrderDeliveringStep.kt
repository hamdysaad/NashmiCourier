package com.mnasat.nashmi.courier.revamp.order.order_steps

import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.revamp.order.*


class OrderDeliveringStep(orderModel: OrderModel?, orderRepo: OrderRepo) : AbstractOrderStep(orderModel,  orderRepo){





    override fun getOrder(): OrderModel?  = orderModel

    override fun getOrderStateEnum(): OrderStateEnum? = OrderStateEnum.DELIVERING


    override fun getNextStep(orderModel: OrderModel?): AbstractOrderStep? = OrderDeliveredStep(orderModel , orderRepo)


}