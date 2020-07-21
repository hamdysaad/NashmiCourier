package com.mnasat.nashmi.courier.revamp.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderAcceptanceStep
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderDeliveredStep
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderDeliveringStep
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderPickupStep
import timber.log.Timber

class OrderProcess(val orderRepo: OrderRepo) {

    private var currentStep : AbstractOrderStep? = null


    /*fun setCurrentStep(step : AbstractOrderStep){
        this.currentStep = step
        step.updateState()
    }*/

    fun getCurrenctStep(): AbstractOrderStep? {
       return currentStep
    }

    fun changeOrderState(orderModel: OrderModel?) : MediatorLiveData<Resource<AbstractOrderStep?>> {

        val liveData = MediatorLiveData<Resource<AbstractOrderStep?>>()

        val nextStep = getCurrenctStep()?.getNextStep(orderModel)


        if(nextStep == null){
            liveData.value = Resource.error<AbstractOrderStep>("Order Finished" , null)
            return liveData
        }

        val orderStatusUpdated = nextStep.updateState()

        liveData.addSource(orderStatusUpdated){

            if(it.status == Status.SUCCESS){
                currentStep = nextStep
                orderModel?.orderStatus = currentStep?.getOrderStateEnum()?.status
                liveData.value = Resource.success(currentStep)
            }else{
                liveData.value = Resource(it.status , null , it.message)
            }
        }

        return liveData

    }

    fun initializeOrderProcess(it: Resource<OrderModel?>): Resource<AbstractOrderStep?> {

        Timber.e("it.status ${it.status}")

        if(it.status != Status.SUCCESS){
            return Resource(it.status , null , it.message)
        }


        val orderModel = it.data

        currentStep = when(orderModel?.orderStatus){

            OrderStateEnum.DriverAssigned.status -> OrderAcceptanceStep(orderModel , orderRepo)
            OrderStateEnum.PICKUP.status -> OrderPickupStep(orderModel , orderRepo)
            OrderStateEnum.DELIVERING.status -> OrderDeliveringStep(orderModel , orderRepo)
            OrderStateEnum.DELIVERED.status -> OrderDeliveredStep(orderModel , orderRepo)

            else -> OrderDeliveredStep(orderModel , orderRepo)

        }


        currentStep?.orderType =  when(orderModel?.orderType){

            OrderType.NORMAL.type -> OrderType.NORMAL
            OrderType.GROCERY.type -> OrderType.GROCERY
            OrderType.MERCHANT.type -> OrderType.MERCHANT
            OrderType.PACKAGE.type -> OrderType.PACKAGE
            OrderType.SEARCH.type -> OrderType.SEARCH
            OrderType.PHARMACY.type -> OrderType.PHARMACY
            OrderType.SERVE.type -> OrderType.SERVE

            else -> OrderType.NORMAL
        }


        return Resource(it.status , currentStep , it.message)

    }


}