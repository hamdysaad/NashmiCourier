package com.mnasat.nashmi.courier.domain.usecases.orderprocess

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.presentation.listeners.OrderStepViewHandler
import com.mnasat.nashmi.courier.presentation.listeners.OrderTypeView
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import timber.log.Timber


abstract class AbstractOrderStep(var orderModel: OrderModel?, val orderRepo: OrderRepo) {

    var orderType: OrderType = orderModel?.getOrderTypeEnum() ?: OrderType.NORMAL

    fun updateState(): LiveData<Resource<OrderModel?>> {

        Timber.e("updateState getOrder()?.id ${getOrder()?.id}")

        //Socket invoke method
        return orderRepo.invokeOrderUpdateStatus(UpdateOrderStatusModel().apply {

            this.orderId = getOrder()?.id

            this.status = getOrderStateEnum()?.status

        })

    }

    fun updateView(
        orderStepViewHandler: OrderStepViewHandler?,
        orderTypeViewHandler: OrderTypeView?
    ) {
        orderStepViewHandler?.update(getOrder())
        orderTypeViewHandler?.update(getOrder())
    }

    abstract fun getOrder(): OrderModel?


    abstract fun getOrderStateEnum(): OrderStateEnum?

    abstract fun getNextStep(orderModel: OrderModel?): AbstractOrderStep?

}