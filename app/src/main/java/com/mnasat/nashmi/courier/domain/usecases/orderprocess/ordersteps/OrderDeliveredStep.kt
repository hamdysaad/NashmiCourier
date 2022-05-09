package com.mnasat.nashmi.courier.domain.usecases.orderprocess.ordersteps

import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum


class OrderDeliveredStep(orderModel: OrderModel?, orderPref: OrderRepo) : AbstractOrderStep(orderModel,  orderPref){


    override fun getOrder(): OrderModel?  = orderModel

    override fun getOrderStateEnum(): OrderStateEnum = OrderStateEnum.DELIVERED


    override fun getNextStep(orderModel: OrderModel?): AbstractOrderStep = OrderFinishedStep(orderModel , orderRepo)


}