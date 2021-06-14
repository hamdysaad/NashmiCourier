package com.mnasat.nashmi.courier.revamp.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderAcceptanceStep
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderDeliveredStep
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderDeliveringStep
import com.mnasat.nashmi.courier.revamp.order.order_steps.OrderPickupStep
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import timber.log.Timber

class OrderProcess(val orderRepo: OrderRepo, val signalRService: SignalRService) {


    val orderRefreshLivedata = SingleLiveEvent<AbstractOrderStep?>()

    private var currentStep: AbstractOrderStep? = null

    //r E/testSocket: USER_ORDER__PAID_CONFIRMATION listener={"orderId":"cd862bda-ff76-445e-9570-f8d73e965ee6","isPaid":null}

    val orderPaidConfirmation = MediatorLiveData<AbstractOrderStep?>()
    val orderDeliveredConfirmation = MediatorLiveData<AbstractOrderStep?>()

    init {

        val isPaidConfirmation = signalRService.userOrderPaidConfirmation

        orderPaidConfirmation.addSource(isPaidConfirmation) {

            val isPaid = it?.getAsJsonPrimitive("orderId")?.asString?.toString().equals(currentStep?.orderModel?.id)

            if (isPaid) {
                currentStep?.orderModel?.isPaid = true
            }

            orderPaidConfirmation.postValue(currentStep)

        }

        orderPaidConfirmation.addSource(signalRService.userOrderPaymentTypeUpdated) {

            val isPaid = it?.getAsJsonPrimitive("orderId")?.asString?.toString().equals(currentStep?.orderModel?.id)

            orderPaidConfirmation.postValue(currentStep)

        }

        val isUserOrderRecieveConfirmation = signalRService.userOrderDeliveredConfirmation

        orderDeliveredConfirmation.addSource(isUserOrderRecieveConfirmation) {

            val isDelivered = it?.get("orderId")?.asString?.toString().equals(currentStep?.orderModel?.id)

            if (isDelivered) {
                currentStep?.orderModel?.isDelivered = true
            }

            orderDeliveredConfirmation.postValue(currentStep)
        }
    }

    fun getCurrenctStep(): AbstractOrderStep? {
        return currentStep
    }

    fun changeOrderState(orderModel: OrderModel?): MediatorLiveData<Resource<AbstractOrderStep?>> {

        val liveData = MediatorLiveData<Resource<AbstractOrderStep?>>()

        val nextStep = getCurrenctStep()?.getNextStep(orderModel)


        if (nextStep == null) {
            liveData.value = Resource.error<AbstractOrderStep>("Order Finished", null)
            return liveData
        }

        val orderStatusUpdated = nextStep.updateState()

        liveData.addSource(orderStatusUpdated) {

            if (it.status == Status.SUCCESS) {
                currentStep = nextStep
                orderModel?.orderStatus = currentStep?.getOrderStateEnum()?.status
                currentStep?.orderType = orderModel?.getOrderTypeEnum() ?: OrderType.NORMAL
                liveData.value = Resource.success(currentStep)
            } else {
                liveData.value = Resource(it.status, null, it.message)
            }
        }

        return liveData

    }

    fun initializeOrderProcess(it: Resource<OrderModel?>): Resource<AbstractOrderStep?> {

        Timber.e("it.status ${it.status}")

        if (it.status != Status.SUCCESS) {
            return Resource(it.status, null, it.message)
        }


        val orderModel = it.data

        currentStep = when (orderModel?.orderStatus) {

            OrderStateEnum.DriverAssigned.status -> OrderAcceptanceStep(orderModel, orderRepo)
            OrderStateEnum.PICKUP.status -> OrderPickupStep(orderModel, orderRepo)
            OrderStateEnum.DELIVERING.status -> OrderDeliveringStep(orderModel, orderRepo)
            OrderStateEnum.DELIVERED.status -> OrderDeliveredStep(orderModel, orderRepo)

            else -> OrderDeliveredStep(orderModel, orderRepo)

        }

        currentStep?.orderType = orderModel?.getOrderTypeEnum() ?: OrderType.NORMAL

        return Resource(it.status, currentStep, it.message)

    }


    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<Resource<AbstractOrderStep?>> {
        val liveData = MediatorLiveData<Resource<AbstractOrderStep?>>()

        val orderModel = currentStep?.orderModel

        if (issueInvoiceModel.orderId == null) {
            liveData.value = Resource.error<AbstractOrderStep>("Order Finished", null)
            return liveData
        }

        //Invoke send Issue invoice
        Timber.e("sendIssueInvoice getOrder()?.id ${issueInvoiceModel?.orderId}")

        //Socket invoke method
        val orderStatusUpdated = orderRepo.invokeSendIssueInvoice(issueInvoiceModel)

        liveData.addSource(orderStatusUpdated) {

            if (it.status == Status.SUCCESS) {
                orderModel?.orderStatus = currentStep?.getOrderStateEnum()?.status
                orderModel?.price = issueInvoiceModel.invoicePrice?.toDouble()

                if (orderModel?.shouldUpdateOrderToPickingUp() == true)
                    liveData.addSource(changeOrderState(orderModel)) {
                        if (it.status == Status.SUCCESS) {
                            liveData.value = Resource.success(currentStep)
                            orderRefreshLivedata.value = currentStep
                        } else
                            liveData.value = Resource(it.status, null, it.message)
                    }
                else {
                    liveData.value = Resource.success(currentStep)
                    orderRefreshLivedata.value = currentStep
                }


            } else {
                liveData.value = Resource(it.status, null, it.message)
            }
        }

        return liveData
    }

    fun finishOrder() {
        currentStep?.orderModel = null
    }

    fun sendUpdateLocation(request: SendDriverLocationModel) {
    }

    fun cancelOrderBySocket(it: CancelOrderModel): LiveData<Resource<Boolean?>> {
        return orderRepo.cancelOrderBySocket(it)

    }


}