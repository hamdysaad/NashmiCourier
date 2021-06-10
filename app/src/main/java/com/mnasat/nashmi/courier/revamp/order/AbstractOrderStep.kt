package com.mnasat.nashmi.courier.revamp.order

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.revamp.order.order_step_view.StepViewHandler
import com.mnasat.nashmi.courier.revamp.order.order_type.IOrderTypeView
import timber.log.Timber


abstract class AbstractOrderStep(var orderModel: OrderModel?, val orderRepo: OrderRepo) {

     var orderType: OrderType  = orderModel?.getOrderTypeEnum() ?: OrderType.NORMAL

    fun updateState(): LiveData<Resource<OrderModel?>> {

        Timber.e("updateState getOrder()?.id ${getOrder()?.id}")

        //Socket invoke method
       return orderRepo.invokeOrderUpdateStatus(UpdateOrderStatusModel().apply {

            this.orderId = getOrder()?.id

            this.status = getOrderStateEnum()?.status

        })

    }

    fun updateView(stepViewHandler: StepViewHandler?, orderTypeViewHandler: IOrderTypeView?){
        stepViewHandler?.update(getOrder())
        orderTypeViewHandler?.update(getOrder())
    }

    abstract fun getOrder() : OrderModel?


    abstract fun getOrderStateEnum() : OrderStateEnum?

    abstract fun getNextStep(orderModel: OrderModel?): AbstractOrderStep?

}