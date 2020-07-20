package com.mnasat.nashmi.courier.revamp.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderAcceptanceStep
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

        currentStep = getCurrenctStep()?.getNextStep(orderModel)


        if(currentStep == null){
            liveData.value = Resource.error<AbstractOrderStep>(null , null)
            return liveData
        }

        val orderStatusUpdated = currentStep!!.updateState()

        liveData.addSource(orderStatusUpdated){

            if(it.status == Status.SUCCESS){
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

            else -> OrderAcceptanceStep(orderModel , orderRepo)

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

        /*if (orderModel.orderType != null) {
            orderType = response.order.orderType
            when {
                response.order.orderType == EXTRA_FEES -> {
                    orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_dark_pink_header)
                    btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_darkpink)
                    setStepsColors(R.color.dark_pink)
                }
                response.order.orderType == ORDER_PACKAGE -> {
                    orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_international_orange_header)
                    btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered__international_yellow)
                    setStepsColors(R.color.international_orange)
                }
                response.order.orderType == SPECIAL_ORDER -> {
                    orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_selective_yellow_header)
                    btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_selective_yellow)
                    setSpecialOrderStepsColors(R.color.selective_yellow)
                    ibIssueInvoice.visibility = View.INVISIBLE
                }
                response.order.orderType == OrderType.MERCHANT.toString() -> {
                    orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_merchant_header)
                    btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_merchant)
                    setStepsColors(R.color.brightMaroon)
                    includeOrderReady.visibility = View.VISIBLE
                    tvStoreReceivableOrderReady.text = if (response.order.storeReceivables > 0) response.order.storeReceivables.toString() else "0"
                    FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
                }

                response.order.orderType == OrderType.GROCERY.toString() -> {
                    cv_info_process_order.visibility = View.VISIBLE
                    tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)
                    orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_grocery_header)
                    btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_gorcery)
                    setStepsColors(R.color.dark_slate_blue)
                }
                response.order.orderType == OrderType.PHARMACY.toString() -> {
                    cv_info_process_order.visibility = View.VISIBLE
                    tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)
                    orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_pharmacy_header)
                    btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_pharmacy)
                    setStepsColors(R.color.mountain_meadow)
                }


            }*/

    }


}