package com.mnasat.nashmi.courier.revamp.order

class OrderProcess(val orderRepo: OrderRepo) {

    private var currentStep : AbstractOrderStep? = null


    fun setCurrentStep(step : AbstractOrderStep){
        this.currentStep = step
        step.updateState()
    }

    fun getCurrenctStep(): AbstractOrderStep? {
       return currentStep
    }


}