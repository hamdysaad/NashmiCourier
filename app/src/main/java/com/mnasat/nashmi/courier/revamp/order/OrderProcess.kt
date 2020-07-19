package com.mnasat.nashmi.courier.revamp.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class OrderProcess(val orderRepo: OrderRepo) {

    private var currentStep : AbstractOrderStep? = null


    fun setCurrentStep(step : AbstractOrderStep){
        this.currentStep = step
        step.updateState()
    }

    fun getCurrenctStep(): AbstractOrderStep? {
       return currentStep
    }

    fun changeOrderState(orderModel: OrderModel?) : LiveData<AbstractOrderStep> {

        val liveData = MutableLiveData<AbstractOrderStep>()

        currentStep = getCurrenctStep()?.getNextStep()?.let{ it ->

            it.updateState()

            it
        }


        liveData.value = currentStep


        return liveData



    }


}