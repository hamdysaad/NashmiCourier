package com.mnasat.nashmi.courier.domain.usecases.orderprocess.ordersteps

import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum


class OrderDeliveringStep(orderModel: OrderModel?, orderRepo: OrderRepo) :
    AbstractOrderStep(orderModel, orderRepo) {


    override fun getOrder(): OrderModel? = orderModel

    override fun getOrderStateEnum(): OrderStateEnum = OrderStateEnum.DELIVERING


    override fun getNextStep(orderModel: OrderModel?): AbstractOrderStep =
        OrderDeliveredStep(orderModel, orderRepo)


}