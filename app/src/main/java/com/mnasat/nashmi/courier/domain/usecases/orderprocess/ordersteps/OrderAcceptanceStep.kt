package com.mnasat.nashmi.courier.domain.usecases.orderprocess.ordersteps

import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum


class OrderAcceptanceStep(orderModel: OrderModel?, orderRepo: OrderRepo) :
    AbstractOrderStep(orderModel, orderRepo) {


    override fun getOrder(): OrderModel? = orderModel

    override fun getOrderStateEnum(): OrderStateEnum = OrderStateEnum.DriverAssigned


    override fun getNextStep(orderModel: OrderModel?): AbstractOrderStep =
        OrderPickupStep(orderModel, orderRepo)


}